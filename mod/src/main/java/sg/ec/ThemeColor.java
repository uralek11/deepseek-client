package sg.ec;

import java.util.EnumMap;

public enum ThemeColor {
   BACKGROUND(-15329770),
   OUTLINE(-14671840),
   HEADER_TEXT(-1),
   CATEGORY_ICON(-8622858),
   ACCENT(-8622858),
   DESCRIPTION_TEXT(-1),
   MODULE_BACKGROUND(-14869219),
   MODULE_TEXT_OFF(-6908002),
   MODULE_TRACK_OFF(-13816531),
   MODULE_KNOB_OFF(-10724260),
   MODULE_KNOB_ON(-1),
   SETTING_TEXT(-1),
   SETTING_TEXT_DIM(-6908002),
   SETTING_ACCENT(-9932545),
   SETTING_BACKGROUND(-14145496),
   SETTING_BACKGROUND_HOVER(-13487566),
   SETTING_BORDER(-13684945),
   TOGGLE_OFF(-13816531),
   TOGGLE_ON(-9932545),
   TOGGLE_ICON(-1),
   SLIDER_TRACK(-13816531),
   SLIDER_FILL(-9932545),
   SLIDER_KNOB(-1),
   CHIP_OFF(-11382190),
   CHIP_OFF_HOVER(-10263709),
   CHIP_ON(-9932545),
   CHIP_ON_HOVER(-8353537),
   CHIP_TEXT(-3487030),
   CHIP_TEXT_ACTIVE(-1),
   SEARCH_BACKGROUND(-15329770),
   SEARCH_BORDER(-13684945),
   SEARCH_BORDER_ACTIVE(-9932545),
   SEARCH_TEXT(-1),
   SEARCH_TEXT_DIM(-6908002),
   HUD_BACKGROUND(-15329771),
   HUD_TEXT(-1),
   HUD_TEXT_SECONDARY(-6250331),
   HUD_ACCENT(-8622858);

   private final int defaultColor;
   private static final EnumMap<ThemeColor, IntSetting> settings = new EnumMap<>(ThemeColor.class);

   ThemeColor(int var3) {
      this.defaultColor = var3;
   }

   public int getDefaultColor() {
      return this.defaultColor;
   }

   public IntSetting getSetting() {
      return settings.get(this);
   }

   public static EnumMap<ThemeColor, IntSetting> getSettings() {
      return settings;
   }

   public static void getSetting(int[] var0) {
      ThemeColor[] var1 = values();
      int var2 = Math.min(var1.length, var0.length);

      for (int var3 = 0; var3 < var2; var3++) {
         var1[var3].getSetting().setValue(var0[var3]);
      }
   }

   public static void resetToDefaults() {
      for (ThemeColor var3 : values()) {
         var3.getSetting().setValue(var3.defaultColor);
      }
   }

   public static int getValue(ThemeColor var0) {
      return settings.get(var0).get();
   }

   public static float getAlpha(ThemeColor var0) {
      return settings.get(var0).getAlpha();
   }

   public static int getSettings(ThemeColor var0, float var1) {
      int var2 = settings.get(var0).get();
      float var3 = ColorUtil.getAlpha(var2) / 255.0F * var1;
      return ColorUtil.applyAlphaFactor(var2, var3);
   }

   public static int getSettings(ThemeColor var0, float var1, float var2) {
      int var3 = settings.get(var0).get();
      float var4 = ColorUtil.getAlpha(var3) / 255.0F * var1 * var2;
      return ColorUtil.applyAlphaFactor(var3, var4);
   }

   public int getColor() {
      return this.getSetting().get();
   }

   public int applyAlpha(float var1) {
      return getSettings(this, var1);
   }

   public int applyAlphaMultiplied(float var1, float var2) {
      return getSettings(this, var1, var2);
   }

   public float getCurrentAlpha() {
      return this.getSetting().getAlpha();
   }

   public float getAlphaFactor(float var1) {
      return this.getSetting().getAlpha() / 255.0F * var1;
   }

   static {
      for (ThemeColor var3 : values()) {
         settings.put(var3, new IntSetting(var3.name(), true, var3.defaultColor));
      }
   }
}
