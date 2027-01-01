package sg.ec;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack.Pose;
import com.mojang.math.Axis;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class CosmeticModelRenderer {
   private static final CosmeticModelRenderer INSTANCE = new CosmeticModelRenderer();
   private final Map<Integer, Map<String, float[]>> modelTransforms;
   private static final String POSITION = "position";
   private static final String VECTOR = "vector";
   private static final String ANIMATIONS = "animations";
   private static final String BONES = "bones";
   private static final float[] FLOAT_TABLE = new float[]{0.0F, 0.0F, 0.0F};
   private final Map<Integer, CosmeticModelRenderer.ModelAnimation> modelAnimations;
   private final Map<Integer, ModelData> modelCache = new ConcurrentHashMap<>();
   private final Set<Integer> invalidCosmeticIds;
   private static final String SCALE = "scale";
   private static final String ROTATION = "rotation";
   private static final String IDLE = "idle";
   private final Map<Integer, Long> modelTimestamps;

   private static void renderCube(ModelData.ModelCube var0, PoseStack var1, VertexConsumer var2, int var3) {
      var1.pushPose();
      var1.translate(var0.pivotX / 16.0F, var0.pivotY / 16.0F, var0.pivotZ / 16.0F);
      renderCube(var1, var0.rotationX, var0.rotationY, var0.rotationZ);
      var1.translate(-var0.pivotX / 16.0F, -var0.pivotY / 16.0F, -var0.pivotZ / 16.0F);
      Pose var4 = var1.last();

      for (ModelData.ModelQuad var8 : var0.quads) {
         if (var8 != null) {
            Vector3f var9 = var4.normal().transform(var8.normalX(), var8.normalY(), var8.normalZ(), new Vector3f()).normalize();
            float var10 = fixNormalDirection(var9.x, var0.sizeY, var0.sizeZ);
            float var11 = fixNormalDirection(var9.y, var0.sizeX, var0.sizeZ);
            float var12 = fixNormalDirection(var9.z, var0.sizeX, var0.sizeY);

            for (ModelData.ModelVertex var16 : var8.vertices()) {
               var2.addVertex(var4.pose(), var16.x(), var16.y(), var16.z())
                  .setColor(-1)
                  .setUv(var16.u(), var16.v())
                  .setOverlay(OverlayTexture.NO_OVERLAY)
                  .setLight(var3)
                  .setNormal(var10, var11, var12);
            }
         }
      }

      var1.popPose();
   }

   private static float renderCube(CosmeticSlot var0, HumanoidModel<?> var1, PoseStack var2) {
      if (var1 == null) {
         return 0.0F;
      }

      return switch (var0) {
         case HEAD -> {
            renderCube(var1.head, var2);
            yield 0.0F;
         }
         case ABOVE_HEAD -> 0.75F;
         case BODY -> {
            renderCube(var1.body, var2);
            yield -0.3F;
         }
         case RIGHT_ARM -> {
            renderCube(var1.rightArm, var2);
            yield -0.25F;
         }
         case LEFT_ARM -> {
            renderCube(var1.leftArm, var2);
            yield -0.25F;
         }
         case RIGHT_LEG -> {
            renderCube(var1.rightLeg, var2);
            yield -0.35F;
         }
         case LEFT_LEG -> {
            renderCube(var1.leftLeg, var2);
            yield -0.35F;
         }
         case FREE -> 0.0F;
      };
   }

   private static Map<String, float[]> renderCube(ModelData var0) {
      Map<String, float[]> var1 = new HashMap<>();

      for (ModelData.ModelBone var3 : var0.bones) {
         renderCube(var3, var1);
      }

      return var1;
   }

   private static ModelData.ModelBone renderCube(ModelData var0, String var1) {
      for (ModelData.ModelBone var3 : var0.bones) {
         ModelData.ModelBone var4 = renderCube(var3, var1);
         if (var4 != null) {
            return var4;
         }
      }

      return null;
   }

   public static CosmeticModelRenderer renderCube() {
      return INSTANCE;
   }

   private static void renderCube(ModelData.ModelBone var0, PoseStack var1, VertexConsumer var2, int var3) {
      var1.pushPose();
      var1.translate(-var0.poseX / 16.0F, var0.poseY / 16.0F, var0.poseZ / 16.0F);
      var1.translate(var0.pivotX / 16.0F, var0.pivotY / 16.0F, var0.pivotZ / 16.0F);
      renderCube(var1, var0.rotationX, var0.rotationY, var0.rotationZ);
      var1.scale(var0.scaleX, var0.scaleY, var0.scaleZ);
      var1.translate(-var0.pivotX / 16.0F, -var0.pivotY / 16.0F, -var0.pivotZ / 16.0F);

      for (ModelData.ModelCube var5 : var0.cubes) {
         renderCube(var5, var1, var2, var3);
      }

      for (ModelData.ModelBone var5_2 : var0.children) {
         renderCube(var5_2, var1, var2, var3);
      }

      var1.popPose();
   }

   private static void applyBoneTransforms(ModelData.ModelBone var0, Map<String, float[]> var1) {
      float[] var2 = var1.get(var0.name);
      if (var2 != null) {
         var0.rotationX = var2[0];
         var0.rotationY = var2[1];
         var0.rotationZ = var2[2];
         var0.poseX = var2[3];
         var0.poseY = var2[4];
         var0.poseZ = var2[5];
         var0.scaleX = var2[6];
         var0.scaleY = var2[7];
         var0.scaleZ = var2[8];
      }

      for (ModelData.ModelBone var4 : var0.children) {
         applyBoneTransforms(var4, var1);
      }
   }

   private static void renderCube(ModelData.ModelBone var0, Map<String, float[]> var1) {
      var1.put(
         var0.name, new float[]{var0.rotationX, var0.rotationY, var0.rotationZ, var0.poseX, var0.poseY, var0.poseZ, var0.scaleX, var0.scaleY, var0.scaleZ}
      );

      for (ModelData.ModelBone var3 : var0.children) {
         renderCube(var3, var1);
      }
   }

   private CosmeticModelRenderer.ModelAnimation renderCube(CosmeticModel var1) {
      int var2 = var1.getId();
      return this.invalidCosmeticIds.contains(var2) ? null : this.modelAnimations.computeIfAbsent(var2, var3 -> {
         CosmeticModelRenderer.ModelAnimation var4 = renderCube(var1.getAnimationJson());
         if (var4 == null) {
            this.invalidCosmeticIds.add(var2);
         }

         return var4;
      });
   }

   private static Map<Float, float[]> applyBoneTransforms(JsonElement var0) {
      Map<Float, float[]> var1 = new LinkedHashMap<>();
      if (var0 != null && var0.isJsonObject()) {
         JsonObject var2 = var0.getAsJsonObject();

         for (Entry<String, JsonElement> var4 : var2.entrySet()) {
            try {
               JsonElement var5 = var4.getValue();
               if (var5.isJsonObject() && var5.getAsJsonObject().has(VECTOR)) {
                  var5 = var5.getAsJsonObject().get(VECTOR);
               }

               var1.put(Float.parseFloat(var4.getKey()), renderCube(var5));
            } catch (RuntimeException var6) {
            }
         }

         return var1;
      } else {
         return var1;
      }
   }

   private static void renderCube(PoseStack var0, float var1, float var2, float var3) {
      if (var3 != 0.0F) {
         var0.mulPose(new Quaternionf().rotationAxis(var3, 0.0F, 0.0F, 1.0F));
      }

      if (var2 != 0.0F) {
         var0.mulPose(new Quaternionf().rotationAxis(var2, 0.0F, 1.0F, 0.0F));
      }

      if (var1 != 0.0F) {
         var0.mulPose(new Quaternionf().rotationAxis(var1, 1.0F, 0.0F, 0.0F));
      }
   }

   private void renderCube(CosmeticModel var1, ModelData var2) {
      CosmeticModelRenderer.ModelAnimation var3 = this.renderCube(var1);
      if (var3 != null) {
         Map<String, float[]> var4 = this.modelTransforms.get(var1.getId());
         if (var4 != null) {
            for (ModelData.ModelBone var6 : var2.bones) {
               applyBoneTransforms(var6, var4);
            }

            long var5 = this.modelTimestamps.computeIfAbsent(var1.getId(), var0 -> System.currentTimeMillis());
            float var7 = (float)(System.currentTimeMillis() - var5) / 1000.0F;
            float var8 = var3.isLooping && var3.animationLength > 0.0F ? var7 % var3.animationLength : Math.min(var7, var3.animationLength);

            for (Entry<String, CosmeticModelRenderer.BoneAnimation> var10 : var3.boneAnimations.entrySet()) {
               ModelData.ModelBone var11 = renderCube(var2, var10.getKey());
               float[] var12 = var4.get(var10.getKey());
               if (var11 != null && var12 != null) {
                  CosmeticModelRenderer.BoneAnimation var13 = var10.getValue();
                  if (!var13.rotationKeyframes.isEmpty()) {
                     float[] var14 = renderCube(var13.rotationKeyframes, var8);
                     var11.rotationX = var12[0] + toRadians(-var14[0]);
                     var11.rotationY = var12[1] + toRadians(-var14[1]);
                     var11.rotationZ = var12[2] + toRadians(var14[2]);
                  }

                  if (!var13.positionKeyframes.isEmpty()) {
                     float[] var14 = renderCube(var13.positionKeyframes, var8);
                     var11.poseX = var12[3] + var14[0];
                     var11.poseY = var12[4] + var14[1];
                     var11.poseZ = var12[5] + var14[2];
                  }

                  if (!var13.scaleKeyframes.isEmpty()) {
                     float[] var14 = renderCube(var13.scaleKeyframes, var8);
                     var11.scaleX = var12[6] * var14[0];
                     var11.scaleY = var12[7] * var14[1];
                     var11.scaleZ = var12[8] * var14[2];
                  }
               }
            }
         }
      }
   }

   private static float fixNormalDirection(float var0, float var1, float var2) {
      return (var1 == 0.0F || var2 == 0.0F) && var0 < 0.0F ? -var0 : var0;
   }

   private static void renderCube(ModelPart var0, PoseStack var1) {
      var1.translate(var0.x * 0.0625F, var0.y * 0.0625F, var0.z * 0.0625F);
      var1.mulPose(Axis.ZP.rotation(var0.zRot));
      var1.mulPose(Axis.YP.rotation(var0.yRot));
      var1.mulPose(Axis.XP.rotation(var0.xRot));
   }

   private static JsonObject applyBoneTransforms(JsonObject var0) {
      JsonObject var1 = null;

      for (Entry<String, JsonElement> var3 : var0.entrySet()) {
         if (var3.getValue().isJsonObject()) {
            JsonObject var4 = var3.getValue().getAsJsonObject();
            if (var1 == null) {
               var1 = var4;
            }

            if (var3.getKey().toLowerCase().contains(IDLE)) {
               return var4;
            }
         }
      }

      return var1;
   }

   private static CosmeticModelRenderer.ModelAnimation renderCube(JsonObject var0) {
      if (var0 != null && var0.has(ANIMATIONS) && var0.get(ANIMATIONS).isJsonObject()) {
         JsonObject var1 = var0.getAsJsonObject(ANIMATIONS);
         if (var1.isEmpty()) {
            return null;
         }

         JsonObject var2 = applyBoneTransforms(var1);
         if (var2 == null) {
            return null;
         }

         CosmeticModelRenderer.ModelAnimation var3 = new CosmeticModelRenderer.ModelAnimation(var2);
         if (var2.has(BONES) && var2.get(BONES).isJsonObject()) {
            for (Entry<String, JsonElement> var5 : var2.getAsJsonObject(BONES).entrySet()) {
               if (var5.getValue().isJsonObject()) {
                  JsonObject var6 = var5.getValue().getAsJsonObject();
                  CosmeticModelRenderer.BoneAnimation var7 = new CosmeticModelRenderer.BoneAnimation();
                  if (var6.has(ROTATION)) {
                     var7.rotationKeyframes.putAll(applyBoneTransforms(var6.get(ROTATION)));
                  }

                  if (var6.has(POSITION)) {
                     var7.positionKeyframes.putAll(applyBoneTransforms(var6.get(POSITION)));
                  }

                  if (var6.has(SCALE)) {
                     var7.scaleKeyframes.putAll(applyBoneTransforms(var6.get(SCALE)));
                  }

                  var3.boneAnimations.put(var5.getKey(), var7);
               }
            }

            return var3;
         } else {
            return var3;
         }
      } else {
         return null;
      }
   }

   public void renderCube(CosmeticModel var1, PoseStack var2, SubmitNodeCollector var3, int var4, HumanoidModel<?> var5) {
      if (var1 != null && var1.getTexture() != null && var1.getModelJson() != null) {
         ModelData var6 = this.modelCache.computeIfAbsent(var1.getId(), var2x -> {
            ModelData var3x = BedrockGeometryParser.readFloatArray(var1.getModelJson());
            if (var3x != null) {
               this.modelTransforms.put(var1.getId(), renderCube(var3x));
            }

            return var3x;
         });
         if (var6 != null) {
            this.renderCube(var1, var6);
            var2.pushPose();
            float var7 = renderCube(var1.getSlot(), var5, var2);
            var2.mulPose(Axis.ZP.rotationDegrees(180.0F));
            var2.translate(var1.getX(), var1.getY() + var7, var1.getZ());
            var2.mulPose(Axis.YP.rotationDegrees(var1.getYaw()));
            var2.mulPose(Axis.XP.rotationDegrees(var1.getPitch()));
            var2.mulPose(Axis.ZP.rotationDegrees(var1.getRoll()));
            var2.scale(var1.getScale(), var1.getScale(), var1.getScale());
            var3.submitCustomGeometry(var2, RenderTypes.entityCutout(var1.getTexture()), (var2x, var3x) -> {
               PoseStack var4x = new PoseStack();
               var4x.last().pose().set(var2x.pose());
               var4x.last().normal().set(var2x.normal());

               for (ModelData.ModelBone var6x : var6.bones) {
                  renderCube(var6x, var4x, var3x, var4);
               }
            });
            var2.popPose();
         }
      }
   }

   private static float[] renderCube(Map<Float, float[]> var0, float var1) {
      if (var0.isEmpty()) {
         return FLOAT_TABLE;
      }

      Float var2 = null;
      Float var3 = null;

      for (Float var5_2 : var0.keySet()) {
         if (var5_2 <= var1 && (var2 == null || var5_2 > var2)) {
            var2 = var5_2;
         }

         if (var5_2 >= var1 && (var3 == null || var5_2 < var3)) {
            var3 = var5_2;
         }
      }

      if (var2 == null) {
         return var0.get(var3);
      } else if (var3 != null && !var2.equals(var3)) {
         float[] var4 = var0.get(var2);
         float[] var5 = var0.get(var3);
         float var6 = (var1 - var2) / (var3 - var2);
         return new float[]{var4[0] + (var5[0] - var4[0]) * var6, var4[1] + (var5[1] - var4[1]) * var6, var4[2] + (var5[2] - var4[2]) * var6};
      } else {
         return var0.get(var2);
      }
   }

   private static float[] renderCube(JsonElement var0) {
      if (var0 != null && var0.isJsonArray()) {
         JsonArray var1 = var0.getAsJsonArray();
         return new float[]{
            var1.size() > 0 && var1.get(0).isJsonPrimitive() ? var1.get(0).getAsFloat() : 0.0F,
            var1.size() > 1 && var1.get(1).isJsonPrimitive() ? var1.get(1).getAsFloat() : 0.0F,
            var1.size() > 2 && var1.get(2).isJsonPrimitive() ? var1.get(2).getAsFloat() : 0.0F
         };
      } else {
         return FLOAT_TABLE;
      }
   }

   private static ModelData.ModelBone renderCube(ModelData.ModelBone var0, String var1) {
      if (var0.name.equals(var1)) {
         return var0;
      }

      for (ModelData.ModelBone var3 : var0.children) {
         ModelData.ModelBone var4 = renderCube(var3, var1);
         if (var4 != null) {
            return var4;
         }
      }

      return null;
   }

   private CosmeticModelRenderer() {
      this.modelAnimations = new ConcurrentHashMap<>();
      this.modelTransforms = new ConcurrentHashMap<>();
      this.modelTimestamps = new ConcurrentHashMap<>();
      this.invalidCosmeticIds = ConcurrentHashMap.newKeySet();
   }

   private static float toRadians(float var0) {
      return (float)Math.toRadians(var0);
   }

   private static final class BoneAnimation {
      private final Map<Float, float[]> scaleKeyframes;
      private final Map<Float, float[]> rotationKeyframes = new LinkedHashMap<>();
      private final Map<Float, float[]> positionKeyframes = new LinkedHashMap<>();

      public Map<Float, float[]> getScaleKeyframes() {
         return this.scaleKeyframes;
      }

      public Map<Float, float[]> getRotationKeyframes() {
         return this.rotationKeyframes;
      }

      public Map<Float, float[]> getPositionKeyframes() {
         return this.positionKeyframes;
      }

      private BoneAnimation() {
         this.scaleKeyframes = new LinkedHashMap<>();
      }
   }

   private static final class ModelAnimation {
      private final float animationLength;
      private final boolean isLooping;
      private final Map<String, CosmeticModelRenderer.BoneAnimation> boneAnimations = new HashMap<>();

      public boolean isLooping() {
         return this.isLooping;
      }

      public float getAnimationLength() {
         return this.animationLength;
      }

      ModelAnimation(JsonObject var1) {
         this.isLooping = !var1.has("loop") || var1.get("loop").getAsBoolean();
         this.animationLength = var1.has("animation_length") ? var1.get("animation_length").getAsFloat() : 1.0F;
      }

      public Map<String, CosmeticModelRenderer.BoneAnimation> getBoneAnimations() {
         return this.boneAnimations;
      }
   }
}
