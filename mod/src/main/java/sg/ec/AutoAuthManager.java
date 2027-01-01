package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AutoAuthManager extends JsonConfigStore<List<AutoAuthManager.AuthEntry>> {
   private static final String SERVER = "server";
   private static final String ENTRIES = "entries";
   private static final String TEMP_AUTOAUTH_FILE = "temp\\autoauth.file";
   private static final String NICKNAME = "nickname";
   private static final String PASSWORD = "password";

   @Override
   protected void resetDefaults() {
      this.data = new ArrayList<>();
   }

   public void saveCredentials(String var1, String var2, String var3) {
      String var4 = normalize(var1);
      String var5 = normalize(var2);
      if (!isBlank(var4) && !isBlank(var5) && !isBlank(var3)) {
         this.save();
      }
   }

   public String findPassword(String var1, String var2) {
      String var3 = normalize(var1);
      String var4 = normalize(var2);
      return !isBlank(var3) && !isBlank(var4)
         ? this.data
            .stream()
            .filter(var2x -> var3.equals(normalize(var2x.getServer())) && var4.equals(normalize(var2x.getNickname())))
            .map(AutoAuthManager.AuthEntry::getPassword)
            .filter(var0 -> !isBlank(var0))
            .findFirst()
            .orElse(null)
         : null;
   }

   @Override
   protected void serializeConfig(JsonObject var1) {
      this.data.clear();
      JsonArray var2 = var1.getAsJsonArray(ENTRIES);
      if (var2 != null) {
         for (JsonElement var4 : var2) {
            if (var4.isJsonObject()) {
               JsonObject var5 = var4.getAsJsonObject();
               String var6 = var5.has(SERVER) ? normalize(var5.get(SERVER).getAsString()) : "";
               String var7 = var5.has(NICKNAME) ? normalize(var5.get(NICKNAME).getAsString()) : "";
               String var8 = var5.has(PASSWORD) ? var5.get(PASSWORD).getAsString() : "";
               if (!isBlank(var6) && !isBlank(var7) && !isBlank(var8)) {
                  this.data.add(new AutoAuthManager.AuthEntry(var6, var7, var8));
               }
            }
         }
      }
   }

   private static String normalize(String var0) {
      return var0 == null ? "" : var0.trim().toLowerCase(Locale.ROOT);
   }

   @Override
   protected JsonObject serializeConfig() {
      JsonObject var1 = new JsonObject();
      JsonArray var2 = new JsonArray();

      for (AutoAuthManager.AuthEntry var4 : this.data) {
         if (var4 != null && !isBlank(var4.getServer()) && !isBlank(var4.getNickname()) && !isBlank(var4.getPassword())) {
            JsonObject var5 = new JsonObject();
            var5.addProperty(SERVER, normalize(var4.getServer()));
            var5.addProperty(NICKNAME, normalize(var4.getNickname()));
            var5.addProperty(PASSWORD, var4.getPassword());
            var2.add(var5);
         }
      }

      var1.add(ENTRIES, var2);
      return var1;
   }

   public AutoAuthManager() {
      super(TEMP_AUTOAUTH_FILE);
   }

   private static boolean isBlank(String var0) {
      return var0 == null || var0.trim().isEmpty();
   }

   public String getStoredPassword(String var1) {
      String var2 = normalize(var1);
      return isBlank(var2) ? null : null;
   }

   public static class AuthEntry {
      private String nickname;
      private String password;
      private String server;

      public String getNickname() {
         return this.nickname;
      }

      public AuthEntry() {
      }

      public void setServer(String var1) {
         this.server = var1;
      }

      public void setNickname(String var1) {
         this.nickname = var1;
      }

      public String getServer() {
         return this.server;
      }

      public AuthEntry(String var1, String var2, String var3) {
         this.server = var1;
         this.nickname = var2;
         this.password = var3;
      }

      public String getPassword() {
         return this.password;
      }

      public void setPassword(String var1) {
         this.password = var1;
      }
   }
}
