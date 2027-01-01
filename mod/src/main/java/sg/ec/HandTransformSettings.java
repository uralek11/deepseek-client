package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.util.Mth;

public final class HandTransformSettings implements MinecraftAccess {
   private final NumberSetting ySetting;
   private final NumberSetting xSetting;
   private float offsetX;
   private final NumberSetting scaleSetting;
   private long lastUpdateTime;
   private final Animation scaleAnimation = new Animation(1.0F, 8.0F, Easing.easeOutCubic);
   public static final float MIN_SCALE = 0.25F;
   private float offsetY;
   public static final float SCALE_STEP = 0.1F;

   private static NumberSetting createSetting(String var0, float var1, float var2, float var3, float var4) {
      return new NumberSetting(var0, var1, var2, var3, var4, () -> false);
   }

   public NumberSetting getScaleSetting() {
      return this.scaleSetting;
   }

   public float getOffsetX() {
      return this.offsetX;
   }

   public void addScale(float var1) {
      this.scaleSetting.setClamped(Mth.clamp(this.scaleSetting.get() + var1 * 0.1F, 0.25F, 1.0F));
   }

   public void createSetting(PoseStack var1, boolean var2) {
      this.scaleAnimation.update(this.scaleSetting.get());
      this.updateSmoothing();
      float var3 = this.scaleAnimation.getValue();
      float var4 = var2 ? 0.56F : -0.56F;
      var1.translate(this.offsetX, this.offsetY, 0.0F);
      var1.translate(var4, -0.52F, -0.72F);
      var1.scale(var3, var3, var3);
      var1.translate(-var4, 0.52F, 0.72F);
   }

   public float getTargetY() {
      return this.ySetting.get();
   }

   public void reset() {
      this.xSetting.setClamped(0.0F);
      this.ySetting.setClamped(0.0F);
      this.scaleSetting.setClamped(1.0F);
   }

   public float getTargetX() {
      return this.xSetting.get();
   }

   public NumberSetting getYSetting() {
      return this.ySetting;
   }

   private void updateSmoothing() {
      float var1 = this.xSetting.get();
      float var2 = this.ySetting.get();
      long var3 = System.nanoTime();
      if (this.lastUpdateTime != 0L && !(Math.abs(var1 - this.offsetX) > 0.45F) && !(Math.abs(var2 - this.offsetY) > 0.45F)) {
         float var5 = Mth.clamp((float)(var3 - this.lastUpdateTime) / 1.0E9F, 0.0F, 0.05F);
         float var6 = 1.0F - (float)Math.exp(-18.0F * var5);
         this.offsetX = Mth.lerp(var6, this.offsetX, var1);
         this.offsetY = Mth.lerp(var6, this.offsetY, var2);
         this.lastUpdateTime = var3;
      } else {
         this.offsetX = var1;
         this.offsetY = var2;
         this.lastUpdateTime = var3;
      }
   }

   public HandTransformSettings(String var1) {
      this.xSetting = createSetting(var1 + " X", 0.0F, -4.0F, 4.0F, 0.001F);
      this.ySetting = createSetting(var1 + " Y", 0.0F, -4.0F, 4.0F, 0.001F);
      this.scaleSetting = createSetting(var1 + " scale", 1.0F, 0.25F, 1.0F, 0.1F);
   }

   public float getOffsetY() {
      return this.offsetY;
   }

   public NumberSetting createSetting() {
      return this.xSetting;
   }
}
