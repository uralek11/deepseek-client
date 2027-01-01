package sg.ec;

import java.util.Random;

public final class ModelRotationSolver {
   private float pitchTolerance;
   private float stallTicks;
   private float olderYawDelta;
   private int targetEntityId;
   private float lastTargetYaw;
   private float lastPitchError;
   private final Random random = new Random();
   private float yawError;
   private static final float DEFAULT_PITCH_TOLERANCE = 15.0F;
   private float[] modelInputs;
   private static final float DEGREES_360_WRAP = 360.0F;
   private static final float DEFAULT_STALL_TICKS = 20.0F;
   private static final float INITIAL_MIN_SCORE = Float.MAX_VALUE;
   private static final float MIN_PITCH_TOLERANCE = 0.5F;
   private boolean withinTolerance;
   private static final float DEGREES_180_MAX = 180.0F;
   private static final float STALL_TICKS_DIVISOR = 20.0F;
   private static final double DEFAULT_TARGET_DISTANCE = 3.0;
   private static final double ASINH_SCALE = 3.0;
   private static final double DISTANCE_LOG_BIAS = 0.5;
   private static final float MIN_PITCH = -90.0F;
   private static final float MAX_PITCH = 90.0F;
   private static final float DEGREES_360_MOD = 360.0F;
   private static final float DEFAULT_YAW_TOLERANCE = 5.0F;
   private static final double MIN_TARGET_DISTANCE = 0.05;
   private float lastYawError;
   private static final float MAX_STALL_TICKS = 20.0F;
   private static final float MIN_YAW_TOLERANCE = 0.5F;
   private float yawTolerance;
   private float stationaryTicks;
   private float lastYawDelta;
   private double targetDistance;
   private float lastPitchDelta;
   private boolean stallResetPending;
   private float pitchError;
   private float lastTargetPitch;
   private static final float DEGREES_180_MIN = -180.0F;
   private static final float TOLERANCE_LOG_DIVISOR = 3.0F;
   private static final float DEGREES_360_ADD = 360.0F;
   private static final String ERROR_INVALID_ROTATION = "Модель выдала некорректный поворот";
   private float olderPitchDelta;

   private void resetForTarget(NeuroModel var1, int var2, float var3, float var4, float var5, float var6) {
      this.modelInputs = var1.loadFromStream();
      this.targetEntityId = var2;
      this.lastTargetYaw = var5;
      this.lastTargetPitch = var6;
      this.stationaryTicks = 0.0F;
      this.lastYawDelta = this.lastPitchDelta = this.olderYawDelta = this.olderPitchDelta = 0.0F;
      this.yawError = this.lastYawError = angleDifference(var3, var5);
      this.pitchError = this.lastPitchError = var6 - var4;
   }

   private static float compressDelta(float var0) {
      return (float)(Math.log(var0 + Math.sqrt(var0 * var0 + 1.0F)) / ASINH_SCALE);
   }

   private static float compressDelta(float var0, float var1) {
      return var1 <= 0.0F ? var0 : Math.round(var0 / var1) * var1;
   }

   public ModelRotationSolver() {
      this.targetEntityId = -1;
      this.stallTicks = DEFAULT_STALL_TICKS;
      this.yawTolerance = DEFAULT_YAW_TOLERANCE;
      this.pitchTolerance = DEFAULT_PITCH_TOLERANCE;
      this.targetDistance = DEFAULT_TARGET_DISTANCE;
   }

   public void resetStallTracking() {
      this.stallResetPending = true;
   }

   public void reset() {
      this.modelInputs = null;
      this.targetEntityId = -1;
      this.stationaryTicks = 0.0F;
      this.stallResetPending = false;
   }

   private float[] resetForTarget(NeuroModel var1, float var2, float var3) {
      return new float[]{
         compressDelta(this.yawError),
         compressDelta(this.pitchError),
         compressDelta(angleDifference(this.lastYawError, this.yawError)),
         compressDelta(this.pitchError - this.lastPitchError),
         compressDelta(var2),
         compressDelta(var3),
         compressDelta(this.lastYawDelta),
         compressDelta(this.lastPitchDelta),
         compressDelta(this.olderYawDelta),
         compressDelta(this.olderPitchDelta),
         compressDelta(this.yawError / this.yawTolerance),
         compressDelta(this.pitchError / this.pitchTolerance),
         (float)Math.log(Math.max(this.targetDistance, MIN_TARGET_DISTANCE) + DISTANCE_LOG_BIAS) / 2.0F,
         (float)Math.log(this.yawTolerance) / TOLERANCE_LOG_DIVISOR,
         this.withinTolerance ? 1.0F : 0.0F,
         this.stallTicks / STALL_TICKS_DIVISOR,
         this.stationaryTicks / var1.getFreezeCutTicks()
      };
   }

   public float[] resetForTarget(
      NeuroModel var1, int var2, float var3, float var4, float var5, float var6, float var7, float var8, double var9, float var11, String var12
   ) {
      ModelRotationSolver.RotationPreset var13 = ModelRotationSolver.RotationPreset.forPreset(var12);
      this.yawTolerance = Math.max(var7, MIN_YAW_TOLERANCE);
      this.pitchTolerance = Math.max(var8, MIN_PITCH_TOLERANCE);
      this.targetDistance = var9;
      if (this.modelInputs == null || this.targetEntityId != var2) {
         this.resetForTarget(var1, var2, var3, var4, var5, var6);
      }

      float var14 = var13.slack * var1.sampleErrorCurve(this.random.nextFloat());
      float var15 = angleDifference(this.lastTargetYaw, var5);
      float var16 = var6 - this.lastTargetPitch;
      this.lastTargetYaw = var5;
      this.lastTargetPitch = var6;
      float var17 = angleDifference(var3, var5);
      float var18 = var6 - var4;
      float[] var19 = var1.loadFromStream(this.resetForTarget(var1, var15, var16), this.modelInputs);
      float var20 = 0.0F;
      float var21 = 0.0F;
      boolean var22 = this.stationaryTicks >= Math.min(var13.stopLimit, var1.getFreezeCutTicks());
      if (var22 || this.random.nextFloat() >= NeuroModel.applySigmoid(var19[0])) {
         float var23 = INITIAL_MIN_SCORE;

         for (int var24 = 0; var24 < var13.samples; var24++) {
            int var25 = 1 + 6 * var1.loadFromStream(var19, this.random.nextFloat());
            float var26 = NeuroModel.squashOutput(var19[var25 + 5]);
            float var27 = (float)Math.sqrt(Math.max(0.0F, 1.0F - var26 * var26));
            float var28 = (float)this.random.nextGaussian();
            float var29 = var26 * var28 + var27 * (float)this.random.nextGaussian();
            float var30 = compressDelta(var13.speed * var1.loadFromStream(var19[var25 + 1], var19[var25 + 3], true, var28, var13.temperature), var11);
            float var31 = compressDelta(var13.speed * var1.loadFromStream(var19[var25 + 2], var19[var25 + 4], false, var29, var13.temperature), var11);
            float var32 = Math.abs((float)Math.hypot(angleDifference(var30, var17) / this.yawTolerance, (var18 - var31) / this.pitchTolerance) - var14);
            if (var32 < var23) {
               var23 = var32;
               var20 = var30;
               var21 = var31;
            }
         }
      }

      if (var22 && var20 == 0.0F && var21 == 0.0F) {
         if (Math.abs(var17) >= Math.abs(var18)) {
            var20 = Math.copySign(var11, var17);
         } else {
            var21 = Math.copySign(var11, var18);
         }
      }

      this.stationaryTicks = var20 == 0.0F && var21 == 0.0F ? this.stationaryTicks + 1.0F : 0.0F;
      float var23 = Math.clamp(var4 + var21, MIN_PITCH, MAX_PITCH);
      var21 = var23 - var4;
      this.olderYawDelta = this.lastYawDelta;
      this.olderPitchDelta = this.lastPitchDelta;
      this.lastYawDelta = var20;
      this.lastPitchDelta = var21;
      this.lastYawError = this.yawError;
      this.lastPitchError = this.pitchError;
      this.yawError = angleDifference(var3 + var20, var5);
      this.pitchError = var6 - var23;
      this.withinTolerance = Math.abs(this.yawError) <= this.yawTolerance && Math.abs(this.pitchError) <= this.pitchTolerance;
      if (this.stallResetPending) {
         this.stallTicks = 0.0F;
         this.stallResetPending = false;
      } else {
         this.stallTicks = Math.min(MAX_STALL_TICKS, this.stallTicks + 1.0F);
      }

      if (Float.isFinite(var20) && Float.isFinite(var21)) {
         return new float[]{var20, var21};
      }

      this.reset();
      throw new IllegalStateException(ERROR_INVALID_ROTATION);
   }

   private static float angleDifference(float var0, float var1) {
      float var2 = (var1 - var0) % DEGREES_360_MOD;
      if (var2 < DEGREES_180_MIN) {
         var2 += DEGREES_360_ADD;
      }

      if (var2 >= DEGREES_180_MAX) {
         var2 -= DEGREES_360_WRAP;
      }

      return var2;
   }

   private record RotationPreset(float slack, float temperature, int samples, int stopLimit, float speed) {
      private static ModelRotationSolver.RotationPreset forPreset(String var0) {
         return switch (var0) {
            case "Safety" -> new ModelRotationSolver.RotationPreset(1.0F, 0.7F, 4, 12, 1.0F);
            case "Rage" -> new ModelRotationSolver.RotationPreset(0.05F, 0.5F, 8, 0, 1.5F);
            default -> new ModelRotationSolver.RotationPreset(0.45F, 0.7F, 4, 12, 1.0F);
         };
      }
   }
}
