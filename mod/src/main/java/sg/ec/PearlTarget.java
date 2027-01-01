package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrownEnderpearl;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class PearlTarget extends Module {
   private static final String CONST_DEFAULT = "Default";
   private Vec3 vec3;
   private LivingEntity killAuraTarget;
   private boolean searchComplete;
   private static final double initialBestDistance = Double.MAX_VALUE;
   private static final String ACTIVATION = "Активация";
   private static final double initialSimulationError = Double.MAX_VALUE;
   private float bestJumpPitch;
   private boolean shouldJump;
   private List<Entity> trajectoryEntities;
   private final ModeSetting target;
   private static final String BY_BIND = "По бинду";
   private int candidateIndex;
   private static final float[] yawOffsets = new float[]{0.0F, 3.0F, -3.0F, 6.0F, -6.0F, 9.0F, -9.0F, 12.0F, -12.0F};
   private static final String KILLAURA = "Киллаура";
   private int pitchIndex;
   private final ModeSetting algorithm;
   private static final String PEARL_TARGET = "pearl-target";
   private static final String ALWAYS = "Всегда";
   private static final float[] pitchDistanceTable = new float[257];
   private boolean jumpScanActive;
   private final Map<ThrownEnderpearl, PearlTarget.PearlImpact> pearlImpacts;
   private int ignoredPearlId;
   private static final String LONG_JUMP = "Дальний прыжок";
   private final NumberSetting throwPause;
   private long lastThrowTime;
   private int jumpCooldownTicks;
   private boolean jumpInProgress;
   private PearlTarget.PearlAimSolution fastestAim;
   private PearlTarget.PearlAimSolution bestAim;
   private Vec3 pearlTargetPos;
   private static final String PEARL_FOLLOW_TARGET = "Бросает перл вслед за целью, которая была у вас в таргете киллауры";
   private static final float MAX_PITCH = 70.0F;
   private static final float SWEEP_MAX_PITCH = 70.0F;
   private PearlTarget.PearlAimSolution closeAim;
   private ThrownEnderpearl trackedPearl;
   private static final double initialCandidateError = Double.MAX_VALUE;
   private double bestJumpDistance;
   private static final String THROW_PAUSE = "Пауза броска";
   private double aimErrorLimit;
   private static final String TARGET = "Цель";
   private static final float PITCH_OFFSET_STEP = 0.5F;
   private PearlTarget.PearlAimSolution reachableAim;
   private final List<PearlTarget.AimCandidate> angleCandidates;
   private static final String PEARL_TARGET_NAME = "Pearl Target";
   private static final int unknownHeight = Integer.MIN_VALUE;
   private double shotErrorLimit;
   private final NumberSetting minDistance;
   private static final String CATCH_FAR_TARGETS = "Догонять дальние";
   private static final int unknownGroundHeight = Integer.MIN_VALUE;
   private final Map<ThrownEnderpearl, Entity> pearlOwners;
   private long lastKillAuraTargetTime;
   private final KeybindSetting constThrow;
   private float[] pitchCandidates;
   private int yawOffsetIndex;
   private Angle aimRotation;
   private boolean startOnGround;
   private static final String CONST_THROW = "Бросок";
   private static float maxPitchDistance;
   private double desiredError;
   private final BooleanSetting longJump;
   private static final double initialJumpDistance = Double.MAX_VALUE;
   private static final String ALGORITHM = "Алгоритм";
   private static float optimalPitch;
   private final ModeSetting activation;
   private static final String MIN_DISTANCE = "Мин. дистанция";
   private final BooleanSetting catchFarTargets;

   private double findGroundHeight(Vec3 var1, int var2) {
      int var3 = Mth.floor(var1.x);
      int var4 = Mth.floor(var1.z);

      for (int var5 = 1; var5 <= 8; var5++) {
         for (int var6 = -var5; var6 <= var5; var6++) {
            for (int var7 = -var5; var7 <= var5; var7++) {
               if (Math.max(Math.abs(var6), Math.abs(var7)) == var5) {
                  int var8 = (var3 >> 4) + var6 << 4;
                  int var9 = (var4 >> 4) + var7 << 4;
                  int var10 = Mth.clamp(var3, var8, var8 + 15);
                  int var11 = Mth.clamp(var4, var9, var9 + 15);
                  if (mc.level.isLoaded(new BlockPos(var10, mc.player.getBlockY(), var11))) {
                     return mc.level.getHeight(Types.MOTION_BLOCKING, var10, var11);
                  }
               }
            }
         }
      }

      return var2 == unknownHeight ? mc.player.getY() : var2;
   }

   private Vec3 getThrowOrigin() {
      return new Vec3(mc.player.getX(), mc.player.getEyeY() - 0.1, mc.player.getZ());
   }

   private PearlTarget.PearlImpact findGroundHeight(Vec3 var1, Vec3 var2, boolean var3) {
      if (var2.lengthSqr() < 1.0E-4) {
         return null;
      }

      Vec3 var4 = var1;
      int var5 = unknownGroundHeight;
      long var6 = System.currentTimeMillis();
      double var8 = var3 ? horizontalDistance(var1, this.pearlTargetPos) + 6.0 : initialSimulationError;

      for (int var10 = 0; var10 < 180; var10++) {
         Vec3 var11 = var4.add(var2);
         BlockPos var12 = BlockPos.containing(var11);
         if (!mc.level.isLoaded(var12)) {
            return this.findGroundHeight(var4, var2, var10, var5);
         }

         if (!var3) {
            var5 = mc.level.getHeight(Types.MOTION_BLOCKING, var12.getX(), var12.getZ());
         }

         BlockHitResult var13 = this.raycastBlocks(var4, var11);
         if (var13.getType() == Type.BLOCK) {
            return new PearlTarget.PearlImpact(var13.getLocation(), var13.getBlockPos(), var10 + 1, false, var6);
         }

         var4 = var11;
         if (var4.y < mc.level.getMinY()) {
            return var3 ? null : new PearlTarget.PearlImpact(new Vec3(var4.x, mc.level.getMinY(), var4.z), null, var10 + 1, false, var6);
         }

         if (var3 && (var4.y < Math.min(var1.y, this.pearlTargetPos.y) - 6.0 || horizontalDistance(var1, var4) > var8)) {
            return null;
         }

         var2 = this.applyProjectileDrag(var2, var4);
      }

      return null;
   }

   private boolean findGroundHeight(BlockPos var1) {
      return var1 != null && (mc.level.getBlockState(var1).is(BlockTags.LEAVES) || mc.level.getBlockState(var1).is(BlockTags.LOGS));
   }

   private void findGroundHeight(float var1, float var2, float var3, float var4, double var5, boolean var7) {
      float var8 = var2;

      while (var8 >= var3) {
         this.angleCandidates.add(new PearlTarget.AimCandidate(var1, var8, var5, var7));
         var8 -= var4;
      }
   }

   private PearlTarget.PearlImpact traceFromRotation(Angle var1, double var2) {
      return this.findGroundHeight(this.getThrowOrigin(), this.computeThrowVelocity(var1, var2), true);
   }

   private Vec3 computeThrowVelocity(Angle var1, double var2) {
      Vec3 var4 = mc.player.getDeltaMovement();
      return Vec3.directionFromRotation(var1.getPitch(), var1.getYaw())
         .scale(1.5)
         .add(var4.x, Double.isNaN(var2) ? (mc.player.onGround() ? 0.0 : var4.y) : var2, var4.z);
   }

   private void scanCandidates() {
      long var1 = System.nanoTime() + 600000L;

      while (this.candidateIndex < this.angleCandidates.size()) {
         PearlTarget.AimCandidate var3 = this.angleCandidates.get(this.candidateIndex++);
         if (!var3.fastest && this.fastestAim != null) {
            this.findGroundHeight(this.fastestAim, this.computeAimTolerance());
            return;
         }

         Angle var4 = new Angle(var3.yaw, var3.pitch);
         PearlTarget.PearlImpact var5 = this.findGroundHeight(var4);
         if (var5 != null) {
            double var6 = var5.position.distanceTo(this.pearlTargetPos);
            if (var6 <= Math.min(var3.tolerance, this.computeAimTolerance())) {
               PearlTarget.PearlAimSolution var8 = new PearlTarget.PearlAimSolution(var4, var6, var5.ticks);
               if (!var3.fastest) {
                  this.findGroundHeight(var8, this.computeAimTolerance());
                  return;
               }

               if (this.fastestAim == null || var8.ticks < this.fastestAim.ticks || var8.ticks == this.fastestAim.ticks && var6 < this.fastestAim.error) {
                  this.fastestAim = var8;
               }
            }
         }

         if (System.nanoTime() >= var1) {
            return;
         }
      }

      this.ignoredPearlId = this.trackedPearl.getId();
      this.clearTarget();
   }

   static {
      for (int var0 = 0; var0 < pitchDistanceTable.length; var0++) {
         float var1 = 70.0F - var0 * 0.5F;
         pitchDistanceTable[var0] = computePitchDistance(var1);
         if (pitchDistanceTable[var0] > maxPitchDistance) {
            maxPitchDistance = pitchDistanceTable[var0];
            optimalPitch = var1;
         }
      }
   }

   public PearlTarget() {
      super(PEARL_TARGET_NAME, PEARL_FOLLOW_TARGET, Category.Combat);
      this.activation = new ModeSetting(ACTIVATION, ALWAYS, ALWAYS, BY_BIND);
      this.constThrow = new KeybindSetting(CONST_THROW, () -> this.activation.isMode(BY_BIND));
      this.algorithm = new ModeSetting(ALGORITHM, CONST_DEFAULT, CONST_DEFAULT, "RW");
      this.target = new ModeSetting(TARGET, KILLAURA, KILLAURA, "Все");
      this.throwPause = new NumberSetting(THROW_PAUSE, 2000.0F, 500.0F, 5000.0F, 50.0F, () -> this.algorithm.isMode("RW"));
      this.minDistance = new NumberSetting(MIN_DISTANCE, 10.0F, 8.0F, 20.0F, 1.0F);
      this.longJump = new BooleanSetting(LONG_JUMP, true, () -> this.algorithm.isMode(CONST_DEFAULT));
      this.catchFarTargets = new BooleanSetting(CATCH_FAR_TARGETS, true, () -> this.algorithm.isMode(CONST_DEFAULT));
      this.pearlOwners = new HashMap<>();
      this.pearlImpacts = new HashMap<>();
      this.angleCandidates = new ArrayList<>();
      this.trajectoryEntities = List.of();
      this.ignoredPearlId = -1;
      this.pitchCandidates = new float[0];
      this.bestJumpPitch = Float.NaN;
      this.bestJumpDistance = initialBestDistance;
      this.addSettings(this.activation, this.constThrow, this.algorithm, this.target, this.throwPause, this.minDistance, this.longJump, this.catchFarTargets);
      this.algorithm.setOnChange(this::resetAll);
      this.target.setOnChange(this::resetAll);
      EventBus.subscribe(this, UpdateEvent.class, this::findGroundHeight);
      EventBus.subscribe(this, PlayerTickEvent.class, this::findGroundHeight);
      EventBus.subscribe(this, MovementInputEvent.class, this::onMovementInput);
      EventBus.subscribe(this, WorldLoadEvent.class, var1 -> this.resetAll());
   }

   private BlockBreakUtil getBlockBreakUtil() {
      return DeepSeekClient.getInstance().getHandlerManager().getBlockBreakUtil();
   }

   private double computeAimTolerance() {
      boolean var1 = this.pearlTargetPos.y - mc.player.getEyeY() > 5.0;
      if (this.raycastBlocks(mc.player.getEyePosition(), this.pearlTargetPos).getType() == Type.BLOCK) {
         return var1 ? 6.0 : 3.75;
      } else {
         return var1 ? 4.5 : (mc.player.getEyePosition().distanceTo(this.pearlTargetPos) > 60.0 ? 3.0 : 2.25);
      }
   }

   private void beginShot(float var1) {
      this.aimRotation = null;
      this.getBlockBreakUtil().setRotationTarget(this);
      this.vec3 = this.getThrowOrigin();
      this.startOnGround = mc.player.onGround();
      double var2 = horizontalDistance(this.vec3, this.pearlTargetPos);
      this.desiredError = Math.min(0.7 + var2 * 0.02, 2.2);
      this.shotErrorLimit = this.desiredError * 1.7;
      this.pitchCandidates = findGroundHeight(var2, var1);
      this.yawOffsetIndex = this.pitchIndex = this.candidateIndex = this.jumpCooldownTicks = 0;
      this.searchComplete = this.jumpInProgress = this.jumpScanActive = this.shouldJump = false;
      this.bestJumpPitch = Float.NaN;
      this.bestJumpDistance = initialJumpDistance;
      this.closeAim = this.reachableAim = this.bestAim = this.fastestAim = null;
      this.angleCandidates.clear();
      if (this.algorithm.isMode("RW")) {
         this.buildCandidates();
      }
   }

   private PearlTarget.PearlImpact findGroundHeight(Angle var1) {
      double var2 = Math.toRadians(var1.getYaw());
      Vec3 var4 = this.getThrowOrigin().add(-Math.cos(var2) * 0.16, 0.0, -Math.sin(var2) * 0.16);
      Vec3 var5 = Vec3.directionFromRotation(var1.getPitch(), var1.getYaw()).scale(1.5).add(0.0, mc.player.getDeltaMovement().y, 0.0);
      return this.traceLanding(var4, var5);
   }

   private void resetAll() {
      this.clearTarget();
      this.pearlOwners.clear();
      this.pearlImpacts.clear();
      this.killAuraTarget = null;
      this.ignoredPearlId = -1;
      this.lastThrowTime = this.lastKillAuraTargetTime = 0L;
   }

   @Override
   public void onDisable() {
      this.resetAll();
      super.onDisable();
   }

   private void onMovementInput(MovementInputEvent var1) {
      if (this.shouldJump && this.canThrow() && this.trackedPearl != null && this.trackedPearl.isAlive()) {
         if (mc.player.onGround()) {
            var1.setJumpPressed(true);
         }

         this.shouldJump = false;
      }
   }

   private BlockHitResult raycastBlocks(Vec3 var1, Vec3 var2) {
      return mc.level.clip(new ClipContext(var1, var2, Block.COLLIDER, Fluid.NONE, mc.player));
   }

   private boolean onMovementInput(BlockPos var1) {
      return mc.level.getBlockState(var1).getCollisionShape(mc.level, var1).isEmpty();
   }

   private LivingEntity resolveKillAuraTarget() {
      if (!this.target.isMode(KILLAURA)) {
         return null;
      }

      AttackAura var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      if (var1 != null && var1.isEnabled()) {
         LivingEntity var2 = var1.findTarget();
         long var3 = System.currentTimeMillis();
         if (var2 != null && var2.isAlive()) {
            this.killAuraTarget = var2;
            this.lastKillAuraTargetTime = var3;
         }

         if (this.killAuraTarget != null && (!this.killAuraTarget.isAlive() || this.killAuraTarget.isRemoved() || var3 - this.lastKillAuraTargetTime >= 10000L)
            )
          {
            this.killAuraTarget = null;
         }

         return this.killAuraTarget;
      } else {
         this.killAuraTarget = null;
         return null;
      }
   }

   private float computeTargetYaw() {
      return (float)Math.toDegrees(Math.atan2(this.pearlTargetPos.z - mc.player.getZ(), this.pearlTargetPos.x - mc.player.getX())) - 90.0F;
   }

   private void clearTarget() {
      this.aimRotation = null;
      this.trackedPearl = null;
      this.pearlTargetPos = this.vec3 = null;
      this.shouldJump = this.jumpScanActive = this.searchComplete = this.jumpInProgress = false;
      this.bestJumpPitch = Float.NaN;
      this.closeAim = this.reachableAim = this.bestAim = this.fastestAim = null;
      this.angleCandidates.clear();
      this.trajectoryEntities = List.of();
      this.getBlockBreakUtil().setRotationTarget(this);
   }

   private void buildCandidates() {
      boolean var1 = this.pearlTargetPos.y - mc.player.getEyeY() > 5.0;
      boolean var2 = mc.player.getEyePosition().distanceTo(this.pearlTargetPos) > 60.0;
      float var3 = this.computeTargetYaw();
      float var4 = var1 ? 89.0F : 85.0F;
      this.findGroundHeight(var3, var4, var1 ? -80.0F : (var2 ? -50.0F : -30.0F), var1 ? 0.3F : (var2 ? 0.5F : 0.42F), var1 ? 4.0 : 2.0, true);
      float var5 = var1 ? -85.0F : (var2 ? -70.0F : -50.0F);
      float var6 = var1 ? 1.0F : (var2 ? 1.2F : 1.5F);
      float var7 = var1 ? 40.0F : (var2 ? 30.0F : 20.0F);
      float var8 = var1 ? 2.0F : (var2 ? 3.0F : 2.5F);
      double var9 = var1 ? 4.5 : (var2 ? 3.0 : 2.25);
      this.findGroundHeight(var3, var4, var5, var6, var9, false);

      for (float var11 = -var7; var11 <= var7; var11 += var8) {
         if (var11 != 0.0F) {
            this.findGroundHeight(var3 + var11, var4, var5, var6, var9, false);
         }
      }

      if (var1) {
         for (float var11 = 89.0F; var11 >= 75.0F; var11 -= 1.5F) {
            for (float var12 = -var7; var12 <= var7; var12 += var8) {
               this.angleCandidates.add(new PearlTarget.AimCandidate(var3 + var12, var11, var9 * 1.5, false));
            }
         }
      }

      for (float var11 = var4; var11 >= 70.0F; var11 -= 2.0F) {
         for (float var12 = -var7; var12 <= var7; var12 += var8 * 2.0F) {
            this.angleCandidates.add(new PearlTarget.AimCandidate(var3 + var12, var11, var1 ? 6.0 : 3.75, false));
         }
      }
   }

   private void processAimResult() {
      if (this.jumpInProgress && this.jumpCooldownTicks > 0 && mc.player.onGround()) {
         this.jumpCooldownTicks--;
      } else if (this.searchComplete) {
         if (this.closeAim != null) {
            this.findGroundHeight(this.closeAim, this.shotErrorLimit);
         } else {
            if ((this.reachableAim == null || this.reachableAim.error > this.desiredError + 0.6)
               && this.longJump.get()
               && mc.player.onGround()
               && !this.jumpInProgress) {
               this.jumpInProgress = this.jumpScanActive = true;
               this.pitchIndex = 0;
            }

            if (this.jumpScanActive) {
               long var1 = System.nanoTime() + 600000L;

               do {
                  float var3 = this.pitchCandidates[this.pitchIndex++];
                  PearlTarget.PearlImpact var4 = this.traceFromRotation(new Angle(this.computeTargetYaw(), var3), 0.35);
                  if (var4 != null && !this.findGroundHeight(var4.block)) {
                     double var5 = var4.position.distanceTo(this.pearlTargetPos);
                     if (var5 < this.bestJumpDistance) {
                        this.bestJumpDistance = var5;
                        this.bestJumpPitch = var3;
                     }
                  }
               } while (this.pitchIndex < this.pitchCandidates.length && System.nanoTime() < var1);

               if (this.pitchIndex < this.pitchCandidates.length) {
                  return;
               }

               this.jumpScanActive = false;
               if (this.bestJumpDistance <= this.shotErrorLimit || this.catchFarTargets.get() && this.bestJumpDistance <= 12.0) {
                  this.shouldJump = true;
                  this.jumpCooldownTicks = 6;
                  return;
               }
            }

            if (this.reachableAim != null) {
               this.findGroundHeight(this.reachableAim, this.shotErrorLimit);
            } else if (this.catchFarTargets.get() && this.bestAim != null && this.bestAim.error <= 12.0) {
               this.findGroundHeight(this.bestAim, 12.0);
            } else {
               this.ignoredPearlId = this.trackedPearl.getId();
               this.clearTarget();
            }
         }
      }
   }

   private boolean findGroundHeight(Angle var1, boolean var2) {
      if (!var2 && this.trajectoryEntities.isEmpty()) {
         return false;
      }

      Vec3 var3 = this.getThrowOrigin();
      Vec3 var4 = this.computeThrowVelocity(var1, Double.NaN);

      for (int var5 = 1; var5 <= 180; var5++) {
         Vec3 var6 = var3.add(var4);
         BlockHitResult var7 = this.raycastBlocks(var3, var6);
         Vec3 var8 = var7.getType() == Type.BLOCK ? var7.getLocation() : var6;
         double var9 = Mth.clamp((var5 - 2) / 20.0, 0.0, 0.3);

         for (Entity var13 : var2
            ? mc.level.getEntities(mc.player, new AABB(var3, var8).inflate(var9 + 4.0), Entity::canBeHitByProjectile)
            : this.trajectoryEntities) {
            Vec3 var14 = var13.position().subtract(var13.xo, var13.yo, var13.zo);
            AABB var15 = var13.getBoundingBox().inflate(var9).expandTowards(var14.scale(Math.min(var5, 10)));
            if (var15.contains(var3) || var15.clip(var3, var8).isPresent()) {
               return true;
            }
         }

         if (var7.getType() == Type.BLOCK || var6.y < mc.level.getMinY()) {
            return false;
         }

         var3 = var6;
         var4 = this.applyProjectileDrag(var4, var3);
      }

      return false;
   }

   private boolean canThrow() {
      return mc.player != null
         && mc.level != null
         && mc.gameMode != null
         && mc.gui.screen() == null
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && !mc.player.isPassenger()
         && !mc.player.isFallFlying()
         && !mc.player.isUnderWater()
         && !mc.player.isInLava()
         && !mc.player.isUsingItem()
         && !mc.gameMode.isDestroying()
         && !mc.options.keyAttack.isDown()
         && mc.player.containerMenu == mc.player.inventoryMenu
         && !DeepSeekClient.getInstance().getHandlerManager().getBundleManager().isActive()
         && (this.activation.isMode(ALWAYS) || this.constThrow.get() >= 0 && KeyName.isKeyDown(this.constThrow.get()))
         && !mc.player.getCooldowns().isOnCooldown(new ItemStack(Items.ENDER_PEARL))
         && (mc.player.getOffhandItem().is(Items.ENDER_PEARL) || InteractionHelper.findItemSlot(Items.ENDER_PEARL) >= 0)
         && System.currentTimeMillis() - this.lastThrowTime >= (this.algorithm.isMode("RW") ? this.throwPause.get().longValue() : 1100L);
   }

   private PearlTarget.PearlImpact traceLanding(Vec3 var1, Vec3 var2) {
      for (int var3 = 1; var3 <= 160; var3++) {
         var1 = var1.add(var2);
         BlockPos var4 = BlockPos.containing(var1);
         if (!mc.level.isLoaded(var4)) {
            return null;
         }

         if (var1.y <= mc.level.getMinY() || !this.onMovementInput(var4)) {
            return new PearlTarget.PearlImpact(
               new Vec3(Math.floor(var1.x) + 0.5, Math.floor(var1.y), Math.floor(var1.z) + 0.5), var4, var3, false, System.currentTimeMillis()
            );
         }

         var2 = var2.scale(0.99).add(0.0, -0.03, 0.0);
      }

      return null;
   }

   private Entity findGroundHeight(ThrownEnderpearl var1) {
      Entity var2 = var1.getOwner();
      if (var2 != null) {
         return var2;
      }

      if (this.pearlOwners.containsKey(var1)) {
         return this.pearlOwners.get(var1);
      }

      double var3 = 36.0;

      for (AbstractClientPlayer var6 : mc.level.players()) {
         double var7 = var6.getEyePosition().distanceToSqr(var1.position());
         if (!(var7 > var3)) {
            var3 = var7;
            var2 = var6;
         }
      }

      if (var2 != null) {
         this.pearlOwners.put(var1, var2);
      }

      return var2;
   }

   private boolean findGroundHeight(List<ThrownEnderpearl> var1, Entity var2) {
      boolean var3 = this.algorithm.isMode("RW");
      ThrownEnderpearl var4 = null;
      PearlTarget.PearlImpact var5 = null;
      double var6 = initialCandidateError;
      long var8 = System.currentTimeMillis();

      for (ThrownEnderpearl var11 : var1) {
         Entity var12 = this.findGroundHeight(var11);
         if (var11.getId() != this.ignoredPearlId
            && var12 != mc.player
            && (!this.target.isMode(KILLAURA) || var12 == var2)
            && (
               !var3
                  || !(var11.distanceToSqr(mc.player) > 16900.0)
                     && (var12 == null || !DeepSeekClient.getInstance().getFriendManager().isFriend(var12.getName().getString()))
            )) {
            PearlTarget.PearlImpact var13 = this.pearlImpacts.get(var11);
            if (var13 == null || var13.estimated || var8 - var13.time > (var3 ? 70 : 400)) {
               var13 = var3
                  ? this.traceLanding(var11.position(), var11.getDeltaMovement())
                  : this.findGroundHeight(var11.position(), var11.getDeltaMovement(), false);
               if (var13 == null) {
                  this.pearlImpacts.remove(var11);
                  continue;
               }

               this.pearlImpacts.put(var11, var13);
            }

            double var14 = mc.player.position().distanceTo(var13.position);
            if (!(var14 < this.minDistance.get().floatValue())
               && !(var14 > (var3 ? 120 : 160))
               && !(var14 >= var6)
               && (
                  !var3
                     || !this.onMovementInput(BlockPos.containing(var13.position).below())
                     || !this.onMovementInput(BlockPos.containing(var13.position).below(2))
               )) {
               var4 = var11;
               var5 = var13;
               var6 = var14;
            }
         }
      }

      if (var4 == null) {
         return false;
      }

      if (var4 != this.trackedPearl
         || this.pearlTargetPos == null
         || this.pearlTargetPos.distanceToSqr(var5.position) > 0.36
         || this.startOnGround != mc.player.onGround()
         || this.vec3 != null && horizontalDistance(this.vec3, this.getThrowOrigin()) > 2.0) {
         float var10 = var4 == this.trackedPearl && !mc.player.onGround() ? this.bestJumpPitch : Float.NaN;
         this.trackedPearl = var4;
         this.pearlTargetPos = var5.position;
         this.beginShot(var10);
      }

      return true;
   }

   private PearlTarget.PearlImpact findGroundHeight(Vec3 var1, Vec3 var2, int var3, int var4) {
      double var5 = this.findGroundHeight(var1, var4);

      while (var3 < 180) {
         var1 = var1.add(var2);
         if (var1.y <= var5 || var1.y < mc.level.getMinY()) {
            break;
         }

         var2 = var2.scale(0.99).add(0.0, -0.03, 0.0);
         var3++;
      }

      return new PearlTarget.PearlImpact(
         new Vec3(var1.x, Math.max(var5, mc.level.getMinY()), var1.z), null, Math.min(var3 + 1, 180), true, System.currentTimeMillis()
      );
   }

   private void searchAim() {
      if (!this.searchComplete && this.pearlTargetPos != null) {
         this.trajectoryEntities = mc.level
            .getEntities(
               mc.player,
               new AABB(this.getThrowOrigin(), this.pearlTargetPos)
                  .inflate(6.5)
                  .expandTowards(0.0, Mth.clamp(horizontalDistance(this.getThrowOrigin(), this.pearlTargetPos) * 0.6, 4.0, 24.0), 0.0),
               Entity::canBeHitByProjectile
            );
         float var1 = this.computeTargetYaw();
         long var2 = System.nanoTime() + 600000L;

         do {
            float var4 = this.pitchCandidates[this.pitchIndex++];
            Angle var5 = new Angle(var1 + yawOffsets[this.yawOffsetIndex], var4);
            PearlTarget.PearlImpact var6 = this.traceFromRotation(var5, Double.NaN);
            if (var6 != null && !this.findGroundHeight(var6.block)) {
               double var7 = var6.position.distanceTo(this.pearlTargetPos);
               PearlTarget.PearlAimSolution var9 = new PearlTarget.PearlAimSolution(var5, var7, var6.ticks);
               if (this.bestAim == null || var7 < this.bestAim.error) {
                  this.bestAim = var9;
               }

               if (var7 <= this.shotErrorLimit && !this.findGroundHeight(var5, false)) {
                  if (this.reachableAim == null || var7 < this.reachableAim.error) {
                     this.reachableAim = var9;
                  }

                  if (var7 <= this.desiredError
                     && (
                        this.closeAim == null
                           || var4 > this.closeAim.rotation.getPitch()
                           || var4 == this.closeAim.rotation.getPitch() && var7 < this.closeAim.error
                     )) {
                     this.closeAim = var9;
                  }
               }
            }

            if (this.pitchIndex == this.pitchCandidates.length) {
               this.pitchIndex = 0;
               if (++this.yawOffsetIndex == yawOffsets.length || this.closeAim != null) {
                  this.searchComplete = true;
               }
            }
         } while (!this.searchComplete && System.nanoTime() < var2);
      }
   }

   private void findGroundHeight(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         LivingEntity var2 = this.resolveKillAuraTarget();
         if (this.canThrow() && (!this.target.isMode(KILLAURA) || var2 != null)) {
            this.pearlOwners.keySet().removeIf(var0 -> var0.isRemoved() || !var0.isAlive());
            this.pearlImpacts.keySet().removeIf(var0 -> var0.isRemoved() || !var0.isAlive());
            List<ThrownEnderpearl> var3 = mc.level.getEntitiesOfClass(ThrownEnderpearl.class, mc.player.getBoundingBox().inflate(160.0), Entity::isAlive);

            for (ThrownEnderpearl var5 : var3) {
               if (this.findGroundHeight(var5) == mc.player) {
                  this.clearTarget();
                  return;
               }
            }

            if (!this.findGroundHeight(var3, var2)) {
               this.clearTarget();
            } else {
               if (this.aimRotation == null) {
                  if (this.algorithm.isMode("RW")) {
                     this.scanCandidates();
                  } else {
                     this.searchAim();
                     this.processAimResult();
                  }
               }

               if (this.aimRotation != null) {
                  this.getRotationManager().rotateTo(this, this.aimRotation, 360.0F, 9);
               }
            }
         } else {
            this.clearTarget();
         }
      } else {
         this.resetAll();
      }
   }

   private void findGroundHeight(PlayerTickEvent var1) {
      if (this.aimRotation != null && this.trackedPearl != null && this.trackedPearl.isAlive() && this.canThrow() && this.getBlockBreakUtil().canInteract(this)
         )
       {
         if (!(Angle.fromVector().lerpVector(this.aimRotation) > 0.5)) {
            Angle var2 = Angle.fromVector();
            PearlTarget.PearlImpact var3 = this.algorithm.isMode("RW") ? this.findGroundHeight(var2) : this.traceFromRotation(var2, Double.NaN);
            if (var3 != null && !(var3.position.distanceTo(this.pearlTargetPos) > this.aimErrorLimit) && !this.findGroundHeight(var2, true)) {
               BundleManager var4 = DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
               if (!var4.isBusy(PEARL_TARGET)) {
                  boolean var5 = mc.player.getOffhandItem().is(Items.ENDER_PEARL);
                  int var6 = var5 ? 45 : InteractionHelper.findItemSlot(Items.ENDER_PEARL);
                  if (var6 >= 0) {
                     boolean[] var7 = new boolean[]{false};
                     var4.startSwap(
                        PEARL_TARGET,
                        var6,
                        mc.player.getInventory().getSelectedSlot(),
                        var5 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND,
                        BundleManager.BundleBypassMode.DIRECT,
                        null,
                        () -> {
                           this.getBlockBreakUtil().markSwing();
                           var7[0] = true;
                        }
                     );
                     if (var7[0]) {
                        this.lastThrowTime = System.currentTimeMillis();
                        this.ignoredPearlId = this.trackedPearl.getId();
                        this.clearTarget();
                     }
                  }
               }
            } else {
               this.beginShot(Float.NaN);
            }
         }
      }
   }

   private static float computePitchDistance(float var0) {
      double var1 = 1.5 * Math.cos(Math.toRadians(-var0));
      double var3 = 1.5 * Math.sin(Math.toRadians(-var0));
      double var5 = 0.0;
      double var7 = 1.52;

      for (int var9 = 0; var9 < 180; var9++) {
         var5 += var1;
         var7 += var3;
         var1 *= 0.99;
         var3 = var3 * 0.99 - 0.03;
         if (var7 <= 0.0 && var9 > 1) {
            break;
         }
      }

      return (float)var5;
   }

   private static float[] findGroundHeight(double var0, float var2) {
      List<Float> var3 = new ArrayList<>();
      if (!Float.isNaN(var2)) {
         var3.add(var2);
      } else if (var0 < maxPitchDistance - 0.5) {
         for (int var4_2 = 1; var4_2 < pitchDistanceTable.length; var4_2++) {
            double var5_3 = pitchDistanceTable[var4_2 - 1] - var0;
            double var7 = pitchDistanceTable[var4_2] - var0;
            if (var5_3 * var7 <= 0.0 && var5_3 != var7) {
               var3.add(70.0F - (var4_2 - 1) * 0.5F - (float)(var5_3 / (var5_3 - var7)) * 0.5F);
            }
         }
      }

      if (var3.isEmpty()) {
         var3.add(optimalPitch);
      }

      LinkedHashSet<Float> var4 = new LinkedHashSet<>();

      for (float var6_2 : var3) {
         var4.add(Mth.clamp(var6_2, -58.0F, 70.0F));

         for (float var7_2 = 0.5F; var7_2 <= 16.0F; var7_2 += PITCH_OFFSET_STEP) {
            var4.add(Mth.clamp(var6_2 - var7_2, -58.0F, 70.0F));
            var4.add(Mth.clamp(var6_2 + var7_2, -58.0F, MAX_PITCH));
         }
      }

      for (float var5_2 = SWEEP_MAX_PITCH; var5_2 >= -58.0F; var5_2 -= 3.0F) {
         var4.add(var5_2);
      }

      float[] var5 = new float[var4.size()];
      int var6 = 0;

      for (float var8 : var4) {
         var5[var6++] = var8;
      }

      return var5;
   }

   private static double horizontalDistance(Vec3 var0, Vec3 var1) {
      return Math.hypot(var0.x - var1.x, var0.z - var1.z);
   }

   private void findGroundHeight(PearlTarget.PearlAimSolution var1, double var2) {
      this.aimRotation = var1.rotation;
      this.aimErrorLimit = var2;
   }

   private Vec3 applyProjectileDrag(Vec3 var1, Vec3 var2) {
      return var1.scale(mc.level.getFluidState(BlockPos.containing(var2)).isEmpty() ? 0.99 : 0.8).add(0.0, -0.03, 0.0);
   }

   private record AimCandidate(float yaw, float pitch, double tolerance, boolean fastest) {
   }

   private record PearlAimSolution(Angle rotation, double error, int ticks) {
   }

   private record PearlImpact(Vec3 position, BlockPos block, int ticks, boolean estimated, long time) {
   }
}
