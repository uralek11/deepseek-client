package sg.ec;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ModelAimRotation implements MinecraftAccess, AimRotationStrategy {
   private static final int NO_TICK = Integer.MIN_VALUE;
   private final ModelRotationSolver rotationSolver = new ModelRotationSolver();
   private int lastTick;
   private static final int UNSET_TICK = Integer.MIN_VALUE;
   private long lastUpdateTime;
   private NeuroModel neuroModel;
   private LivingEntity target;

   @Override
   public void aimAtTarget(AttackAura var1, LivingEntity var2) {
      NeuroTrainer var3 = var1.getNeuroTrainer();
      NeuroModel var4 = var3.getNeuroModel();
      if (!var3.isRecording() && var4 != null && var2 != null && var2.isAlive() && mc.player != null && mc.gui.screen() == null) {
         long var5 = System.currentTimeMillis();
         if (this.target != var2 || this.neuroModel != var4 || var5 - this.lastUpdateTime > 500L) {
            this.reset();
         }

         this.target = var2;
         this.neuroModel = var4;
         this.lastUpdateTime = var5;
         if (this.lastTick != mc.player.tickCount) {
            this.lastTick = mc.player.tickCount;
            Vec3 var7 = mc.player.getEyePosition();
            AABB var8 = var2.getBoundingBox();
            double var9 = distanceToBox(var7, var8);
            boolean var11 = VisibilityUtil.hasLineOfSight(var2);
            boolean var12 = var1.getBypassHitThroughWalls().get() && !var1.getNoHitThroughWalls().get();
            if (!(var9 > var1.getAttackRadius().get().floatValue()) && (var11 || var12)) {
               Vec3 var13 = var8.getCenter();
               Vec3 var14 = var13.subtract(var7);
               double var15 = Math.max(1.0E-4, Math.hypot(var14.x, var14.z));
               float var17 = (float)(Math.toDegrees(Math.atan2(var14.z, var14.x)) - 90.0);
               float var18 = (float)(-Math.toDegrees(Math.atan2(var14.y, var15)));
               double var19 = var8.getXsize() * 0.5;
               double var21 = var8.getYsize() * 0.5;
               float var23 = Math.max(0.5F, (float)Math.toDegrees(Math.atan2(var19, var15)));
               float var24 = Math.max(0.5F, (float)Math.toDegrees(Math.atan2(var21, var15)));
               float var25 = mc.player.getYRot();
               float var26 = mc.player.getXRot();

               try {
                  float[] var27_2 = this.rotationSolver
                     .resetForTarget(var4, var2.getId(), var25, var26, var17, var18, var23, var24, var9, getMouseSensitivity(), var1.getNeuroPreset().get());
                  var1.getRotationManager().rotateTo(new Angle(var25 + var27_2[0], var26 + var27_2[1]), 1);
               } catch (RuntimeException var27) {
                  var3.setStatusMessage(var27.getMessage());
                  var1.setEnabled(false);
               }
            } else {
               var1.getRotationManager().resetRotation();
            }
         }
      } else {
         this.reset();
         var1.getRotationManager().resetRotation();
      }
   }

   public void reset() {
      this.rotationSolver.reset();
      this.target = null;
      this.neuroModel = null;
      this.lastTick = NO_TICK;
   }

   @Override
   public void onEnable(AttackAura var1) {
      this.reset();
   }

   @Override
   public void onAttack(AttackAura var1) {
      this.rotationSolver.resetStallTracking();
   }

   @Override
   public void onAimReleased(AttackAura var1) {
      this.reset();
   }

   public ModelAimRotation() {
      this.lastTick = UNSET_TICK;
   }

   private static float getMouseSensitivity() {
      double var0 = (Double)mc.options.sensitivity().get();
      double var2 = var0 * 0.6 + 0.2;
      return (float)(var2 * var2 * var2 * 1.2);
   }

   private static double distanceToBox(Vec3 var0, AABB var1) {
      double var2 = Mth.clamp(var0.x, var1.minX, var1.maxX);
      double var4 = Mth.clamp(var0.y, var1.minY, var1.maxY);
      double var6 = Mth.clamp(var0.z, var1.minZ, var1.maxZ);
      return var0.distanceTo(new Vec3(var2, var4, var6));
   }

   @Override
   public void onDisable(AttackAura var1) {
      this.reset();
      var1.getNeuroTrainer().pauseRecording();
   }
}
