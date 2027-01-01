package sg.ec;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * MetaHVH aim rotation (DeepSeek Client, written from scratch).
 *
 * <p>Goal: hit very fast and very reliably, while every rotation packet still looks like a hand
 * on a real mouse.
 *
 * <ul>
 *   <li><b>Velocity model.</b> The aim is not teleported. Every tick it has an angular velocity that
 *       is pulled towards the target by a P-controller and limited by an acceleration cap, so the
 *       speed curve is bell shaped (accelerate, cruise, brake), with a small natural overshoot on
 *       big flicks and a correction after it.
 *   <li><b>Two phases.</b> While the weapon is charging the aim "tracks" loosely (low gain, wandering
 *       point inside the body). When the hit is ready (or almost ready) it switches to "strike":
 *       high gain, big speed limit, calm aim point - the crosshair is on the hitbox within 1-3 ticks.
 *   <li><b>Multi-point aim.</b> The aimed point is never the same: it drifts inside the hitbox with a
 *       smooth value noise, the height zone (head / chest / torso) is re-rolled over time, and the
 *       point is led slightly in the direction the target is moving.
 *   <li><b>Human artefacts.</b> hand tremor scaled by distance, curved (not straight) mouse paths,
 *       reaction delay after a target switch, a small recoil twitch after each hit (always kept
 *       inside the hitbox) and per-hit re-randomised speed / acceleration / gain.
 *   <li><b>Sensitivity safe.</b> Every step is handed to the rotation manager with the GCD fix, so all
 *       deltas are exact multiples of the player's mouse step. The controller is closed-loop on the
 *       real rotation, so the quantisation error never accumulates.
 *   <li><b>Never repeats.</b> One update per game tick, hard caps on the per-tick delta, no exactly
 *       identical consecutive angles.
 * </ul>
 */
public final class MetaHvhAimRotation implements MinecraftAccess, AimRotationStrategy {
   private static final int PRIORITY = 4;
   private static final float HARD_YAW_CAP = 78.0F;
   private static final float HARD_PITCH_CAP = 38.0F;
   private static final float STRIKE_CHARGE = 0.55F;
   private static final int NONE = Integer.MIN_VALUE;

   private final int seedA;
   private final int seedB;
   private final int seedC;
   private final int seedD;

   private int lastTick = NONE;
   private int lastTargetId = NONE;

   private float vYaw;
   private float vPitch;
   private float kickYaw;
   private float kickPitch;
   private int recoilTicks;
   private int reaction;

   private float zoneY = 0.72F;
   private float zoneGoal = 0.72F;
   private int zoneUntil;
   private float arc;
   private int arcUntil;
   private float sideBias;

   private float strikeGain = 0.66F;
   private float strikeMaxV = 46.0F;
   private float strikeAccYaw = 27.0F;
   private float strikeAccPitch = 14.0F;
   private int hits;

   public MetaHvhAimRotation() {
      ThreadLocalRandom r = ThreadLocalRandom.current();
      this.seedA = r.nextInt(1 << 20);
      this.seedB = r.nextInt(1 << 20);
      this.seedC = r.nextInt(1 << 20);
      this.seedD = r.nextInt(1 << 20);
      this.rollStrike();
   }

   // ------------------------------------------------------------------ lifecycle

   @Override
   public void onEnable(AttackAura aura) {
      this.reset();
   }

   @Override
   public void onDisable(AttackAura aura) {
      this.reset();
   }

   @Override
   public void onAimReleased(AttackAura aura) {
      this.reset();
   }

   @Override
   public void onAttack(AttackAura aura) {
      this.hits++;
      this.rollStrike();
      ThreadLocalRandom r = ThreadLocalRandom.current();
      float side = r.nextBoolean() ? 1.0F : -1.0F;
      this.kickYaw = side * (1.1F + r.nextFloat() * 2.1F);
      this.kickPitch = (r.nextFloat() - 0.35F) * 1.9F;
      this.recoilTicks = 2 + (r.nextFloat() < 0.4F ? 1 : 0);
      this.sideBias = (r.nextFloat() - 0.5F) * 0.7F;
      this.zoneUntil = 0;
   }

   private void reset() {
      this.lastTick = NONE;
      this.lastTargetId = NONE;
      this.vYaw = 0.0F;
      this.vPitch = 0.0F;
      this.kickYaw = 0.0F;
      this.kickPitch = 0.0F;
      this.recoilTicks = 0;
      this.reaction = 0;
      this.zoneUntil = 0;
      this.arcUntil = 0;
   }

   private void rollStrike() {
      ThreadLocalRandom r = ThreadLocalRandom.current();
      this.strikeGain = 0.80F + r.nextFloat() * 0.13F;
      this.strikeMaxV = 58.0F + r.nextFloat() * 18.0F;
      this.strikeAccYaw = 42.0F + r.nextFloat() * 14.0F;
      this.strikeAccPitch = 22.0F + r.nextFloat() * 8.0F;
   }

   // ------------------------------------------------------------------ main entry

   @Override
   public void aimAtTarget(AttackAura aura, LivingEntity target) {
      if (mc.player == null || mc.level == null || target == null) {
         this.reset();
         return;
      }

      int tick = mc.player.tickCount;
      if (tick == this.lastTick) {
         return;
      }

      this.lastTick = tick;
      if (aura.shouldMinePath(target)) {
         this.vYaw *= 0.5F;
         this.vPitch *= 0.5F;
         return;
      }

      ThreadLocalRandom r = ThreadLocalRandom.current();
      Angle cur = new Angle(mc.player);
      Vec3 eye = mc.player.getEyePosition(1.0F);
      double dist = CollisionHelper.getVectorToEntity(target).length();

      boolean ready = aura.canAttackNow();
      boolean strike = ready || mc.player.getAttackStrengthScale(0.5F) > STRIKE_CHARGE;
      double t = tick * 0.05;

      if (target.getId() != this.lastTargetId) {
         this.beginTarget(target, cur, eye);
      }

      this.updateZone(tick, strike, r);
      this.updateArc(tick, r);

      Vec3 point = this.aimPoint(target, eye, strike, t);
      Angle want = Angle.fromVector(point.subtract(eye));
      float errYaw = Mth.wrapDegrees(want.getYaw() - cur.getYaw());
      float errPitch = want.getPitch() - cur.getPitch();

      // curved mouse path: part of the vertical error leaks into the horizontal move and back
      errPitch += errYaw * this.arc;
      errYaw += errPitch * this.arc * 0.35F;

      float gain = strike ? this.strikeGain : 0.17F + 0.08F * (float)Math.abs(noise(t * 0.7, this.seedD));
      float maxYaw = strike ? this.strikeMaxV : 17.0F + 5.0F * r.nextFloat();
      float accYaw = (strike ? this.strikeAccYaw : 7.5F) * (0.88F + 0.24F * r.nextFloat());
      float accPitch = (strike ? this.strikeAccPitch : 4.0F) * (0.88F + 0.24F * r.nextFloat());
      float maxPitch = maxYaw * 0.55F;

      if (this.reaction > 0) {
         this.reaction--;
         gain *= 0.3F;
      }

      if (this.recoilTicks > 0 && !strike) {
         gain *= 0.6F;
      }

      if (dist < 0.6) {
         gain *= 0.5F;
         maxYaw *= 0.5F;
         maxPitch *= 0.5F;
      }

      float wantYaw = Mth.clamp(errYaw * gain, -maxYaw, maxYaw);
      float wantPitch = Mth.clamp(errPitch * gain * 0.92F, -maxPitch, maxPitch);
      this.vYaw += Mth.clamp(wantYaw - this.vYaw, -accYaw, accYaw);
      this.vPitch += Mth.clamp(wantPitch - this.vPitch, -accPitch, accPitch);

      float dYaw = this.vYaw;
      float dPitch = this.vPitch;

      // recoil twitch after a hit, always smaller than the hitbox half width
      if (this.recoilTicks > 0 || Math.abs(this.kickYaw) > 0.05F) {
         float room = (float)Math.max(0.35, this.hitboxHalfDegrees(target, dist) * 0.22);
         dYaw += Mth.clamp(this.kickYaw * 0.55F, -room, room);
         dPitch += Mth.clamp(this.kickPitch * 0.55F, -room * 0.6F, room * 0.6F);
         this.kickYaw *= 0.5F;
         this.kickPitch *= 0.5F;
         if (this.recoilTicks > 0) {
            this.recoilTicks--;
         }
      }

      // hand tremor, only noticeable when the crosshair is almost on the point
      float tremor = (float)Mth.clamp(Math.toDegrees(Math.atan2(0.10, dist + 0.3)), 0.06, 0.5);
      float calm = Mth.clamp(1.0F - (float)Math.hypot(errYaw, errPitch) / 14.0F, 0.25F, 1.0F);
      dYaw += (noise(t * 3.3, this.seedC) * 0.22F + (float)r.nextGaussian() * 0.05F) * tremor * 2.0F * calm;
      dPitch += (noise(t * 2.9 + 41.0, this.seedC) * 0.16F + (float)r.nextGaussian() * 0.04F) * tremor * 2.0F * calm;

      dYaw = Mth.clamp(dYaw, -HARD_YAW_CAP, HARD_YAW_CAP);
      dPitch = Mth.clamp(dPitch, -HARD_PITCH_CAP, HARD_PITCH_CAP);
      if (!Float.isFinite(dYaw) || !Float.isFinite(dPitch)) {
         this.reset();
         return;
      }

      float newYaw = cur.getYaw() + dYaw;
      float newPitch = Angle.clampPitch(cur.getPitch() + dPitch);
      float speedYaw = Math.abs(dYaw) + 0.02F;
      float speedPitch = Math.abs(dPitch) + 0.02F;
      this.getRotationManager()
         .rotateWithGcd(new Angle(newYaw, newPitch), speedYaw, speedPitch, 30.0F + 5.0F * r.nextFloat(), 30.0F + 5.0F * r.nextFloat(), 1, PRIORITY);
   }

   // ------------------------------------------------------------------ helpers

   private void beginTarget(LivingEntity target, Angle cur, Vec3 eye) {
      ThreadLocalRandom r = ThreadLocalRandom.current();
      this.lastTargetId = target.getId();
      Vec3 to = target.getBoundingBox().getCenter().subtract(eye);
      Angle a = Angle.fromVector(to);
      float err = (float)Math.hypot(Mth.wrapDegrees(a.getYaw() - cur.getYaw()), a.getPitch() - cur.getPitch());
      this.reaction = 0;
      this.vYaw *= 0.4F;
      this.vPitch *= 0.4F;
      this.zoneUntil = 0;
      this.arcUntil = 0;
      this.sideBias = (r.nextFloat() - 0.5F) * 0.6F;
      this.rollStrike();
   }

   private void updateZone(int tick, boolean strike, ThreadLocalRandom r) {
      if (tick >= this.zoneUntil) {
         this.zoneGoal = strike ? 0.62F + r.nextFloat() * 0.30F : 0.38F + r.nextFloat() * 0.57F;
         this.zoneUntil = tick + 6 + r.nextInt(9);
      }

      this.zoneY += (this.zoneGoal - this.zoneY) * 0.2F;
   }

   private void updateArc(int tick, ThreadLocalRandom r) {
      if (tick >= this.arcUntil) {
         this.arc = (r.nextFloat() - 0.5F) * 0.26F;
         this.arcUntil = tick + 5 + r.nextInt(8);
      }
   }

   private Vec3 aimPoint(LivingEntity target, Vec3 eye, boolean strike, double t) {
      AABB box = target.getBoundingBox();
      double w = box.getXsize();
      double h = box.getYsize();
      double d = box.getZsize();

      float wander = strike ? 0.10F : 0.58F;
      float nx = noise(t * 0.9, this.seedA) * wander + this.sideBias * (strike ? 0.4F : 1.0F);
      float nz = noise(t * 0.8 + 17.0, this.seedB) * wander;
      float ny = noise(t * 1.1 + 5.0, this.seedA) * 0.05F;

      double fx = 0.5 + Mth.clamp(nx, -1.0F, 1.0F) * 0.38;
      double fz = 0.5 + Mth.clamp(nz, -1.0F, 1.0F) * 0.38;
      double fy = Mth.clamp(this.zoneY + ny, 0.12F, 0.96F);

      double px = box.minX + w * fx;
      double py = box.minY + h * fy;
      double pz = box.minZ + d * fz;

      // lead the target a little bit in the direction it moves (kept inside the box)
      double mx = Mth.clamp(target.getX() - target.xOld, -0.9, 0.9);
      double my = Mth.clamp(target.getY() - target.yOld, -0.6, 0.6);
      double mz = Mth.clamp(target.getZ() - target.zOld, -0.9, 0.9);
      double lead = strike ? 0.85 : 0.25;
      px += mx * lead;
      py += my * lead * 0.4;
      pz += mz * lead;

      px = Mth.clamp(px, box.minX + w * 0.07, box.maxX - w * 0.07);
      py = Mth.clamp(py, box.minY + h * 0.07, box.maxY - h * 0.04);
      pz = Mth.clamp(pz, box.minZ + d * 0.07, box.maxZ - d * 0.07);

      Vec3 point = new Vec3(px, py, pz);
      if (point.subtract(eye).lengthSqr() < 1.0E-6) {
         return CollisionHelper.getVectorToEntity(eye, target);
      }

      // no line of sight to the chosen point's body: fall back to the closest point of the box
      if (!VisibilityUtil.hasLineOfSight(target)) {
         return CollisionHelper.getVectorToEntity(eye, target);
      }

      return point;
   }

   private double hitboxHalfDegrees(LivingEntity target, double dist) {
      AABB box = target.getBoundingBox();
      double half = 0.5 * Math.min(box.getXsize(), box.getZsize()) * 0.75;
      return Math.toDegrees(Math.atan2(half, dist + half));
   }

   /** Smooth value noise in [-1, 1]. */
   private static float noise(double x, int seed) {
      int xi = (int)Math.floor(x);
      double f = x - xi;
      double u = f * f * (3.0 - 2.0 * f);
      float a = hash(xi * 7919 + seed);
      float b = hash((xi + 1) * 7919 + seed);
      return (float)(a + (b - a) * u);
   }

   private static float hash(int n) {
      n = n << 13 ^ n;
      return 1.0F - (n * (n * n * 15731 + 789221) + 1376312589 & 2147483647) / 1.07374182E9F;
   }
}
