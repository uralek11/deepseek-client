package sg.ec;

import com.google.gson.JsonObject;

final class CosmeticModelParser {
   private static final String ANIMATION = "animation";
   private static final String SCALE = "scale";
   private static final String MODEL = "model";
   private static final String ROLL = "roll";
   private static final String PITCH = "pitch";

   private static float getFloatOrDefault(JsonObject var0, String var1, float var2) {
      return var0.has(var1) ? var0.get(var1).getAsFloat() : var2;
   }

   private CosmeticModelParser() {
   }

   private static int getIntOrDefault(JsonObject var0, String var1, int var2) {
      return var0.has(var1) ? var0.get(var1).getAsInt() : var2;
   }

   static CosmeticModel getFloatOrDefault(CosmeticEntry var0) {
      try {
         JsonObject var1_2 = var0.getData();
         if (var1_2.has(MODEL) && var1_2.get(MODEL).isJsonObject()) {
            JsonObject var2 = var1_2.has(ANIMATION) && var1_2.get(ANIMATION).isJsonObject() ? var1_2.getAsJsonObject(ANIMATION) : null;
            float var3 = getFloatOrDefault(var1_2, SCALE, 1.0F);
            float var4 = getFloatOrDefault(var1_2, "x", 0.0F);
            float var5 = getFloatOrDefault(var1_2, "y", 0.0F);
            float var6 = getFloatOrDefault(var1_2, "z", 0.0F);
            switch (var0.getId()) {
               case 14:
                  var3 = 1.28F;
                  var5 = -1.606F;
                  var6 = -0.106F;
                  break;
               case 18:
                  var3 = 1.16F;
                  var5 = -1.39F;
                  var6 = -0.12F;
                  break;
               case 20:
                  var4 = -0.16F;
                  break;
               case 21:
                  var3 = 1.16F;
                  var5 = -1.389F;
                  var6 = -0.129F;
                  break;
               case 25:
                  var3 = 1.15F;
                  var5 = -0.009F;
                  var6 = -0.054F;
                  break;
               case 58:
               case 59:
               case 60:
               case 62:
                  var5 = 0.118F;
                  break;
               case 61:
                  var5 = 0.188F;
            }

            return new CosmeticModel(
               var0.getHash(),
               var0.getName(),
               var1_2.getAsJsonObject(MODEL),
               var0.getTexture(),
               CosmeticSlot.fromOrdinal(getIntOrDefault(var1_2, "pos", 1)),
               var3,
               var4,
               var5,
               var6,
               getFloatOrDefault(var1_2, "yaw", 0.0F),
               getFloatOrDefault(var1_2, PITCH, 0.0F),
               getFloatOrDefault(var1_2, ROLL, 0.0F),
               var2
            );
         } else {
            return null;
         }
      } catch (Exception var1) {
         return null;
      }
   }
}
