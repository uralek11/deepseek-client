package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;

public class BlockESPManager extends JsonConfigStore<List<BlockESPManager.EspBlockEntry>> {
   private static final String COLOR = "color";
   private static final String BLOCK = "block";
   private static final String BLOCKESP = "blockesp";
   private static final String TEMP_BLOCKESP_FILE = "temp\\blockesp.file";

   public BlockESPManager() {
      super(TEMP_BLOCKESP_FILE);
   }

   @Override
   protected void serializeConfig(JsonObject var1) {
      this.data.clear();
      JsonArray var2 = var1.getAsJsonArray(BLOCKESP);
      if (var2 != null) {
         for (JsonElement var4 : var2) {
            if (var4.isJsonObject()) {
               JsonObject var5 = var4.getAsJsonObject();
               getData(var5, BLOCK, var2x -> getData(var5, COLOR, var2xx -> {
                  try {
                     this.data.add(new BlockESPManager.EspBlockEntry(var2x.getAsString(), var2xx.getAsInt()));
                  } catch (Exception var4x) {
                  }
               }));
            }
         }
      }
   }

   public void addBlock(String var1, int var2) {
      if (var1 != null) {
         String var3 = var1.trim().toLowerCase();
         this.data.removeIf(var1x -> var1x.getBlock().equalsIgnoreCase(var3));
         this.data.add(new BlockESPManager.EspBlockEntry(var3, var2));
         this.save();
      }
   }

   public List<BlockESPManager.EspBlockEntry> getBlocks() {
      return new ArrayList<>(this.data);
   }

   public void clearBlocks() {
      if (!this.data.isEmpty()) {
         this.data.clear();
         this.save();
      }
   }

   public boolean removeBlock(String var1) {
      if (var1 == null) {
         return false;
      }

      boolean var2 = this.data.removeIf(var1x -> var1x.getBlock().equalsIgnoreCase(var1.trim()));
      if (var2) {
         this.save();
      }

      return var2;
   }

   @Override
   protected void resetDefaults() {
      this.data = new ArrayList<>();
   }

   @Override
   protected JsonObject serializeConfig() {
      JsonObject var1 = new JsonObject();
      JsonArray var2 = new JsonArray();

      for (BlockESPManager.EspBlockEntry var4 : this.data) {
         JsonObject var5 = new JsonObject();
         var5.addProperty(BLOCK, var4.getBlock());
         var5.addProperty(COLOR, var4.getColor());
         var2.add(var5);
      }

      var1.add(BLOCKESP, var2);
      return var1;
   }

   public static class EspBlockEntry {
      private final String block;
      private final int color;

      public int getColor() {
         return this.color;
      }

      public EspBlockEntry(String var1, int var2) {
         this.block = var1;
         this.color = var2;
      }

      public String getBlock() {
         return this.block;
      }
   }
}
