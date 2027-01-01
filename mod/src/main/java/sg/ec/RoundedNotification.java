package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class RoundedNotification extends NotificationBase {
   private final float width;
   private final int color;
   private static final String MINECRAFT = "minecraft";
   private final Identifier icon;

   public RoundedNotification(String var1, Component var2) {
      this(var1, var2, -1);
   }

   public float getTotalWidth() {
      return this.width;
   }

   private static Identifier parseIcon(String var0) {
      return var0.contains(":") ? Identifier.parse(var0) : Identifier.fromNamespaceAndPath(MINECRAFT, var0);
   }

   public Identifier getIcon() {
      return this.icon;
   }

   public int getColor() {
      return this.color;
   }

   @Override
   public float getWidth() {
      return this.width;
   }

   public RoundedNotification(String var1, Component var2, int var3) {
      super(var2);
      this.icon = parseIcon(var1);
      this.color = var3;
      this.width = render(8.0F, font.getStringWidth(this.messageText));
   }

   @Override
   protected void renderContent(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      float var5 = content(var2);
      float var6 = content(var3, 8.0F);
      int var7 = ColorUtil.applyAlphaFactor(this.color, var4);
      RoundedRectShader.drawGlowRectCorners(this.icon, var5, var6, 8.0F, 8.0F, var7);
      int var8 = ThemeColor.SETTING_BORDER.applyAlpha(var4);
      RoundedRectShader.drawBlurRectUniformDefault(initSlideAnimation(var2, 8.0F), separatorY(var3), 0.5F, separatorHeight(), var8);
      font.drawComponent(var1, this.message, textX(var2, 8.0F), content(var3, font.getLineHeight()), ThemeColor.HUD_TEXT.applyAlpha(var4));
   }
}
