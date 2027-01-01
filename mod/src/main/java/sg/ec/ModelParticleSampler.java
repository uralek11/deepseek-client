package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart.Polygon;
import net.minecraft.client.model.geom.ModelPart.Vertex;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class ModelParticleSampler {
   public static final int MAX_SAMPLE_COUNT = 720;
   public static final int MIN_SAMPLE_COUNT = 220;

   public static List<Vec3> sampleSurface(PoseStack var0, EntityModel<?> var1) {
      List<Vector3f[]> var2 = collectQuads(var0, var1);
      if (var2.isEmpty()) {
         return List.of();
      }

      float var3 = 0.0F;
      float[] var4 = new float[var2.size()];

      for (int var5 = 0; var5 < var2.size(); var5++) {
         var4[var5] = Math.max(1.0E-6F, sampleSurface(var2.get(var5)));
         var3 += var4[var5];
      }

      int var5 = Math.round(var3 / 0.01F);
      var5 = Math.max(220, Math.min(720, var5));
      return sampleSurface(var2, var4, var3, var5);
   }

   private static List<Vec3> sampleSurface(List<Vector3f[]> var0, float[] var1, float var2, int var3) {
      List<Vec3> var4 = new ArrayList<>(var3);
      if (!var0.isEmpty() && !(var2 <= 1.0E-4F) && var3 > 0) {
         ThreadLocalRandom var5 = ThreadLocalRandom.current();

         for (int var6_2 = 0; var6_2 < var0.size(); var6_2++) {
            Vector3f[] var7_2 = var0.get(var6_2);
            float var8 = var1[var6_2] / var2 * var3;
            int var9 = (int)var8 + (var5.nextFloat() < var8 - (int)var8 ? 1 : 0);
            if (var9 == 0 && var1[var6_2] / var2 > 8.0E-4F) {
               var9 = 1;
            }

            for (int var10 = 0; var10 < var9; var10++) {
               Vector3f var11 = sampleSurface(var7_2, var5.nextFloat(), var5.nextFloat());
               var4.add(new Vec3(var11.x, var11.y, var11.z));
            }
         }

         if (var4.isEmpty()) {
            Vector3f[] var6 = var0.get(0);
            Vector3f var7 = sampleSurface(var6, 0.5F, 0.5F);
            var4.add(new Vec3(var7.x, var7.y, var7.z));
         }

         return var4;
      } else {
         return var4;
      }
   }

   private static float sampleSurface(Vector3f[] var0) {
      Vector3f var1 = new Vector3f(var0[1]).sub(var0[0]);
      Vector3f var2 = new Vector3f(var0[3]).sub(var0[0]);
      return var1.cross(var2).length();
   }

   private ModelParticleSampler() {
   }

   private static Vector3f sampleSurface(Vector3f[] var0, float var1, float var2) {
      Vector3f var3 = new Vector3f(var0[0]).lerp(var0[1], var1);
      Vector3f var4 = new Vector3f(var0[3]).lerp(var0[2], var1);
      return var3.lerp(var4, var2);
   }

   private static List<Vector3f[]> collectQuads(PoseStack var0, EntityModel<?> var1) {
      List<Vector3f[]> var2 = new ArrayList<>();
      var0.pushPose();
      var1.root().visit(var0, (var1x, var2x, var3, var4) -> {
         Matrix4f var5 = var1x.pose();

         for (Polygon var9 : var4.polygons) {
            Vertex[] var10 = var9.vertices();
            if (var10.length >= 4) {
               Vector3f[] var11 = new Vector3f[4];
               boolean var12 = true;

               for (int var13 = 0; var13 < 4; var13++) {
                  Vertex var14 = var10[var13];
                  Vector3f var15 = var5.transformPosition(var14.worldX(), var14.worldY(), var14.worldZ(), new Vector3f());
                  if (!Float.isFinite(var15.x) || !Float.isFinite(var15.y) || !Float.isFinite(var15.z)) {
                     var12 = false;
                     break;
                  }

                  var11[var13] = var15;
               }

               if (var12) {
                  var2.add(var11);
               }
            }
         }
      });
      var0.popPose();
      return var2;
   }

   public static List<Vec3> sampleSurface(PoseStack var0, EntityModel<?> var1, int var2) {
      return sampleSurface(var0, var1, var2 <= 0 ? 0.02F : Math.max(0.004F, 2.5F / var2), Math.min(720, Math.max(32, var2)));
   }

   public static List<Vec3> sampleSurface(PoseStack var0, EntityModel<?> var1, float var2, int var3) {
      List<Vector3f[]> var4 = collectQuads(var0, var1);
      if (var4.isEmpty()) {
         return List.of();
      }

      float var5 = 0.0F;
      float[] var6 = new float[var4.size()];

      for (int var7 = 0; var7 < var4.size(); var7++) {
         var6[var7] = Math.max(1.0E-6F, sampleSurface(var4.get(var7)));
         var5 += var6[var7];
      }

      float var7_2 = Math.max(0.0025F, var2);
      int var8 = Math.round(var5 / var7_2);
      var8 = Math.max(32, Math.min(var3, var8));
      return sampleSurface(var4, var6, var5, var8);
   }
}
