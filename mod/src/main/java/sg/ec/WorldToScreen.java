package sg.ec;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.util.Mth;

public final class WorldToScreen implements MinecraftAccess {
   private static final String MOD_5 = "Мод 5";
   private static final String MOD_2 = "Мод 2";
   private static final float LEFT_HAND_BASE_X = 0.19F;
   private static final float HAND_OFFSET_X_BASE = 0.16F;
   private static final String MOD_7 = "Мод 7";
   private static final float HAND_OFFSET_Y_BASE = 0.07F;
   private static final String MOD_4 = "Мод 4";
   private static final float BASE_Y_OFFHAND = 0.72F;
   private static final float HAND_HITBOX_RADIUS = 0.13F;
   private static final float MIN_HAND_SCALE = 0.7F;
   private static final float RIGHT_HAND_BASE_X = 0.81F;
   private static final float HAND_BASE_Y = 0.78F;

   public boolean isPointInsideHand(HandTransformSettings var1, boolean var2, double var3, double var5, int var7, int var8) {
      double var9 = this.computeBothHandsBounds(var1, var2, var7, var8);
      double var11 = this.computeBothHandsBounds(var1, var8);
      double var13 = this.computeBothHandsBounds(var9, var2, var7);
      double var15 = this.computeBothHandsBounds(var11, var8);
      double var17 = Math.min(var7, var8) * 0.13F * computeBothHandsBounds(var1);
      return computeBothHandsBounds(var3, var5, var9, var11, var13, var15) <= var17 * var17;
   }

   public ScreenRect computeBothHandsBounds(HandTransformSettings var1, boolean var2, HandTransformSettings var3, boolean var4) {
      int var5 = mc.getWindow().getWidth();
      int var6 = mc.getWindow().getHeight();
      double var7 = this.computeBothHandsBounds(var1, var2, var5, var6) / var5;
      double var9 = 1.0 - this.computeBothHandsBounds(var1, var6) / var6;
      double var11 = this.computeBothHandsBounds(var3, var4, var5, var6) / var5;
      double var13 = 1.0 - this.computeBothHandsBounds(var3, var6) / var6;
      return new ScreenRect((float)var7, (float)var9, (float)var11, (float)var13);
   }

   public float computeFovScale() {
      float var1 = Mth.clamp(((Integer)mc.options.fov().get()).floatValue(), 30.0F, 110.0F);
      return 1.44F * (float)Math.tan(Math.toRadians(var1 * 0.5F));
   }

   public double computeBothHandsBounds(HandTransformSettings var1, int var2) {
      return var2 * (0.78F - var1.getTargetY() / this.computeFovScale());
   }

   private double computeBothHandsBounds(double var1, boolean var3, int var4) {
      return var1 + (var3 ? -1.0 : 1.0) * var4 * (0.16F + this.getSwordOffsetX());
   }

   public double computeHandDistanceSquared(HandTransformSettings var1, boolean var2, double var3, double var5, int var7, int var8) {
      double var9 = this.computeBothHandsBounds(var1, var2, var7, var8);
      double var11 = this.computeBothHandsBounds(var1, var8);
      return computeBothHandsBounds(var3, var5, var9, var11, this.computeBothHandsBounds(var9, var2, var7), this.computeBothHandsBounds(var11, var8))
         / (var7 * var7);
   }

   private static float computeBothHandsBounds(HandTransformSettings var0) {
      return Math.max(0.7F, Mth.clamp(var0.getScaleSetting().get(), 0.25F, 1.0F));
   }

   public double computeBothHandsBounds(HandTransformSettings var1, boolean var2, int var3, int var4) {
      double var5 = var2 ? 0.81F : 0.19F;
      return var3 * (var5 + var1.getTargetX() / this.computeHorizontalFovScale(var3, var4));
   }

   private static SwordAnimations computeBothHandsBounds() {
      return DeepSeekClient.getInstance() != null && DeepSeekClient.getInstance().getModuleManager() != null
         ? DeepSeekClient.getInstance().getModuleManager().getModuleByName(SwordAnimations.class)
         : null;
   }

   private float getSwordOffsetY() {
      SwordAnimations var1 = computeBothHandsBounds();
      if (var1 != null && var1.isEnabled()) {
         return switch ((String)var1.textMod.get()) {
            case MOD_2, MOD_4 -> 0.1F;
            case MOD_5, MOD_7 -> 0.08F;
            default -> 0.02F;
         };
      } else {
         return 0.0F;
      }
   }

   private static double computeBothHandsBounds(double var0, double var2, double var4, double var6, double var8, double var10) {
      double var12 = var8 - var4;
      double var14 = var10 - var6;
      double var16 = var0 - var4;
      double var18 = var2 - var6;
      double var20 = var12 * var12 + var14 * var14;
      double var22 = var20 <= 1.0E-4 ? 0.0 : Mth.clamp((var16 * var12 + var18 * var14) / var20, 0.0, 1.0);
      double var24 = var0 - (var4 + var12 * var22);
      double var26 = var2 - (var6 + var14 * var22);
      return var24 * var24 + var26 * var26;
   }

   public double[] computeBothHandsBounds(double var1, double var3) {
      Window var5 = mc.getWindow();
      int var6 = Math.max(1, var5.getScreenWidth());
      int var7 = Math.max(1, var5.getScreenHeight());
      return new double[]{var1 * var5.getWidth() / var6, var3 * var5.getHeight() / var7};
   }

   public float computeHorizontalFovScale(int var1, int var2) {
      return this.computeFovScale() * var1 / var2;
   }

   private float getSwordOffsetX() {
      SwordAnimations var1 = computeBothHandsBounds();
      if (var1 != null && var1.isEnabled()) {
         return switch ((String)var1.textMod.get()) {
            case MOD_2, MOD_4 -> 0.18F;
            case MOD_5, MOD_7 -> 0.14F;
            default -> 0.04F;
         };
      } else {
         return 0.0F;
      }
   }

   private double computeBothHandsBounds(double var1, int var3) {
      return var1 - var3 * (0.07F + this.getSwordOffsetY());
   }

   public ScreenRect computeBothHandsBounds(HandTransformSettings var1, boolean var2) {
      int var3 = mc.getWindow().getWidth();
      int var4 = mc.getWindow().getHeight();
      double var5 = this.computeBothHandsBounds(var1, var2, var3, var4);
      double var7 = this.computeBothHandsBounds(var1, var4);
      double var9 = this.computeBothHandsBounds(var5, var2, var3);
      double var11 = this.computeBothHandsBounds(var7, var4);
      double var13 = Math.min(var3, var4) * 0.13F * computeBothHandsBounds(var1);
      double var15 = Math.min(var5, var9) - var13;
      double var17 = Math.max(var5, var9) + var13;
      double var19 = Math.min(var7, var11) - var13;
      double var21 = Math.max(var7, var11) + var13;
      return new ScreenRect(
         Mth.clamp((float)(var15 / var3), 0.0F, 1.0F),
         Mth.clamp((float)(var19 / var4), 0.0F, 1.0F),
         Mth.clamp((float)(var17 / var3), 0.0F, 1.0F),
         Mth.clamp((float)(var21 / var4), 0.0F, 1.0F)
      );
   }
}
