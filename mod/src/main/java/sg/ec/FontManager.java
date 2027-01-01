package sg.ec;

public class FontManager {
   public static volatile AnimatedFont[] animatedFont2 = new AnimatedFont[28];
   private static final String TRAINED_ICONS = "trained_icons";
   public static volatile AnimatedFont[] animatedFont = new AnimatedFont[53];
   public static volatile AnimatedFont[] semiboldFont = new AnimatedFont[38];
   public static volatile AnimatedFont[] boldFont = new AnimatedFont[18];
   public static volatile AnimatedFont[] icons = new AnimatedFont[41];
   private static final String ICONS = "icons";
   public static final String ASSETS_DEEPSEEK_FONTS = "/assets/deepseek/fonts/";
   public static volatile AnimatedFont[] watermarkIcons = new AnimatedFont[41];
   private static final String SF_REGULAR = "sf_regular";
   public static volatile AnimatedFont[] waypointIcons = new AnimatedFont[37];
   public static volatile AnimatedFont[] guiIcons = new AnimatedFont[42];
   private static final String WAYPOINT_ICONS = "waypoint_icons";
   public static volatile AnimatedFont[] categoryIcons = new AnimatedFont[42];
   public static volatile AnimatedFont[] cosmeticIcons = new AnimatedFont[42];
   private static final String CATEGORY_ICONS = "category_icons";
   public static volatile AnimatedFont[] trainedIcons = new AnimatedFont[42];
   private static final String SF_SEMIBOLD = "sf_semibold";
   private static final String SF_MEDIUM = "sf_medium";
   private static final String COSMETIC_ICONS = "cosmetic_icons";
   private static final String WATERMARK_ICONS = "watermark_icons";
   private static final String GUIICONS = "guiIcons";
   private static final String SF_BOLD = "sf_bold";

   private static void initFont(AnimatedFont[] var0, String var1, float var2) {
      for (int var3 = 1; var3 < var0.length; var3++) {
         var0[var3] = new AnimatedFont(var1, var3, var2);
      }
   }

   public static void initFonts() {
      initFont(animatedFont2, SF_REGULAR, 0.0F);
      initFont(animatedFont, SF_MEDIUM, 0.0F);
      initFont(boldFont, SF_BOLD, -1.0F);
      initFont(semiboldFont, SF_SEMIBOLD, 0.0F);
      initFont(icons, ICONS, 0.0F);
      initFont(watermarkIcons, WATERMARK_ICONS, 0.0F);
      initFont(waypointIcons, WAYPOINT_ICONS, 0.0F);
      initFont(guiIcons, GUIICONS, 0.0F);
      initFont(categoryIcons, CATEGORY_ICONS, 0.0F);
      initFont(cosmeticIcons, COSMETIC_ICONS, 0.0F);
      initFont(trainedIcons, TRAINED_ICONS, 0.0F);
   }
}
