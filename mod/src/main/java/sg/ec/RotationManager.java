package sg.ec;

import java.util.Locale;
import java.util.Random;
import net.minecraft.util.Mth;

public class RotationManager implements MinecraftAccess {
   private static final float INSTANT_PITCH_SPEED = 360.0F;
   private static final Random RANDOM = new Random();
   private int returnTicks;
   private static final float RETURN_YAW_JITTER = 0.5F;
   private Object owner;
   private static final float JITTER_SERVER_BASE_SPEED = 10.0F;
   private static final String FUNTIME_SERVER_KEYWORD = "funtime";
   private RotationManager.RotationState state = RotationManager.RotationState.IDLE;
   private static final float INSTANT_RETURN_YAW_SPEED = 45.0F;
   private static final float DEFAULT_RANDOM_RANGE = 3.0F;
   private static final double RETURN_PITCH_NOISE_AMPLITUDE = 3.0;
   private boolean returnAfterRotation;
   private boolean returnEnabled;
   private float targetPitch;
   private boolean gcdFix;
   private int lastTurnTick = -1;
   private static final float INSTANT_YAW_SPEED = 360.0F;
   private static final float JITTER_BASE_SPEED = 30.0F;
   private float lastPitch;
   private static final float ANGLE_EPSILON = 1.0F;
   private static final String SPOOKYTIME_SERVER_KEYWORD = "spookytime";
   private int priority;
   private boolean instantRotation;
   private static final float RANDOM_STEP_RANGE = 3.0F;
   private float pitchTurnSpeed;
   private float floatValue;
   private float yawTurnSpeed;
   private float pitchSpeedOverride;
   private static final float RETURN_PITCH_JITTER = 0.5F;
   private static final float LOCK_RETURN_PITCH_SPEED = 45.0F;
   private int holdTicks;
   private static final double RETURN_YAW_NOISE_PERIOD_MS = 45.0;
   private static final float LOCK_RETURN_YAW_SPEED = 45.0F;
   private static final double RETURN_PITCH_NOISE_PERIOD_MS = 45.0;
   private float floatValue2;
   private float maxYawStep;
   private static final float SPEED_EPSILON = 0.5F;
   private int tickCounter;
   private float lastYaw;
   private float returnPitchSpeed;
   private boolean extendedMode;
   private static final float INSTANT_RETURN_PITCH_SPEED = 45.0F;
   private float floatValue3;
   private static final double RETURN_YAW_NOISE_AMPLITUDE = 4.0;
   private static final float JITTER_SPEED_RANGE = 5.0F;
   private static final String SMOOTH_RETURN_MODE_NAME = "Плавный";
   private float floatValue4;

   private float getYawTurnSpeed() {
      return this.floatValue4 > 0.0F ? this.floatValue4 : this.yawTurnSpeed;
   }

   private static float randomizedStep(float var0, float var1) {
      float var2 = Math.max(0.0F, var1) + RANDOM.nextFloat() * RANDOM_STEP_RANGE;
      return Math.min(Math.abs(var0), var2);
   }

   private float getPitchTurnSpeed() {
      return this.pitchSpeedOverride > 0.0F ? this.pitchSpeedOverride : this.pitchTurnSpeed;
   }

   public void rotateTo(Angle var1, float var2, float var3, float var4, float var5, int var6) {
      this.rotateTo(var1, var2, var3, var4, var5, var4, var5, var6);
   }

   public void rotateTo(Angle var1, float var2, float var3, int var4) {
      this.rotateTo(var1, var2, var3, 0.0F, 0.0F, var4);
   }

   public void rotateTo(Angle var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      this.rotateTo(var1, var2, var3, var4, var5, var6, var7, false);
   }

   public float getLastPitch() {
      return this.lastPitch;
   }

   private static RotationHandler getHandler() {
      return DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
   }

   public float getLastYaw() {
      return this.lastYaw;
   }

   public RotationManager.RotationState getState() {
      return this.state;
   }

   private static AimRotationStrategy getAuraRotationMode() {
      AttackAura var0 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      return var0 == null ? null : var0.getActiveAimRotation();
   }

   public void rotateTo(Angle var1, int var2) {
      this.rotateTo(var1, INSTANT_YAW_SPEED, INSTANT_PITCH_SPEED, INSTANT_RETURN_YAW_SPEED, INSTANT_RETURN_PITCH_SPEED, 0, var2, false, false, true);
   }

   private boolean rotateTo(float var1, float var2, float var3, float var4) {
      float var5 = Mth.wrapDegrees(var1 - mc.player.getYRot());
      float var6 = var2 - mc.player.getXRot();
      this.applyRotationDelta(var5, var6, var3, var4);
      return new Angle(mc.player).lerpVector(new Angle(var1, var2)) < 1.0;
   }

   private void applyRotationDelta(float var1, float var2, float var3, float var4) {
      float var5 = mc.player.getYRot();
      float var6 = mc.player.getXRot();
      this.lastYaw = var5;
      this.lastPitch = var6;
      float var7 = randomizedStep(var1, var3);
      float var8 = randomizedStep(var2, var4);
      float var9;
      float var10;
      if (this.instantRotation && this.state == RotationManager.RotationState.TURNING) {
         var9 = var5 + var1;
         var10 = Angle.clampPitch(var6 + var2);
      } else if (this.gcdFix) {
         var9 = var5 + Angle.quantizeToMouseStep(0.0F, Mth.clamp(var1, -var7, var7));
         var10 = Angle.clampPitch(var6 + Angle.quantizeToMouseStep(0.0F, Mth.clamp(var2, -var8, var8)));
      } else {
         float var11_2 = var5 + Mth.clamp(var1, -var7, var7);
         float var12 = Angle.clampPitch(var6 + Mth.clamp(var2, -var8, var8));
         var9 = Angle.quantizeToMouseStep(var5, var11_2);
         var10 = Angle.clampPitch(Angle.quantizeToMouseStep(var6, var12));
      }

      mc.player.setYRot(var9);
      mc.player.setXRot(var10);
      RotationHandler var11 = getHandler();
      var11.updatePlayerRotation(var9, var10);
      var11.updateInterpolation();
   }

   private static boolean isJitterServer() {
      String var0 = EntityTargetHelper.getServerIp().toLowerCase(Locale.ROOT);
      return var0.contains(FUNTIME_SERVER_KEYWORD) || var0.contains(SPOOKYTIME_SERVER_KEYWORD);
   }

   private static float randomOffset(float var0) {
      return (RANDOM.nextFloat() * 2.0F - 1.0F) * var0;
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player == null) {
         this.resetRotation();
         if (this.owner != null) {
            this.releaseOwner(this.owner);
         }
      } else {
         RotationHandler var2 = getHandler();
         if (!var2.isActive()) {
            this.state = RotationManager.RotationState.IDLE;
            this.priority = 0;
            this.returnAfterRotation = false;
            this.owner = null;
         } else {
            if (this.state == RotationManager.RotationState.TURNING) {
               if (this.extendedMode) {
                  if (this.tickCounter++ <= this.holdTicks) {
                     return;
                  }

                  this.stopRotation();
               } else if (mc.player.tickCount == this.lastTurnTick) {
                  this.rotateTo(this.floatValue, this.targetPitch, this.getYawTurnSpeed(), this.getPitchTurnSpeed());
                  return;
               }

               this.stopRotation();
            }

            if (this.state == RotationManager.RotationState.RETURNING) {
               AimRotationStrategy var3 = getAuraRotationMode();
               if (this.owner != null || var3 == null || !var3.skipsRotationReturn()) {
                  boolean var4 = this.stepReturnToOriginal();
                  if (!this.extendedMode) {
                     this.stepReturnToOriginal();
                  }

                  float var5 = RotationHandler.getYaw();
                  float var6 = RotationHandler.getPitch();
                  boolean var7 = this.extendedMode ? var4 : new Angle(mc.player).lerpVector(new Angle(var5, var6)) < 1.0;
                  boolean var8 = !this.extendedMode && ++this.returnTicks >= 40;
                  if (var7 || var8) {
                     var2.endRotation();
                     this.state = RotationManager.RotationState.IDLE;
                     this.priority = 0;
                     this.returnAfterRotation = false;
                     this.owner = null;
                  }
               }
            }
         }
      }
   }

   public void rotateTo(Angle var1, float var2, int var3) {
      this.rotateTo(var1, var2, var2, var3);
   }

   public void rotateWithGcd(Angle var1, float var2, float var3, float var4, float var5, int var6, int var7) {
      this.rotateTo(var1, var2, var3, var4, var5, var6, var7, false, true);
   }

   private void rotateTo(Angle var1, float var2, float var3, float var4, float var5, int var6, int var7, boolean var8, boolean var9, boolean var10) {
      if (var1 != null && mc.player != null) {
         if (this.state != RotationManager.RotationState.RETURNING || var7 >= this.priority) {
            if (this.state == RotationManager.RotationState.IDLE || this.state == RotationManager.RotationState.RETURNING || var7 >= this.priority) {
               boolean var11 = this.state == RotationManager.RotationState.IDLE;
               this.owner = null;
               this.returnAfterRotation = this.returnEnabled;
               this.extendedMode = true;
               this.gcdFix = var9;
               this.instantRotation = var10;
               this.priority = var7;
               this.yawTurnSpeed = Math.max(0.0F, var2);
               this.pitchTurnSpeed = Math.max(0.0F, var3);
               this.floatValue3 = Math.max(0.0F, var4);
               this.returnPitchSpeed = Math.max(0.0F, var5);
               this.holdTicks = Math.max(0, var6);
               this.tickCounter = 0;
               this.floatValue = var1.getYaw();
               this.targetPitch = var1.getPitch();
               this.returnTicks = 0;
               this.lastTurnTick = mc.player.tickCount;
               if (!var11 || !var8) {
                  getHandler().startRotation();
               }

               this.state = RotationManager.RotationState.TURNING;
               this.rotateTo(this.floatValue, this.targetPitch, this.yawTurnSpeed, this.pitchTurnSpeed);
            }
         }
      }
   }

   private boolean stepReturnToOriginal() {
      if (this.owner != null) {
         return this.rotateTo(RotationHandler.getYaw(), RotationHandler.getPitch(), this.floatValue3, this.returnPitchSpeed);
      }

      float var1 = RotationHandler.getYaw() + randomOffset(RETURN_YAW_JITTER);
      float var2 = Angle.clampPitch(RotationHandler.getPitch() + randomOffset(RETURN_PITCH_JITTER));
      float var3 = Mth.wrapDegrees(var1 - mc.player.getYRot());
      float var4 = var2 - mc.player.getXRot();
      var3 += (float)(Math.cos(System.currentTimeMillis() / RETURN_YAW_NOISE_PERIOD_MS) * RETURN_YAW_NOISE_AMPLITUDE + RANDOM.nextGaussian());
      var4 += (float)(Math.cos(System.currentTimeMillis() / RETURN_PITCH_NOISE_PERIOD_MS) * RETURN_PITCH_NOISE_AMPLITUDE + RANDOM.nextGaussian());
      if (this.extendedMode && isJitterServer()) {
         float var5 = getJitterSpeed();
         this.applyRotationDelta(var3, var4, var5, var5);
      } else {
         this.applyRotationDelta(var3, var4, this.getReturnYawSpeed(), this.getReturnPitchSpeed());
      }

      return new Angle(mc.player).lerpVector(new Angle(var1, var2)) < 1.0;
   }

   public boolean isOwnerRotating(Object var1) {
      return this.owner == var1 && this.isSilentRotating();
   }

   public boolean isRotating() {
      return this.state != RotationManager.RotationState.IDLE;
   }

   public void rotateTo(Angle var1, float var2, float var3, float var4, float var5, int var6, int var7, boolean var8) {
      this.rotateTo(var1, var2, var3, var4, var5, var6, var7, var8, false);
   }

   public boolean isSilentRotating() {
      return this.owner != null && this.isRotating() && getHandler().isActive();
   }

   public void rotateTo(Angle var1, float var2) {
      this.rotateTo(var1, var2, 0);
   }

   public void rotateTo(Angle var1, float var2, float var3, float var4, float var5, float var6, float var7, int var8) {
      if (var1 != null && mc.player != null) {
         if (this.state != RotationManager.RotationState.RETURNING || var8 >= this.priority) {
            if (this.state == RotationManager.RotationState.IDLE || this.state == RotationManager.RotationState.RETURNING || var8 >= this.priority) {
               this.owner = null;
               this.returnAfterRotation = this.returnEnabled;
               this.extendedMode = false;
               this.gcdFix = false;
               this.instantRotation = false;
               this.holdTicks = 0;
               this.tickCounter = 0;
               this.priority = var8;
               this.yawTurnSpeed = Math.max(0.0F, var2);
               this.pitchTurnSpeed = Math.max(0.0F, var3);
               this.maxYawStep = Math.max(0.0F, var4);
               this.floatValue2 = Math.max(0.0F, var5);
               this.floatValue4 = Math.max(0.0F, var6);
               this.pitchSpeedOverride = Math.max(0.0F, var7);
               this.floatValue3 = this.floatValue4;
               this.returnPitchSpeed = this.pitchSpeedOverride;
               this.floatValue = var1.getYaw();
               this.targetPitch = Angle.clampPitch(var1.getPitch());
               this.returnTicks = 0;
               this.lastTurnTick = mc.player.tickCount;
               getHandler().startRotation();
               this.state = RotationManager.RotationState.TURNING;
               this.rotateTo(this.floatValue, this.targetPitch, this.yawTurnSpeed, this.pitchTurnSpeed);
            }
         }
      }
   }

   private static float getJitterSpeed() {
      return isJitterServer() ? JITTER_SERVER_BASE_SPEED + RANDOM.nextFloat() * 2.0F : JITTER_BASE_SPEED + RANDOM.nextFloat() * JITTER_SPEED_RANGE;
   }

   public void releaseOwner(Object var1) {
      if (this.owner == var1) {
         if (mc.player != null && getHandler().isActive()) {
            this.stopRotation();
         } else {
            this.owner = null;
            this.state = RotationManager.RotationState.IDLE;
            this.priority = 0;
            getHandler().endRotation();
         }
      }
   }

   public boolean isReturning() {
      return this.state == RotationManager.RotationState.RETURNING;
   }

   public boolean rotateTo(Object var1, Angle var2, float var3, int var4) {
      if (var1 != null && var2 != null && mc.player != null && (!this.isRotating() || var4 >= this.priority)) {
         this.rotateTo(var2, var3, var3, LOCK_RETURN_YAW_SPEED, LOCK_RETURN_PITCH_SPEED, 0, var4);
         this.owner = var1;
         return true;
      } else {
         return false;
      }
   }

   private float getReturnPitchSpeed() {
      if (this.extendedMode && isJitterServer()) {
         return getJitterSpeed();
      } else if (this.returnPitchSpeed > 0.0F) {
         return this.returnPitchSpeed;
      } else {
         return this.pitchSpeedOverride > 0.0F ? this.pitchSpeedOverride : getJitterSpeed();
      }
   }

   private void rotateTo(Angle var1, float var2, float var3, float var4, float var5, int var6, int var7, boolean var8, boolean var9) {
      this.rotateTo(var1, var2, var3, var4, var5, var6, var7, var8, var9, false);
   }

   public void runWithReturn(Runnable var1) {
      boolean var2 = this.returnEnabled;
      this.returnEnabled = true;

      try {
         var1.run();
      } finally {
         this.returnEnabled = var2;
      }
   }

   private float getReturnYawSpeed() {
      if (this.extendedMode && isJitterServer()) {
         return getJitterSpeed();
      } else if (this.floatValue3 > 0.0F) {
         return this.floatValue3;
      } else {
         return this.floatValue4 > 0.0F ? this.floatValue4 : getJitterSpeed();
      }
   }

   public RotationManager() {
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate, 4);
      EventBus.subscribe(this, MovementInputEvent.class, var1 -> {
         if (this.isSilentRotating() && mc.player != null) {
            MovementUtil.computeMovementYaw(var1, RotationHandler.getYaw());
         }
      }, 4);
   }

   public void stopRotation() {
      if (this.state != RotationManager.RotationState.IDLE && mc.player != null && getHandler().isActive()) {
         if (this.returnAfterRotation) {
            this.resetRotation();
         } else {
            this.state = RotationManager.RotationState.RETURNING;
            this.returnTicks = 0;
         }
      }
   }

   public void resetRotation() {
      if (this.returnAfterRotation) {
         RotationHandler var1 = getHandler();
         AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
         boolean var3 = var2 != null && var2.getRotationReverse().get();
         if (mc.player != null && var1.isActive() && var3 && var2.getReverseMode().isMode(SMOOTH_RETURN_MODE_NAME)) {
            if (this.state != RotationManager.RotationState.RETURNING) {
               this.returnTicks = 0;
               this.state = RotationManager.RotationState.RETURNING;
            }
         } else {
            if (mc.player != null) {
               float var4 = var3 ? mc.player.getYRot() : RotationHandler.getYaw();
               float var5 = var3 ? mc.player.getXRot() : RotationHandler.getPitch();
               mc.player.setYRot(var4);
               mc.player.setXRot(var5);
               var1.resetRotation(var4, var5);
               mc.player.yRotO = var4;
               mc.player.xRotO = var5;
               mc.player.yBob = mc.player.yBobO = var4;
               mc.player.xBob = mc.player.xBobO = var5;
               this.lastYaw = var4;
               this.lastPitch = var5;
            }

            var1.endRotation();
            this.state = RotationManager.RotationState.IDLE;
            this.priority = 0;
            this.returnTicks = 0;
            this.lastTurnTick = -1;
            this.holdTicks = 0;
            this.tickCounter = 0;
            this.returnAfterRotation = false;
         }
      }
   }

   public enum RotationState {
      IDLE,
      TURNING,
      RETURNING;
   }
}
