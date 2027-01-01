package sg.ec;

import java.util.Random;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class NoiseAimRotation implements MinecraftAccess, AimRotationStrategy {
   private static final double MAX_AIM_OFFSET = 120.0;
   private static final double GAUSSIAN_YAW_WEIGHT = 0.15;
   private long lastUpdateTime;
   private static final double INSTABILITY_FRACTAL_FACTOR = 0.8;
   private static final double OVERSHOOT_RATIO = 1.1;
   private static final long MAX_DELTA_TIME_MS = 100L;
   private static final double INSTABILITY_OFFSET_THRESHOLD = 5.0;
   private static final double MIN_DYNAMIC_SCALE = 0.3;
   private static final double RANDOM_JITTER_SCALE = 0.08;
   private static final double MID_DISTANCE_THRESHOLD = 15.0;
   private static final double PITCH_AMPLITUDE = 0.15;
   private static final double FRACTAL_YAW_SCALE = 0.8;
   private static final double PROXIMITY_THRESHOLD = 0.5;
   private static final int NO_TARGET_ID = Integer.MIN_VALUE;
   private static final double YAW_OFFSET_DECAY = 0.88;
   private static final double FAR_DISTANCE_MULTIPLIER = 0.5;
   private static final float MAX_PITCH_SPEED = 26.4F;
   private static final double SIGMOID_WEIGHT = 45.0;
   private float yawNoise;
   private static final float MAX_YAW_SPEED = 30.0F;
   private double pitchOffset;
   private static final double NOISE_PHASE_STEP = 0.16;
   private static final double PITCH_OFFSET_DECAY = 0.88;
   private static final int RESET_TICK_VALUE = Integer.MIN_VALUE;
   private static final double DEFAULT_DELTA_TIME_MS = 50.0;
   private double instability;
   private static final double NEAR_DISTANCE_MULTIPLIER = 1.5;
   private static final double LARGE_ANGLE_THRESHOLD = 20.0;
   private static final float FRACTAL_YAW_ASPECT = 0.7F;
   private int lastTick;
   private static final double PI_YAW = Math.PI;
   private static final double SIGMOID_SLOPE = -10.0;
   private static final double GAUSSIAN_PITCH_SCALE = 0.2;
   private static final double SPIKE_CHANCE = 0.02;
   private double proximityFactor;
   private static final double SPIKE_AMPLITUDE = 0.15;
   private static final double YAW_AMPLITUDE = 0.15;
   private static final double GAUSSIAN_CENTER = 30.0;
   private static final double SLOW_WAVE_PERIOD = 2000.0;
   private static final double FRACTAL_PITCH_SCALE_A = 0.8;
   private static final double CLAMP_RATIO = 0.9;
   private double noisePhase;
   private static final double PROXIMITY_MAX_DISTANCE = 8.0;
   private static final double GAUSSIAN_WIDTH = 40.0;
   private int lastTargetId;
   private static final double TARGET_SWITCH_YAW_FACTOR = 0.35;
   private static final double HIGH_PROXIMITY_LERP = 0.13999999999999999;
   private static final double SMALL_ANGLE_FACTOR = 0.5;
   private static final double PROXIMITY_DISTANCE_SCALE = 8.0;
   private static final float MIN_PITCH_STEP = 0.01F;
   private static final double LARGE_ANGLE_DAMPING = 0.3;
   private static final double SIGMOID_MIDPOINT = 0.1;
   private static final double SMALL_ANGLE_THRESHOLD = 0.5;
   private static final double INSTABILITY_DAMPING = 0.2;
   private static final double GAUSSIAN_WEIGHT = 22.5;
   private static final float FRACTAL_PITCH_ASPECT = 0.8F;
   private final PerlinNoise perlinNoise;
   private long noiseStartTime;
   private static final double FAST_WAVE_PERIOD = 3500.0;
   private static final double DYNAMIC_DISTANCE_DIVISOR = 50.0;
   private static final double INSTABILITY_DECAY_RATE = 1.0E-4;
   private static final double TIME_DIVISOR_MS = 400.0;
   private static final double FRACTAL_PITCH_SCALE_B = 0.6;
   private static final double PI_PITCH = Math.PI;
   private static final double CLAMP_MAX_OFFSET = 120.0;
   private static final double DECREASE_LERP_FACTOR = 0.25;
   private static final int RESET_TARGET_ID = Integer.MIN_VALUE;
   private static final double NEAR_DISTANCE_THRESHOLD = 5.0;
   private final Random random = new Random();
   private static final float PERLIN_PERSISTENCE = 0.5F;
   private static final double PROXIMITY_DAMPING = 0.6;
   private static final double LOW_PROXIMITY_LERP = 0.35;
   private static final double INSTABILITY_INCREASE_RATE = 5.0E-5;
   private static final double GAUSSIAN_POWER = 2.0;
   private static final float MIN_YAW_STEP = 0.01F;
   private static final double PITCH_SCALE_FACTOR = 0.7;
   private static final double GAUSSIAN_PITCH_WEIGHT = 0.15;
   private static final double INSTABILITY_SCALE_FACTOR = 0.5;
   private double yawOffset;
   private static final double GAUSSIAN_YAW_SCALE = 0.3;
   private static final double MIN_VECTOR_LENGTH_SQ = 1.0E-6;
   private static final double PROXIMITY_DECAY_RATE = 0.1;
   private static final double MAX_ANGLE_DIVISOR = 180.0;
   private static final float PERLIN_LACUNARITY = 0.1F;
   private static final double PROXIMITY_LERP_ALPHA = 0.15;
   private static final int RESET_TICK = Integer.MIN_VALUE;
   private static final double SLOW_WAVE_AMPLITUDE = 0.1;
   private static final double PITCH_FREQUENCY_MULTIPLIER = 2.6;
   private static final double YAW_FREQUENCY_MULTIPLIER = 2.0;
   private static final double FAST_WAVE_AMPLITUDE = 0.05;
   private static final double TARGET_SWITCH_PITCH_FACTOR = 0.35;
   private float pitchNoise;

   private void updateProximity(double var1) {
      if (var1 > PROXIMITY_MAX_DISTANCE) {
         this.proximityFactor = Math.max(0.0, this.proximityFactor - PROXIMITY_DECAY_RATE);
      } else {
         double var3 = 1.0 - var1 / PROXIMITY_DISTANCE_SCALE;
         this.proximityFactor = Mth.lerp(PROXIMITY_LERP_ALPHA, this.proximityFactor, var3);
      }
   }

   @Override
   public void aimAtTarget(AttackAura var1, LivingEntity var2) {
      if (mc.player == null || mc.level == null || var2 == null) {
         this.reset();
      } else if (mc.player.tickCount != this.lastTick) {
         this.lastTick = mc.player.tickCount;
         if (var2.getId() != this.lastTargetId) {
            this.lastTargetId = var2.getId();
            this.yawOffset = this.yawOffset * TARGET_SWITCH_YAW_FACTOR;
            this.pitchOffset = this.pitchOffset * TARGET_SWITCH_PITCH_FACTOR;
            this.lastUpdateTime = 0L;
         }

         Angle var3 = new Angle(mc.player);
         Vec3 var4 = CollisionHelper.getVectorToEntity(var2);
         Angle var5 = var4.lengthSqr() < MIN_VECTOR_LENGTH_SQ ? new Angle(var3.getYaw(), var3.getPitch()) : Angle.fromVector(var4);
         Angle var6 = this.computeOffset(var3, var5);
         float var7 = var3.getYaw() + var6.getYaw();
         float var8 = Angle.clampPitch(var3.getPitch() + var6.getPitch());
         float var9 = Math.abs(var6.getYaw()) + MIN_YAW_STEP;
         float var10 = Math.abs(var6.getPitch()) + MIN_PITCH_STEP;
         float var11 = MAX_YAW_SPEED;
         float var12 = MAX_PITCH_SPEED;
         var1.getRotationManager().rotateTo(new Angle(var7, var8), var9, var10, var11, var12, var9, var10, 6);
      }
   }

   public NoiseAimRotation() {
      this.perlinNoise = new PerlinNoise(this.random.nextInt(), 4, PERLIN_PERSISTENCE, 2.0F, PERLIN_LACUNARITY);
      this.lastTick = RESET_TICK;
      this.lastTargetId = NO_TARGET_ID;
   }

   private Angle computeOffset(Angle var1, Angle var2) {
      long var3 = System.currentTimeMillis();
      double var5 = this.lastUpdateTime == 0L ? DEFAULT_DELTA_TIME_MS : Math.min(var3 - this.lastUpdateTime, MAX_DELTA_TIME_MS);
      this.lastUpdateTime = var3;
      double var7 = Mth.wrapDegrees(var2.getYaw() - var1.getYaw());
      double var9 = var2.getPitch() - var1.getPitch();
      double var11 = Math.hypot(var7, var9);
      this.updateProximity(var11);
      this.updateInstability(var5);
      double var13 = this.computeOffset(this.computeMaxOffset(var11), var3);
      var13 = Mth.clamp(var13, 0.0, MAX_AIM_OFFSET);
      double var15 = Math.atan2(var9, var7);
      double var17 = Math.cos(var15) * var13;
      double var19 = Math.sin(var15) * var13;
      double var21 = this.proximityFactor < PROXIMITY_THRESHOLD ? LOW_PROXIMITY_LERP : HIGH_PROXIMITY_LERP;
      double var23 = Math.hypot(this.yawOffset, this.pitchOffset);
      double var25 = var13 > var23 ? var21 : DECREASE_LERP_FACTOR;
      this.yawOffset = this.yawOffset + (var17 - this.yawOffset) * var25;
      this.pitchOffset = this.pitchOffset + (var19 - this.pitchOffset) * var25;
      this.yawOffset = this.yawOffset * YAW_OFFSET_DECAY;
      this.pitchOffset = this.pitchOffset * PITCH_OFFSET_DECAY;
      double[] var27 = this.computeOffset(var11);
      double[] var28 = this.computeOffset(var3, var11);
      this.yawNoise = (float)(var27[0] + var28[0]);
      this.pitchNoise = (float)(var27[1] + var28[1]);
      double var29 = clampOffset(this.yawOffset + this.yawNoise, var7);
      double var31 = clampOffset(this.pitchOffset + this.pitchNoise, var9);
      return new Angle((float)var29, (float)var31);
   }

   private double[] computeOffset(long var1, double var3) {
      if (this.noiseStartTime == 0L) {
         this.noiseStartTime = var1;
      }

      float var5 = (float)((var1 - this.noiseStartTime) / TIME_DIVISOR_MS);
      double var6 = this.perlinNoise.fractalNoise(var5, var5 * FRACTAL_YAW_ASPECT, 0.0F) * FRACTAL_YAW_SCALE;
      double var8 = this.perlinNoise.fractalNoise(var5 * FRACTAL_PITCH_ASPECT, var5, 1.0F) * FRACTAL_PITCH_SCALE_A * FRACTAL_PITCH_SCALE_B;
      double var10 = var3 < NEAR_DISTANCE_THRESHOLD ? NEAR_DISTANCE_MULTIPLIER : (var3 < MID_DISTANCE_THRESHOLD ? 1.0 : FAR_DISTANCE_MULTIPLIER);
      var10 *= 1.0 + this.instability * INSTABILITY_FRACTAL_FACTOR;
      return new double[]{var6 * var10, var8 * var10};
   }

   private double[] computeOffset(double var1) {
      this.noisePhase = this.noisePhase + NOISE_PHASE_STEP;
      double var3 = Math.max(MIN_DYNAMIC_SCALE, 1.0 - Math.hypot(this.yawOffset, this.pitchOffset) / DYNAMIC_DISTANCE_DIVISOR);
      var3 *= 1.0 + this.instability * INSTABILITY_SCALE_FACTOR;
      if (var1 > LARGE_ANGLE_THRESHOLD) {
         var3 *= LARGE_ANGLE_DAMPING;
      }

      double var5 = Math.sin(this.noisePhase * PI_YAW * YAW_FREQUENCY_MULTIPLIER) * YAW_AMPLITUDE * var3;
      double var7 = Math.cos(this.noisePhase * PI_PITCH * PITCH_FREQUENCY_MULTIPLIER) * PITCH_AMPLITUDE * var3 * PITCH_SCALE_FACTOR;
      var5 += this.random.nextGaussian() * GAUSSIAN_YAW_WEIGHT * GAUSSIAN_YAW_SCALE * var3;
      var7 += this.random.nextGaussian() * GAUSSIAN_PITCH_WEIGHT * GAUSSIAN_PITCH_SCALE * var3;
      return new double[]{var5, var7};
   }

   private double computeMaxOffset(double var1) {
      double var3 = var1 / MAX_ANGLE_DIVISOR;
      double var5 = 1.0 / (1.0 + Math.exp(SIGMOID_SLOPE * (var3 - SIGMOID_MIDPOINT)));
      double var7 = Math.exp(-Math.pow((var1 - GAUSSIAN_CENTER) / GAUSSIAN_WIDTH, GAUSSIAN_POWER));
      double var9 = SIGMOID_WEIGHT * var5 + GAUSSIAN_WEIGHT * var7;
      var9 *= 1.0 - this.proximityFactor * PROXIMITY_DAMPING;
      var9 *= 1.0 - this.instability * INSTABILITY_DAMPING;
      return Math.min(var9, CLAMP_MAX_OFFSET);
   }

   private void reset() {
      this.yawOffset = this.pitchOffset = 0.0;
      this.noisePhase = this.instability = this.proximityFactor = 0.0;
      this.lastUpdateTime = 0L;
      this.noiseStartTime = 0L;
      this.lastTick = RESET_TICK_VALUE;
      this.lastTargetId = RESET_TARGET_ID;
      this.yawNoise = this.pitchNoise = 0.0F;
   }

   private void updateInstability(double var1) {
      if (Math.hypot(this.yawOffset, this.pitchOffset) > INSTABILITY_OFFSET_THRESHOLD) {
         this.instability = Math.min(1.0, this.instability + var1 * INSTABILITY_INCREASE_RATE);
      } else {
         this.instability = Math.max(0.0, this.instability - var1 * INSTABILITY_DECAY_RATE);
      }
   }

   private double computeOffset(double var1, long var3) {
      double var5 = Math.sin(var3 / SLOW_WAVE_PERIOD) * SLOW_WAVE_AMPLITUDE + Math.cos(var3 / FAST_WAVE_PERIOD) * FAST_WAVE_AMPLITUDE;
      double var7 = this.random.nextGaussian() * RANDOM_JITTER_SCALE;
      double var9 = this.random.nextDouble() < SPIKE_CHANCE ? this.random.nextGaussian() * SPIKE_AMPLITUDE : 0.0;
      return var1 * (1.0 + var5 + var7 + var9);
   }

   private static double clampOffset(double var0, double var2) {
      if (Math.abs(var2) < SMALL_ANGLE_THRESHOLD) {
         return var2 * SMALL_ANGLE_FACTOR;
      } else {
         return Math.abs(var0) > Math.abs(var2) * OVERSHOOT_RATIO ? Math.signum(var2) * Math.abs(var2) * CLAMP_RATIO : var0;
      }
   }
}
