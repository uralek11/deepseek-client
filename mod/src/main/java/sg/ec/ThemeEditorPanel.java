package sg.ec;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

public class ThemeEditorPanel extends CategoryPanel implements MinecraftAccess {
   private static final String COULD_NOT_DELETE_THEME = "Could not delete theme";
   private static final String INVALID_NAME_MESSAGE = "Invalid name (max 32)";
   private final Animation scrollAnimation;
   private String selectedTheme;
   private final TextSettingElement nameInput;
   private int[] previousColors;
   private static final float NAME_INPUT_HEIGHT = 13.0F;
   private static final String CREATE = "Create";
   private static final String CUSTOM = "Custom";
   private int[] targetColors;
   private String errorMessage;
   private int[] editedColors;
   private boolean dirty;
   private static final String ACCENT_LABEL = "Accent";
   private static final String THEMES = "Themes";
   private float maxScroll;
   public static final float LIST_AREA_HEIGHT = 155.0F;
   private static final float CORNER_RADIUS = 4.0F;
   private static final String COULD_NOT_CREATE_THEME = "Could not create theme";
   public static final float PANEL_HEIGHT = 197.0F;
   private static final String ENTER_A_THEME_NAME = "Enter a theme name";
   private static final String COULD_NOT_SAVE_THEME = "Could not save theme";
   private static final float SCROLLBAR_WIDTH = 2.0F;
   private final TextSetting themeNameSetting;
   private final Map<String, Animation> rowAnimations;
   private float scrollTarget;
   private final Animation createButtonHover;
   private static final String THEME_NAME = "Theme name";
   private final ColorPickerWidget colorPicker;
   private static final float COLOR_SWATCH_SIZE = 8.0F;
   public static final float PANEL_WIDTH = 116.5F;
   private static final String UE00B = "\ue00b";
   private final Map<String, Animation> panelAnimations;
   private static final String NAME_ALREADY_EXISTS = "Name already exists";
   private static final float HEADER_HEIGHT = 26.0F;
   private String editingTheme;
   private static final float CONTENT_TOP_OFFSET = 26.0F;
   private static final float ROW_HEIGHT = 17.0F;
   private final IntSetting accentSetting;
   private static final float TEXT_END_PADDING = 9.0F;
   private final Animation openAnimation = new Animation(0.0F, 5.0F, Easing.easeOutExpo);
   private final Animation colorAnimation;
   private static final float ROW_LEFT_PADDING = 7.0F;

   @Override
   public boolean mouseReleased(MouseButtonEvent var1, double var2, double var4) {
      if (this.colorPicker.isOpen() && var1.button() == 0) {
         Vec2 var6 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
         this.colorPicker.handleDrag(var6.x, var6.y);
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (!this.isOpen()) {
         return false;
      }

      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      float var4 = var3.x;
      float var5 = var3.y;
      if (this.colorPicker.isOpen()) {
         if (this.colorPicker.isMouseOver(var4, var5)) {
            if (var1.button() == 0) {
               this.colorPicker.mousePressed(var4, var5);
            }

            return true;
         }

         if (!this.saveThemeIfDirty()) {
            return true;
         }

         this.colorPicker.close();
      }

      this.layoutNameInput();
      if (this.nameInput.mouseClicked(var1, var2)) {
         return true;
      }

      if (var1.button() != 0) {
         return HoverUtil.isHovered(var4, var5, this.getX(), this.getY(), 116.5F, 197.0F);
      }

      if (HoverUtil.isHovered(var4, var5, this.getX() + 7.0F, this.getCreateButtonY(), 102.5F, 17.0F)) {
         this.createTheme();
         return true;
      }

      float var6 = this.getX();
      float var7 = this.getY();
      float var8 = var7 + 26.0F;
      float var9 = var7 + 155.0F - 2.0F;
      if (var5 >= var8 && var5 <= var9) {
         float var10 = var8 + 2.0F - this.scrollAnimation.getValue();

         for (Entry<String, int[]> var12 : this.renderOverlay().entrySet()) {
            if (HoverUtil.isHovered(var4, var5, var6 + 7.0F, var10, 102.5F, 17.0F)) {
               boolean var13 = this.getThemeManager().getThemes().containsKey(var12.getKey());
               if (var13 && HoverUtil.isHovered(var4, var5, this.getDeleteButtonX(), var10 + 1.0F, 13.0F, 15.0F)) {
                  if (!this.getThemeManager().deleteTheme(var12.getKey())) {
                     this.errorMessage = COULD_NOT_DELETE_THEME;
                     return true;
                  }

                  if (var12.getKey().equals(this.editingTheme)) {
                     this.editingTheme = null;
                     this.editedColors = null;
                     this.dirty = false;
                  }

                  this.rowAnimations.remove(var12.getKey());
                  this.panelAnimations.remove(var12.getKey());
                  if (var12.getKey().equals(this.selectedTheme)) {
                     String var14 = ThemePresets.getDefaultPresetName();
                     this.getThemeManager(ThemePresets.getPresets().get(var14), var14);
                  }

                  this.errorMessage = "";
                  return true;
               }

               if (var13 && HoverUtil.isHovered(var4, var5, this.getThemeManager(true) - 2.0F, var10, 12.0F, 17.0F)) {
                  this.getThemeManager(var12.getKey(), var12.getValue());
                  return true;
               }

               if (!var12.getKey().equals(this.selectedTheme)) {
                  this.getThemeManager(var12.getValue(), var12.getKey());
               }

               return true;
            }

            var10 += 19.0F;
         }
      }

      return HoverUtil.isHovered(var4, var5, var6, var7, 116.5F, 197.0F);
   }

   private static String resolveCurrentTheme() {
      String var0 = DeepSeekClient.getInstance() != null && DeepSeekClient.getInstance().getConfigManager() != null ? DeepSeekClient.getInstance().getConfigManager().getTheme() : null;
      return var0 != null && DeepSeekClient.getInstance().getThemeManager() != null && DeepSeekClient.getInstance().getThemeManager().getThemeColors(var0) != null
         ? var0
         : ThemePresets.getDefaultPresetName();
   }

   private void renderDeleteButton(GuiGraphicsExtractor var1, float var2, float var3, float var4, float var5) {
      float var6 = this.getDeleteButtonX();
      boolean var7 = HoverUtil.isHovered(var2, var3, var6, var4 + 1.0F, 13.0F, 15.0F);
      int var8 = ColorUtil.applyAlphaFactor(var7 ? -39561 : ThemeColor.SETTING_TEXT_DIM.getColor(), var5);
      if (var7) {
         RoundedRectShader.drawBlurRectUniformDefault(var6, var4 + 1.0F, 13.0F, 15.0F, 3.0F, ColorUtil.applyAlphaFactor(-39561, var5 * 0.12F));
      }

      AnimatedFont var9 = FontManager.cosmeticIcons[22];
      String var10 = UE00B;
      var9.drawComponent(var1, var10, var6 + (13.0F - var9.getStringWidth(var10)) / 2.0F, var4 + (17.0F - var9.getLineHeight()) / 2.0F, var8);
   }

   private void updateColorTransition() {
      if (this.previousColors != null) {
         this.colorAnimation.update(1.0F);
         float var1 = this.colorAnimation.getValue();
         ThemeColor[] var2 = ThemeColor.values();
         int var3 = Math.min(var2.length, this.targetColors.length);

         for (int var4 = 0; var4 < var3; var4++) {
            IntSetting var5 = var2[var4].getSetting();
            var5.setValue(ColorUtil.rgb(this.previousColors[var4], this.targetColors[var4], var1));
         }

         if (this.colorAnimation.isFinished()) {
            this.previousColors = null;
            this.targetColors = null;
         }
      }
   }

   private void renderScrollbar(float var1, float var2, float var3, float var4, float var5) {
      if (!(this.maxScroll <= 0.0F)) {
         float var6 = var3 + this.maxScroll;
         float var7 = Math.max(20.0F, var3 / var6 * var3);
         float var8 = var2 + var4 / this.maxScroll * (var3 - var7);
         RoundedRectShader.drawBlurRectUniformDefault(
            var1 + 116.5F - 3.5F, var8, 2.0F, var7, 1.0F, ColorUtil.applyAlphaFactor(ThemeColor.MODULE_TEXT_OFF.getColor(), 0.35F * var5)
         );
      }
   }

   @Override
   public boolean mouseReleased(MouseButtonEvent var1) {
      if (!this.colorPicker.isOpen()) {
         return false;
      }

      Vec2 var2 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      this.colorPicker.stopDragging(var2.x, var2.y);
      this.saveThemeIfDirty();
      return true;
   }

   private void createTheme() {
      if (this.saveThemeIfDirty()) {
         String var1 = this.themeNameSetting.get().trim();
         if (!ThemeManager.isValidName(var1)) {
            this.errorMessage = var1.isEmpty() ? ENTER_A_THEME_NAME : INVALID_NAME_MESSAGE;
         } else if (this.getThemeManager().hasTheme(var1)) {
            this.errorMessage = NAME_ALREADY_EXISTS;
         } else {
            int[] var2 = ThemePresets.createTheme(ThemeColor.ACCENT.getColor() | 0xFF000000);
            if (!this.getThemeManager().saveTheme(var1, var1, var2, CUSTOM)) {
               this.errorMessage = COULD_NOT_CREATE_THEME;
            } else {
               this.themeNameSetting.setValue("");
               this.getThemeManager(var1, var2);
               int var3 = this.renderOverlay().size();
               this.maxScroll = Math.max(0.0F, var3 * 19.0F - 127.0F);
               this.scrollTarget = this.maxScroll;
               this.scrollAnimation.snapTo(this.scrollTarget);
            }
         }
      }
   }

   private boolean isOpen() {
      return this.openAnimation.getValue() > 0.001F;
   }

   private ThemeManager getThemeManager() {
      return DeepSeekClient.getInstance().getThemeManager();
   }

   public void getThemeManager(int[] var1, String var2) {
      ThemeColor[] var3 = ThemeColor.values();
      int var4 = Math.min(var3.length, var1.length);
      this.selectedTheme = var2;
      this.previousColors = new int[var4];
      this.targetColors = new int[var4];

      for (int var5 = 0; var5 < var4; var5++) {
         this.previousColors[var5] = var3[var5].getSetting().get();
         this.targetColors[var5] = var1[var5];
      }

      this.colorAnimation.snapTo(0.0F);
      if (DeepSeekClient.getInstance() != null && DeepSeekClient.getInstance().getConfigManager() != null) {
         DeepSeekClient.getInstance().getConfigManager().setTheme(var2);
      }
   }

   private float getDeleteButtonX() {
      return this.getX() + 116.5F - 7.0F - 15.0F;
   }

   @Override
   public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      if (!(var4 <= 0.001F)) {
         this.updateColorTransition();
         float var5 = this.getX();
         float var6 = this.getY();
         RoundedRectShader.drawBlurRectUniformDefault(
            var5,
            var6,
            116.5F,
            197.0F,
            9.0F,
            ColorUtil.applyAlphaFactor(ThemeColor.BACKGROUND.getColor(), var4 - 0.05F),
            ColorUtil.applyAlphaFactor(ThemeColor.BACKGROUND.getColor(), var4 - 0.3F),
            3.0F,
            var4
         );
         AnimatedFont var7 = FontManager.animatedFont[18];
         AnimatedFont var8 = FontManager.categoryIcons[21];
         float var9 = var8.getStringWidth("f");
         var7.drawComponent(var1, THEMES, var5 + 8.0F, var6 + 8.5F, ThemeColor.HEADER_TEXT.applyAlpha(var4));
         var8.drawComponent(var1, "f", var5 + 116.5F - var9 - 8.0F, var6 + 8.5F, ThemeColor.CATEGORY_ICON.applyAlpha(var4));
         float var10 = 2.0F;
         float var11 = 2.0F;
         float var12 = var6 + 26.0F;
         float var13 = 127.0F;
         float var14 = var12 + var13;
         Map<String, int[]> var15 = this.renderOverlay();
         int var16 = var15.size();
         float var17 = var16 * 19.0F;
         if (var16 > 0) {
            var17 -= 2.0F;
         }

         this.maxScroll = Math.max(0.0F, 2.0F + var17 - var13);
         this.scrollTarget = Mth.clamp(this.scrollTarget, 0.0F, this.maxScroll);
         this.scrollAnimation.update(this.scrollTarget);
         float var18 = this.scrollAnimation.getValue();
         AnimatedFont var19 = FontManager.animatedFont[14];
         ScissorStack.push(var5, var12, 116.5, var13);
         float var20 = var12 + 2.0F - var18;

         for (Entry<String, int[]> var22 : var15.entrySet()) {
            boolean var23 = var20 + 17.0F > var12 && var20 < var14;
            boolean var24 = var23 && HoverUtil.isHovered(var2, var3, var5 + 7.0F, var20, 102.5F, 17.0F) && var3 >= var12 && var3 <= var14;
            Animation var25 = this.panelAnimations.computeIfAbsent(var22.getKey(), var0 -> new Animation(0.0F, 5.0F, Easing.easeOutCubic));
            var25.update(var24 ? 1.0F : 0.0F);
            float var26 = var25.getValue();
            if (var23) {
               if (var24) {
                  CursorManager.requestHand(true);
               }

               boolean var27 = var22.getKey().equals(this.selectedTheme);
               Animation var28 = this.rowAnimations.computeIfAbsent(var22.getKey(), var0 -> new Animation(0.0F, 10.0F));
               var28.update(var27 ? 1.0F : 0.0F);
               float var29 = var28.getValue();
               drawRowBackground(var5 + 7.0F, var20, 102.5F, var4);
               RoundedRectShader.drawBlurRectUniformDefault(
                  var5 + 7.0F, var20, 102.5F, 17.0F, 4.5F, ThemeColor.ACCENT.applyAlphaMultiplied(var4, var26 * 0.045F)
               );
               int var30 = ColorUtil.applyAlphaFactor(
                  ColorUtil.rgb(ThemeColor.MODULE_TEXT_OFF.getColor(), ThemeColor.ACCENT.getColor(), Math.max(var29, var26 * 0.5F)), var4
               );
               boolean var31 = this.getThemeManager().getThemes().containsKey(var22.getKey());
               float var32 = this.getThemeManager(var31);
               var19.drawComponent(
                  var1,
                  this.getThemeManager(var19, var22.getKey(), var32 - var5 - 7.0F - 9.0F),
                  var5 + 7.0F + 5.0F,
                  var20 + (17.0F - var19.getLineHeight()) / 2.0F,
                  var30
               );
               int var33 = var22.getValue()[ThemeColor.ACCENT.ordinal()];
               float var34 = var20 + 4.5F;
               RoundedRectShader.drawBlurRectUniformDefault(var32, var34, 8.0F, 8.0F, 4.0F, ColorUtil.applyAlphaFactor(var33, var4));
               int var35 = ColorUtil.rgb(var33, -1, var29);
               RoundedRectShader.drawGlowRectCorners(var32, var34, 8.0F, 8.0F, 4.0F, 1.0F, var35, var4);
               if (var31) {
                  this.renderDeleteButton(var1, var2, var3, var20, var4);
               }
            }

            var20 += 19.0F;
         }

         ScissorStack.pop();
         this.renderScrollbar(var5, var12, var13, var18, var4);
         this.renderCreateButton(var1, var2, var3, var4);
         this.layoutColorPicker();
         this.colorPicker.updateOpenAnimation();
         this.colorPicker.render(var1, var2, var3, var4);
      }
   }

   @Override
   public boolean mouseReleased(double var1, double var3, double var5, double var7) {
      if (this.isOpen() && var7 != 0.0) {
         if (this.colorPicker.isMouseOver((float)var1, (float)var3)) {
            return true;
         } else if (var1 < this.getX() || var1 > this.getX() + 116.5F || var3 < this.getY() || var3 > this.getY() + 197.0F) {
            return false;
         } else if (!(var3 < this.getY() + 26.0F) && !(var3 > this.getY() + 155.0F - 2.0F) && !(this.maxScroll <= 0.0F)) {
            this.scrollTarget = Mth.clamp(this.scrollTarget - (float)var7 * 10.0F, 0.0F, this.maxScroll);
            return true;
         } else {
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean isNameInputFocused() {
      return this.nameInput.isFocused();
   }

   private String getThemeManager(AnimatedFont var1, String var2, float var3) {
      if (var1.getStringWidth(var2) <= var3) {
         return var2;
      }

      while (!var2.isEmpty() && var1.getStringWidth(var2 + "...") > var3) {
         var2 = var2.substring(0, var2.offsetByCodePoints(var2.length(), -1));
      }

      return var2 + "...";
   }

   private Map<String, int[]> renderOverlay() {
      Map<String, int[]> var1 = new LinkedHashMap<>(ThemePresets.getPresets());
      var1.putAll(this.getThemeManager().getThemes());
      if (this.editingTheme != null && this.editedColors != null) {
         var1.put(this.editingTheme, this.editedColors);
      }

      return var1;
   }

   private static void drawRowBackground(float var0, float var1, float var2, float var3) {
      isInsideContent(var0, var1, var2, 17.0F, var3);
   }

   private float getThemeManager(boolean var1) {
      return this.getX() + 116.5F - 7.0F - 8.0F - 5.0F - (var1 ? 14.0F : 0.0F);
   }

   private static void isInsideContent(float var0, float var1, float var2, float var3, float var4) {
      int var5 = ThemeColor.HUD_BACKGROUND.applyAlpha(var4);
      RoundedRectShader.drawBlurRectUniformDefault(
         var0, var1, var2, var3, 3.0F, ColorUtil.applyAlphaFactor(var5, var4 - 0.06F), ColorUtil.applyAlphaFactor(var5, var4 - 0.4F), 0.0F, var4
      );
      RoundedRectShader.drawBlurRectUniformDefault(
         var0, var1, var2, var3, 3.0F, ColorUtil.applyAlphaFactor(HudBackgroundRenderer.getAccentColor(), var4 - 0.98F)
      );
   }

   public Animation getOpenAnimation() {
      return this.openAnimation;
   }

   private void renderCreateButton(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
      float var5 = this.getX() + 7.0F;
      float var6 = 102.5F;
      this.layoutNameInput();
      this.nameInput.render(var1, var2, var3, var4);
      boolean var7 = !this.themeNameSetting.get().isBlank();
      boolean var8 = HoverUtil.isHovered(var2, var3, var5, this.getCreateButtonY(), var6, 17.0F);
      this.createButtonHover.update(var8 ? 1.0F : 0.0F);
      float var9 = this.createButtonHover.getValue();
      if (var8 && var7) {
         CursorManager.requestHand(true);
      }

      int var10 = ColorUtil.rgb(ThemeColor.SETTING_BACKGROUND.getColor(), ThemeColor.ACCENT.getColor(), var7 ? 0.64F + var9 * 0.2F : 0.42F + var9 * 0.16F);
      RoundedRectShader.drawBlurRectUniformDefault(var5, this.getCreateButtonY(), var6, 17.0F, 4.0F, ColorUtil.applyAlphaFactor(var10, var4));
      RoundedRectShader.drawGlowRectCorners(
         var5, this.getCreateButtonY(), var6, 17.0F, 4.0F, 0.6F, ThemeColor.ACCENT.getColor(), var4 * (var7 ? 0.5F + var9 * 0.5F : 0.25F + var9 * 0.2F)
      );
      RoundedRectShader.drawGlowRectCorners(
         var5 - 1.0F, this.getCreateButtonY() - 1.0F, var6 + 2.0F, 19.0F, 5.0F, 0.7F, ThemeColor.ACCENT.getColor(), var4 * var9 * 0.25F
      );
      AnimatedFont var11 = FontManager.animatedFont[this.errorMessage.isEmpty() ? 14 : 10];
      String var12 = this.errorMessage.isEmpty() ? CREATE : this.getThemeManager(var11, this.errorMessage, var6 - 6.0F);
      var11.drawComponent(
         var1,
         var12,
         var5 + (var6 - var11.getStringWidth(var12)) / 2.0F,
         this.getCreateButtonY() + (17.0F - var11.getLineHeight()) / 2.0F,
         !this.errorMessage.isEmpty() ? ColorUtil.applyAlphaFactor(-30827, var4) : ThemeColor.HEADER_TEXT.applyAlphaMultiplied(var4, var7 ? 1.0F : 0.8F)
      );
   }

   @Override
   public boolean handleKeyPressed(KeyEvent var1) {
      if (!this.isOpen()) {
         return false;
      }

      if (this.colorPicker.isOpen() && var1.key() == 256) {
         if (this.saveThemeIfDirty()) {
            this.colorPicker.close();
         }

         return true;
      } else {
         if (!this.nameInput.isFocused() || var1.key() != 257 && var1.key() != 335) {
            return this.nameInput.handleKeyPressed(var1);
         }

         this.createTheme();
         return true;
      }
   }

   @Override
   public void close() {
      this.saveThemeIfDirty();
      this.colorPicker.closeImmediately();
      this.nameInput.clearFocus();
      if (this.targetColors != null) {
         ThemeColor.getSetting(this.targetColors);
         this.previousColors = null;
         this.targetColors = null;
      }
   }

   @Override
   public boolean handleCharTyped(CharacterEvent var1) {
      return this.isOpen() && this.nameInput.handleCharTyped(var1);
   }

   private void layoutNameInput() {
      this.nameInput.setX(this.getX() + 7.0F);
      this.nameInput.setY(this.getY() + 155.0F + 2.0F);
      this.nameInput.handleKeyPressed(102.5F);
   }

   public String getSelectedTheme() {
      return this.selectedTheme;
   }

   private void layoutColorPicker() {
      float var1 = this.getX() - 98.0F - 6.0F;
      float var2 = this.getY() + 155.0F - this.colorPicker.getWidgetHeight();
      this.colorPicker
         .setPosition(
            Mth.clamp(var1, 4.0F, Math.max(4.0F, GuiScaleHelper.getScaledWidth() - 98.0F - 4.0F)),
            Mth.clamp(var2, 4.0F, Math.max(4.0F, GuiScaleHelper.getScaledHeight() - this.colorPicker.getWidgetHeight() - 4.0F))
         );
   }

   public ThemeEditorPanel() {
      super(null);
      this.scrollAnimation = new Animation(0.0F, 6.0F, Easing.easeOutExpo);
      this.rowAnimations = new LinkedHashMap<>();
      this.panelAnimations = new LinkedHashMap<>();
      this.themeNameSetting = new TextSetting(THEME_NAME);
      this.nameInput = new ThemeEditorPanel.ThemeNameInput(this.themeNameSetting);
      this.createButtonHover = new Animation(0.0F, 7.0F, Easing.easeOutCubic);
      this.accentSetting = new IntSetting(ACCENT_LABEL, false, ThemeColor.ACCENT.getColor());
      this.colorPicker = new ColorPickerWidget(false);
      this.errorMessage = "";
      this.selectedTheme = resolveCurrentTheme();
      this.colorAnimation = new Animation(1.0F, 4.0F);
      this.setWidth(116.5F);
      this.setHeight(197.0F);
      this.themeNameSetting.setOnChange(() -> this.errorMessage = "");
      this.accentSetting.setOnChange(() -> {
         if (this.editingTheme != null) {
            this.editedColors = ThemePresets.createTheme(this.accentSetting.get() | 0xFF000000);
            this.previousColors = null;
            this.targetColors = null;
            ThemeColor.getSetting(this.editedColors);
            this.dirty = true;
         }
      });
   }

   private void getThemeManager(String var1, int[] var2) {
      if (this.saveThemeIfDirty()) {
         this.editingTheme = null;
         this.accentSetting.setValue(var2[ThemeColor.ACCENT.ordinal()]);
         this.editingTheme = var1;
         this.editedColors = (int[])var2.clone();
         this.getThemeManager(var2, var1);
         this.nameInput.clearFocus();
         this.colorPicker.open(0.0F, 0.0F, this.accentSetting);
         this.layoutColorPicker();
      }
   }

   private float getCreateButtonY() {
      return this.getY() + 155.0F + 1.0F + 13.0F + 5.0F;
   }

   private boolean saveThemeIfDirty() {
      if (this.dirty && this.editingTheme != null) {
         if (!this.getThemeManager().saveTheme(this.editingTheme, this.editingTheme, this.editedColors, CUSTOM)) {
            this.errorMessage = COULD_NOT_SAVE_THEME;
            return false;
         } else {
            this.dirty = false;
            this.errorMessage = "";
            return true;
         }
      } else {
         return true;
      }
   }

   private static final class ThemeNameInput extends TextSettingElement {
      @Override
      protected boolean isHovered(float var1, float var2) {
         return HoverUtil.isHovered(var1, var2, this.getX(), this.getY(), this.getWidth(), 13.0F);
      }

      @Override
      public void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
         ThemeEditorPanel.isInsideContent(this.getX(), this.getY(), this.getWidth(), 13.0F, var4);
         if (this.isHovered(var2, var3)) {
            CursorManager.requestHand(true);
         }

         AnimatedFont var5 = FontManager.animatedFont[14];
         String var6 = this.mouseReleased().get();
         String var7 = var6.isEmpty() && !this.isFocused()
            ? "Write name theme..."
            : var6 + (this.isFocused() && System.currentTimeMillis() / 500L % 2L == 0L ? "_" : "");
         float var8 = this.getWidth() - 10.0F;
         float var9 = this.getX() + 5.0F - Math.max(0.0F, var5.getStringWidth(var7) - var8);
         ScissorStack.push(this.getX() + 5.0F, this.getY(), var8, 13.0);
         var5.drawComponent(var1, var7, var9, this.getY() + (13.0F - var5.getLineHeight()) / 2.0F, ThemeColor.MODULE_TEXT_OFF.applyAlpha(var4));
         ScissorStack.pop();
      }

      private ThemeNameInput(TextSetting var1) {
         super(var1, false);
         this.setHeight(13.0F);
      }
   }
}
