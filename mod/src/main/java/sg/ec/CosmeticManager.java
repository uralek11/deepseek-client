package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CosmeticManager extends JsonConfigStore<EnumMap<CosmeticCategory, Integer>> implements MinecraftAccess {
   private static final String DEEPSEEK = "deepseek";
   private static final String MOON_HUNTRESS = "Лунная охотница";
   private static final String PURPLE_AURA = "Фиолетовая аура";
   private static final String BRO9I = "bro9i";
   private static final String CAPE_VARIED_11_PNG = "cape_varied_11.png";
   private static final String MOON_DRAGON = "Лунный дракон";
   private static final String TYPE = "type";
   private static final String PINK_WITCH = "Розовая ведьма";
   private static final String CAPE_ANIME_08_PNG = "cape_anime_08.png";
   private static final String FAILED_TO_LOAD_SWORD_COSMETIC_CATALOG = "Failed to load sword cosmetic catalog";
   private static final String WING = "wing";
   private static final String DARK_NEKO = "Тёмная Нэко";
   private static final String WOTA = "wota";
   private static final String CAPE_VARIED_05_PNG = "cape_varied_05.png";
   private static final String UCHIHA_CLAN = "Клан Учиха";
   private static final String CAPE_ANIME_04_PNG = "cape_anime_04.png";
   private static final String CAPE_ANIME_03_PNG = "cape_anime_03.png";
   private static final String FLUGER = "fluger";
   private static final String NIMB = "nimb";
   private static final String WILD_NEKO = "Дикая Нэко";
   private static final String DEEPSEEK_NAME = "DeepSeek Client";
   private static final String CAPE_ANIME_13_PNG = "cape_anime_13.png";
   private static final String CAPE_ANIME_05_PNG = "cape_anime_05.png";
   private static final String BODYWEAR = "bodywear";
   private static final String VAPORWAVE = "Vaporwave";
   private static final String RED_MOON = "Красная луна";
   private static final String CAPE_VARIED_14_PNG = "cape_varied_14.png";
   private static final String RED_RIFT = "Красный разлом";
   private static final String MODEL = "model";
   private static final String CAPE_VARIED_10_PNG = "cape_varied_10.png";
   private static final String BLOOMING_NEKO = "Цветущая Нэко";
   private static final String NEON_TIGER = "Неоновый тигр";
   private final List<CosmeticEntry> catalogEntries = new ArrayList<>();
   private static final String TEMP_COSMETICS_FILE = "temp\\cosmetics.file";
   private static final String CAPE_ANIME_14_PNG = "cape_anime_14.png";
   private static final String CAPE_ANIME_02_PNG = "cape_anime_02.png";
   private static final String CAPE_ANIME_10_PNG = "cape_anime_10.png";
   private static final String NAME = "name";
   private static final String CAPE_MAIN_PNG = "cape_main.png";
   private static final int FIRST_CATALOG_ID = 14;
   private static final String CAPE_VARIED_08_PNG = "cape_varied_08.png";
   private static final String CAPE_ANIME_09_PNG = "cape_anime_09.png";
   private static final String CAPE_VARIED_09_PNG = "cape_varied_09.png";
   private static final String CAPE_ANIME_01_PNG = "cape_anime_01.png";
   private static final String CAPE_VARIED_04_PNG = "cape_varied_04.png";
   private static final String ANGEL_WINGS = "Крылья ангела";
   private static final String NEKOMIMI = "Нэкомими";
   private static final String THUNDERCLOUDS = "Грозовые облака";
   private static final String PURPLE_STORM = "Фиолетовая буря";
   private static final String RADISH = "radish";
   private static final String SHARINGAN = "Шаринган";
   private static final String DARK_GRIN = "Тёмный оскал";
   private static final int CATALOG_ID_LIMIT = 256;
   private static final String AKVI4 = "akvi4";
   private static final String NEON_WOLF = "Неоновый волк";
   private static final String CAPE_VARIED_02_PNG = "cape_varied_02.png";
   private static final String CAPE_VARIED_13_PNG = "cape_varied_13.png";
   private static final String WINGS = "wings";
   private static final String CAPE_VARIED_03_PNG = "cape_varied_03.png";
   private static final String GALACTIC_NIGHT = "Галактическая ночь";
   private static final Logger LOGGER = LoggerFactory.getLogger(CosmeticManager.DEEPSEEK_COSMETICS);
   private static final String BLUE_MOON = "Синяя луна";
   private static final String KAKASHI = "Какаши";
   private static final String PULSE = "pulse";
   private static final String CAPE_VARIED_07_PNG = "cape_varied_07.png";
   private static final String CAPE_ANIME_12_PNG = "cape_anime_12.png";
   private static final String SAMURAI_PATH = "Путь самурая";
   private static final String FAILED_TO_LOAD_COSMETIC_CATALOG_ENTRY = "Failed to load cosmetic catalog entry {}";
   private static final String MEGUMIN = "Мегумин";
   private static final String CAPE_VARIED_06_PNG = "cape_varied_06.png";
   private static final String CAPE_ANIME_07_PNG = "cape_anime_07.png";
   private static final String ASSETS_DEEPSEEK_ITEM_REPLACER_SWORDS_JSON = "/assets/deepseek/item_replacer/swords.json";
   private static final String BLACK_KNIGHT = "Чёрный рыцарь";
   private static final String DEEPSEEK_COSMETICS = "DeepSeek/Cosmetics";
   private static final String SWORD_COSMETIC_CATALOG_IS_MISSING = "Sword cosmetic catalog is missing: {}";
   private static final String SAKURA_NEKO = "Сакура Нэко";
   private static final String CAPE_VARIED_01_PNG = "cape_varied_01.png";
   private static final String CAPE_ANIME_06_PNG = "cape_anime_06.png";
   private static final int SWORD_CATALOG_ID_OFFSET = 1000;
   private static final String CAPE_ANIME_11_PNG = "cape_anime_11.png";
   private static final String CAPE_MEGUMIN_PNG = "cape_megumin.png";
   private static final String SNOW_CAT = "Снежная кошка";
   private static final String BLOODY_SUNSET = "Кровавый закат";
   private static final int CAPE_CATALOG_ID_OFFSET = 2000;
   private static final String LOADED_LOCAL_COSMETICS = "Loaded {} local cosmetics";
   private static final String WHITE_LIGHTNING = "Белая молния";
   private static final String CAPE_VARIED_12_PNG = "cape_varied_12.png";

   public List<CosmeticEntry> getEquippedEntries(int var1) {
      List<CosmeticEntry> var2 = new ArrayList<>();

      for (CosmeticCategory var6 : CosmeticCategory.values()) {
         if (var6 != CosmeticCategory.SWORD && var6 != CosmeticCategory.CAPE) {
            CosmeticEntry var7 = this.resolveDefaultType(var6, var1);
            if (var7 != null) {
               var2.add(var7);
            }
         }
      }

      return var2;
   }

   public JsonObject toJson() {
      return this.serializeConfig();
   }

   private static String resolveDefaultType(int var0, String var1, JsonObject var2) {
      String var3 = var1.toLowerCase(Locale.ROOT);
      int var4 = var2.has("pos") ? var2.get("pos").getAsInt() : -1;
      if (!var3.contains(WING) && var0 > 26) {
         if (!var3.contains("pet") && !var3.contains("bee") && !var3.contains(RADISH) && (var0 < 38 || var0 > 49)) {
            return !var3.contains("hat") && !var3.contains(NIMB) && var4 != 2 && var0 < 50 ? BODYWEAR : "hat";
         } else {
            return "pet";
         }
      } else {
         return WINGS;
      }
   }

   public CosmeticEntry resolveDefaultType(CosmeticCategory var1) {
      Integer var2 = this.data.get(var1);
      return var2 == null ? null : this.resolveDefaultType(var2);
   }

   @Override
   public void init() {
      this.loadCatalog();
      super.init();
   }

   private void loadSwordCatalog() {
      String var1 = ASSETS_DEEPSEEK_ITEM_REPLACER_SWORDS_JSON;

      try {
         label70: {
            try (InputStream var2_2 = CosmeticManager.class.getResourceAsStream(var1)) {
               if (var2_2 != null) {
                  JsonArray var3 = JsonParser.parseReader(new InputStreamReader(var2_2, StandardCharsets.UTF_8)).getAsJsonArray();
                  int var4 = 0;

                  for (JsonElement var6 : var3) {
                     if (var6.isJsonObject()) {
                        JsonObject var7 = var6.getAsJsonObject();
                        String var8 = getEquippedEntries(var7, NAME, "Sword " + (var4 + 1));
                        String var9 = getEquippedEntries(var7, MODEL, "");
                        if (!var9.isBlank()) {
                           Identifier var10 = Identifier.fromNamespaceAndPath(DEEPSEEK, "item_replacer/sword/" + var9);
                           this.catalogEntries.add(new CosmeticEntry(1000 + var4, var8.hashCode(), var8, var10, var7));
                           var4++;
                        }
                     }
                  }
                  break label70;
               }

               LOGGER.warn(SWORD_COSMETIC_CATALOG_IS_MISSING, var1);
            }

            return;
         }
      } catch (Exception var2) {
         LOGGER.warn(FAILED_TO_LOAD_SWORD_COSMETIC_CATALOG, var2);
      }
   }

   @Override
   protected void resetDefaults() {
      this.data = new EnumMap<>(CosmeticCategory.class);
   }

   public Map<CosmeticCategory, Integer> resolveDefaultType(JsonElement var1) {
      if (var1 != null && var1.isJsonObject()) {
         EnumMap<CosmeticCategory, Integer> var2 = new EnumMap<>(CosmeticCategory.class);
         JsonObject var3 = var1.getAsJsonObject();

         for (CosmeticCategory var7 : CosmeticCategory.values()) {
            JsonElement var8 = var3.get(var7.name().toLowerCase(Locale.ROOT));
            if (var8 != null && var8.isJsonPrimitive() && var8.getAsJsonPrimitive().isNumber()) {
               try {
                  int var9 = var8.getAsBigDecimal().intValueExact();
                  CosmeticEntry var10 = this.resolveDefaultType(var9);
                  if (var10 != null && var10.getCategory() == var7) {
                     var2.put(var7, var9);
                  }
               } catch (ArithmeticException | NumberFormatException var11) {
               }
            }
         }

         return Map.copyOf(var2);
      } else {
         return Map.of();
      }
   }

   @Override
   protected JsonObject serializeConfig() {
      JsonObject var1 = new JsonObject();

      for (Entry<CosmeticCategory, Integer> var3 : this.data.entrySet()) {
         var1.addProperty(var3.getKey().name().toLowerCase(Locale.ROOT), var3.getValue());
      }

      return var1;
   }

   private static String stripNamePrefix(String var0) {
      String var1 = var0.replace('_', ' ').trim();
      int var2 = var1.indexOf(32);
      if (var2 > 0) {
         String var3 = var1.substring(0, var2).toLowerCase(Locale.ROOT);
         if (var3.equals(PULSE) || var3.equals(AKVI4) || var3.equals(BRO9I) || var3.equals(FLUGER) || var3.equals(WOTA)) {
            var1 = var1.substring(var2 + 1);
         }
      }

      return var1;
   }

   @Override
   protected void serializeConfig(JsonObject var1) {
      this.data.clear();

      for (CosmeticCategory var5 : CosmeticCategory.values()) {
         JsonElement var6 = var1.get(var5.name().toLowerCase(Locale.ROOT));
         if (var6 != null && var6.isJsonPrimitive()) {
            int var7 = var6.getAsInt();
            CosmeticEntry var8 = this.resolveDefaultType(var7);
            if (var8 != null && var8.getCategory() == var5) {
               this.data.put(var5, var7);
            }
         }
      }
   }

   private CosmeticEntry resolveDefaultType(int var1) {
      for (CosmeticEntry var3 : this.catalogEntries) {
         if (var3.getId() == var1) {
            return var3;
         }
      }

      return null;
   }

   public CosmeticEntry resolveDefaultType(CosmeticCategory var1, Player var2) {
      if (var2 == null) {
         return null;
      }

      if (var2 == mc.player) {
         return this.resolveDefaultType(var1);
      }

      PartyManager var3 = DeepSeekClient.getInstance().getPartyManager();
      if (var3 == null) {
         return null;
      }

      Integer var4 = var3.getPlayerCosmetics(var2).get(var1);
      return var4 == null ? null : this.resolveDefaultType(var4);
   }

   public void toggleEquip(CosmeticEntry var1) {
      if (var1 != null) {
         if (this.isEquipped(var1)) {
            this.data.remove(var1.getCategory());
         } else {
            this.data.put(var1.getCategory(), var1.getId());
         }

         this.save();
      }
   }

   private void loadCatalog() {
      this.catalogEntries.clear();

      for (int var1 = 14; var1 < 256; var1++) {
         String var2 = "/assets/deepseek/cosmetics/models/cosmetic_" + var1 + ".json";

         try (InputStream var3 = CosmeticManager.class.getResourceAsStream(var2)) {
            if (var3 != null) {
               JsonObject var4 = JsonParser.parseReader(new InputStreamReader(var3, StandardCharsets.UTF_8)).getAsJsonObject();
               String var5 = getEquippedEntries(var4, NAME, "Cosmetic " + (var1 + 1));
               String var6 = getEquippedEntries(var4, TYPE, resolveDefaultType(var1, var5, var4));
               int var7 = var4.has("id") ? var4.get("id").getAsInt() : var5.hashCode();
               this.catalogEntries.add(new CosmeticEntry(var1, var7, stripNamePrefix(var5), CosmeticCategory.fromName(var6), var4));
            }
         } catch (Exception var3_2) {
            LOGGER.warn(FAILED_TO_LOAD_COSMETIC_CATALOG_ENTRY, var1, var3_2);
         }
      }

      this.registerCapes();
      this.loadSwordCatalog();
      LOGGER.info(LOADED_LOCAL_COSMETICS, this.catalogEntries.size());
   }

   public CosmeticModel getEquippedEntries(CosmeticEntry var1) {
      if (var1 != null && var1.getCategory() != CosmeticCategory.SWORD && var1.getCategory() != CosmeticCategory.CAPE) {
         CosmeticModel var2 = var1.getModel();
         if (var2 != null) {
            return var2;
         }

         CosmeticModel var3 = CosmeticModelParser.getFloatOrDefault(var1);
         var1.setModel(var3);
         return var3;
      } else {
         return null;
      }
   }

   private void registerCapes() {
      this.resolveDefaultType(0, DEEPSEEK_NAME, CAPE_MAIN_PNG);
      this.resolveDefaultType(1, MEGUMIN, CAPE_MEGUMIN_PNG);
      this.resolveDefaultType(2, RED_MOON, CAPE_ANIME_01_PNG);
      this.resolveDefaultType(3, KAKASHI, CAPE_ANIME_02_PNG);
      this.resolveDefaultType(4, NEKOMIMI, CAPE_ANIME_03_PNG);
      this.resolveDefaultType(5, PURPLE_AURA, CAPE_ANIME_04_PNG);
      this.resolveDefaultType(6, SNOW_CAT, CAPE_ANIME_05_PNG);
      this.resolveDefaultType(7, WILD_NEKO, CAPE_ANIME_06_PNG);
      this.resolveDefaultType(8, RED_RIFT, CAPE_ANIME_07_PNG);
      this.resolveDefaultType(9, DARK_NEKO, CAPE_ANIME_08_PNG);
      this.resolveDefaultType(10, UCHIHA_CLAN, CAPE_ANIME_09_PNG);
      this.resolveDefaultType(11, MOON_HUNTRESS, CAPE_ANIME_10_PNG);
      this.resolveDefaultType(12, PINK_WITCH, CAPE_ANIME_11_PNG);
      this.resolveDefaultType(13, SAKURA_NEKO, CAPE_ANIME_12_PNG);
      this.resolveDefaultType(14, SHARINGAN, CAPE_ANIME_13_PNG);
      this.resolveDefaultType(15, BLOOMING_NEKO, CAPE_ANIME_14_PNG);
      this.resolveDefaultType(16, GALACTIC_NIGHT, CAPE_VARIED_01_PNG);
      this.resolveDefaultType(17, MOON_DRAGON, CAPE_VARIED_02_PNG);
      this.resolveDefaultType(18, NEON_WOLF, CAPE_VARIED_03_PNG);
      this.resolveDefaultType(19, THUNDERCLOUDS, CAPE_VARIED_04_PNG);
      this.resolveDefaultType(20, DARK_GRIN, CAPE_VARIED_05_PNG);
      this.resolveDefaultType(21, ANGEL_WINGS, CAPE_VARIED_06_PNG);
      this.resolveDefaultType(22, BLACK_KNIGHT, CAPE_VARIED_07_PNG);
      this.resolveDefaultType(23, WHITE_LIGHTNING, CAPE_VARIED_08_PNG);
      this.resolveDefaultType(24, BLUE_MOON, CAPE_VARIED_09_PNG);
      this.resolveDefaultType(25, BLOODY_SUNSET, CAPE_VARIED_10_PNG);
      this.resolveDefaultType(26, VAPORWAVE, CAPE_VARIED_11_PNG);
      this.resolveDefaultType(27, NEON_TIGER, CAPE_VARIED_12_PNG);
      this.resolveDefaultType(28, SAMURAI_PATH, CAPE_VARIED_13_PNG);
      this.resolveDefaultType(29, PURPLE_STORM, CAPE_VARIED_14_PNG);
   }

   public CosmeticManager() {
      super(TEMP_COSMETICS_FILE, false);
   }

   public CosmeticEntry resolveDefaultType(CosmeticCategory var1, int var2) {
      if (mc.player != null && var2 == mc.player.getId()) {
         return this.resolveDefaultType(var1);
      } else {
         return mc.level != null && mc.level.getEntity(var2) instanceof Player var3 ? this.resolveDefaultType(var1, var3) : null;
      }
   }

   public List<CosmeticEntry> getLocalEquippedEntries() {
      List<CosmeticEntry> var1 = new ArrayList<>();

      for (CosmeticCategory var5 : CosmeticCategory.values()) {
         if (var5 != CosmeticCategory.SWORD && var5 != CosmeticCategory.CAPE) {
            CosmeticEntry var6 = this.resolveDefaultType(var5);
            if (var6 != null) {
               var1.add(var6);
            }
         }
      }

      return var1;
   }

   private void resolveDefaultType(int var1, String var2, String var3) {
      int var4 = 2000 + var1;
      Identifier var5 = Identifier.fromNamespaceAndPath(DEEPSEEK, "cape/variants/" + var3);
      this.catalogEntries.add(new CosmeticEntry(var4, var2.hashCode(), var2, var5, CosmeticCategory.CAPE));
   }

   public boolean isEquipped(CosmeticEntry var1) {
      return var1 != null && Integer.valueOf(var1.getId()).equals(this.data.get(var1.getCategory()));
   }

   public List<CosmeticEntry> getEntries() {
      return Collections.unmodifiableList(this.catalogEntries);
   }

   static String getEquippedEntries(JsonObject var0, String var1, String var2) {
      return var0.has(var1) && !var0.get(var1).isJsonNull() ? var0.get(var1).getAsString() : var2;
   }
}
