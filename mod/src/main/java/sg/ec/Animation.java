package sg.ec;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.util.Mth;

public class Animation {
   private float target;
   private float speed;
   private boolean animating;
   private float from;
   private float value;
   private long startTime;
   private final EasingFunction easing;

   public void snapTo(float var1) {
      this.value = this.target = this.from = var1;
      this.animating = false;
   }

   public Animation(float var1, float var2) {
      this.value = this.target = this.from = var1;
      this.speed = var2;
      this.easing = Easing.linear;
   }

   public float getFrom() {
      return this.from;
   }

   public Animation(float var1, float var2, EasingFunction var3) {
      this.value = this.target = this.from = var1;
      this.speed = var2;
      this.easing = var3;
   }

   public void update(float var1) {
      if (this.target != var1 || !this.animating) {
         this.from = this.value;
         this.target = var1;
         this.startTime = System.nanoTime();
         this.animating = true;
      }

      double var2 = Mth.clamp((System.nanoTime() - this.startTime) / (1.0E9 / this.speed), 0.0, 1.0);
      this.value = Mth.lerp((float)this.easing.apply(var2), this.from, var1);
      if (var2 >= 1.0) {
         this.animating = false;
      }
   }

   public float getValue() {
      return this.value;
   }

   public void setStartTime(long var1) {
      this.startTime = var1;
   }

   public boolean isAnimating() {
      return this.animating;
   }

   public long getStartTime() {
      return this.startTime;
   }

   public boolean isFinished() {
      return !this.animating;
   }

   public static void scaleAround(float var0, float var1, float var2) {
      RenderSystem.getModelViewStack().pushMatrix();
      RenderSystem.getModelViewStack().translate(var0, var1, 0.0F);
      RenderSystem.getModelViewStack().scale(var2, var2, 1.0F);
      RenderSystem.getModelViewStack().translate(-var0, -var1, 0.0F);
   }

   public float getSpeed() {
      return this.speed;
   }

   public void setFrom(float var1) {
      this.from = var1;
   }

   public EasingFunction getEasing() {
      return this.easing;
   }

   public void setAnimating(boolean var1) {
      this.animating = var1;
   }

   public float getTarget() {
      return this.target;
   }

   public void setTarget(float var1) {
      this.target = var1;
   }

   public void setSpeed(float var1) {
      this.speed = var1;
   }

   public float getCurrentValue() {
      return this.value;
   }

   public static void popScale() {
      RenderSystem.getModelViewStack().popMatrix();
   }

   public void setValue(float var1) {
      this.value = var1;
   }
}
