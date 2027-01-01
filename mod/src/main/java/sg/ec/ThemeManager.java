package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ThemeManager extends JsonConfigStore<ThemeManager.CustomTheme> {
   private static final String PRESETCOLORS = "presetColors";
   private static final String CREATOR = "creator";
   private final Map<String, int[]> themePalettes = new LinkedHashMap<>();
   private static final File themesDirectory = new File(ClientPaths.SYSTEM_DRIVE + "themes\\");
   private static final String WINDOWS_RESERVED_NAMES = "CON|PRN|AUX|NUL|COM[0-9¹²³]|LPT[0-9¹²³]|MANAGER";
   private static final String THEMES_MANAGER_FILE = "themes\\manager.file";
   private static final String PRESETNAME = "presetName";
   private static final String UNKNOWN = "Unknown";
   private static final String FILE = ".file";

   public Map<String, int[]> getThemes() {
      return Collections.unmodifiableMap(this.themePalettes);
   }

   @Override
   protected void resetDefaults() {
      this.data = null;
   }

   @Override
   public void init() {
      themesDirectory.mkdirs();
      super.init();
      this.themePalettes.clear();

      for (String var2 : this.deleteTheme()) {
         ThemeManager.CustomTheme var3 = this.readTheme(var2);
         if (var3 != null && ThemePresets.getPresets().keySet().stream().noneMatch(var1 -> var1.equalsIgnoreCase(var2))) {
            this.themePalettes.put(var2, var3.getColors());
         }
      }
   }

   @Override
   protected JsonObject serializeConfig() {
      return new JsonObject();
   }

   public boolean deleteTheme(String var1) {
      if (isValidName(var1) && this.themePalettes.containsKey(var1)) {
         try {
            if (!Files.deleteIfExists(new File(themesDirectory, var1 + ".file").toPath())) {
               return false;
            }

            this.themePalettes.remove(var1);
            return true;
         } catch (Exception var2) {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean saveTheme(String var1, String var2, int[] var3, String var4) {
      if (isValidName(var1)
         && var3 != null
         && var3.length == ThemeColor.values().length
         && !ThemePresets.getPresets().keySet().stream().anyMatch(var1x -> var1x.equalsIgnoreCase(var1))) {
         try {
            themesDirectory.mkdirs();
            JsonObject var5_2 = new JsonObject();
            var5_2.addProperty(PRESETNAME, var2 == null ? var1 : var2);
            var5_2.addProperty(CREATOR, var4 == null ? UNKNOWN : var4);
            JsonArray var6 = new JsonArray();
            if (var3 != null) {
               for (int var10 : var3) {
                  var6.add(var10);
               }
            }

            var5_2.add(PRESETCOLORS, var6);
            Files.writeString(new File(themesDirectory, var1.trim() + ".file").toPath(), GSON.toJson(var5_2));
            this.themePalettes.put(var1, (int[])var3.clone());
            return true;
         } catch (Exception var5) {
            return false;
         }
      } else {
         return false;
      }
   }

   public List<String> deleteTheme() {
      File[] var1 = themesDirectory.listFiles((var0, var1x) -> var1x.endsWith(FILE));
      if (var1 == null) {
         return Collections.emptyList();
      }

      List<String> var2 = new ArrayList<>();

      for (File var6 : var1) {
         String var7 = var6.getName().substring(0, var6.getName().length() - 5);
         if (var6.isFile() && isValidName(var7)) {
            var2.add(var7);
         }
      }

      var2.sort(String.CASE_INSENSITIVE_ORDER);
      return var2;
   }

   public ThemeManager() {
      super(THEMES_MANAGER_FILE, false);
   }

   public ThemeManager.CustomTheme readTheme(String var1) {
      if (!isValidName(var1)) {
         return null;
      }

      File var2 = new File(themesDirectory, var1.trim() + ".file");
      if (!var2.exists()) {
         return null;
      }

      ThemeManager.CustomTheme var3 = new ThemeManager.CustomTheme(var1.trim());

      try {
         JsonObject var4 = (JsonObject)GSON.fromJson(Files.readString(var2.toPath()), JsonObject.class);
         if (var4.has(PRESETNAME)) {
            var3.presetName = var4.get(PRESETNAME).getAsString();
         }

         if (var4.has(CREATOR)) {
            var3.creator = var4.get(CREATOR).getAsString();
         }

         if (var4.has(PRESETCOLORS) && var4.get(PRESETCOLORS).isJsonArray()) {
            JsonArray var5 = var4.getAsJsonArray(PRESETCOLORS);
            var3.colors = new int[var5.size()];

            for (int var6 = 0; var6 < var5.size(); var6++) {
               var3.colors[var6] = var5.get(var6).getAsInt();
            }
         }
      } catch (Exception var4_2) {
         return null;
      }

      return var3.colors != null && var3.colors.length == ThemeColor.values().length ? var3 : null;
   }

   public static boolean isValidName(String var0) {
      if (var0 != null
         && !var0.isBlank()
         && var0.length() <= 32
         && var0.equals(var0.trim())
         && !var0.endsWith(".")
         && !var0.chars().anyMatch(var0x -> var0x < 32 || "<>:\"/\\|?*".indexOf(var0x) >= 0)) {
         String var1 = var0.split("\\.", 2)[0].toUpperCase(Locale.ROOT);
         return !var1.matches(WINDOWS_RESERVED_NAMES);
      } else {
         return false;
      }
   }

   public int[] getThemeColors(String var1) {
      int[] var2 = ThemePresets.getPresets().get(var1);
      return var2 != null ? var2 : this.themePalettes.get(var1);
   }

   @Override
   protected void serializeConfig(JsonObject var1) {
   }

   public boolean hasTheme(String var1) {
      return ThemePresets.getPresets().keySet().stream().anyMatch(var1x -> var1x.equalsIgnoreCase(var1))
         || this.deleteTheme().stream().anyMatch(var1x -> var1x.equalsIgnoreCase(var1));
   }

   public static class CustomTheme {
      private final String name;
      private String creator;
      private int[] colors;
      private String presetName;

      public CustomTheme(String var1) {
         this.name = var1;
      }

      public String getName() {
         return this.name;
      }

      public String getCreator() {
         return this.creator;
      }

      public String getPresetName() {
         return this.presetName;
      }

      public int[] getColors() {
         return this.colors;
      }
   }
}
