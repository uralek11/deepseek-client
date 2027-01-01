package sg.ec;

import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class ThemePresets {
   private static final String PRESET_CYAN = "Cyan";
   private static final int SKY_PRIMARY = -9517313;
   private static final int CRIMSON_PRIMARY = -46500;
   private static final int ROSE_SECONDARY = -41844;
   private static final int OCEAN_SECONDARY = -10711809;
   private static final int MAGENTA_SECONDARY = -1036360;
   private static final int SILVER_SECONDARY = -4670266;
   private static final String PRESET_FUCHSIA = "Fuchsia";
   private static final int GOLD_SECONDARY = -998340;
   private static final String PRESET_INDIGO = "Indigo";
   private static final int SAPPHIRE_PRIMARY = -13673250;
   private static final int MINT_PRIMARY = -8722248;
   private static final int ICE_SECONDARY = -5580033;
   private static final int SAPPHIRE_SECONDARY = -12752144;
   private static final String PRESET_ORANGE = "Orange";
   private static final int MAGENTA_PRIMARY = -49720;
   private static final String PRESET_LIME = "Lime";
   private static final int ORANGE_SECONDARY = -1016796;
   private static final String PRESET_SALMON = "Salmon";
   private static final String PRESET_PINK = "Pink";
   private static final int FOREST_PRIMARY = -12737444;
   private static final int OLIVE_PRIMARY = -4668854;
   private static final int CHERRY_PRIMARY = -2085028;
   private static final int AMBER_SECONDARY = -1005020;
   private static final String PRESET_MINT = "Mint";
   private static final int ROSE_PRIMARY = -37987;
   private static final String PRESET_SUNSET = "Sunset";
   private static final String PRESET_SLATE = "Slate";
   private static final int RED_SECONDARY = -1036497;
   private static final int LAVENDER_SECONDARY = -5665537;
   private static final int LAVENDER_PRIMARY = -4743937;
   private static final int FUCHSIA_SECONDARY = -3130128;
   private static final String PRESET_RED = "Red";
   private static final int SLATE_SECONDARY = -8746852;
   private static final int TEAL_SECONDARY = -14374250;
   private static final Map<String, int[]> presetPalettes;
   private static final int FOREST_SECONDARY = -13658544;
   private static final String PRESET_OCEAN = "Ocean";
   private static final int INDIGO_PRIMARY = -9806593;
   private static final int EMERALD_PRIMARY = -11870592;
   private static final int CHERRY_SECONDARY = -3136432;
   private static final String PRESET_CRIMSON = "Crimson";
   private static final int LIME_PRIMARY = -6496182;
   private static final String PRESET_SAPPHIRE = "Sapphire";
   private static final String PRESET_ICE = "Ice";
   private static final String PRESET_PURPLE = "Purple";
   private static final String PRESET_ROSE = "Rose";
   private static final int MINT_SECONDARY = -9643350;
   private static final int TEAL_PRIMARY = -13649756;
   private static final int AZURE_PRIMARY = -12743681;
   private static final String PRESET_AZURE = "Azure";
   private static final String PRESET_FOREST = "Forest";
   private static final String PRESET_AMBER = "Amber";
   private static final String PRESET_EMERALD = "Emerald";
   private static final float CHIP_HOVER_ALPHA = 0.15F;
   private static final int PINK_SECONDARY = -34120;
   private static final String PRESET_GOLD = "Gold";
   private static final int RED_PRIMARY = -49859;
   private static final int LIME_SECONDARY = -7548868;
   private static final String PRESET_MAGENTA = "Magenta";
   private static final int ICE_PRIMARY = -4658945;
   private static final int CYAN_PRIMARY = -12721952;
   private static final int OLIVE_SECONDARY = -5589956;
   private static final int SKY_SECONDARY = -10700545;
   private static final int SILVER_PRIMARY = -3617580;
   private static final int SLATE_PRIMARY = -7694678;
   private static final int EMERALD_SECONDARY = -13318038;
   private static final String PRESET_DEEPSEEK = "DeepSeek Client";
   private static final String PRESET_DIMASIK = "Dimasik";
   private static final int DIMASIK_PRIMARY = 0xFF4C6EF5;
   private static final int DIMASIK_SECONDARY = 0xFF5B8DEF;
   private static final int CORAL_PRIMARY = -34212;
   private static final int PURPLE_PRIMARY = -6534401;
   private static final int CYAN_SECONDARY = -13643568;
   private static final String PRESET_TEAL = "Teal";
   private static final int PURPLE_SECONDARY = -7586576;
   private static final int AZURE_SECONDARY = -13665040;
   private static final int INDIGO_SECONDARY = -8753921;
   private static final int CRIMSON_SECONDARY = -1033138;
   private static final String PRESET_CHERRY = "Cherry";
   private static final int CORAL_SECONDARY = -1020850;
   private static final String PRESET_LAVENDER = "Lavender";
   private static final String PRESET_SKY = "Sky";
   private static final String PRESET_SILVER = "Silver";
   private static final String PRESET_OLIVE = "Olive";
   private static final int OCEAN_PRIMARY = -11886849;
   private static final int FUCHSIA_PRIMARY = -2077953;
   private static final String PRESET_CORAL = "Coral";

   private static int[] createTheme(int var0, int var1) {
      EnumMap<ThemeColor, Integer> var2 = new EnumMap<>(ThemeColor.class);
      var2.put(ThemeColor.ACCENT, var0);
      var2.put(ThemeColor.CATEGORY_ICON, var0);
      var2.put(ThemeColor.HUD_ACCENT, var0);
      var2.put(ThemeColor.SETTING_ACCENT, var1);
      var2.put(ThemeColor.SEARCH_BORDER_ACTIVE, var1);
      var2.put(ThemeColor.TOGGLE_ON, var1);
      var2.put(ThemeColor.SLIDER_FILL, var1);
      var2.put(ThemeColor.CHIP_ON, var1);
      var2.put(ThemeColor.CHIP_ON_HOVER, ColorUtil.rgb(var1, -1, CHIP_HOVER_ALPHA));
      return createTheme(var2);
   }

   private static int[] createDefaultTheme() {
      ThemeColor[] var0 = ThemeColor.values();
      int[] var1 = new int[var0.length];

      for (int var2 = 0; var2 < var0.length; var2++) {
         var1[var2] = var0[var2].getDefaultColor();
      }

      return var1;
   }

   public static String getDefaultPresetName() {
      return presetPalettes.keySet().iterator().next();
   }

   public static int[] createTheme(int var0) {
      return createTheme(var0, var0);
   }

   public static Map<String, int[]> getPresets() {
      return presetPalettes;
   }

   private static int[] createTheme(EnumMap<ThemeColor, Integer> var0) {
      int[] var1 = createDefaultTheme();
      var0.forEach((var1x, var2) -> var1[var1x.ordinal()] = var2);
      return var1;
   }

   static {
      LinkedHashMap<String, int[]> var0 = new LinkedHashMap<>();
      var0.put(PRESET_DEEPSEEK, createDefaultTheme());
      var0.put(PRESET_DIMASIK, createTheme(DIMASIK_PRIMARY, DIMASIK_SECONDARY));
      var0.put(PRESET_OCEAN, createTheme(OCEAN_PRIMARY, OCEAN_SECONDARY));
      var0.put(PRESET_EMERALD, createTheme(EMERALD_PRIMARY, EMERALD_SECONDARY));
      var0.put(PRESET_SUNSET, createTheme(-26020, -30134));
      var0.put(PRESET_ROSE, createTheme(ROSE_PRIMARY, ROSE_SECONDARY));
      var0.put(PRESET_CRIMSON, createTheme(CRIMSON_PRIMARY, CRIMSON_SECONDARY));
      var0.put(PRESET_SKY, createTheme(SKY_PRIMARY, SKY_SECONDARY));
      var0.put(PRESET_AZURE, createTheme(AZURE_PRIMARY, AZURE_SECONDARY));
      var0.put(PRESET_SAPPHIRE, createTheme(SAPPHIRE_PRIMARY, SAPPHIRE_SECONDARY));
      var0.put(PRESET_INDIGO, createTheme(INDIGO_PRIMARY, INDIGO_SECONDARY));
      var0.put(PRESET_LAVENDER, createTheme(LAVENDER_PRIMARY, LAVENDER_SECONDARY));
      var0.put(PRESET_PURPLE, createTheme(PURPLE_PRIMARY, PURPLE_SECONDARY));
      var0.put(PRESET_FUCHSIA, createTheme(FUCHSIA_PRIMARY, FUCHSIA_SECONDARY));
      var0.put(PRESET_MAGENTA, createTheme(MAGENTA_PRIMARY, MAGENTA_SECONDARY));
      var0.put(PRESET_PINK, createTheme(-29498, PINK_SECONDARY));
      var0.put(PRESET_CHERRY, createTheme(CHERRY_PRIMARY, CHERRY_SECONDARY));
      var0.put(PRESET_RED, createTheme(RED_PRIMARY, RED_SECONDARY));
      var0.put(PRESET_CORAL, createTheme(CORAL_PRIMARY, CORAL_SECONDARY));
      var0.put(PRESET_SALMON, createTheme(-25460, -30086));
      var0.put(PRESET_ORANGE, createTheme(-30161, ORANGE_SECONDARY));
      var0.put(PRESET_AMBER, createTheme(-18385, AMBER_SECONDARY));
      var0.put(PRESET_GOLD, createTheme(-11702, GOLD_SECONDARY));
      var0.put(PRESET_OLIVE, createTheme(OLIVE_PRIMARY, OLIVE_SECONDARY));
      var0.put(PRESET_LIME, createTheme(LIME_PRIMARY, LIME_SECONDARY));
      var0.put(PRESET_FOREST, createTheme(FOREST_PRIMARY, FOREST_SECONDARY));
      var0.put(PRESET_MINT, createTheme(MINT_PRIMARY, MINT_SECONDARY));
      var0.put(PRESET_TEAL, createTheme(TEAL_PRIMARY, TEAL_SECONDARY));
      var0.put(PRESET_CYAN, createTheme(CYAN_PRIMARY, CYAN_SECONDARY));
      var0.put(PRESET_ICE, createTheme(ICE_PRIMARY, ICE_SECONDARY));
      var0.put(PRESET_SILVER, createTheme(SILVER_PRIMARY, SILVER_SECONDARY));
      var0.put(PRESET_SLATE, createTheme(SLATE_PRIMARY, SLATE_SECONDARY));
      presetPalettes = Collections.unmodifiableMap(var0);
   }

   private ThemePresets() {
   }
}
