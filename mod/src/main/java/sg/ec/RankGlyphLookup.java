package sg.ec;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.chat.FontDescription;
import net.minecraft.network.chat.FontDescription.Resource;

public class RankGlyphLookup {
   private static final String RESOURCE_WINTER = "custom:groups/winter";
   private static final String RESOURCE_DEFAULT = "custom:groups/default";
   private static final String NAME_PHOBOS_RU = "Фобос";
   private static final String NAME_COLD_RU = "Холод";
   private static final String NAME_CERBERUS_RU = "Цербер";
   private static final String RANK_HYDRA = "HYDRA";
   private static final String NAME_PANDAR_RU = "Пандар";
   private static final String REPLACEMENT_LOWER_M = "m";
   private static final int GLYPH_CODE_COBRA = 42312;
   private static final String RANK_OVERLORD = "OVERLORD";
   private static final String RESOURCE_ARISTOCRAT = "custom:groups/aristocrat";
   private static final String RESOURCE_HEAT = "custom:groups/heat";
   private static final Map<Object, String> glyphsByCode = new HashMap<>();
   private static final String RANK_BUNNY = "BUNNY";
   private static final int GLYPH_CODE_ML_MODER = 42259;
   private static final String RANK_TIGER = "TIGER";
   private static final int GLYPH_CODE_HYDRA = 42304;
   private static final String NAME_MODER_RU = "Модер";
   private static final String RESOURCE_SMODER = "custom:groups/smoder";
   private static final String NAME_YOUTUBER_RU = "Ютубер";
   private static final String REPLACEMENT_UPPER_C = "C";
   private static final String REPLACEMENT_LOWER_A = "a";
   private static final String RANK_GL_MODER = "GL.MODER";
   private static final Map<String, String> rankNameByResource = new HashMap<>();
   private static final String NAME_ST_MODER_RU = "Ст Модер";
   private static final String RANK_PLAYER = "PLAYER";
   private static final String RANK_ML_ADMIN = "ML.ADMIN";
   private static final float COLOR_PHASE_SCALE = 0.75F;
   private static final String RESOURCE_MODER = "custom:groups/moder";
   private static final String RESOURCE_HYDRA = "custom:groups/hydra";
   private static final String NAME_TRITON_RU = "Тритон";
   private static final Map<String, Integer> rankColorByResource = new HashMap<>();
   private static final String RESOURCE_SHELPER = "custom:groups/shelper";
   private static final int GLYPH_CODE_HELPER = 42249;
   private static final String REPLACEMENT_LOWER_T = "t";
   private static final String NAME_ST_HELPER_RU = "Ст Хелпер";
   private static final int GLYPH_CODE_ADMIN = 42295;
   private static final String REPLACEMENT_LOWER_K = "k";
   private static final String REPLACEMENT_UPPER_T = "T";
   private static final int GLYPH_CODE_GOD = 42305;
   private static final String RESOURCE_COLD = "custom:groups/cold";
   private static final String RANK_COBRA = "COBRA";
   private static final String GLYPH_F = "F";
   private static final String RESOURCE_SUMMER = "custom:groups/summer";
   private static final String RANK_IMPERATOR = "IMPERATOR";
   private static final String RESOURCE_TRITON = "custom:groups/triton";
   private static final String GLYPH_L = "L";
   private static final String RESOURCE_YOUTUBER = "custom:groups/youtuber";
   private static final String GLYPH_O = "O";
   private static final String REPLACEMENT_LOWER_P = "p";
   private static final String REPLACEMENT_LOWER_B = "b";
   private static final String GLYPH_Z = "Z";
   private static final String REPLACEMENT_UPPER_M = "M";
   private static final String REPLACEMENT_LOWER_C = "c";
   private static final int GLYPH_CODE_DRAGON = 42280;
   private static final String GLYPH_Q = "Q";
   private static final String GLYPH_E = "E";
   private static final String RANK_MEDIA = "MEDIA";
   private static final int GLYPH_CODE_GL_MODER = 42281;
   private static final int GLYPH_CODE_DRACULA = 42308;
   private static final int GLYPH_CODE_RABBIT = 42322;
   private static final String RESOURCE_PHOENIX = "custom:groups/phoenix";
   private static final String REPLACEMENT_UPPER_Y = "Y";
   private static final String RESOURCE_PHOBOS = "custom:groups/phobos";
   private static final int GLYPH_CODE_D_HELPER = 42336;
   private static final String GLYPH_R = "R";
   private static final String RESOURCE_HELPER = "custom:groups/helper";
   private static final int GLYPH_CODE_EXTRA_F = 42800;
   private static final int GLYPH_CODE_TITAN = 42248;
   private static final int GLYPH_CODE_ML_ADMIN = 42291;
   private static final int GLYPH_CODE_MODER_PLUS = 42273;
   private static final String RANK_HERO = "HERO";
   private static final String GLYPH_W = "W";
   private static final String RESOURCE_ADMIN = "custom:groups/admin";
   private static final String RESOURCE_CERBERUS = "custom:groups/cerberus";
   private static final String REPLACEMENT_LOWER_J = "j";
   private static final String REPLACEMENT_UPPER_A = "A";
   private static final String REPLACEMENT_UPPER_E = "E";
   private static final String RANK_MODER = "MODER";
   private static final String NAME_ARISTOCRAT_RU = "Аристократ";
   private static final String RANK_RABBIT = "RABBIT";
   private static final String NAME_ADMIN_RU = "Админ";
   private static final Map<Integer, String> replacements = new HashMap<>();
   private static final String GLYPH_H = "H";
   private static final String REPLACEMENT_LOWER_N = "n";
   private static final String GLYPH_C = "C";
   private static final String RANK_DRAGON = "DRAGON";
   private static final int GLYPH_CODE_TIGER = 42294;
   private static final String RANK_BULL = "BULL";
   private static final String RANK_DRACULA = "DRACULA";
   private static final String NAME_PHOENIX_RU = "Феникс";
   private static final String GLYPH_G = "G";
   private static final String NAME_HEAT_RU = "Жара";
   private static final String GLYPH_N = "N";
   private static final String GLYPH_B = "B";
   private static final String REPLACEMENT_UPPER_H = "H";
   private static final String RANK_D_HELPER = "D.HELPER";
   private static final String NAME_SUMMER_RU = "Лето";
   private static final String REPLACEMENT_LOWER_D = "d";
   private static final int GLYPH_CODE_BUNNY = 42326;
   private static final String RANK_MODER_PLUS = "MODER+";
   private static final int GLYPH_CODE_IMPERATOR = 42276;
   private static final int GLYPH_CODE_OVERLORD = 42262;
   private static final String RANK_AVENGER = "AVENGER";
   private static final String GLYPH_D = "D";
   private static final String REPLACEMENT_LOWER_I = "i";
   private static final String REPLACEMENT_LOWER_W = "w";
   private static final String RANK_GOD = "GOD";
   private static final String RANK_MAGISTER = "MAGISTER";
   private static final String RANK_TITAN = "TITAN";
   private static final String RANK_ML_MODER = "ML.MODER";
   private static final Map<Integer, Integer> glyphColors = new HashMap<>();
   private static final String RANK_ADMIN = "ADMIN";
   private static final String RESOURCE_KRONOS = "custom:groups/kronos";
   private static final String RANK_YT = "YT";
   private static final int GLYPH_CODE_ST_MODER = 42277;
   private static final String REPLACEMENT_UPPER_O = "O";
   private static final String NAME_PLAYER_RU = "Игрок";
   private static final String GLYPH_S = "S";
   private static final String REPLACEMENT_LOWER_Y = "y";
   private static final String NAME_KRONOS_RU = "Кронос";
   private static final String GLYPH_K = "K";
   private static final String GLYPH_Y = "Y";
   private static final String RESOURCE_PANDAR = "custom:groups/pandar";
   private static final String NAME_ARES_RU = "Арес";
   private static final String REPLACEMENT_LOWER_H = "h";
   private static final String GLYPH_M = "M";
   private static final String GLYPH_P = "P";
   private static final String GLYPH_U = "U";
   private static final String GLYPH_J = "J";
   private static final String REPLACEMENT_LOWER_S = "s";
   private static final String NAME_HELPER_RU = "Хелпер";
   private static final Map<String, Integer> codeByGlyphName = new HashMap<>();
   private static final String GLYPH_V = "V";
   private static final String NAME_HYDRA_RU = "Гидра";
   private static final String GLYPH_T = "T";
   private static final String REPLACEMENT_UPPER_B = "B";
   private static final int GLYPH_CODE_AVENGER = 42258;
   private static final int GLYPH_CODE_MAGISTER = 42272;
   private static final String RANK_ST_MODER = "ST.MODER";
   private static final String GLYPH_A = "A";
   private static final String REPLACEMENT_LOWER_U = "u";
   private static final String NAME_WINTER_RU = "Зима";
   private static final int GLYPH_CODE_MEDIA = 42241;
   private static final int GLYPH_CODE_BULL = 42290;
   private static final String REPLACEMENT_LOWER_X = "x";
   private static final String RANK_HELPER = "HELPER";
   private static final int GLYPH_CODE_MODER = 42263;
   private static final String REPLACEMENT_LOWER_O = "o";
   private static final int GLYPH_CODE_EXTRA_S = 42801;
   private static final String RESOURCE_ARES = "custom:groups/ares";
   private static final int GLYPH_CODE_HERO = 42244;
   private static final int GLYPH_CODE_YT = 42245;
   private static final String REPLACEMENT_UPPER_X = "X";
   private static final String REPLACEMENT_UPPER_K = "K";
   private static final String GLYPH_X = "X";
   private static final String REPLACEMENT_UPPER_P = "P";
   private static final int GLYPH_CODE_PLAYER = 42240;
   private static final String GLYPH_I = "I";
   private static final String REPLACEMENT_LOWER_E = "e";

   private static void putGlyph(int var0, String var1) {
      glyphsByCode.put(var0, var1);
   }

   private static void registerColoredGlyph(int var0, String var1, int var2, int var3, int var4) {
      glyphsByCode.put(var0, var1);
      glyphColors.put(var0, ColorUtil.rgb(var2, var3, var4));
      codeByGlyphName.put(var1, var0);
   }

   private static void registerColoredGlyph(String var0, String var1, int var2) {
      rankNameByResource.put(var0, var1);
      rankColorByResource.put(var0, var2);
   }

   public static String registerColoredGlyph(FontDescription var0) {
      return var0 instanceof Resource var1 ? rankNameByResource.get(var1.id().toString()) : null;
   }

   static {
      registerColoredGlyph(RESOURCE_HYDRA, NAME_HYDRA_RU, ColorUtil.rgb(144, 238, 144));
      registerColoredGlyph(RESOURCE_CERBERUS, NAME_CERBERUS_RU, ColorUtil.rgb(0, 255, 0));
      registerColoredGlyph(RESOURCE_TRITON, NAME_TRITON_RU, ColorUtil.rgb(173, 216, 230));
      registerColoredGlyph(RESOURCE_PHOENIX, NAME_PHOENIX_RU, ColorUtil.rgb(187, 0, 0));
      registerColoredGlyph(RESOURCE_PANDAR, NAME_PANDAR_RU, ColorUtil.rgb(255, 0, 0));
      registerColoredGlyph(RESOURCE_HEAT, NAME_HEAT_RU, ColorUtil.rgb(255, 69, 0));
      registerColoredGlyph(RESOURCE_COLD, NAME_COLD_RU, ColorUtil.rgb(135, 206, 250));
      registerColoredGlyph(RESOURCE_KRONOS, NAME_KRONOS_RU, ColorUtil.rgb(139, 0, 139));
      registerColoredGlyph(RESOURCE_SUMMER, NAME_SUMMER_RU, ColorUtil.rgb(255, 215, 0));
      registerColoredGlyph(RESOURCE_WINTER, NAME_WINTER_RU, ColorUtil.rgb(240, 248, 255));
      registerColoredGlyph(RESOURCE_PHOBOS, NAME_PHOBOS_RU, ColorUtil.rgb(255, 165, 0));
      registerColoredGlyph(RESOURCE_ARES, NAME_ARES_RU, ColorUtil.rgb(255, 215, 0));
      registerColoredGlyph(RESOURCE_ARISTOCRAT, NAME_ARISTOCRAT_RU, ColorUtil.rgb(100, 149, 237));
      registerColoredGlyph(RESOURCE_YOUTUBER, NAME_YOUTUBER_RU, ColorUtil.rgb(255, 0, 0));
      registerColoredGlyph(RESOURCE_HELPER, NAME_HELPER_RU, ColorUtil.rgb(184, 134, 11));
      registerColoredGlyph(RESOURCE_SHELPER, NAME_ST_HELPER_RU, ColorUtil.rgb(255, 215, 0));
      registerColoredGlyph(RESOURCE_MODER, NAME_MODER_RU, ColorUtil.rgb(0, 0, 255));
      registerColoredGlyph(RESOURCE_SMODER, NAME_ST_MODER_RU, ColorUtil.rgb(65, 105, 225));
      registerColoredGlyph(RESOURCE_ADMIN, NAME_ADMIN_RU, ColorUtil.rgb(255, 0, 0));
      registerColoredGlyph(RESOURCE_DEFAULT, NAME_PLAYER_RU, ColorUtil.rgb(255, 255, 255));
      registerColoredGlyph(GLYPH_CODE_PLAYER, RANK_PLAYER, 120, 120, 120);
      registerColoredGlyph(GLYPH_CODE_HERO, RANK_HERO, 100, 113, 251);
      registerColoredGlyph(GLYPH_CODE_TITAN, RANK_TITAN, 214, 200, 42);
      registerColoredGlyph(GLYPH_CODE_AVENGER, RANK_AVENGER, 101, 189, 56);
      registerColoredGlyph(GLYPH_CODE_OVERLORD, RANK_OVERLORD, 64, 151, 214);
      registerColoredGlyph(GLYPH_CODE_MAGISTER, RANK_MAGISTER, 202, 130, 60);
      registerColoredGlyph(GLYPH_CODE_IMPERATOR, RANK_IMPERATOR, 202, 60, 60);
      registerColoredGlyph(GLYPH_CODE_DRAGON, RANK_DRAGON, 245, 51, 238);
      registerColoredGlyph(GLYPH_CODE_D_HELPER, RANK_D_HELPER, 214, 200, 42);
      registerColoredGlyph(GLYPH_CODE_BULL, RANK_BULL, 121, 81, 202);
      registerColoredGlyph(GLYPH_CODE_TIGER, RANK_TIGER, 202, 130, 60);
      registerColoredGlyph(GLYPH_CODE_DRACULA, RANK_DRACULA, 202, 60, 60);
      registerColoredGlyph(GLYPH_CODE_BUNNY, RANK_BUNNY, 68, 65, 66);
      registerColoredGlyph(GLYPH_CODE_COBRA, RANK_COBRA, 127, 214, 86);
      registerColoredGlyph(GLYPH_CODE_HYDRA, RANK_HYDRA, 92, 120, 7);
      registerColoredGlyph(GLYPH_CODE_RABBIT, RANK_RABBIT, 120, 120, 120);
      registerColoredGlyph(GLYPH_CODE_HELPER, RANK_HELPER, 214, 200, 42);
      registerColoredGlyph(GLYPH_CODE_ML_MODER, RANK_ML_MODER, 100, 113, 251);
      registerColoredGlyph(GLYPH_CODE_MODER, RANK_MODER, 100, 113, 251);
      registerColoredGlyph(GLYPH_CODE_MODER_PLUS, RANK_MODER_PLUS, 121, 81, 202);
      registerColoredGlyph(GLYPH_CODE_ST_MODER, RANK_ST_MODER, 100, 113, 251);
      registerColoredGlyph(GLYPH_CODE_GL_MODER, RANK_GL_MODER, 121, 81, 202);
      registerColoredGlyph(GLYPH_CODE_ML_ADMIN, RANK_ML_ADMIN, 64, 151, 214);
      registerColoredGlyph(GLYPH_CODE_ADMIN, RANK_ADMIN, 202, 60, 60);
      registerColoredGlyph(GLYPH_CODE_MEDIA, RANK_MEDIA, 121, 81, 202);
      registerColoredGlyph(GLYPH_CODE_YT, RANK_YT, 255, 255, 255);
      registerColoredGlyph(GLYPH_CODE_GOD, RANK_GOD, 214, 200, 42);
      putGlyph(7424, GLYPH_A);
      putGlyph(665, GLYPH_B);
      putGlyph(7428, GLYPH_C);
      putGlyph(7429, GLYPH_D);
      putGlyph(7431, GLYPH_E);
      putGlyph(GLYPH_CODE_EXTRA_F, GLYPH_F);
      putGlyph(610, GLYPH_G);
      putGlyph(668, GLYPH_H);
      putGlyph(618, GLYPH_I);
      putGlyph(7434, GLYPH_J);
      putGlyph(7435, GLYPH_K);
      putGlyph(671, GLYPH_L);
      putGlyph(7437, GLYPH_M);
      putGlyph(628, GLYPH_N);
      putGlyph(7439, GLYPH_O);
      putGlyph(7448, GLYPH_P);
      putGlyph(491, GLYPH_Q);
      putGlyph(640, GLYPH_R);
      putGlyph(7451, GLYPH_T);
      putGlyph(7452, GLYPH_U);
      putGlyph(GLYPH_CODE_EXTRA_S, GLYPH_S);
      putGlyph(7456, GLYPH_V);
      putGlyph(7457, GLYPH_W);
      putGlyph(7521, GLYPH_X);
      putGlyph(655, GLYPH_Y);
      putGlyph(7458, GLYPH_Z);
      putReplacement(1072, REPLACEMENT_LOWER_A);
      putReplacement(1077, REPLACEMENT_LOWER_E);
      putReplacement(1086, REPLACEMENT_LOWER_O);
      putReplacement(1088, REPLACEMENT_LOWER_P);
      putReplacement(1089, REPLACEMENT_LOWER_C);
      putReplacement(1091, REPLACEMENT_LOWER_Y);
      putReplacement(1093, REPLACEMENT_LOWER_X);
      putReplacement(1074, REPLACEMENT_LOWER_B);
      putReplacement(1085, REPLACEMENT_LOWER_H);
      putReplacement(1082, REPLACEMENT_LOWER_K);
      putReplacement(1084, REPLACEMENT_LOWER_M);
      putReplacement(1090, REPLACEMENT_LOWER_T);
      putReplacement(1110, REPLACEMENT_LOWER_I);
      putReplacement(1109, REPLACEMENT_LOWER_S);
      putReplacement(1112, REPLACEMENT_LOWER_J);
      putReplacement(1281, REPLACEMENT_LOWER_D);
      putReplacement(1400, REPLACEMENT_LOWER_N);
      putReplacement(1405, REPLACEMENT_LOWER_U);
      putReplacement(1121, REPLACEMENT_LOWER_W);
      putReplacement(1040, REPLACEMENT_UPPER_A);
      putReplacement(1045, REPLACEMENT_UPPER_E);
      putReplacement(1054, REPLACEMENT_UPPER_O);
      putReplacement(1056, REPLACEMENT_UPPER_P);
      putReplacement(1057, REPLACEMENT_UPPER_C);
      putReplacement(1059, REPLACEMENT_UPPER_Y);
      putReplacement(1061, REPLACEMENT_UPPER_X);
      putReplacement(1042, REPLACEMENT_UPPER_B);
      putReplacement(1053, REPLACEMENT_UPPER_H);
      putReplacement(1050, REPLACEMENT_UPPER_K);
      putReplacement(1052, REPLACEMENT_UPPER_M);
      putReplacement(1058, REPLACEMENT_UPPER_T);
   }

   public static String getGlyph(int var0) {
      return glyphsByCode.get(var0);
   }

   public static int registerColoredGlyph(int var0, int var1, int var2, float var3) {
      Integer var4 = glyphColors.get(var0);
      if (var4 == null) {
         return ColorUtil.applyAlphaFactor(-1, var3);
      }

      float var5 = (float)var1 / (var2 - 1);
      int var6 = ColorUtil.parseHex(var4, COLOR_PHASE_SCALE);
      int var7 = ColorUtil.rgb(var4, var6, var5);
      return ColorUtil.applyAlphaFactor(var7, var3);
   }

   public static int registerColoredGlyph(FontDescription var0, int var1) {
      if (var0 instanceof Resource var2) {
         Integer var3 = rankColorByResource.get(var2.id().toString());
         if (var3 != null) {
            return var3;
         }
      }

      return var1;
   }

   private static void putReplacement(int var0, String var1) {
      replacements.put(var0, var1);
   }

   public static String normalizeText(String var0) {
      if (var0 == null) {
         return null;
      }

      StringBuilder var1 = new StringBuilder(var0.length());
      int var2 = 0;

      while (var2 < var0.length()) {
         int var3 = var0.codePointAt(var2);
         String var4 = replacements.get(var3);
         if (var4 != null && var4.length() == 1) {
            var1.append(var4.charAt(0));
         } else {
            var1.appendCodePoint(var3);
         }

         var2 += Character.charCount(var3);
      }

      return var1.toString();
   }

   public static String getRankSymbol(String var0) {
      Integer var1 = codeByGlyphName.get(var0);
      return var1 == null ? null : new String(Character.toChars(var1));
   }
}
