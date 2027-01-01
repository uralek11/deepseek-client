package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class DraggingManager extends JsonConfigStore<DraggingManager.HudPanelRegistry> {
   private static final String TEMP_DRAGS_FILE = "temp\\drags.file";
   private static final String DRAGS = "drags";
   private JsonArray panels;
   private static final String NAME = "name";

   @Override
   protected void resetDefaults() {
      this.data = new DraggingManager.HudPanelRegistry();
   }

   private void applyStoredPositions() {
      if (this.panels != null) {
         for (JsonElement var2 : this.panels) {
            if (var2.isJsonObject()) {
               JsonObject var3 = var2.getAsJsonObject();
               String var4 = var3.has(NAME) ? var3.get(NAME).getAsString() : null;
               if (var4 != null) {
                  HudPanel var5 = this.data.panelById.get(var4);
                  if (var5 != null) {
                     if (var3.has("x")) {
                        var5.setX(var3.get("x").getAsFloat());
                     }

                     if (var3.has("y")) {
                        var5.setY(var3.get("y").getAsFloat());
                     }

                     if (var3.has("w")) {
                        var5.setWidth(var3.get("w").getAsFloat());
                     }

                     if (var3.has("h")) {
                        var5.setHeight(var3.get("h").getAsFloat());
                     }
                  }
               }
            }
         }
      }
   }

   public void saveLayout() {
      for (HudPanel var2 : this.data.orderedPanels) {
         if (var2 != null && var2.isDraggable()) {
            var2.resetToDefault();
         }
      }

      this.save();
   }

   @Override
   protected void serializeConfig(JsonObject var1) {
      JsonArray var2 = var1.getAsJsonArray(DRAGS);
      if (var2 != null) {
         this.panels = var2;
         this.applyStoredPositions();
      }
   }

   public void bringToFront(HudPanel var1) {
      if (var1 != null) {
         this.data.orderedPanels.remove(var1);
         this.data.orderedPanels.add(var1);
      }
   }

   public LinkedHashMap<String, HudPanel> bringToFront() {
      return this.data.panelById;
   }

   public List<HudPanel> getPanels() {
      return this.data.orderedPanels;
   }

   public void registerPanel(HudPanel var1) {
      if (var1 != null) {
         this.data.panelById.put(var1.getName(), var1);
         if (!this.data.orderedPanels.contains(var1)) {
            this.data.orderedPanels.add(var1);
         }

         this.applyStoredPositions();
      }
   }

   public DraggingManager() {
      super(TEMP_DRAGS_FILE);
   }

   @Override
   protected JsonObject serializeConfig() {
      JsonObject var1 = new JsonObject();
      JsonArray var2 = new JsonArray();

      for (HudPanel var4 : this.data.orderedPanels) {
         JsonObject var5 = new JsonObject();
         var5.addProperty(NAME, var4.getName());
         var5.addProperty("x", var4.getTargetX());
         var5.addProperty("y", var4.getTargetY());
         var5.addProperty("w", var4.getWidth());
         var5.addProperty("h", var4.getHeight());
         var2.add(var5);
      }

      var1.add(DRAGS, var2);
      return var1;
   }

   public static class HudPanelRegistry {
      private final LinkedHashMap<String, HudPanel> panelById = new LinkedHashMap<>();
      private final List<HudPanel> orderedPanels = new ArrayList<>();

      public List<HudPanel> getOrderedPanels() {
         return this.orderedPanels;
      }

      public LinkedHashMap<String, HudPanel> getPanelById() {
         return this.panelById;
      }
   }
}
