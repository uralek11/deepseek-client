package sg.ec;

import java.util.Iterator;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MovementUtil implements MinecraftAccess {
   private static final float maxAngleDelta = Float.MAX_VALUE;

   public static double computeMovementYaw(float var0, double var1, double var3) {
      if (var1 < 0.0) {
         var0 += 180.0F;
      }

      float var5 = 1.0F;
      if (var1 < 0.0) {
         var5 = -0.5F;
      } else if (var1 > 0.0) {
         var5 = 0.5F;
      }

      if (var3 > 0.0) {
         var0 -= 90.0F * var5;
      }

      if (var3 < 0.0) {
         var0 += 90.0F * var5;
      }

      return Math.toRadians(var0);
   }

   public static boolean hasMovementInput() {
      if (mc.player == null) {
         return false;
      }

      Input var0 = mc.player.input.keyPresses;
      float var1 = hasSpaceBelow(var0.forward(), var0.backward());
      float var2 = hasSpaceBelow(var0.left(), var0.right());
      return var2 != 0.0F || var1 != 0.0F;
   }

   public static boolean hasSpaceBelow(float var0) {
      if (mc.player != null && mc.level != null) {
         if (mc.player.getY() < 0.0) {
            return false;
         }

         AABB var1 = mc.player.getBoundingBox().move(0.0, -var0, 0.0);
         Iterator<VoxelShape> var2 = mc.level.getBlockCollisions(mc.player, var1).iterator();
         return !var2.hasNext();
      } else {
         return false;
      }
   }

   public static double computeMovementYaw(boolean var0) {
      if (mc.player == null) {
         return 0.0;
      }

      Input var1 = mc.player.input.keyPresses;
      float var2 = hasSpaceBelow(var1.forward(), var1.backward());
      float var3 = hasSpaceBelow(var1.left(), var1.right());
      double var4 = computeMovementYaw(mc.player.getYRot(), var2, var3);
      return var0 ? var4 : Math.toDegrees(var4);
   }

   private static float hasSpaceBelow(boolean var0, boolean var1) {
      if (var0 == var1) {
         return 0.0F;
      } else {
         return var0 ? 1.0F : -1.0F;
      }
   }

   public static void setSpeed(double var0) {
      if (mc.player != null && hasMovementInput()) {
         double var2 = computeMovementYaw(true);
         double var4 = mc.player.getDeltaMovement().y;
         mc.player.setDeltaMovement(new Vec3(-Math.sin(var2) * var0, var4, Math.cos(var2) * var0));
      }
   }

   public static void computeMovementYaw(MovementInputEvent var0, float var1) {
      if (mc.player != null) {
         float var2 = var0.getForwardImpulse();
         float var3 = var0.getStrafeImpulse();
         float var4 = mc.player.isFallFlying() ? mc.player.getYRot() : var1;
         double var5 = Mth.wrapDegrees(Math.toDegrees(computeMovementYaw(var4, var2, var3)));
         if (var2 != 0.0F || var3 != 0.0F) {
            float var7 = 0.0F;
            float var8 = 0.0F;
            float var9 = maxAngleDelta;

            for (float var10 = -1.0F; var10 <= 1.0F; var10++) {
               for (float var11 = -1.0F; var11 <= 1.0F; var11++) {
                  if (var11 != 0.0F || var10 != 0.0F) {
                     double var12 = Mth.wrapDegrees(Math.toDegrees(computeMovementYaw(mc.player.getYRot(), var10, var11)));
                     double var14 = Math.abs(var5 - var12);
                     if (var14 < var9) {
                        var9 = (float)var14;
                        var7 = var10;
                        var8 = var11;
                     }
                  }
               }
            }

            var0.setForwardImpulse(var7);
            var0.setStrafeImpulse(var8);
         }
      }
   }
}
