package sg.ec;

import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * RageHVH aim rotation (DeepSeek Client, written from scratch) - for servers where cheats are allowed.
 *
 * <p>No smoothing, no humanisation: every tick the look direction snaps straight onto the target, so the
 * hit is possible on the very tick the weapon is charged.
 *
 * <ul>
 *   <li>Aims at the upper body (head / chest height), centred on the hitbox.
 *   <li>Leads the target by its per-tick velocity multiplied by ping compensation (half of the round trip
 *       plus the tick the attack packet needs), so strafing targets are still hit.
 *   <li>The led point is clamped well inside the current hitbox, so the client side "is the crosshair on
 *       the hitbox" gate of the aura always passes.
 *   <li>If a wall is in the way it falls back to the closest visible point of the hitbox.
 * </ul>
 */
public final class RageHvhAimRotation implements MinecraftAccess, AimRotationStrategy {
   private static final int PRIORITY = 6;
   private static final float SNAP_SPEED = 360.0F;
   private static final double BODY_HEIGHT_FRACTION = 0.78;
   private static final double MAX_LEAD_TICKS = 4.0;
   private static final double MAX_STEP = 1.0;

   @Override
   public void aimAtTarget(AttackAura aura, LivingEntity target) {
      if (mc.player == null || mc.level == null || target == null) {
         return;
      }

      if (aura.shouldMinePath(target)) {
         return;
      }

      Vec3 eye = mc.player.getEyePosition(1.0F);
      Vec3 point = this.aimPoint(target, eye);
      Vec3 to = point.subtract(eye);
      if (to.lengthSqr() < 1.0E-6) {
         return;
      }

      Angle angle = Angle.fromVector(to);
      this.getRotationManager().rotateTo(new Angle(angle.getYaw(), Angle.clampPitch(angle.getPitch())), SNAP_SPEED, SNAP_SPEED, PRIORITY);
   }

   private Vec3 aimPoint(LivingEntity target, Vec3 eye) {
      AABB box = target.getBoundingBox();
      double w = box.getXsize();
      double h = box.getYsize();
      double d = box.getZsize();

      double leadTicks = Mth.clamp(0.6 + this.pingMs() / 100.0, 0.6, MAX_LEAD_TICKS);
      double mx = Mth.clamp(target.getX() - target.xOld, -MAX_STEP, MAX_STEP);
      double my = Mth.clamp(target.getY() - target.yOld, -MAX_STEP, MAX_STEP);
      double mz = Mth.clamp(target.getZ() - target.zOld, -MAX_STEP, MAX_STEP);

      double px = (box.minX + box.maxX) * 0.5 + mx * leadTicks;
      double py = box.minY + h * BODY_HEIGHT_FRACTION + my * leadTicks * 0.3;
      double pz = (box.minZ + box.maxZ) * 0.5 + mz * leadTicks;

      // keep the led point well inside the hitbox so the crosshair is always really on the target
      px = Mth.clamp(px, box.minX + w * 0.22, box.maxX - w * 0.22);
      py = Mth.clamp(py, box.minY + h * 0.30, box.minY + h * 0.92);
      pz = Mth.clamp(pz, box.minZ + d * 0.22, box.maxZ - d * 0.22);

      if (!VisibilityUtil.hasLineOfSight(target)) {
         return CollisionHelper.getVectorToEntity(eye, target);
      }

      return new Vec3(px, py, pz);
   }

   private double pingMs() {
      if (mc.getConnection() == null || mc.player == null) {
         return 0.0;
      }

      PlayerInfo info = mc.getConnection().getPlayerInfo(mc.player.getUUID());
      return info == null ? 0.0 : Math.max(0, info.getLatency());
   }
}
