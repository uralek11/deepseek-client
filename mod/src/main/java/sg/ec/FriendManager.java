package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class FriendManager extends JsonConfigStore<List<FriendManager.FriendEntry>> {
   private static final String NAME = "name";
   private static final String ADDEDTIME = "addedTime";
   private static final String TEMP_FRIENDS_FILE = "temp\\friends.file";
   private static final String FRIENDS = "friends";

   @Override
   protected void serializeConfig(JsonObject var1) {
      this.data.clear();
      JsonArray var2 = var1.getAsJsonArray(FRIENDS);
      if (var2 != null) {
         for (JsonElement var4 : var2) {
            if (var4.isJsonObject()) {
               JsonObject var5 = var4.getAsJsonObject();
               getData(var5, NAME, var2x -> getData(var5, ADDEDTIME, var2xx -> {
                  try {
                     String var3_2 = var2x.getAsString();
                     String var4x = var2xx.getAsString();
                     LocalDateTime var5x = LocalDateTime.parse(var4x, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                     this.data.add(new FriendManager.FriendEntry(var3_2, var5x));
                  } catch (Exception var3) {
                     System.err.println("Не удалось разобрать запись друга: " + var3.getMessage());
                  }
               }));
            }
         }
      }
   }

   public boolean isFriend(String var1) {
      return var1 == null ? false : this.data.stream().anyMatch(var1x -> var1x.getName().equalsIgnoreCase(var1.trim()));
   }

   public void addFriend(String var1) {
      if (var1 != null && !var1.trim().isEmpty()) {
         String var2 = var1.trim();
         if (!this.isFriend(var2)) {
            this.data.add(new FriendManager.FriendEntry(var2, LocalDateTime.now()));
            this.save();
         }
      }
   }

   @Override
   protected void resetDefaults() {
      this.data = new ArrayList<>();
   }

   public FriendManager() {
      super(TEMP_FRIENDS_FILE);
   }

   public List<FriendManager.FriendEntry> getFriends() {
      return new ArrayList<>(this.data);
   }

   public void clearFriends() {
      if (!this.data.isEmpty()) {
         this.data.clear();
         this.save();
      }
   }

   @Override
   protected JsonObject serializeConfig() {
      JsonObject var1 = new JsonObject();
      JsonArray var2 = new JsonArray();

      for (FriendManager.FriendEntry var4 : this.data) {
         JsonObject var5 = new JsonObject();
         var5.addProperty(NAME, var4.getName());
         var5.addProperty(ADDEDTIME, var4.getAddedAt().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
         var2.add(var5);
      }

      var1.add(FRIENDS, var2);
      return var1;
   }

   public void removeFriend(String var1) {
      if (var1 != null) {
         boolean var2 = this.data.removeIf(var1x -> var1x.getName().equalsIgnoreCase(var1.trim()));
         if (var2) {
            this.save();
         }
      }
   }

   public static class FriendEntry {
      private final LocalDateTime addedAt;
      private final String name;

      public LocalDateTime getAddedAt() {
         return this.addedAt;
      }

      @Override
      public String toString() {
         return this.name + " (" + this.addedAt.format(DateTimeFormatter.ISO_LOCAL_DATE_TIME) + ")";
      }

      public String getName() {
         return this.name;
      }

      public FriendEntry(String var1, LocalDateTime var2) {
         this.name = var1;
         this.addedAt = var2;
      }
   }
}
