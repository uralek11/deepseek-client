package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ConfigManager extends JsonConfigStore<ConfigManager.ConfigUiState> {
   private static final String SETTINGS = "settings";
   private static final String LAST_LOADED_CONFIG_KEY = "lastLoadedConfig";
   private static final String NAME = "name";
   private static final String ENABLED = "enabled";
   private static final String AUTOSAVE = "autosave";
   private static final String MODULES = "modules";
   private static final String SELECTEDTHEME = "selectedTheme";
   private static final String INDEX = "index";
   private static final String FIREBALL = "[★] Огненный шар";
   private static final String BIND = "bind";
   private static final String FIRST_AUTOSAVE_CREATED = "[ConfigManager] Создан первый autosave.cfg";
   private static final String FIRE_TORNADO = "[★] Огненный смерч";
   private static final String AUTOSAVE_CFG = "autosave.cfg";
   private static final String CUSTOM_MANAGER_FILE = "custom\\manager.file";
   private static final String SAVEDAT = "savedAt";
   private static final File configDir = new File(ClientPaths.SYSTEM_DRIVE + "custom\\");

   private void applySettingValue(Setting<?> var1, JsonElement var2) {
      if (var1 instanceof BooleanGroupSetting var3_2) {
         this.applySettingValue(var3_2, var2);
      } else {
         Object var3 = var1.get();
         if (var3 instanceof Boolean) {
            ((Setting<Boolean>)var1).setValue(var2.getAsBoolean());
         } else if (var3 instanceof Integer) {
            ((Setting<Integer>)var1).setValue(var2.getAsInt());
         } else if (var3 instanceof Float) {
            ((Setting<Float>)var1).setValue(var2.getAsFloat());
         } else if (var3 instanceof Double) {
            ((Setting<Double>)var1).setValue(var2.getAsDouble());
         } else if (var3 instanceof String) {
            ((Setting<String>)var1).setValue(var2.getAsString());
         }
      }
   }

   @Override
   protected JsonObject serializeConfig() {
      JsonObject var1 = new JsonObject();
      var1.addProperty(LAST_LOADED_CONFIG_KEY, this.data.getLastLoadedConfig());
      var1.addProperty(SELECTEDTHEME, this.data.getSelectedTheme());
      return var1;
   }

   public ConfigManager() {
      super(CUSTOM_MANAGER_FILE, false);
   }

   public void loadLastConfig() {
      String var1 = this.data.getLastLoadedConfig();
      if (var1 != null && !var1.isBlank()) {
         File var2 = new File(configDir, var1 + ".cfg");
         if (var2.exists()) {
            this.loadConfig(var1);
         }
      }
   }

   public void resetAll() {
      Module.setConfigLoading(true);

      try {
         for (Module var2 : DeepSeekClient.getInstance().getModuleManager().getModules()) {
            var2.setEnabled(false);
            var2.setBind(-100);

            for (Setting<?> var4 : var2.getSettings()) {
               this.resetSetting(var4);
            }
         }
      } finally {
         Module.setConfigLoading(false);
      }

      this.data.setLastLoadedConfig(null);
      this.save();
   }

   public void saveAutosave() {
      this.saveConfig(AUTOSAVE);
   }

   public void setTheme(String var1) {
      this.data.setSelectedTheme(var1);
      this.save();
   }

   @Override
   public void init() {
      configDir.mkdirs();
      super.init();
   }

   public void resetSetting(Setting<?> var1) {
      if (!(var1 instanceof BooleanGroupSetting var2_5)) {
         if (var1 instanceof BooleanSetting var2_4) {
            var2_4.setValue(var2_4.defaultValue);
         } else if (var1 instanceof NumberSetting var2_2) {
            var2_2.setClamped(var2_2.defaultValue);
         } else if (var1 instanceof IntSetting var2_8) {
            var2_8.setValue(var2_8.defaultValue);
         } else if (var1 instanceof ModeSetting var2_6) {
            var2_6.setValue(var2_6.defaultMode);
         } else if (var1 instanceof KeybindSetting var2_3) {
            var2_3.setValue(-1);
         } else if (var1 instanceof TextSetting var2) {
            var2.setValue("");
         } else if (var1 instanceof StringSetting var2_7) {
            var2_7.setValue("");
         } else {
            Object var2_9 = var1.get();
            if (var2_9 instanceof Boolean) {
               ((Setting<Boolean>)var1).setValue(false);
            } else if (var2_9 instanceof Integer) {
               ((Setting<Integer>)var1).setValue(0);
            } else if (var2_9 instanceof Float) {
               ((Setting<Float>)var1).setValue(0.0F);
            } else if (var2_9 instanceof Double) {
               ((Setting<Double>)var1).setValue(0.0);
            } else if (var2_9 instanceof String) {
               ((Setting<String>)var1).setValue("");
            }
         }
      } else {
         for (BooleanSetting var4 : var2_5.get()) {
            var4.setValue(var4.defaultValue);
         }
      }
   }

   public void saveAutosaveOnExit() {
      this.saveAutosave();
   }

   public void loadConfig(String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.trim();
         File var3 = new File(configDir, var2 + ".cfg");
         if (!var3.exists()) {
            System.out.println("[ConfigManager] Файл конфига не найден: " + var2);
         } else {
            try {
               String var4_2 = Files.readString(var3.toPath());
               JsonObject var5 = JsonParser.parseString(var4_2).getAsJsonObject();
               if (var5.has(MODULES)) {
                  JsonArray var6 = var5.getAsJsonArray(MODULES);
                  Module.setConfigLoading(true);
                  int var7 = 0;

                  try {
                     for (JsonElement var9 : var6) {
                        try {
                           JsonObject var10_2 = var9.getAsJsonObject();
                           String var11 = var10_2.get(NAME).getAsString();
                           Module var12 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(var11);
                           if (var12 != null) {
                              if (var10_2.has(ENABLED)) {
                                 boolean var13_2 = var10_2.get(ENABLED).getAsBoolean();
                                 var12.setEnabled(var13_2);
                                 if (var13_2) {
                                    var7++;
                                 }
                              }

                              if (var10_2.has(BIND)) {
                                 var12.setBind(var10_2.get(BIND).getAsInt());
                              }

                              if (var10_2.has(SETTINGS)) {
                                 JsonArray var13 = var10_2.getAsJsonArray(SETTINGS);
                                 Map<String, Integer> var14 = new HashMap<>();

                                 for (JsonElement var16 : var13) {
                                    try {
                                       JsonObject var17 = var16.getAsJsonObject();
                                       String var18 = var17.get(NAME).getAsString();
                                       int var19 = var14.getOrDefault(var18, 0);
                                       var14.put(var18, var19 + 1);
                                       Setting<?> var20 = applySettingValue(var12.getSettings(), var17, var18, var19);
                                       if (var20 != null) {
                                          this.applySettingValue(var20, var17.get("value"));
                                       }
                                    } catch (Exception var17_2) {
                                       System.err.println("Не удалось загрузить настройку для модуля " + var11 + ": " + var17_2.getMessage());
                                    }
                                 }
                              }
                           }
                        } catch (Exception var10) {
                           System.err.println("Не удалось загрузить конфиг модуля: " + var10.getMessage());
                        }
                     }

                     System.out.println("[ConfigManager] Конфиг загружен: " + var2 + " (" + var7 + " модулей включено)");
                  } finally {
                     Module.setConfigLoading(false);
                  }
               }
            } catch (Exception var4) {
               System.err.println("Не удалось загрузить конфиг: " + var4.getMessage());
               var4.printStackTrace();
            }

            this.data.setLastLoadedConfig(var2);
            this.save();
         }
      }
   }

   public String getTheme() {
      return this.data.getSelectedTheme();
   }

   public void saveConfig(String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.trim();
         File var3 = new File(configDir, var2 + ".cfg");
         JsonObject var4 = new JsonObject();
         var4.addProperty(NAME, var2);
         var4.addProperty(SAVEDAT, System.currentTimeMillis());
         JsonArray var5 = new JsonArray();

         for (Module var7 : DeepSeekClient.getInstance().getModuleManager().getModules()) {
            try {
               JsonObject var8 = new JsonObject();
               var8.addProperty(NAME, var7.getName());
               var8.addProperty(ENABLED, var7.isEnabled());
               var8.addProperty(BIND, var7.getBind());
               JsonArray var9 = new JsonArray();
               List<Setting<?>> var10 = var7.getSettings();

               for (int var11 = 0; var11 < var10.size(); var11++) {
                  Setting<?> var12 = var10.get(var11);

                  try {
                     JsonObject var13_2 = new JsonObject();
                     var13_2.addProperty(NAME, var12.getName());
                     var13_2.addProperty(INDEX, var11);
                     var13_2.add("value", this.serializeSetting(var12));
                     var9.add(var13_2);
                  } catch (Exception var13) {
                     System.err.println("Не удалось сохранить настройку " + var12.getName() + " для модуля " + var7.getName() + ": " + var13.getMessage());
                  }
               }

               var8.add(SETTINGS, var9);
               var5.add(var8);
            } catch (Exception var8_2) {
               System.err.println("Не удалось сохранить модуль " + var7.getName() + ": " + var8_2.getMessage());
            }
         }

         var4.add(MODULES, var5);

         try {
            configDir.mkdirs();
            Files.writeString(var3.toPath(), GSON.toJson(var4));
            System.out.println("[ConfigManager] Конфиг сохранён: " + var2);
         } catch (Exception var6) {
            System.err.println("Не удалось сохранить конфиг: " + var6.getMessage());
            var6.printStackTrace();
            return;
         }

         this.data.setLastLoadedConfig(var2);
         this.save();
      }
   }

   public List<String> listConfigs() {
      File[] var1 = configDir.listFiles((var0, var1x) -> var1x.endsWith(".cfg"));
      if (var1 == null) {
         return Collections.emptyList();
      }

      List<String> var2 = new ArrayList<>();

      for (File var6 : var1) {
         var2.add(var6.getName().replace(".cfg", ""));
      }

      return var2;
   }

   @Override
   protected void resetDefaults() {
      this.data = new ConfigManager.ConfigUiState();
   }

   public void loadAutosave() {
      File var1 = new File(configDir, AUTOSAVE_CFG);
      if (!var1.exists()) {
         this.saveConfig(AUTOSAVE);
         System.out.println(FIRST_AUTOSAVE_CREATED);
      }

      if (var1.exists()) {
         this.loadConfig(AUTOSAVE);
      }
   }

   @Override
   protected void serializeConfig(JsonObject var1) {
      if (var1.has(LAST_LOADED_CONFIG_KEY) && !var1.get(LAST_LOADED_CONFIG_KEY).isJsonNull()) {
         this.data.setLastLoadedConfig(var1.get(LAST_LOADED_CONFIG_KEY).getAsString());
      }

      if (var1.has(SELECTEDTHEME) && !var1.get(SELECTEDTHEME).isJsonNull()) {
         this.data.setSelectedTheme(var1.get(SELECTEDTHEME).getAsString());
      }
   }

   private static Setting<?> applySettingValue(List<Setting<?>> var0, JsonObject var1, String var2, int var3) {
      if (FIRE_TORNADO.equals(var2)) {
         var2 = FIREBALL;
      }

      if (var1.has(INDEX) && !var1.get(INDEX).isJsonNull()) {
         try {
            int var4 = var1.get(INDEX).getAsInt();
            if (var4 >= 0 && var4 < var0.size()) {
               Setting<?> var5 = var0.get(var4);
               if (var5.getName().equals(var2)) {
                  return var5;
               }
            }
         } catch (RuntimeException var7) {
         }
      }

      int var4 = 0;

      for (Setting<?> var6 : var0) {
         if (var6.getName().equals(var2)) {
            if (var4 == var3) {
               return var6;
            }

            var4++;
         }
      }

      return null;
   }

   public boolean deleteConfig(String var1) {
      if (var1 != null && !var1.isBlank()) {
         String var2 = var1.trim();
         File var3 = new File(configDir, var2 + ".cfg");
         boolean var4 = var3.delete();
         if (var4 && var2.equalsIgnoreCase(this.data.getLastLoadedConfig())) {
            this.data.setLastLoadedConfig(null);
            this.save();
         }

         return var4;
      } else {
         return false;
      }
   }

   private JsonElement serializeSetting(Setting<?> var1) {
      if (!(var1 instanceof BooleanGroupSetting var2)) {
         return GSON.toJsonTree(var1.get());
      } else {
         JsonArray var3 = new JsonArray();

         for (BooleanSetting var5 : var2.get()) {
            JsonObject var6 = new JsonObject();
            var6.addProperty(NAME, var5.getName());
            var6.addProperty("value", var5.get());
            var3.add(var6);
         }

         return var3;
      }
   }

   public void reloadAutosave() {
      this.loadAutosave();
   }

   private void applySettingValue(BooleanGroupSetting var1, JsonElement var2) {
      if (var2 != null && var2.isJsonArray()) {
         for (JsonElement var5 : var2.getAsJsonArray()) {
            if (var5.isJsonObject()) {
               JsonObject var6 = var5.getAsJsonObject();
               if (var6.has(NAME) && var6.has("value")) {
                  String var7 = var6.get(NAME).getAsString();
                  boolean var8 = var6.get("value").getAsBoolean();

                  for (BooleanSetting var10 : var1.get()) {
                     if (var10.getName().equalsIgnoreCase(var7)) {
                        var10.setValue(var8);
                        break;
                     }
                  }
               }
            }
         }
      }
   }

   public static class ConfigUiState {
      private String lastLoadedConfig;
      private String selectedTheme;

      public String getSelectedTheme() {
         return this.selectedTheme;
      }

      public void setLastLoadedConfig(String var1) {
         this.lastLoadedConfig = var1;
      }

      public void setSelectedTheme(String var1) {
         this.selectedTheme = var1;
      }

      public String getLastLoadedConfig() {
         return this.lastLoadedConfig;
      }
   }
}
