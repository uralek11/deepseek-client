package sg.ec;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Collection;
import net.minecraft.client.Camera;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector2f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import sg.mx.GameRendererMixin2;
import sg.mx.PlayerMixin3;

public class ProjectionHelper implements MinecraftAccess {
   private static final float initialMinScreenX = Float.MAX_VALUE;
   private static final float initialMaxScreenY = Float.MIN_VALUE;
   private static final float initialMinScreenY = Float.MAX_VALUE;
   private static final float initialMaxScreenX = Float.MIN_VALUE;
   private static final int unsetMinBlockX = Integer.MAX_VALUE;

   public static Vec3 getAabbCenter(AABB var0) {
      return new Vec3((var0.minX + var0.maxX) * 0.5, (var0.minY + var0.maxY) * 0.5, (var0.minZ + var0.maxZ) * 0.5);
   }

   public static Vector4f getAabbScreenBounds(AABB var0) {
      Vec3[] var1 = getAabbCorners(var0);
      float var2 = initialMinScreenX;
      float var3 = initialMinScreenY;
      float var4 = initialMaxScreenX;
      float var5 = initialMaxScreenY;

      for (Vec3 var9 : var1) {
         Vector2f var10 = createEntityBox(var9);
         if (var10 != null) {
            if (var10.x < var2) {
               var2 = var10.x;
            }

            if (var10.y < var3) {
               var3 = var10.y;
            }

            if (var10.x > var4) {
               var4 = var10.x;
            }

            if (var10.y > var5) {
               var5 = var10.y;
            }
         }
      }

      return new Vector4f(var2, var3, var4, var5);
   }

   public static AABB createEntityBox(Entity var0, Vec3 var1) {
      AABB var2 = var0.getBoundingBox();
      Vec3 var3 = new Vec3(var2.getXsize(), var2.getYsize(), var2.getZsize());
      boolean var4 = var0 instanceof LivingEntity var5 && var5.isCrouching();
      boolean var5_2 = ((PlayerMixin3)mc.player).getPlayerAbilities().flying;
      double var6 = 0.2 - (var4 && !var5_2 ? 0.1 : 0.0);
      return new AABB(var1.x - var3.x / 2.0, var1.y, var1.z - var3.z / 2.0, var1.x + var3.x / 2.0, var1.y + var3.y + var6, var1.z + var3.z / 2.0);
   }

   public static Vec3[] getAabbCorners(AABB var0) {
      return new Vec3[]{
         new Vec3(var0.minX, var0.minY, var0.minZ),
         new Vec3(var0.minX, var0.minY, var0.maxZ),
         new Vec3(var0.minX, var0.maxY, var0.minZ),
         new Vec3(var0.minX, var0.maxY, var0.maxZ),
         new Vec3(var0.maxX, var0.minY, var0.minZ),
         new Vec3(var0.maxX, var0.minY, var0.maxZ),
         new Vec3(var0.maxX, var0.maxY, var0.minZ),
         new Vec3(var0.maxX, var0.maxY, var0.maxZ)
      };
   }

   public static Matrix4f getViewRotationMatrix() {
      Camera var0 = mc.gameRenderer.mainCamera();
      return !var0.isInitialized() ? null : new Matrix4f(getCameraRenderState().viewRotationMatrix);
   }

   public static ProjectionHelper.ScreenProjector createEntityBox(CameraRenderState var0) {
      GameRendererMixin2 var1 = (GameRendererMixin2)mc.gameRenderer;
      Matrix4f var2 = new Matrix4f(var0.projectionMatrix);
      PoseStack var3 = new PoseStack();
      var1.invokeBobHurt(var0, var3);
      if ((Boolean)mc.options.bobView().get()) {
         var1.invokeBobView(var0, var3);
      }

      Matrix4f var4 = new Matrix4f(var2).mul(var3.last().pose());
      Matrix4f var5 = new Matrix4f(var0.viewRotationMatrix);
      Vec3 var6 = var0.pos;
      Frustum var7 = new Frustum(var5, var2);
      var7.prepare(var6.x, var6.y, var6.z);
      return new ProjectionHelper.ScreenProjector(
         var6, var4.mul(var5), var7, GuiScaleHelper.getScaledWidth(), GuiScaleHelper.getScaledHeight(), RenderSystem.getDevice().getDeviceInfo().isZZeroToOne()
      );
   }

   public static Matrix4f getBobbingProjectionMatrix() {
      Camera var0 = mc.gameRenderer.mainCamera();
      if (!var0.isInitialized()) {
         return null;
      }

      GameRendererMixin2 var1 = (GameRendererMixin2)mc.gameRenderer;
      CameraRenderState var2 = getCameraRenderState();
      Matrix4f var3 = new Matrix4f(var2.projectionMatrix);
      PoseStack var4 = new PoseStack();
      var1.invokeBobHurt(var2, var4);
      if ((Boolean)mc.options.bobView().get()) {
         var1.invokeBobView(var2, var4);
      }

      var3.mul(var4.last().pose());
      return var3;
   }

   public static AABB createEntityBox(Collection<BlockPos> var0) {
      if (var0 != null && !var0.isEmpty()) {
         int var1 = Integer.MAX_VALUE;
         int var2 = Integer.MAX_VALUE;
         int var3 = Integer.MAX_VALUE;
         int var4 = Integer.MIN_VALUE;
         int var5 = Integer.MIN_VALUE;
         int var6 = Integer.MIN_VALUE;

         for (BlockPos var8 : var0) {
            if (var8 != null) {
               int var9 = var8.getX();
               int var10 = var8.getY();
               int var11 = var8.getZ();
               var1 = Math.min(var1, var9);
               var2 = Math.min(var2, var10);
               var3 = Math.min(var3, var11);
               var4 = Math.max(var4, var9);
               var5 = Math.max(var5, var10);
               var6 = Math.max(var6, var11);
            }
         }

         return var1 == unsetMinBlockX ? null : new AABB(var1, var2, var3, var4 + 1, var5 + 1, var6 + 1);
      } else {
         return null;
      }
   }

   public static Vector2f createEntityBox(Vec3 var0) {
      Camera var1 = mc.gameRenderer.mainCamera();
      if (!var1.isInitialized()) {
         return null;
      }

      Vec3 var2 = var0.subtract(var1.position());
      Matrix4f var3 = getBobbingProjectionMatrix();
      Matrix4f var4 = getViewRotationMatrix();
      if (var3 != null && var4 != null) {
         Matrix4f var5 = new Matrix4f(var3).mul(var4);
         Vector4f var6 = new Vector4f((float)var2.x, (float)var2.y, (float)var2.z, 1.0F);
         var5.transform(var6);
         if (var6.w <= 0.0F) {
            return null;
         } else {
            Vector3f var7 = new Vector3f(var6.x / var6.w, var6.y / var6.w, var6.z / var6.w);
            float var8 = RenderSystem.getDevice().getDeviceInfo().isZZeroToOne() ? 0.0F : -1.0F;
            if (!(var7.z < var8) && !(var7.z > 1.0F)) {
               int var9 = GuiScaleHelper.getScaledWidth();
               int var10 = GuiScaleHelper.getScaledHeight();
               float var11 = (var7.x * 0.5F + 0.5F) * var9;
               float var12 = (0.5F - var7.y * 0.5F) * var10;
               return !(var11 < 0.0F) && !(var11 > var9) && !(var12 < 0.0F) && !(var12 > var10) ? new Vector2f(var11, var12) : null;
            } else {
               return null;
            }
         }
      } else {
         return null;
      }
   }

   private static CameraRenderState getCameraRenderState() {
      return mc.gameRenderer.gameRenderState().levelRenderState.cameraRenderState;
   }

   public static boolean isEntityVisible(Entity var0) {
      Camera var1 = mc.gameRenderer.mainCamera();
      return !var1.isInitialized() ? false : var1.getCullFrustum().isVisible(var0.getBoundingBox());
   }

   public static Matrix4f getProjectionMatrix() {
      Camera var0 = mc.gameRenderer.mainCamera();
      return !var0.isInitialized() ? null : new Matrix4f(getCameraRenderState().projectionMatrix);
   }

   public static Vec3 createEntityBox(Entity var0, float var1) {
      return new Vec3(Mth.lerp(var1, var0.xOld, var0.getX()), Mth.lerp(var1, var0.yOld, var0.getY()), Mth.lerp(var1, var0.zOld, var0.getZ()));
   }

   public static ProjectionHelper.ScreenProjector createCurrentProjectionContext() {
      Camera var0 = mc.gameRenderer.mainCamera();
      return !var0.isInitialized() ? null : createEntityBox(getCameraRenderState());
   }

   public static final class ScreenProjector {
      private final Matrix4f viewProjectionMatrix;
      private final float minDepth;
      private final Vec3 cameraPosition;
      private final int scaledHeight;
      private final int scaledWidth;
      private final Frustum frustum;

      public Vector2f projectViewPoint(Vec3 var1) {
         Vector4f var2 = this.projectToClip(var1.x, var1.y, var1.z);
         return var2 == null ? null : new Vector2f(this.toScreenX(var2), this.toScreenY(var2));
      }

      private float toScreenX(Vector4f var1) {
         return (var1.x / var1.w * 0.5F + 0.5F) * this.scaledWidth;
      }

      public Vector2f projectWorldPoint(Vec3 var1) {
         return this.projectWorldPoint(var1.x, var1.y, var1.z);
      }

      ScreenProjector(Vec3 var1, Matrix4f var2, Frustum var3, int var4, int var5, boolean var6) {
         this.cameraPosition = var1;
         this.viewProjectionMatrix = new Matrix4f(var2);
         this.frustum = var3;
         this.scaledWidth = var4;
         this.scaledHeight = var5;
         this.minDepth = var6 ? 0.0F : -1.0F;
      }

      public Vector4f getScreenBounds(AABB var1) {
         float var2 = Float.MAX_VALUE;
         float var3 = Float.MAX_VALUE;
         float var4 = Float.MIN_VALUE;
         float var5 = Float.MIN_VALUE;

         for (int var6 = 0; var6 < 8; var6++) {
            Vector4f var7 = this.worldToClip(
               (var6 & 4) == 0 ? var1.minX : var1.maxX, (var6 & 2) == 0 ? var1.minY : var1.maxY, (var6 & 1) == 0 ? var1.minZ : var1.maxZ
            );
            if (var7 != null) {
               float var8 = this.toScreenX(var7);
               float var9 = this.toScreenY(var7);
               if (var8 < var2) {
                  var2 = var8;
               }

               if (var9 < var3) {
                  var3 = var9;
               }

               if (var8 > var4) {
                  var4 = var8;
               }

               if (var9 > var5) {
                  var5 = var9;
               }
            }
         }

         return new Vector4f(var2, var3, var4, var5);
      }

      private Vector4f projectToClip(double var1, double var3, double var5) {
         Vector4f var7 = new Vector4f((float)var1, (float)var3, (float)var5, 1.0F);
         this.viewProjectionMatrix.transform(var7);
         if (var7.w <= 0.0F) {
            return null;
         } else {
            float var8 = var7.z / var7.w;
            if (!(var8 < this.minDepth) && !(var8 > 1.0F)) {
               float var9 = this.toScreenX(var7);
               float var10 = this.toScreenY(var7);
               return !(var9 < 0.0F) && !(var9 > this.scaledWidth) && !(var10 < 0.0F) && !(var10 > this.scaledHeight) ? var7 : null;
            } else {
               return null;
            }
         }
      }

      public boolean isEntityVisible(Entity var1) {
         return this.frustum.isVisible(var1.getBoundingBox());
      }

      private Vector4f worldToClip(double var1, double var3, double var5) {
         return this.projectToClip(var1 - this.cameraPosition.x, var3 - this.cameraPosition.y, var5 - this.cameraPosition.z);
      }

      private float toScreenY(Vector4f var1) {
         return (0.5F - var1.y / var1.w * 0.5F) * this.scaledHeight;
      }

      public Vector2f projectWorldPoint(double var1, double var3, double var5) {
         Vector4f var7 = this.worldToClip(var1, var3, var5);
         return var7 == null ? null : new Vector2f(this.toScreenX(var7), this.toScreenY(var7));
      }
   }
}
