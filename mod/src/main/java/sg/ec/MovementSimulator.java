package sg.ec;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class MovementSimulator implements MinecraftAccess {
   private static final double QUARTER_PI = Math.PI / 4;
   private static final double ANGLE_QUANTIZATION = Math.PI / 4;

   private static Vec3 backOffFromEdge(Player var0, AABB var1, Vec3 var2) {
      double var3 = var2.x;
      double var5 = var2.z;

      while (var3 != 0.0 && mc.level.noCollision(var0, var1.move(var3, -0.5, 0.0))) {
         var3 = stepTowardZero(var3);
      }

      while (var5 != 0.0 && mc.level.noCollision(var0, var1.move(0.0, -0.5, var5))) {
         var5 = stepTowardZero(var5);
      }

      while (var3 != 0.0 && var5 != 0.0 && mc.level.noCollision(var0, var1.move(var3, -0.5, var5))) {
         var3 = stepTowardZero(var3);
         var5 = stepTowardZero(var5);
      }

      return new Vec3(var3, var2.y, var5);
   }

   private static boolean containsCobweb(AABB var0) {
      for (BlockPos var2 : BlockPos.betweenClosed(BlockPos.containing(var0.minX, var0.minY, var0.minZ), BlockPos.containing(var0.maxX, var0.maxY, var0.maxZ))) {
         if (mc.level.getBlockState(var2).is(Blocks.COBWEB)) {
            return true;
         }
      }

      return false;
   }

   private MovementSimulator() {
   }

   private static Vec3 backOffFromEdge(Player var0, AABB var1, Vec3 var2, boolean var3) {
      Vec3 var4 = Entity.collideBoundingBox(var0, var2, var1, mc.level, List.of());
      if (!(var0.maxUpStep() <= 0.0F) && (var3 || var4.y != var2.y && var2.y < 0.0) && (var4.x != var2.x || var4.z != var2.z)) {
         Vec3 var5 = Entity.collideBoundingBox(var0, new Vec3(var2.x, var0.maxUpStep(), var2.z), var1, mc.level, List.of());
         Vec3 var6 = Entity.collideBoundingBox(var0, new Vec3(0.0, var0.maxUpStep(), 0.0), var1.expandTowards(var2.x, 0.0, var2.z), mc.level, List.of());
         Vec3 var7 = Entity.collideBoundingBox(var0, new Vec3(var2.x, 0.0, var2.z), var1.move(var6), mc.level, List.of()).add(var6);
         if (var6.y < var0.maxUpStep() && var7.horizontalDistanceSqr() > var5.horizontalDistanceSqr()) {
            var5 = var7;
         }

         return var5.horizontalDistanceSqr() <= var4.horizontalDistanceSqr()
            ? var4
            : var5.add(Entity.collideBoundingBox(var0, new Vec3(0.0, var2.y - var5.y, 0.0), var1.move(var5), mc.level, List.of()));
      } else {
         return var4;
      }
   }

   public static AABB backOffFromEdge(Player var0, int var1) {
      AABB var2 = var0.getBoundingBox();
      if (var1 > 0 && !var0.isPassenger() && !containsCobweb(var2)) {
         Vec3 var3 = var0.position().subtract(new Vec3(var0.xo, var0.yo, var0.zo));
         if (Double.isFinite(var3.lengthSqr()) && !(var3.lengthSqr() > 64.0)) {
            boolean var4 = var0.onGround();
            boolean var5 = !var4;
            boolean var6 = var3.horizontalDistanceSqr() >= 0.014641;
            double var7 = Math.toRadians(var0.getYRot());
            Vec3 var9 = Vec3.ZERO;
            if (var3.horizontalDistanceSqr() > 0.0025) {
               double var10_2 = Math.atan2(-var3.x, var3.z) - var7;
               var10_2 = Math.round(var10_2 / ANGLE_QUANTIZATION) * QUARTER_PI;
               var9 = new Vec3(-Math.sin(var7 + var10_2), 0.0, Math.cos(var7 + var10_2)).scale(var0.isShiftKeyDown() ? 0.294 : 0.98);
            }

            int var10 = 0;

            for (int var11 = 0; var11 < var1; var11++) {
               BlockPos var12 = BlockPos.containing(var2.getCenter().x, var2.minY, var2.getCenter().z);
               boolean var13 = mc.level.getFluidState(var12).is(FluidTags.WATER);
               boolean var14 = mc.level.getFluidState(var12).is(FluidTags.LAVA);
               boolean var15 = mc.level.getBlockState(var12).is(BlockTags.CLIMBABLE);
               if (containsCobweb(var2)) {
                  break;
               }

               double var16 = var0.hasEffect(MobEffects.SLOW_FALLING) && var3.y <= 0.0 ? 0.01 : 0.08;
               var3 = new Vec3(snapToZero(var3.x), snapToZero(var3.y), snapToZero(var3.z));
               if (var10 > 0) {
                  var10--;
               }

               if (!var5 || !var13 && !var14) {
                  if (var5 && var4 && var10 == 0) {
                     double var18 = 0.42 * mc.level.getBlockState(var12.below()).getBlock().getJumpFactor();
                     if (var0.hasEffect(MobEffects.JUMP_BOOST)) {
                        var18 += 0.1 * (var0.getEffect(MobEffects.JUMP_BOOST).getAmplifier() + 1);
                     }

                     var3 = new Vec3(var3.x, var18, var3.z);
                     if (var6) {
                        var3 = var3.add(-Math.sin(var7) * 0.2, 0.0, Math.cos(var7) * 0.2);
                     }

                     var10 = 10;
                  }
               } else {
                  var3 = var3.add(0.0, 0.04, 0.0);
               }

               double var18 = mc.level.getBlockState(var12.below()).getBlock().getFriction();
               double var20 = var4 ? var18 * 0.91 : 0.91;
               if (var0.isFallFlying() && !var4 && !var13 && !var14) {
                  var3 = backOffFromEdge(var3, var0.getXRot(), var0.getYRot(), var16);
               } else {
                  double var22 = var4 ? var0.getAttributeValue(Attributes.MOVEMENT_SPEED) * (0.21600002 / (var18 * var18 * var18)) : (var6 ? 0.026 : 0.02);
                  if (var13 || var14) {
                     var22 = 0.02;
                  }

                  var3 = var3.add(var9.scale(var22));
                  if (var15) {
                     var3 = new Vec3(
                        Math.clamp(var3.x, -0.15, 0.15),
                        var0.isShiftKeyDown() ? Math.max(0.0, var3.y) : Math.max(-0.15, var3.y),
                        Math.clamp(var3.z, -0.15, 0.15)
                     );
                  }
               }

               if (var0.isShiftKeyDown() && var4 && !var13 && !var14) {
                  var3 = backOffFromEdge(var0, var2, var3);
               }

               Vec3 var22_2 = backOffFromEdge(var0, var2, var3, var4);
               boolean var23 = var22_2.x != var3.x || var22_2.z != var3.z;
               var4 = var22_2.y != var3.y && var3.y < 0.0;
               var2 = var2.move(var22_2);
               var3 = new Vec3(var22_2.x == var3.x ? var3.x : 0.0, var22_2.y == var3.y ? var3.y : 0.0, var22_2.z == var3.z ? var3.z : 0.0);
               if (var13) {
                  double var24 = var0.getAttributeValue(Attributes.WATER_MOVEMENT_EFFICIENCY) * (var4 ? 1.0 : 0.5);
                  double var26 = var6 ? 0.9 : 0.8;
                  var26 += (0.54600006 - var26) * var24 / 3.0;
                  if (var0.hasEffect(MobEffects.DOLPHINS_GRACE)) {
                     var26 = 0.96;
                  }

                  var3 = var3.multiply(var26, 0.8, var26).add(0.0, var0.isNoGravity() ? 0.0 : -var16 / 16.0, 0.0);
                  if (var23 && var15) {
                     var3 = new Vec3(var3.x, 0.2, var3.z);
                  }
               } else if (var14) {
                  var3 = var3.scale(0.5).add(0.0, var0.isNoGravity() ? 0.0 : -var16 / 4.0, 0.0);
               } else if (!var0.isFallFlying()) {
                  double var24 = var3.y;
                  if (var0.hasEffect(MobEffects.LEVITATION)) {
                     var24 += (0.05 * (var0.getEffect(MobEffects.LEVITATION).getAmplifier() + 1) - var24) * 0.2;
                  } else if (!var0.isNoGravity()) {
                     var24 -= var16;
                  }

                  if (var15 && (var23 || var5)) {
                     var24 = 0.2;
                  }

                  var3 = new Vec3(var3.x * var20, var24 * 0.98, var3.z * var20);
               }
            }

            return var2;
         } else {
            return var2;
         }
      } else {
         return var2;
      }
   }

   private static Vec3 backOffFromEdge(Vec3 var0, float var1, float var2, double var3) {
      Vec3 var5 = Vec3.directionFromRotation(var1, var2);
      double var6 = Math.toRadians(var1);
      double var8 = var5.horizontalDistance();
      double var10 = var0.horizontalDistance();
      double var12 = Math.cos(var6) * Math.cos(var6);
      Vec3 var14 = var0.add(0.0, var3 * (-1.0 + var12 * 0.75), 0.0);
      if (var14.y < 0.0 && var8 > 0.0) {
         double var15 = var14.y * -0.1 * var12;
         var14 = var14.add(var5.x * var15 / var8, var15, var5.z * var15 / var8);
      }

      if (var6 < 0.0 && var8 > 0.0) {
         double var15 = var10 * -Math.sin(var6) * 0.04;
         var14 = var14.add(-var5.x * var15 / var8, var15 * 3.2, -var5.z * var15 / var8);
      }

      if (var8 > 0.0) {
         var14 = var14.add((var5.x / var8 * var10 - var14.x) * 0.1, 0.0, (var5.z / var8 * var10 - var14.z) * 0.1);
      }

      return var14.multiply(0.99, 0.98, 0.99);
   }

   private static double snapToZero(double var0) {
      return Math.abs(var0) < 0.003 ? 0.0 : var0;
   }

   private static double stepTowardZero(double var0) {
      return Math.abs(var0) <= 0.05 ? 0.0 : var0 - Math.copySign(0.05, var0);
   }
}
