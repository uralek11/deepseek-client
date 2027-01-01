package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.ArrayList;
import java.util.List;

public class StaffManager extends JsonConfigStore<List<StaffManager.StaffMember>> {
   private static final String NAME = "name";
   private static final String STAFF = "staff";
   private static final String TEMP_STAFF_FILE = "temp\\staff.file";

   public void clearAll() {
      if (!this.data.isEmpty()) {
         this.data.clear();
         this.save();
      }
   }

   public StaffManager() {
      super(TEMP_STAFF_FILE);
   }

   public void add(String var1) {
      if (var1 != null && !var1.trim().isEmpty()) {
         String var2 = var1.trim();
         if (!this.contains(var2)) {
            this.data.add(new StaffManager.StaffMember(var2));
            this.save();
         }
      }
   }

   @Override
   protected void serializeConfig(JsonObject var1) {
      this.data.clear();
      JsonArray var2 = var1.getAsJsonArray(STAFF);
      if (var2 != null) {
         for (JsonElement var4 : var2) {
            if (var4.isJsonPrimitive()) {
               this.data.add(new StaffManager.StaffMember(var4.getAsString()));
            } else if (var4.isJsonObject()) {
               getData(var4.getAsJsonObject(), NAME, var1x -> this.data.add(new StaffManager.StaffMember(var1x.getAsString())));
            }
         }
      }
   }

   @Override
   protected JsonObject serializeConfig() {
      JsonObject var1 = new JsonObject();
      JsonArray var2 = new JsonArray();

      for (StaffManager.StaffMember var4 : this.data) {
         var2.add(new JsonPrimitive(var4.getNickname()));
      }

      var1.add(STAFF, var2);
      return var1;
   }

   public List<StaffManager.StaffMember> getAll() {
      return new ArrayList<>(this.data);
   }

   public void getAll(String var1) {
      if (var1 != null) {
         boolean var2 = this.data.removeIf(var1x -> var1x.getNickname().equalsIgnoreCase(var1.trim()));
         if (var2) {
            this.save();
         }
      }
   }

   @Override
   protected void resetDefaults() {
      this.data = new ArrayList<>();
   }

   public boolean contains(String var1) {
      return var1 == null ? false : this.data.stream().anyMatch(var1x -> var1x.getNickname().equalsIgnoreCase(var1.trim()));
   }

   public static class StaffMember {
      private final String nickname;

      public String getNickname() {
         return this.nickname;
      }

      public StaffMember(String var1) {
         this.nickname = var1;
      }
   }
}
