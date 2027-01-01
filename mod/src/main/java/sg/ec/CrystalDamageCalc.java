package sg.ec;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class CrystalDamageCalc implements MinecraftAccess {
   private static final float WORST_DIG_SCORE = -Float.MAX_VALUE;
   private static final float WORST_CRYSTAL_SCORE = -Float.MAX_VALUE;
   private static final List<PlacementHelper.PlacementPos> PLACEMENT_OFFSETS = PlacementHelper.getSortedOffsets();
   private static final float WORST_EMPTY_SCORE = -Float.MAX_VALUE;

   private CrystalDamageCalc() {
   }

   public static boolean isValidBasePos(BlockPos var0, Vec3 var1, float var2, CrystalDamageCalc.AutoDigContext var3) {
      if (var3.enabled && !var3.blocked.contains(var0) && BlockUtil.isBreakableBlock(var0) && !(BlockUtil.distanceToBoxSq(var1, new AABB(var0)) > var2 * var2)) {
         BlockPos var4 = mc.player.blockPosition();
         return var0.getX() != var4.getX() || var0.getZ() != var4.getZ() || Math.abs(var0.getY() - var4.getY()) > 1;
      } else {
         return false;
      }
   }

   private static float isValidBasePos(Vec3 var0, Player var1, AABB var2, AABB var3, List<BlockPos> var4) {
      return BlockUtil.canPlaceBlock(var0, var1, var2, var3 == null && var4.isEmpty() ? -1.0F : BlockUtil.canPlaceBlock(var0, var2, var3, var4));
   }

   public static EndCrystal isValidBasePos(List<Player> var0, List<Player> var1, float var2, float var3, float var4, float var5) {
      EndCrystal var6 = null;
      float var7 = WORST_CRYSTAL_SCORE;

      for (EndCrystal var9 : mc.level.getEntitiesOfClass(EndCrystal.class, mc.player.getBoundingBox().inflate(var2 + 2.0F))) {
         if (var9.isAlive() && !(BlockUtil.distanceToBoxSq(mc.player.getEyePosition(), var9.getBoundingBox()) > var2 * var2)) {
            float var10 = 0.0F;

            for (Player var12 : var0) {
               var10 = Math.max(var10, BlockUtil.canPlaceBlock(var9.position(), var12));
            }

            if (!(var10 < var3)) {
               float var11 = BlockUtil.canPlaceBlock(var9.position(), mc.player);
               float var12_2 = BlockUtil.canPlaceBlock(var9.position(), var1);
               if (PlacementHelper.isDamageAcceptable(var10, var11, var12_2, var3, var4, var5)) {
                  float var13 = var10 - var11 * 2.0F - var12_2 * 2.0F;
                  if (var13 > var7) {
                     var7 = var13;
                     var6 = var9;
                  }
               }
            }
         }
      }

      return var6;
   }

   private static List<BlockPos> isValidBasePos(
      Vec3 var0, AABB var1, AABB var2, List<BlockPos> var3, Vec3 var4, float var5, CrystalDamageCalc.AutoDigContext var6
   ) {
      List<BlockPos> var7 = new ArrayList<>();

      for (int var8 = 0; var8 < 9 && var3.size() + var7.size() < 4; var8++) {
         Vec3 var9 = var8 == 8
            ? var1.getCenter()
            : new Vec3(
               (var8 & 1) == 0 ? var1.minX + var1.getXsize() * 0.15 : var1.maxX - var1.getXsize() * 0.15,
               (var8 & 2) == 0 ? var1.minY + var1.getYsize() * 0.05 : var1.maxY - var1.getYsize() * 0.05,
               (var8 & 4) == 0 ? var1.minZ + var1.getZsize() * 0.15 : var1.maxZ - var1.getZsize() * 0.15
            );
         if (var2 == null || !var2.clip(var0, var9).isPresent()) {
            for (int var10 = 0; var10 < 3 && var3.size() + var7.size() < 4; var10++) {
               List<BlockPos> var11 = new ArrayList<>(var3);
               var11.addAll(var7);
               BlockHitResult var12 = new BlockUtil.RemovedBlockView(var11).clip(new ClipContext(var9, var0, Block.COLLIDER, Fluid.NONE, mc.player));
               if (var12.getType() != Type.BLOCK || !isValidBasePos(var12.getBlockPos(), var4, var5, var6) || var7.contains(var12.getBlockPos())) {
                  break;
               }

               var7.add(var12.getBlockPos().immutable());
            }
         }
      }

      return var7;
   }

   public static CrystalDamageCalc.CrystalPlacement isValidBasePos(
      List<CrystalDamageCalc.PlayerTarget> var0,
      List<Player> var1,
      float var2,
      float var3,
      float var4,
      float var5,
      float var6,
      boolean var7,
      CrystalDamageCalc.AutoDigContext var8
   ) {
      Vec3 var9 = mc.player.getEyePosition();
      CrystalDamageCalc.CrystalPlacement var10 = null;
      CrystalDamageCalc.CrystalPlacement var11 = null;
      float var12 = WORST_EMPTY_SCORE;
      float var13 = WORST_DIG_SCORE;
      int var14 = 0;
      int var15 = var8.enabled ? 16 : 0;

      label236:
      for (CrystalDamageCalc.PlayerTarget var17 : var0) {
         AABB var18 = var17.box;
         Vec3 var19 = new Vec3((var18.minX + var18.maxX) / 2.0, var18.minY, (var18.minZ + var18.maxZ) / 2.0);
         BlockPos var20 = BlockPos.containing(var19);
         Iterator var21 = PLACEMENT_OFFSETS.iterator();

         while (true) {
            PlacementHelper.PlacementPos var22;
            BlockPos var23;
            Vec3 var24;
            boolean var25;
            boolean var26;
            BlockPos var27;
            boolean var28;
            List<BlockPos> var29;
            AABB var30;
            float var31;
            List<BlockPos> var32;
            while (true) {
               if (!var21.hasNext()) {
                  continue label236;
               }

               var22 = (PlacementHelper.PlacementPos)var21.next();
               if (var14 >= 150) {
                  return var10 == null ? var11 : var10;
               }

               var23 = var20.offset(var22.x(), var22.y(), var22.z());
               if (mc.level.getWorldBorder().isWithinBounds(var23)
                  && !mc.level.isOutsideBuildHeight(var23.above())
                  && !(BlockUtil.distanceToBoxSq(var9, new AABB(var23)) > var2 * var2)) {
                  var24 = BlockUtil.getTopCenter(var23);
                  if (!(
                     BlockUtil.distanceToBoxSq(var9, new AABB(var24.x - 1.0, var24.y, var24.z - 1.0, var24.x + 1.0, var24.y + 2.0, var24.z + 1.0))
                        > var3 * var3
                  )) {
                     var25 = !BlockUtil.isObsidianOrBedrock(var23);
                     var26 = var25 && !mc.level.getBlockState(var23).canBeReplaced();
                     if (!var25 || var7 && (var26 ? isValidBasePos(var23, var9, var2, var8) : BlockUtil.randomJitter(var23))) {
                        var27 = var23.above();
                        var28 = !mc.level.getBlockState(var27).isAir();
                        if ((!var28 || isValidBasePos(var27, var9, var2, var8))
                           && !BlockUtil.isBlockOccupied(var27)
                           && !(BlockUtil.canPlaceBlock(var24, var17.player, var18, 1.0F) < var4)) {
                           var29 = new ArrayList<>(4);
                           if (var28) {
                              var29.add(var27);
                           }

                           if (var26) {
                              var29.add(var23);
                           }

                           var30 = var25 ? new AABB(var23).deflate(1.0E-4) : null;
                           var31 = isValidBasePos(var24, var17.player, var18, var30, var29);
                           var32 = List.of();
                           if (var31 < var4 && var10 == null && var15 > 0 && var29.size() < 4) {
                              var15--;
                              var32 = isValidBasePos(var24, var18, var30, var29, var9, var2, var8);
                              var29.addAll(var32);
                              if (!var32.isEmpty()) {
                                 var31 = isValidBasePos(var24, var17.player, var18, var30, var29);
                              }
                           }

                           if (!(var31 < var4)) {
                              if (!var25 && var29.isEmpty() || var18.equals(var17.player.getBoundingBox())) {
                                 break;
                              }

                              var31 = Math.min(var31, isValidBasePos(var24, var17.player, var17.player.getBoundingBox(), var30, var29));
                              if (!(var31 < var4)) {
                                 break;
                              }
                           }
                        }
                     }
                  }
               }
            }

            if (!var25 || BlockUtil.canPlaceBlock(var23, var9, var2, var29) != null) {
               var14++;
               float var33 = isValidBasePos(var24, mc.player, mc.player.getBoundingBox(), var30, var29);
               float var34 = BlockUtil.canPlaceBlock(var24, var1);
               if (PlacementHelper.isDamageAcceptable(var31, var33, var34, var4, var5, var6)) {
                  boolean var35 = !var17.player.onGround() && var17.player.getDeltaMovement().y > 0.08;
                  float var36 = 0.0F;

                  for (BlockPos var38_2 : var29) {
                     var36 += BlockUtil.getBreakTime(var38_2) * (var38_2.equals(var8.current) ? 1.0F - var8.progress : 1.0F);
                  }

                  float var37 = PlacementHelper.isDamageAcceptable(
                     var31,
                     var33,
                     var34,
                     Math.hypot(var23.getX() + 0.5 - var19.x, var23.getZ() + 0.5 - var19.z),
                     var25,
                     var23.getY() + 1 > var18.minY + 0.5 && !var35,
                     var22.x() == 0 && var22.z() == 0,
                     var23.equals(var8.preferred),
                     var36,
                     var29.size(),
                     var29.contains(var8.current)
                  );
                  if (var29.isEmpty()) {
                     if (var37 > var12) {
                        var12 = var37;
                        var10 = new CrystalDamageCalc.CrystalPlacement(var23, var25, List.of(), var31, var33);
                     }
                  } else if (var37 > var13) {
                     List<BlockPos> var38 = new ArrayList<>(var32);
                     if (var28 && !var38.contains(var27)) {
                        var38.add(var27);
                     }

                     if (var26 && !var38.contains(var23)) {
                        var38.add(var23);
                     }

                     var13 = var37;
                     var11 = new CrystalDamageCalc.CrystalPlacement(var23, var25, List.copyOf(var38), var31, var33);
                  }
               }
            }
         }
      }

      return var10 == null ? var11 : var10;
   }

   public record AutoDigContext(boolean enabled, BlockPos current, float progress, BlockPos preferred, Set<BlockPos> blocked) {
   }

   public record CrystalPlacement(BlockPos base, boolean foundation, List<BlockPos> dig, float damage, float self) {
   }

   public record PlayerTarget(Player player, AABB box) {
   }
}
