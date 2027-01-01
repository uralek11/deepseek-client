package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

public class MacroManager extends JsonConfigStore<List<MacroManager.MacroTrigger>> {
   private static final String MACROS = "macros";
   private static final String NAME = "name";
   private static final String TEMP_MACROS_FILE = "temp\\macros.file";

   public MacroManager() {
      super(TEMP_MACROS_FILE);
   }

   public void addMacro(String var1, int var2, String var3) {
      if (var1 != null && var3 != null) {
         this.removeMacro(var1);
         this.data.add(new MacroManager.MacroTrigger(var1.trim(), var2, var3));
         this.save();
      }
   }

   @Override
   protected void serializeConfig(JsonObject var1) {
      this.data.clear();
      JsonArray var2 = var1.getAsJsonArray(MACROS);
      if (var2 != null) {
         for (JsonElement var4 : var2) {
            if (var4.isJsonObject()) {
               JsonObject var5 = var4.getAsJsonObject();
               getData(var5, NAME, var2x -> getData(var5, "key", var3 -> getData(var5, "cmd", var3x -> {
                  try {
                     this.data.add(new MacroManager.MacroTrigger(var2x.getAsString(), var3.getAsInt(), var3x.getAsString()));
                  } catch (Exception var5x) {
                  }
               })));
            }
         }
      }
   }

   public List<MacroManager.MacroTrigger> getMacros() {
      return new ArrayList<>(this.data);
   }

   public void clearMacros() {
      if (!this.data.isEmpty()) {
         this.data.clear();
         this.save();
      }
   }

   public void removeMacro(String var1) {
      if (var1 != null) {
         boolean var2 = this.data.removeIf(var1x -> var1x.getName().equalsIgnoreCase(var1.trim()));
         if (var2) {
            this.save();
         }
      }
   }

   @Override
   protected JsonObject serializeConfig() {
      JsonObject var1 = new JsonObject();
      JsonArray var2 = new JsonArray();

      for (MacroManager.MacroTrigger var4 : this.data) {
         JsonObject var5 = new JsonObject();
         var5.addProperty(NAME, var4.getName());
         var5.addProperty("key", var4.getKey());
         var5.addProperty("cmd", var4.getCommand());
         var2.add(var5);
      }

      var1.add(MACROS, var2);
      return var1;
   }

   @Override
   protected void resetDefaults() {
      this.data = new ArrayList<>();
   }

   public static class MacroTrigger {
      private final String name;
      private final String command;
      private final int key;

      public MacroTrigger(String var1, int var2, String var3) {
         this.name = var1;
         this.key = var2;
         this.command = var3;
      }

      public String getCommand() {
         return this.command;
      }

      public int getKey() {
         return this.key;
      }

      public String getName() {
         return this.name;
      }
   }
}
