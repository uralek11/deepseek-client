package sg.ec;

import java.util.Optional;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;

public class VisibilityUtil implements MinecraftAccess {
   public static boolean canSee(Vec3 var0, float var1, float var2, double var3, Entity var5, boolean var6, double var7) {
      if (var0 != null && var5 != null && mc.player != null && mc.level != null) {
         Vec3 var9 = mc.player.calculateViewVector(var2, var1);
         Vec3 var10 = var0.add(var9.scale(var3));
         AABB var11 = var5.getBoundingBox().inflate(Math.max(0.0, var7));
         boolean var12 = var11.contains(var0);
         Optional<Vec3> var13 = var12 ? Optional.empty() : var11.clip(var0, var10);
         if (!var12 && var13.isEmpty()) {
            return false;
         }

         if (var6) {
            Vec3 var14 = var12 ? var0 : var13.get();
            ClipContext var15 = new ClipContext(var0, var14, Block.OUTLINE, Fluid.NONE, CollisionContext.of(mc.player));
            if (mc.level.clip(var15).getType() != Type.MISS) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static boolean canSee(float var0, float var1, double var2, Entity var4, boolean var5) {
      return canSee(var0, var1, var2, var4, var5, 0.0);
   }

   public static boolean canSee(Vec3 var0, float var1, float var2, double var3, Entity var5, boolean var6) {
      return canSee(var0, var1, var2, var3, var5, var6, 0.0);
   }

   public static boolean hasLineOfSight(Entity var0) {
      if (mc.player != null && mc.level != null && var0 != null) {
         Vec3 var1 = mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
         Vec3 var2 = CollisionHelper.getVectorToEntity(var1, var0);
         ClipContext var3 = new ClipContext(var1, var2, Block.COLLIDER, Fluid.NONE, CollisionContext.of(mc.player));
         BlockHitResult var4 = mc.level.clip(var3);
         return var4.getType() != Type.BLOCK ? true : var4.getLocation().distanceToSqr(var1) >= var2.distanceToSqr(var1) - 0.01;
      } else {
         return false;
      }
   }

   public static boolean canSee(float var0, float var1, double var2, Entity var4, boolean var5, double var6) {
      Vec3 var8 = mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
      return canSee(var8, var0, var1, var2, var4, var5, var6);
   }
}
