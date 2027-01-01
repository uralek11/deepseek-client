package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.HashMap;
import java.util.Map;

public final class BedrockGeometryParser {
   private static final String VERTEX_ORDER_UP = "up";
   private static final String NAME = "name";
   private static final String UV_OFFSET_UP = "up";
   private static final String FACE_WEST = "west";
   private static final String ARRAY_UV_EAST = "east";
   private static final String ROTATION = "rotation";
   private static final String MINECRAFT_GEOMETRY = "minecraft:geometry";
   private static final String TEXTURE_WIDTH = "texture_width";
   private static final String VERTEX_ORDER_EAST = "east";
   private static final float MODEL_UNIT_MIN_Y = 16.0F;
   private static final String VERTEX_ORDER_NORTH = "north";
   private static final String INFLATE = "inflate";
   private static final String UV_OFFSET_WEST = "west";
   private static final String TEXTURE_HEIGHT = "texture_height";
   private static final String ARRAY_UV_NORTH = "north";
   private static final float MODEL_UNIT_MAX_X = 16.0F;
   private static final String PARENT = "parent";
   private static final String INFLATE_KEY = "inflate";
   private static final float MODEL_UNIT_MAX_Z = 16.0F;
   private static final String CUBES = "cubes";
   private static final String BONES = "bones";
   private static final String ARRAY_UV_SOUTH = "south";
   private static final String FACE_SOUTH = "south";
   private static final String DESCRIPTION = "description";
   private static final String VERTEX_ORDER_SOUTH = "south";
   private static final String FACE_DOWN = "down";
   private static final float MODEL_UNIT_MIN_X = 16.0F;
   private static final String FACE_UV_KEY = "uv";
   private static final String ORIGIN = "origin";
   private static final String VERTEX_ORDER_WEST = "west";
   private static final String CUBE_ROTATION = "rotation";
   private static final float NEGATIVE_NORMAL_Z = -1.0F;
   private static final String CUBE_PIVOT = "pivot";
   private static final float NEGATIVE_NORMAL_X = -1.0F;
   private static final String FACE_UP = "up";
   private static final String PIVOT = "pivot";
   private static final String ARRAY_UV_WEST = "west";
   private static final float MODEL_UNIT_MIN_Z = 16.0F;
   private static final float MODEL_UNIT_MAX_Y = 16.0F;
   private static final String FACE_EAST = "east";
   private static final String SIZE_KEY = "size";
   private static final float NEGATIVE_NORMAL_Y = -1.0F;
   private static final String FACE_NORTH = "north";
   private static final float NEGATIVE_NORMAL_Z_ARRAY_UV = -1.0F;
   private static final String UV_OFFSET_NORTH = "north";
   private static final String UV_KEY = "uv";
   private static final String ARRAY_UV_DOWN = "down";
   private static final float NEGATIVE_NORMAL_X_ARRAY_UV = -1.0F;
   private static final float NEGATIVE_NORMAL_Y_ARRAY_UV = -1.0F;
   private static final String UV_OFFSET_EAST = "east";
   private static final String UV_SIZE_KEY = "uv_size";
   private static final String UV_OFFSET_SOUTH = "south";
   private static final String ARRAY_UV_UP = "up";

   private static ModelData.ModelBone parseBone(JsonObject var0, int var1, int var2) {
      ModelData.ModelBone var3 = new ModelData.ModelBone(var0.get(NAME).getAsString());
      float[] var4 = readFloatArray(var0, PIVOT, new float[]{0.0F, 0.0F, 0.0F});
      var3.pivotX = -var4[0];
      var3.pivotY = var4[1];
      var3.pivotZ = var4[2];
      float[] var5 = readFloatArray(var0, ROTATION, new float[]{0.0F, 0.0F, 0.0F});
      var3.rotationX = toRadians(-var5[0]);
      var3.rotationY = toRadians(-var5[1]);
      var3.rotationZ = toRadians(var5[2]);
      if (var0.has(CUBES)) {
         for (JsonElement var7 : var0.getAsJsonArray(CUBES)) {
            var3.cubes.add(parseCube(var7.getAsJsonObject(), var1, var2));
         }
      }

      return var3;
   }

   private static float[] readFloatArray(JsonObject var0, String var1, float[] var2) {
      if (var0.has(var1) && var0.get(var1).isJsonArray()) {
         JsonArray var3 = var0.getAsJsonArray(var1);
         float[] var4 = new float[var3.size()];

         for (int var5 = 0; var5 < var3.size(); var5++) {
            var4[var5] = var3.get(var5).getAsFloat();
         }

         return var4;
      } else {
         return var2;
      }
   }

   private static ModelData.ModelCube parseCube(JsonObject var0, int var1, int var2) {
      float[] var3 = readFloatArray(var0, ORIGIN, new float[]{0.0F, 0.0F, 0.0F});
      float[] var4 = readFloatArray(var0, SIZE_KEY, new float[]{1.0F, 1.0F, 1.0F});
      float[] var5 = readFloatArray(var0, CUBE_PIVOT, (float[])var3.clone());
      float[] var6 = readFloatArray(var0, CUBE_ROTATION, new float[]{0.0F, 0.0F, 0.0F});
      float var7 = var0.has(INFLATE) ? var0.get(INFLATE_KEY).getAsFloat() : 0.0F;
      ModelData.ModelCube var8 = new ModelData.ModelCube();
      var8.sizeX = var4[0];
      var8.sizeY = var4[1];
      var8.sizeZ = var4[2];
      var8.pivotX = -var5[0];
      var8.pivotY = var5[1];
      var8.pivotZ = var5[2];
      var8.rotationX = toRadians(-var6[0]);
      var8.rotationY = toRadians(-var6[1]);
      var8.rotationZ = toRadians(var6[2]);
      readFloatArray(var8, var3, var4, var7, var0, var1, var2);
      return var8;
   }

   public static ModelData readFloatArray(JsonObject var0) {
      JsonArray var1 = var0.getAsJsonArray(MINECRAFT_GEOMETRY);
      if (var1 != null && !var1.isEmpty()) {
         JsonObject var2 = var1.get(0).getAsJsonObject();
         JsonObject var3 = var2.getAsJsonObject(DESCRIPTION);
         int var4 = var3 != null && var3.has(TEXTURE_WIDTH) ? var3.get(TEXTURE_WIDTH).getAsInt() : 64;
         int var5 = var3 != null && var3.has(TEXTURE_HEIGHT) ? var3.get(TEXTURE_HEIGHT).getAsInt() : 64;
         JsonArray var6 = var2.getAsJsonArray(BONES);
         if (var6 == null) {
            return null;
         }

         ModelData var7 = new ModelData();
         Map<String, ModelData.ModelBone> var8 = new HashMap<>();

         for (JsonElement var10 : var6) {
            ModelData.ModelBone var11_2 = parseBone(var10.getAsJsonObject(), var4, var5);
            var8.put(var11_2.name, var11_2);
         }

         for (JsonElement var10 : var6) {
            JsonObject var11 = var10.getAsJsonObject();
            ModelData.ModelBone var12 = var8.get(var11.get(NAME).getAsString());
            if (var11.has(PARENT) && var8.containsKey(var11.get(PARENT).getAsString())) {
               var8.get(var11.get(PARENT).getAsString()).children.add(var12);
            } else {
               var7.bones.add(var12);
            }
         }

         return var7;
      } else {
         return null;
      }
   }

   private static float toRadians(float var0) {
      return (float)Math.toRadians(var0);
   }

   private static ModelData.ModelQuad readFloatArray(
      JsonObject var0,
      String var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      int var11,
      int var12
   ) {
      if (!var0.has(var1)) {
         return null;
      }

      JsonObject var13 = var0.getAsJsonObject(var1);
      JsonArray var14 = var13.getAsJsonArray(FACE_UV_KEY);
      JsonArray var15 = var13.getAsJsonArray(UV_SIZE_KEY);
      float var16 = var14.get(0).getAsFloat() / var11;
      float var17 = var14.get(1).getAsFloat() / var12;
      float var18 = var15.get(0).getAsFloat() / var11;
      float var19 = var15.get(1).getAsFloat() / var12;
      return new ModelData.ModelQuad(readFloatArray(var1, var2, var3, var4, var5, var6, var7, var16, var17, var18, var19), var8, var9, var10);
   }

   private BedrockGeometryParser() {
   }

   private static void readFloatArray(ModelData.ModelCube var0, float[] var1, float[] var2, float var3, JsonObject var4, int var5, int var6) {
      float var7 = var1[0] - var3;
      float var8 = var1[1] - var3;
      float var9 = var1[2] - var3;
      float var10 = var2[0] + var3 * 2.0F;
      float var11 = var2[1] + var3 * 2.0F;
      float var12 = var2[2] + var3 * 2.0F;
      float var13 = -(var7 + var10) / MODEL_UNIT_MIN_X;
      float var14 = var8 / MODEL_UNIT_MIN_Y;
      float var15 = var9 / MODEL_UNIT_MIN_Z;
      float var16 = -var7 / MODEL_UNIT_MAX_X;
      float var17 = (var8 + var11) / MODEL_UNIT_MAX_Y;
      float var18 = (var9 + var12) / MODEL_UNIT_MAX_Z;
      JsonElement var19 = var4.get(UV_KEY);
      if (var19 != null && var19.isJsonObject()) {
         JsonObject var20_2 = var19.getAsJsonObject();
         var0.quads[0] = readFloatArray(var20_2, FACE_WEST, var13, var14, var15, var13, var17, var18, NEGATIVE_NORMAL_X, 0.0F, 0.0F, var5, var6);
         var0.quads[1] = readFloatArray(var20_2, FACE_EAST, var16, var14, var15, var16, var17, var18, 1.0F, 0.0F, 0.0F, var5, var6);
         var0.quads[2] = readFloatArray(var20_2, FACE_DOWN, var13, var14, var15, var16, var14, var18, 0.0F, NEGATIVE_NORMAL_Y, 0.0F, var5, var6);
         var0.quads[3] = readFloatArray(var20_2, FACE_UP, var13, var17, var15, var16, var17, var18, 0.0F, 1.0F, 0.0F, var5, var6);
         var0.quads[4] = readFloatArray(var20_2, FACE_NORTH, var13, var14, var15, var16, var17, var15, 0.0F, 0.0F, NEGATIVE_NORMAL_Z, var5, var6);
         var0.quads[5] = readFloatArray(var20_2, FACE_SOUTH, var13, var14, var18, var16, var17, var18, 0.0F, 0.0F, 1.0F, var5, var6);
      } else {
         float var20 = 0.0F;
         float var21 = 0.0F;
         if (var19 != null && var19.isJsonArray()) {
            var20 = var19.getAsJsonArray().get(0).getAsFloat();
            var21 = var19.getAsJsonArray().get(1).getAsFloat();
         }

         var0.quads[0] = readFloatArray(
            ARRAY_UV_WEST, var13, var14, var15, var13, var17, var18, NEGATIVE_NORMAL_X_ARRAY_UV, 0.0F, 0.0F, var20, var21, var10, var11, var12, var5, var6
         );
         var0.quads[1] = readFloatArray(
            ARRAY_UV_EAST, var16, var14, var15, var16, var17, var18, 1.0F, 0.0F, 0.0F, var20, var21, var10, var11, var12, var5, var6
         );
         var0.quads[2] = readFloatArray(
            ARRAY_UV_DOWN, var13, var14, var15, var16, var14, var18, 0.0F, NEGATIVE_NORMAL_Y_ARRAY_UV, 0.0F, var20, var21, var10, var11, var12, var5, var6
         );
         var0.quads[3] = readFloatArray(ARRAY_UV_UP, var13, var17, var15, var16, var17, var18, 0.0F, 1.0F, 0.0F, var20, var21, var10, var11, var12, var5, var6);
         var0.quads[4] = readFloatArray(
            ARRAY_UV_NORTH, var13, var14, var15, var16, var17, var15, 0.0F, 0.0F, NEGATIVE_NORMAL_Z_ARRAY_UV, var20, var21, var10, var11, var12, var5, var6
         );
         var0.quads[5] = readFloatArray(
            ARRAY_UV_SOUTH, var13, var14, var18, var16, var17, var18, 0.0F, 0.0F, 1.0F, var20, var21, var10, var11, var12, var5, var6
         );
      }
   }

   private static ModelData.ModelVertex readFloatArray(float var0, float var1, float var2, float var3, float var4) {
      return new ModelData.ModelVertex(var0, var1, var2, var3, var4);
   }

   private static ModelData.ModelVertex[] readFloatArray(
      String var0, float var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8, float var9, float var10
   ) {
      float var11 = var7 + var9;
      float var12 = var8 + var10;

      return switch (var0) {
         case VERTEX_ORDER_NORTH -> new ModelData.ModelVertex[]{
            readFloatArray(var4, var5, var3, var7, var8),
            readFloatArray(var1, var5, var3, var11, var8),
            readFloatArray(var1, var2, var3, var11, var12),
            readFloatArray(var4, var2, var3, var7, var12)
         };
         case VERTEX_ORDER_SOUTH -> new ModelData.ModelVertex[]{
            readFloatArray(var1, var5, var6, var7, var8),
            readFloatArray(var4, var5, var6, var11, var8),
            readFloatArray(var4, var2, var6, var11, var12),
            readFloatArray(var1, var2, var6, var7, var12)
         };
         case VERTEX_ORDER_EAST -> new ModelData.ModelVertex[]{
            readFloatArray(var4, var5, var6, var7, var8),
            readFloatArray(var4, var5, var3, var11, var8),
            readFloatArray(var4, var2, var3, var11, var12),
            readFloatArray(var4, var2, var6, var7, var12)
         };
         case VERTEX_ORDER_WEST -> new ModelData.ModelVertex[]{
            readFloatArray(var1, var5, var3, var7, var8),
            readFloatArray(var1, var5, var6, var11, var8),
            readFloatArray(var1, var2, var6, var11, var12),
            readFloatArray(var1, var2, var3, var7, var12)
         };
         case VERTEX_ORDER_UP -> new ModelData.ModelVertex[]{
            readFloatArray(var1, var5, var3, var7, var8),
            readFloatArray(var1, var5, var6, var7, var12),
            readFloatArray(var4, var5, var6, var11, var12),
            readFloatArray(var4, var5, var3, var11, var8)
         };
         default -> new ModelData.ModelVertex[]{
            readFloatArray(var4, var2, var3, var7, var8),
            readFloatArray(var4, var2, var6, var7, var12),
            readFloatArray(var1, var2, var6, var11, var12),
            readFloatArray(var1, var2, var3, var11, var8)
         };
      };
   }

   private static ModelData.ModelQuad readFloatArray(
      String var0,
      float var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      float var7,
      float var8,
      float var9,
      float var10,
      float var11,
      float var12,
      float var13,
      float var14,
      int var15,
      int var16
   ) {
      float var17;
      float var18;
      float var19;
      float var20;
      switch (var0) {
         case UV_OFFSET_NORTH:
            var17 = (var10 + var14 + var12) / var15;
            var18 = (var11 + var14) / var16;
            var19 = var12 / var15;
            var20 = var13 / var16;
            break;
         case UV_OFFSET_SOUTH:
            var17 = (var10 + var14 + var12 + var14) / var15;
            var18 = (var11 + var14) / var16;
            var19 = var12 / var15;
            var20 = var13 / var16;
            break;
         case UV_OFFSET_EAST:
            var17 = var10 / var15;
            var18 = (var11 + var14) / var16;
            var19 = var14 / var15;
            var20 = var13 / var16;
            break;
         case UV_OFFSET_WEST:
            var17 = (var10 + var14 + var12) / var15;
            var18 = (var11 + var14) / var16;
            var19 = var14 / var15;
            var20 = var13 / var16;
            break;
         case UV_OFFSET_UP:
            var17 = (var10 + var14) / var15;
            var18 = var11 / var16;
            var19 = var12 / var15;
            var20 = var14 / var16;
            break;
         default:
            var17 = (var10 + var14 + var12) / var15;
            var18 = var11 / var16;
            var19 = var12 / var15;
            var20 = var14 / var16;
      }

      return new ModelData.ModelQuad(readFloatArray(var0, var1, var2, var3, var4, var5, var6, var17, var18, var19, var20), var7, var8, var9);
   }
}
