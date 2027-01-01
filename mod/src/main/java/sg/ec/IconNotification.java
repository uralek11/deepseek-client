package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class IconNotification extends NotificationBase {
   private final boolean categoryIcon;
   private static final String COLOR_ABCDEF = "abcdef";
   private final String icon;
   private final float width;

   public String getIcon() {
      return this.icon;
   }

   public float getTotalWidth() {
      return this.width;
   }

   public boolean isCategoryIcon() {
      return this.categoryIcon;
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      AnimatedFont var5 = this.categoryIcon ? FontManager.categoryIcons[16] : FontManager.icons[16];
      float var6 = var5.getStringWidth(this.icon);
      int var7 = ColorUtil.applyAlphaFactor(ThemeColor.ACCENT.getColor(), var4);
      int var8 = ThemeColor.HUD_TEXT.applyAlpha(var4);
      int var9 = ThemeColor.SETTING_BORDER.applyAlpha(var4);
      float var10 = content(var2);
      float var11 = initSlideAnimation(var2, var6);
      float var12 = textX(var2, var6);
      float var13 = content(var3, var5.getLineHeight());
      float var14 = content(var3, font.getLineHeight());
      var5.drawComponent(var1, this.icon, var10, var13, var7);
      RoundedRectShader.drawBlurRectUniformDefault(var11, separatorY(var3), 0.5F, separatorHeight(), var9);
      font.drawComponent(var1, this.message, var12, var14, var8);
   }

   public IconNotification(String var1, Component var2) {
      super(var2);
      this.icon = var1;
      this.categoryIcon = var1 != null && var1.length() == 1 && COLOR_ABCDEF.contains(var1.toLowerCase());
      AnimatedFont var3 = this.categoryIcon ? FontManager.categoryIcons[16] : FontManager.icons[16];
      float var4 = var3.getStringWidth(var1);
      float var5 = font.getStringWidth(var2.getString());
      this.width = render(var4, var5);
      this.lifetimeMs = 1500L;
   }

   @Override
   public float getWidth() {
      return this.width;
   }
}
