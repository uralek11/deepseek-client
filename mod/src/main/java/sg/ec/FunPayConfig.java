package sg.ec;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

public final class FunPayConfig {
   public String nickBlacklist;
   public int secondPayDelayMs;
   public int returnAnarchy;
   public int pollSeconds;
   private static final String TEXT_S = "[,;\\s]+";
   private static final String CONFIG_SAVE_FAILED = "Не удалось сохранить конфиг";
   public boolean enabled;
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final String CONFIG_LOAD_FAILED = "Не удалось загрузить конфиг";
   public String userAgent;
   public String goldenKey = "";
   public int unitAmount;
   private static final String CONFIG_FILE_PATH = "C:/DeepSeek/Funpay/funpay_seller.json";
   public int anarchyDelayMs;
   public int startDelayMs;

   public FunPayConfig() {
      this.userAgent = "";
      this.unitAmount = 1000000;
      this.pollSeconds = 3;
      this.anarchyDelayMs = 4000;
      this.secondPayDelayMs = 4000;
      this.startDelayMs = 10000;
      this.returnAnarchy = 503;
      this.nickBlacklist = "";
   }

   public static Path getConfigPath() {
      return Path.of(ClientPaths.SYSTEM_DRIVE, "Funpay", "funpay_seller.json");
   }

   public boolean isBlacklisted(String var1) {
      String var2 = var1.trim().toLowerCase(Locale.ROOT);
      if (!var2.isBlank() && this.nickBlacklist != null) {
         for (String var6 : this.nickBlacklist.split(TEXT_S)) {
            if (var2.equals(var6.toLowerCase(Locale.ROOT))) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   public static FunPayConfig load() {
      try {
         if (Files.exists(getConfigPath())) {
            FunPayConfig var0 = (FunPayConfig)GSON.fromJson(Files.readString(getConfigPath()), FunPayConfig.class);
            if (var0 != null) {
               return var0;
            }
         }
      } catch (Exception var0_2) {
         FunPayLogger.error(CONFIG_LOAD_FAILED, var0_2);
      }

      FunPayConfig var0 = new FunPayConfig();
      var0.save();
      return var0;
   }

   public boolean isValid() {
      return this.goldenKey != null && this.userAgent != null && !this.goldenKey.isBlank() && !this.userAgent.isBlank();
   }

   public void save() {
      try {
         Files.createDirectories(getConfigPath().getParent());
         Files.writeString(getConfigPath(), GSON.toJson(this));
      } catch (Exception var1) {
         FunPayLogger.error(CONFIG_SAVE_FAILED, var1);
      }
   }
}
