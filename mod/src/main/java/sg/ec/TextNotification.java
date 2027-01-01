package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public class TextNotification extends NotificationBase {
   private final float width;
   private final AnimatedFont animatedFont = FontManager.icons[22];
   private final int gradientStartColor;
   private final float textWidth;
   private final float gradientStep;
   private final String prefix;
   private final int gradientSeed;
   private final float iconWidth;
   private final String suffix;
   private final AnimatedFont animatedFont2 = font;
   private final int gradientEndColor;
   private final boolean plainText;
   private final String plainMessage;
   private final NotificationType type;

   public float getGradientStep() {
      return this.gradientStep;
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      float var5 = content(var2);
      float var6 = initSlideAnimation(var2, this.iconWidth);
      float var7 = textX(var2, this.iconWidth);
      float var8 = content(var3, this.animatedFont.getLineHeight());
      float var9 = content(var3, this.animatedFont2.getLineHeight());
      int var10 = ColorUtil.applyAlphaFactor(this.type.getColor(), var4);
      int var11 = ThemeColor.SETTING_BORDER.applyAlpha(var4);
      int var12 = ThemeColor.HUD_TEXT.applyAlpha(var4);
      this.animatedFont.drawComponent(var1, this.type.getSymbol(), var5, var8, var10);
      RoundedRectShader.drawBlurRectUniformDefault(var6, separatorY(var3), 0.5F, separatorHeight(), var11);
      if (this.prefix != null) {
         float var13 = var7;
         int var14 = ColorUtil.applyAlphaFactor(this.gradientStartColor, var4);
         int var15 = ColorUtil.applyAlphaFactor(this.gradientEndColor, var4);
         this.animatedFont2.drawComponent(var1, this.prefix, var13, var9, var14, var15, var4, this.gradientSeed, this.gradientStep);
         var13 += this.animatedFont2.getStringWidth(this.prefix);
         this.animatedFont2.drawComponent(var1, this.suffix, var13, var9, var12);
      } else if (this.plainText) {
         this.animatedFont2.drawComponent(var1, this.plainMessage, var7, var9, var12);
      } else {
         this.animatedFont2.drawComponent(var1, this.message, var7, var9, var12);
      }
   }

   public float getIconWidth() {
      return this.iconWidth;
   }

   public float getTextWidth() {
      return this.textWidth;
   }

   public TextNotification(NotificationType var1, String var2) {
      super(Component.literal(var2));
      this.type = var1;
      this.plainText = true;
      this.plainMessage = var2;
      this.iconWidth = this.animatedFont.getStringWidth(var1.getSymbol());
      this.textWidth = this.animatedFont2.getStringWidth(var2);
      this.width = render(this.iconWidth, this.textWidth);
      this.prefix = null;
      this.suffix = null;
      this.gradientStartColor = 0;
      this.gradientEndColor = 0;
      this.gradientSeed = 0;
      this.gradientStep = 0.0F;
   }

   public TextNotification(NotificationType var1, String var2, String var3, int var4, int var5, int var6, float var7) {
      super(Component.literal(var2 + var3));
      this.type = var1;
      this.plainText = false;
      this.plainMessage = null;
      this.iconWidth = this.animatedFont.getStringWidth(var1.getSymbol());
      this.prefix = var2;
      this.suffix = var3;
      this.gradientStartColor = var4;
      this.gradientEndColor = var5;
      this.gradientSeed = var6;
      this.gradientStep = var7;
      this.textWidth = this.animatedFont2.getStringWidth(var2) + this.animatedFont2.getStringWidth(var3);
      this.width = render(this.iconWidth, this.textWidth);
   }

   public AnimatedFont getTextFont() {
      return this.animatedFont2;
   }

   public String separatorY() {
      return this.prefix;
   }

   public String getSuffix() {
      return this.suffix;
   }

   public int getGradientStartColor() {
      return this.gradientStartColor;
   }

   public int getGradientEndColor() {
      return this.gradientEndColor;
   }

   public AnimatedFont getIconFont() {
      return this.animatedFont;
   }

   public String getPlainMessage() {
      return this.plainMessage;
   }

   public boolean isPlainText() {
      return this.plainText;
   }

   public int getGradientSeed() {
      return this.gradientSeed;
   }

   public float getTotalWidth() {
      return this.width;
   }

   public TextNotification(NotificationType var1, Component var2) {
      super(var2);
      this.type = var1;
      this.plainText = false;
      this.plainMessage = null;
      this.iconWidth = this.animatedFont.getStringWidth(var1.getSymbol());
      this.textWidth = this.animatedFont2.drawString(var2);
      this.width = render(this.iconWidth, this.textWidth);
      this.prefix = null;
      this.suffix = null;
      this.gradientStartColor = 0;
      this.gradientEndColor = 0;
      this.gradientSeed = 0;
      this.gradientStep = 0.0F;
   }

   public NotificationType getType() {
      return this.type;
   }

   @Override
   public float getWidth() {
      return this.width;
   }
}
