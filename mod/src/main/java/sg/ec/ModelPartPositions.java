package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector4f;

public final class ModelPartPositions {
   private ModelPartPositions() {
   }

   private static Vec3 getPartOrigin(PoseStack var0, ModelPart... var1) {
      var0.pushPose();

      for (ModelPart var5 : var1) {
         var5.translateAndRotate(var0);
      }

      Matrix4f var2 = new Matrix4f(var0.last().pose());
      Vector4f var3 = var2.transform(new Vector4f(0.0F, 0.0F, 0.0F, 1.0F));
      var0.popPose();
      return new Vec3(var3.x, var3.y, var3.z);
   }

   public static ModelPartPositions.ModelPartSnapshot getPartOrigin(PoseStack var0, HumanoidModel var1, int var2) {
      ModelPart var3 = var1.root();
      ModelPart var4 = var1.head;
      ModelPart var5 = var1.body;
      ModelPart var6 = var1.leftArm;
      ModelPart var7 = var1.rightArm;
      ModelPart var8 = var1.leftLeg;
      ModelPart var9 = var1.rightLeg;
      Vec3 var10 = getPartOriginWithOffset(var0, 0.0F, -0.25F, 0.0F, var3, var4);
      Vec3 var11 = getPartOrigin(var0, var3, var5);
      Vec3 var12 = getPartOrigin(var0, var3, var6);
      Vec3 var13 = getPartOrigin(var0, var3, var7);
      Vec3 var14 = getPartOrigin(var0, var3, var8);
      Vec3 var15 = getPartOrigin(var0, var3, var9);
      float var16 = 0.625F;
      float var17 = 0.75F;
      Vec3 var18 = getPartOriginWithOffset(var0, 0.0F, var16, 0.0F, var3, var6);
      Vec3 var19 = getPartOriginWithOffset(var0, 0.0F, var16, 0.0F, var3, var7);
      Vec3 var20 = getPartOriginWithOffset(var0, 0.0F, var17, 0.0F, var3, var8);
      Vec3 var21 = getPartOriginWithOffset(var0, 0.0F, var17, 0.0F, var3, var9);
      return new ModelPartPositions.ModelPartSnapshot(var2, var10, var11, var12, var13, var14, var15, var18, var19, var20, var21);
   }

   private static Vec3 getPartOriginWithOffset(PoseStack var0, float var1, float var2, float var3, ModelPart... var4) {
      var0.pushPose();

      for (ModelPart var8 : var4) {
         var8.translateAndRotate(var0);
      }

      Matrix4f var5 = new Matrix4f(var0.last().pose());
      Vector4f var6 = var5.transform(new Vector4f(var1, var2, var3, 1.0F));
      var0.popPose();
      return new Vec3(var6.x, var6.y, var6.z);
   }

   public record ModelPartSnapshot(
      int entityId, Vec3 head, Vec3 body, Vec3 lArm, Vec3 rArm, Vec3 lLeg, Vec3 rLeg, Vec3 lHand, Vec3 rHand, Vec3 lFoot, Vec3 rFoot
   ) {
   }
}
