package sg.ec;

import java.awt.Color;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public class ColorPickerWidget implements MinecraftAccess {
   private ColorPickerWidget.ColorPickerMode dragMode;
   private float alpha;
   private final Animation openAnimation = new Animation(0.0F, 8.0F);
   private static final float SWATCH_SIZE = 7.0F;
   private final Animation pasteButtonAnimation;
   private float widgetY;
   private float widgetX;
   private static final float SMALL_GAP = 3.0F;
   private IntSetting colorSetting;
   private float hue;
   public static final float WIDGET_WIDTH = 98.0F;
   private float saturation;
   private static final float CLOSED_EPSILON = 0.01F;
   private float brightness;
   private static final float BAR_SPACING = 5.0F;
   private static final float EDGE_PADDING = 4.0F;
   private final boolean supportsAlpha;
   private final Animation copyButtonAnimation = new Animation(0.0F, 8.0F);
   public static final float WIDGET_HEIGHT = 126.0F;
   private static final String COPY = "Copy";
   private static final String PASTE = "Paste";
   private static final float SATURATION_SQUARE_WIDTH = 90.0F;
   private static final float SATURATION_SQUARE_HEIGHT = 88.0F;
   private static final float CLIPBOARD_BUTTON_HEIGHT = 11.0F;
   private static final float CURSOR_INNER_RADIUS = 3.0F;
   private static final float HUE_BAR_OFFSET = 4.0F;
   private static final float BUTTON_GAP = 3.0F;
   private boolean open;

   private float getButtonWidth() {
      return 43.5F;
   }

   public boolean isClosed() {
      return !this.open && this.openAnimation.isFinished() && this.openAnimation.getValue() <= 0.01F;
   }

   public ColorPickerWidget(boolean var1) {
      this.pasteButtonAnimation = new Animation(0.0F, 8.0F);
      this.dragMode = ColorPickerWidget.ColorPickerMode.NONE;
      this.hue = 0.0F;
      this.saturation = 1.0F;
      this.brightness = 1.0F;
      this.alpha = 1.0F;
      this.supportsAlpha = var1;
   }

   private void setColor(int var1, int var2, int var3, int var4) {
      if (!this.supportsAlpha) {
         var4 = 255;
      }

      int var5 = ColorUtil.rgb(var1, var2, var3);
      float[] var6 = Color.RGBtoHSB(var1, var2, var3, null);
      this.hue = var6[0];
      this.saturation = var6[1];
      this.brightness = var6[2];
      this.alpha = Math.clamp(var4, 0, 255) / 255.0F;
      this.colorSetting.setValue(ColorUtil.withAlpha(var5, var4));
   }

   public void updateOpenAnimation() {
      this.openAnimation.update(this.open ? 1.0F : 0.0F);
   }

   private void syncFromSetting() {
      if (this.colorSetting != null) {
         int var1 = this.colorSetting.get();
         float[] var2 = Color.RGBtoHSB(ColorUtil.red(var1), ColorUtil.pulse(var1), ColorUtil.blue(var1), null);
         this.hue = var2[0];
         this.saturation = var2[1];
         this.brightness = var2[2];
         this.alpha = this.supportsAlpha ? ColorUtil.getAlpha(var1) / 255.0F : 1.0F;
      }
   }

   public void setPosition(float var1, float var2) {
      this.widgetX = var1;
      this.widgetY = var2;
   }

   private void renderSaturationValueSquare(float var1) {
      float var2 = this.widgetX + 4.0F;
      float var3 = this.widgetY + 4.0F;
      int var4 = Color.HSBtoRGB(this.hue, 1.0F, 1.0F);
      int var5 = ColorUtil.rgb(255, 255, 255, 255);
      int var6 = ColorUtil.rgb(0, 0, 0, 255);
      RoundedRectShader.drawGlowRectCorners(var2, var3, 90.0F, 88.0F, 3.0F, var5, var4, var6, var6, var1);
   }

   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      if (this.open || !(this.openAnimation.getValue() <= 0.01F)) {
         float var5 = this.openAnimation.getValue() * var4;
         this.renderBackground(var5);
         this.renderSaturationValueSquare(var5);
         this.renderHueBar(var5);
         if (this.supportsAlpha) {
            this.renderAlphaBar(var5);
         }

         this.renderSaturationValueCursor(var5);
         this.isMouseOver(var1, var2, var3, var5);
      }
   }

   private void renderSaturationValueCursor(float var1) {
      float var2 = this.widgetX + 4.0F;
      float var3 = this.widgetY + 4.0F;
      float var4 = 3.5F;
      float var5 = -1.5F;
      float var6 = var2 - var5 + this.saturation * (90.0F + var5 * 2.0F);
      float var7 = var3 - var5 + (1.0F - this.brightness) * (88.0F + var5 * 2.0F);
      var6 = Math.clamp(var6, var2 + var4, var2 + 90.0F - var4);
      var7 = Math.clamp(var7, var3 + var4, var3 + 88.0F - var4);
      RoundedRectShader.drawGlowRectCorners(var6 - var4, var7 - var4, 7.0F, 7.0F, var4, 1.25F, ColorUtil.rgb(255, 255, 255, (int)(255.0F * var1)), var1);
   }

   public void open(float var1, float var2, IntSetting var3) {
      this.widgetX = var1;
      this.widgetY = var2;
      this.colorSetting = var3;
      this.dragMode = ColorPickerWidget.ColorPickerMode.NONE;
      this.syncFromSetting();
      this.open = true;
   }

   private void renderAlphaBar(float var1) {
      float var2 = this.widgetX + 4.0F;
      float var3 = this.widgetY + 4.0F + 88.0F + 5.0F + 4.0F + 3.0F + 1.0F;
      float var4 = 3.5F;
      float var5 = -1.5F;
      int var6 = Color.HSBtoRGB(this.hue, this.saturation, this.brightness);
      int var7 = ColorUtil.rgb(ColorUtil.red(var6), ColorUtil.pulse(var6), ColorUtil.blue(var6), 255);
      RoundedRectShader.drawGlowRectCorners(var2, var3, 90.0F, 4.0F, 0.5F, var7, var1);
      float var8 = var2 - var5 + this.alpha * (90.0F + var5 * 2.0F);
      var8 = Math.clamp(var8, var2 + var4, var2 + 90.0F - var4);
      float var9 = var3 + 2.0F;
      RoundedRectShader.drawGlowRectCorners(var8 - var4, var9 - var4, 7.0F, 7.0F, var4, 1.5F, ColorUtil.rgb(255, 255, 255, (int)(255.0F * var1)), var1);
   }

   private void copyHexToClipboard() {
      int var1 = Color.HSBtoRGB(this.hue, this.saturation, this.brightness);
      int var2 = ColorUtil.red(var1);
      int var3 = ColorUtil.pulse(var1);
      int var4 = ColorUtil.blue(var1);
      int var5 = (int)(this.alpha * 255.0F);
      String var6 = String.format("%02X%02X%02X%02X", var2, var3, var4, var5);
      mc.keyboardHandler.setClipboard(var6);
   }

   public void stopDragging(float var1, float var2) {
      this.dragMode = ColorPickerWidget.ColorPickerMode.NONE;
   }

   private boolean handleClipboardButtonClick(float var1, float var2) {
      float var3 = this.getButtonRowY();
      if (!(var2 < var3) && !(var2 > var3 + 11.0F)) {
         float var4 = this.widgetX + 4.0F;
         float var5 = this.getButtonWidth();
         float var6 = var4;
         float var7 = var4 + var5 + 3.0F;
         if (var1 >= var6 && var1 <= var6 + var5) {
            this.copyHexToClipboard();
            return true;
         }

         if (var1 >= var7 && var1 <= var7 + var5) {
            try {
               this.pasteFromClipboard();
            } catch (NumberFormatException var9) {
            }

            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public void handleDrag(float var1, float var2) {
      switch (this.dragMode) {
         case PALETTE:
            this.render(var1, var2);
            break;
         case HUE:
            this.updateHueFromMouse(var1);
            break;
         case ALPHA:
            this.updateAlphaFromMouse(var1);
      }
   }

   private void render(float var1, float var2) {
      float var3 = this.widgetX + 4.0F;
      float var4 = this.widgetY + 4.0F;
      float var5 = -1.5F;
      this.saturation = Math.clamp((var1 - var3 + var5) / (90.0F + var5 * 2.0F), 0.0F, 1.0F);
      this.brightness = Math.clamp(1.0F - (var2 - var4 + var5) / (88.0F + var5 * 2.0F), 0.0F, 1.0F);
      this.applyHsbColor();
   }

   public ColorPickerWidget() {
      this(true);
   }

   private void renderHueBar(float var1) {
      float var2 = this.widgetX + 4.0F;
      float var3 = this.widgetY + 4.0F + 88.0F + 5.0F;
      float var4 = 3.5F;
      float var5 = -2.5F;
      RoundedRectShader.drawBlurRectUniformDefault(var2, var3, 90.0F, 4.0F, 0.5F, var1);
      float var6 = var2 - var5 + this.hue * (90.0F + var5 - 0.5F);
      var6 = Math.clamp(var6, var2 + var4, var2 + 90.0F - var4);
      float var7 = var3 + 2.0F;
      RoundedRectShader.drawGlowRectCorners(var6 - var4, var7 - var4, 7.0F, 7.0F, var4, 1.5F, ColorUtil.rgb(255, 255, 255, (int)(255.0F * var1)), var1);
   }

   public boolean isMouseOver(float var1, float var2) {
      return !this.open ? false : var1 >= this.widgetX && var1 <= this.widgetX + 98.0F && var2 >= this.widgetY && var2 <= this.widgetY + this.getWidgetHeight();
   }

   public boolean isOpen() {
      return this.open;
   }

   public float getWidgetHeight() {
      return 126.0F - (this.supportsAlpha ? 0.0F : 7.0F);
   }

   private void updateAlphaFromMouse(float var1) {
      if (this.supportsAlpha) {
         float var2 = this.widgetX + 4.0F;
         float var3 = -1.5F;
         this.alpha = Math.clamp((var1 - var2 + var3) / (90.0F + var3 * 2.0F), 0.0F, 1.0F);
         this.applyHsbColor();
      }
   }

   private void applyHsbColor() {
      if (this.colorSetting != null) {
         if (!this.supportsAlpha) {
            this.alpha = 1.0F;
         }

         int var1 = Color.HSBtoRGB(this.hue, this.saturation, this.brightness);
         this.colorSetting.setValue(ColorUtil.rgb(ColorUtil.red(var1), ColorUtil.pulse(var1), ColorUtil.blue(var1), (int)(this.alpha * 255.0F)));
      }
   }

   public boolean mousePressed(float var1, float var2) {
      float var3 = this.widgetX + 4.0F;
      float var4 = this.widgetY + 4.0F;
      float var5 = var4 + 88.0F + 5.0F;
      float var6 = var5 + 4.0F + 3.0F;
      if (this.handleClipboardButtonClick(var1, var2)) {
         return true;
      } else if (var1 >= var3 && var1 <= var3 + 90.0F && var2 >= var4 && var2 <= var4 + 88.0F) {
         this.dragMode = ColorPickerWidget.ColorPickerMode.PALETTE;
         this.render(var1, var2);
         return true;
      } else if (var1 >= var3 && var1 <= var3 + 90.0F && var2 >= var5 && var2 <= var5 + 4.0F) {
         this.dragMode = ColorPickerWidget.ColorPickerMode.HUE;
         this.updateHueFromMouse(var1);
         return true;
      } else if (this.supportsAlpha && var1 >= var3 && var1 <= var3 + 90.0F && var2 >= var6 && var2 <= var6 + 4.0F) {
         this.dragMode = ColorPickerWidget.ColorPickerMode.ALPHA;
         this.updateAlphaFromMouse(var1);
         return true;
      } else {
         return false;
      }
   }

   private void isMouseOver(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      float var5 = this.getButtonRowY();
      float var6 = this.widgetX + 4.0F;
      float var7 = this.getButtonWidth();
      float var8 = var6;
      float var9 = var6 + var7 + 3.0F;
      boolean var10 = var2 >= var8 && var2 <= var8 + var7 && var3 >= var5 && var3 <= var5 + 11.0F;
      boolean var11 = var2 >= var9 && var2 <= var9 + var7 && var3 >= var5 && var3 <= var5 + 11.0F;
      this.copyButtonAnimation.update(var10 ? 1.0F : 0.0F);
      this.pasteButtonAnimation.update(var11 ? 1.0F : 0.0F);
      if (var10 || var11) {
         CursorManager.requestHand(true);
      }

      this.open(var1, var8, var5, var7, COPY, this.copyButtonAnimation.getValue(), var4);
      this.open(var1, var9, var5, var7, PASTE, this.pasteButtonAnimation.getValue(), var4);
   }

   private int handleClipboardButtonClick(int var1) {
      return Math.clamp(var1, 0, 255);
   }

   private void updateHueFromMouse(float var1) {
      float var2 = this.widgetX + 4.0F;
      float var3 = -2.5F;
      this.hue = Math.clamp((var1 - var2 + var3) / (90.0F + var3 - 0.5F), 0.0F, 1.0F);
      this.applyHsbColor();
   }

   public Animation getOpenAnimation() {
      return this.openAnimation;
   }

   private void open(GuiGraphicsExtractor var1, float var2, float var3, float var4, String var5, float var6, float var7) {
      int var8 = ColorUtil.rgb(ThemeColor.SETTING_TEXT_DIM.getColor(), ThemeColor.ACCENT.getColor(), var6);
      RoundedRectShader.drawBlurRectUniformDefault(var2, var3, var4, 11.0F, 2.0F, ThemeColor.MODULE_BACKGROUND.applyAlpha(var7));
      RoundedRectShader.drawGlowRectCorners(var2, var3, var4, 11.0F, 2.0F, 0.6F, ThemeColor.OUTLINE.getColor(), var7);
      AnimatedFont var9 = FontManager.animatedFont[10];
      float var10 = var9.getStringWidth(var5);
      float var11 = var2 + (var4 - var10) / 2.0F;
      float var12 = var3 + (11.0F - var9.getLineHeight()) / 2.0F;
      var9.drawComponent(var1, var5, var11, var12, ColorUtil.applyAlphaFactor(var8, var7));
   }

   public void closeImmediately() {
      this.open = false;
      this.dragMode = ColorPickerWidget.ColorPickerMode.NONE;
      this.openAnimation.snapTo(0.0F);
   }

   private float getButtonRowY() {
      return this.widgetY + 4.0F + 88.0F + 5.0F + 4.0F + (this.supportsAlpha ? 7.0F : 0.0F) + 3.0F;
   }

   private void renderBackground(float var1) {
      RoundedRectShader.drawBlurRectUniformDefault(this.widgetX, this.widgetY, 98.0F, this.getWidgetHeight(), 4.0F, ThemeColor.BACKGROUND.applyAlpha(var1));
      RoundedRectShader.drawGlowRectCorners(this.widgetX, this.widgetY, 98.0F, this.getWidgetHeight(), 4.0F, 0.6F, ThemeColor.OUTLINE.getColor(), var1);
   }

   public void close() {
      this.open = false;
      this.dragMode = ColorPickerWidget.ColorPickerMode.NONE;
   }

   private void pasteFromClipboard() {
      if (this.colorSetting != null) {
         String var1 = mc.keyboardHandler.getClipboard();
         if (var1 != null) {
            String var2 = var1.trim();
            if (var2.startsWith("#")) {
               var2 = var2.substring(1);
            }

            if (var2.length() != 6 && var2.length() != 8) {
               String[] var3_2 = var2.replace(" ", "").split(",");
               if (var3_2.length >= 3) {
                  int var4 = this.handleClipboardButtonClick(Integer.parseInt(var3_2[0]));
                  int var5 = this.handleClipboardButtonClick(Integer.parseInt(var3_2[1]));
                  int var6 = this.handleClipboardButtonClick(Integer.parseInt(var3_2[2]));
                  int var7 = var3_2.length >= 4 ? this.handleClipboardButtonClick(Integer.parseInt(var3_2[3])) : (int)(this.alpha * 255.0F);
                  this.setColor(var4, var5, var6, var7);
               }
            } else {
               int var3 = Integer.parseInt(var2.substring(0, 2), 16);
               int var4 = Integer.parseInt(var2.substring(2, 4), 16);
               int var5 = Integer.parseInt(var2.substring(4, 6), 16);
               int var6 = var2.length() == 8 ? Integer.parseInt(var2.substring(6, 8), 16) : (int)(this.alpha * 255.0F);
               this.setColor(var3, var4, var5, var6);
            }
         }
      }
   }

   private enum ColorPickerMode {
      NONE,
      PALETTE,
      HUE,
      ALPHA;
   }
}
