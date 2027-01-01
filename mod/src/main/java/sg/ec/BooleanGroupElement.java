package sg.ec;

import java.util.HashMap;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.phys.Vec2;

public class BooleanGroupElement extends SettingElement {
   private final AnimatedFont.TextFadeState countTextAnimator = new AnimatedFont.TextFadeState();
   private static final float CHIP_GAP = 3.0F;
   private static final float CHIP_TEXT_OFFSET_X = 2.5F;
   private static final float CHIP_TEXT_PADDING_X = 2.5F;
   private static final float CHIP_ROW_HEIGHT = 13.0F;
   private static final float CHIP_HEIGHT = 10.5F;
   private final BooleanGroupSetting setting;
   private static final float CHIP_CORNER_RADIUS = 1.5F;
   private final HashMap<String, Animation> hashMap = new HashMap<>();
   private final HashMap<String, Animation> hashMap2 = new HashMap<>();
   private final Animation countWidthAnimation = new Animation(0.0F, 8.0F);

   public BooleanGroupElement(BooleanGroupSetting var1) {
      this.setting = var1;
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      boolean var3 = var1.button() == 2;
      if (var1.button() != 0 && !var3) {
         return false;
      }

      Vec2 var4 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      AnimatedFont var5 = FontManager.animatedFont[13];
      float var6 = this.getX() + 12.0F;
      float var7 = this.getX() + this.getWidth() - 5.0F;
      float var8 = var7 - 5.0F;
      float var9 = var6;
      float var10 = this.getY() + 13.0F;

      for (BooleanSetting var12 : this.setting.get()) {
         float var13 = var5.getStringWidth(var12.getName()) + 5.0F;
         if (var9 + var13 > var8) {
            var9 = var6;
            var10 += 13.0F;
         }

         if (var4.x >= var9 && var4.x <= var9 + var13 && var4.y >= var10 && var4.y <= var10 + 10.5F) {
            if (var3) {
               DeepSeekClient.getInstance().getConfigManager().resetSetting(var12);
            } else {
               var12.setValue(!var12.get());
            }

            return true;
         }

         var9 += var13 + 3.0F;
      }

      if (var3 && this.containsPoint(var4.x, var4.y)) {
         DeepSeekClient.getInstance().getConfigManager().resetSetting(this.setting);
         return true;
      } else {
         return false;
      }
   }

   public Animation getCountWidthAnimation() {
      return this.countWidthAnimation;
   }

   @Override
   public boolean isVisible() {
      return this.setting.isVisible();
   }

   public HashMap<String, Animation> getHoverAnimations() {
      return this.hashMap;
   }

   public HashMap<String, Animation> getValueAnimations() {
      return this.hashMap2;
   }

   public AnimatedFont.TextFadeState getCountTextAnimator() {
      return this.countTextAnimator;
   }

   public BooleanGroupSetting getSetting() {
      return this.setting;
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = FontManager.animatedFont[14];
      AnimatedFont var6 = FontManager.animatedFont[13];
      float var7 = this.getX() + 12.0F;
      float var8 = this.getX() + this.getWidth() - 5.0F;
      float var9 = var8 - 7.0F;
      float var10 = var8 - 5.0F;
      List<BooleanSetting> var11 = this.setting.get();
      long var12 = var11.stream().filter(Setting::get).count();
      String var14 = var12 + "/" + var11.size();
      float var15 = var6.getStringWidth(var14);
      this.countWidthAnimation.update(var15);
      float var16 = var9 - this.countWidthAnimation.getValue() - var7 - 6.0F;
      boolean var17 = this.containsPoint(var2, var3);
      var5.drawComponent(var1, this.setting.getName(), var7, this.getY(), var16, ThemeColor.SETTING_TEXT.applyAlpha(var4), var17, this.getFont());
      var6.drawComponent(var1, var14, var9, this.getY(), ThemeColor.SETTING_TEXT.applyAlpha(var4), var15 + 10.0F, this.countTextAnimator);
      float var18 = var7;
      float var19 = this.getY() + 13.0F;

      for (BooleanSetting var21 : var11) {
         float var22 = var6.getStringWidth(var21.getName()) + 5.0F;
         if (var18 + var22 > var10) {
            var18 = var7;
            var19 += 13.0F;
         }

         boolean var23 = var21.get();
         boolean var24 = var2 >= var18 && var2 <= var18 + var22 && var3 >= var19 && var3 <= var19 + 10.5F;
         Animation var25 = this.hashMap.computeIfAbsent(var21.getName(), var0 -> new Animation(0.0F, 8.0F));
         Animation var26 = this.hashMap2.computeIfAbsent(var21.getName(), var1x -> new Animation(var23 ? 1.0F : 0.0F, 8.0F));
         var25.update(var24 ? 1.0F : 0.0F);
         var26.update(var23 ? 1.0F : 0.0F);
         float var27 = var25.getValue();
         float var28 = var26.getValue();
         int var29 = ColorUtil.rgb(ThemeColor.CHIP_OFF.getColor(), ThemeColor.CHIP_OFF_HOVER.getColor(), var27);
         int var30 = ColorUtil.rgb(ThemeColor.CHIP_ON.getColor(), ThemeColor.CHIP_ON_HOVER.getColor(), var27);
         int var31 = ColorUtil.rgb(var29, var30, var28);
         int var32 = ColorUtil.rgb(ThemeColor.CHIP_TEXT.getColor(), ThemeColor.CHIP_TEXT_ACTIVE.getColor(), var28);
         RoundedRectShader.drawBlurRectUniformDefault(var18, var19, var22, 10.5F, 1.5F, ColorUtil.applyAlphaFactor(var31, var4));
         var6.drawComponent(var1, var21.getName(), var18 + 2.5F, var19 + (10.5F - var6.getLineHeight()) / 2.0F, ColorUtil.applyAlphaFactor(var32, var4));
         var18 += var22 + 3.0F;
      }

      this.setHeight(var19 + 10.5F - this.getY() + 1.0F);
   }
}
