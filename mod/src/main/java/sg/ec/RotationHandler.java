package sg.ec;

import net.minecraft.world.phys.Vec2;

public class RotationHandler implements MinecraftAccess {
   private Vec2 vec2;
   private Vec2 previousSmoothedRotation;
   private boolean active;
   private boolean smoothRotation = false;
   private Vec2 lastRotation = Vec2.ZERO;
   private boolean rotating;
   private Vec2 smoothedRotation;

   public void setRotating(boolean var1) {
      this.rotating = var1;
      if (var1 && mc.player != null) {
         this.startRotation();
      }
   }

   public void updatePlayerRotation(float var1, float var2) {
      if (this.rotating) {
         this.lastRotation = this.vec2;
         this.vec2 = new Vec2(var1, Angle.clampPitch(var2));
      }
   }

   public void onTurn(TurnEvent var1) {
      if (this.active) {
         float var2 = Angle.smoothTowards(this.vec2.x, var1.rotation.x);
         float var3 = Angle.clampPitch(Angle.smoothTowards(this.vec2.y, var1.rotation.y));
         this.lastRotation = this.vec2;
         this.vec2 = new Vec2(var2, var3);
         this.updateInterpolation();
         var1.setCancelled(true);
      }
   }

   public void resetRotation(float var1, float var2) {
      float var3 = Angle.clampPitch(var2);
      this.vec2 = new Vec2(var1, var3);
      this.lastRotation = this.vec2;
      this.smoothedRotation = this.vec2;
      this.previousSmoothedRotation = this.vec2;
   }

   public Vec2 onTurn() {
      return this.lastRotation;
   }

   public void startRotation() {
      if (!this.active) {
         this.vec2 = new Vec2(mc.player.getYRot(), mc.player.getXRot());
         this.lastRotation = this.vec2;
         this.smoothedRotation = this.previousSmoothedRotation = this.vec2;
         this.active = true;
      }
   }

   public boolean isRotating() {
      return this.rotating;
   }

   public Vec2 updatePlayerRotation() {
      return this.previousSmoothedRotation;
   }

   public void setRotation(float var1, float var2) {
      this.lastRotation = this.vec2;
      this.vec2 = new Vec2(var1, Angle.clampPitch(var2));
   }

   public boolean isActive() {
      return this.active;
   }

   public boolean isSmoothRotation() {
      return this.smoothRotation;
   }

   public void updateInterpolation() {
      this.previousSmoothedRotation = this.smoothedRotation;
      this.smoothedRotation = Angle.lerpVector(this.smoothedRotation, this.vec2);
   }

   public Vec2 resetRotation() {
      return this.vec2;
   }

   public void endRotation() {
      this.active = false;
   }

   public static float getYaw() {
      RotationHandler var0 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      if (var0.isActive()) {
         return var0.resetRotation().x;
      } else {
         return mc.player != null ? mc.player.getYRot() : 0.0F;
      }
   }

   public void setSmoothRotation(boolean var1) {
      this.smoothRotation = var1;
   }

   public Vec2 setRotation() {
      return this.smoothedRotation;
   }

   public void resetRotation(CameraSetupEvent var1) {
      if (this.active) {
         var1.setRotation(this.vec2);
      }
   }

   public RotationHandler() {
      this.vec2 = Vec2.ZERO;
      this.smoothedRotation = Vec2.ZERO;
      this.previousSmoothedRotation = Vec2.ZERO;
      EventBus.subscribe(this, TurnEvent.class, this::onTurn);
      EventBus.subscribe(this, CameraSetupEvent.class, this::resetRotation);
   }

   public static float getPitch() {
      RotationHandler var0 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      if (var0.isActive()) {
         return var0.resetRotation().y;
      } else {
         return mc.player != null ? mc.player.getXRot() : 0.0F;
      }
   }
}
