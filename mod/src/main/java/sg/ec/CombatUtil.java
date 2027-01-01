package sg.ec;

import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class CombatUtil implements MinecraftAccess {
   private static final double NO_HIT_DISTANCE = Double.MAX_VALUE;

   public static float getExplosionDamage(Vec3 var0, LivingEntity var1) {
      return var1 == null ? 0.0F : getExplosionDamage(var0, var1, var1.getBoundingBox());
   }

   public static boolean getExplosionDamage(Vec3 var0, Vec3 var1) {
      return mc.level.clip(new ClipContext(var0, var1, Block.COLLIDER, Fluid.NONE, mc.player)).getType() == Type.MISS;
   }

   private static float calculateExplosionDamage(Vec3 var0, LivingEntity var1, AABB var2, BlockGetter var3) {
      if (var1 != null && var1.isAlive() && var3 != null) {
         if (!(var1 instanceof Player var4 && (var4.isCreative() || var4.isSpectator()))) {
            Vec3 var4_2 = new Vec3((var2.minX + var2.maxX) * 0.5, var2.minY, (var2.minZ + var2.maxZ) * 0.5);
            double var5 = var4_2.distanceTo(var0);
            if (var5 > 12.0) {
               return 0.0F;
            }

            double var7 = (1.0 - var5 / 12.0) * calculateExplosionDamage(var0, var2, var1, var3);
            float var9 = (float)((var7 * var7 + var7) * 0.5 * 7.0 * 12.0 + 1.0);
            int var10 = var1 instanceof Player ? mc.level.getDifficulty().getId() : 2;

            var9 = switch (var10) {
               case 0 -> 0.0F;
               case 1 -> Math.min(var9 / 2.0F + 1.0F, var9);
               default -> var9;
               case 3 -> var9 * 1.5F;
            };
            float var11 = var1.getArmorValue();
            float var12 = (float)var1.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
            float var13 = Mth.clamp(var11 - var9 / (2.0F + var12 / 4.0F), var11 * 0.2F, 20.0F);
            var9 *= 1.0F - var13 / 25.0F;
            int var14 = 0;

            for (EquipmentSlot var18 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
               ItemStack var19 = var1.getItemBySlot(var18);

               for (Entry<Holder<Enchantment>> var21 : var19.getEnchantments().entrySet()) {
                  Optional<ResourceKey<Enchantment>> var22 = ((Holder)var21.getKey()).unwrapKey();
                  if (!var22.isEmpty()) {
                     if (var22.get().equals(Enchantments.BLAST_PROTECTION)) {
                        var14 += var21.getIntValue() * 2;
                     } else if (var22.get().equals(Enchantments.PROTECTION)) {
                        var14 += var21.getIntValue();
                     }
                  }
               }
            }

            var9 *= 1.0F - Mth.clamp(var14, 0, 20) / 25.0F;
            if (var1.hasEffect(MobEffects.RESISTANCE)) {
               int var15 = var1.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1;
               var9 *= Math.max(0.0F, 1.0F - var15 * 0.2F);
            }

            return Math.max(0.0F, var9);
         } else {
            return 0.0F;
         }
      } else {
         return 0.0F;
      }
   }

   public static BlockHitResult calculateExplosionDamage(BlockPos var0, Direction var1, Vec3 var2, double var3, boolean var5) {
      BlockHitResult var6 = null;
      double var7 = var3 * var3;

      for (Direction var12 : Direction.values()) {
         if (var1 == null || var12 == var1) {
            Vec3 var13 = Vec3.atCenterOf(var0).add(var12.getStepX() * 0.5, var12.getStepY() * 0.5, var12.getStepZ() * 0.5);
            double var14 = var2.distanceToSqr(var13);
            if (!(var14 > var7)) {
               BlockHitResult var16 = new BlockHitResult(var13, var12, var0, false);
               if (!var5) {
                  Vec3 var17 = var13.add(Vec3.atCenterOf(var0).subtract(var13).scale(0.002));
                  var16 = mc.level.clip(new ClipContext(var2, var17, Block.OUTLINE, Fluid.NONE, mc.player));
                  if (var16.getType() != Type.BLOCK || !var16.getBlockPos().equals(var0) || var16.getDirection() != var12) {
                     continue;
                  }
               }

               var7 = var14;
               var6 = var16;
            }
         }
      }

      return var6;
   }

   public static float getExplosionDamage(Vec3 var0, LivingEntity var1, AABB var2) {
      return calculateExplosionDamage(var0, var1, var2, mc.level);
   }

   private static double calculateExplosionDamage(Vec3 var0, AABB var1, Entity var2, BlockGetter var3) {
      double var4 = 1.0 / ((var1.maxX - var1.minX) * 2.0 + 1.0);
      double var6 = 1.0 / ((var1.maxY - var1.minY) * 2.0 + 1.0);
      double var8 = 1.0 / ((var1.maxZ - var1.minZ) * 2.0 + 1.0);
      double var10 = (1.0 - Math.floor(1.0 / var4) * var4) / 2.0;
      double var12 = (1.0 - Math.floor(1.0 / var8) * var8) / 2.0;
      int var14 = 0;
      int var15 = 0;

      for (double var16 = 0.0; var16 <= 1.0; var16 += var4) {
         for (double var18 = 0.0; var18 <= 1.0; var18 += var6) {
            for (double var20 = 0.0; var20 <= 1.0; var20 += var8) {
               Vec3 var22 = new Vec3(
                  Mth.lerp(var16, var1.minX, var1.maxX) + var10, Mth.lerp(var18, var1.minY, var1.maxY), Mth.lerp(var20, var1.minZ, var1.maxZ) + var12
               );
               HitResult var23 = var3.clip(new ClipContext(var22, var0, Block.COLLIDER, Fluid.NONE, var2));
               if (var23.getType() == Type.MISS) {
                  var14++;
               }

               var15++;
            }
         }
      }

      return var15 == 0 ? 0.0 : (double)var14 / var15;
   }

   public static boolean isObsidianOrBedrock(BlockPos var0) {
      BlockState var1 = mc.level.getBlockState(var0);
      return var1.is(Blocks.OBSIDIAN) || var1.is(Blocks.BEDROCK);
   }

   public static AABB calculateExplosionDamage(LivingEntity var0, int var1) {
      AABB var2 = var0.getBoundingBox();
      Vec3 var3 = var0.getDeltaMovement();
      double var4 = var3.length() * var1;
      if (var4 > 4.0) {
         var3 = var3.scale(4.0 / var4);
      }

      for (int var6 = 0; var6 < var1; var6++) {
         AABB var7 = var2.move(var3);
         if (!mc.level.noCollision(var0, var7)) {
            break;
         }

         var2 = var7;
      }

      return var2;
   }

   public static CombatUtil.PlacementCandidate calculateExplosionDamage(BlockPos var0, Vec3 var1, double var2) {
      return calculateExplosionDamage(var0, var1, var2, false);
   }

   public static CombatUtil.PlacementCandidate calculateExplosionDamage(BlockPos var0, Vec3 var1, double var2, boolean var4) {
      CombatUtil.PlacementCandidate var5 = null;
      double var6 = NO_HIT_DISTANCE;

      for (Direction var11 : Direction.values()) {
         BlockPos var12 = var0.relative(var11.getOpposite());
         BlockState var13 = mc.level.getBlockState(var12);
         if (!var13.canBeReplaced()
            && var13.isFaceSturdy(mc.level, var12, var11)
            && !var13.is(Blocks.RESPAWN_ANCHOR)
            && var13.getMenuProvider(mc.level, var12) == null) {
            BlockHitResult var14 = calculateExplosionDamage(var12, var11, var1, var2, var4);
            if (var14 != null) {
               Vec3 var15 = var14.getLocation();
               double var16 = var1.distanceToSqr(var15);
               if (var16 <= var2 * var2 && var16 < var6) {
                  var6 = var16;
                  var5 = new CombatUtil.PlacementCandidate(var12, var11, var15);
               }
            }
         }
      }

      return var5;
   }

   public static boolean hasEntityAbove(BlockPos var0) {
      AABB var1 = new AABB(var0.getX(), var0.getY(), var0.getZ(), var0.getX() + 1, var0.getY() + 2, var0.getZ() + 1);
      return !mc.level.getEntities((Entity)null, var1).isEmpty();
   }

   private CombatUtil() {
   }

   public static float calculateExplosionDamage(BlockPos var0, LivingEntity var1, AABB var2) {
      return calculateExplosionDamage(Vec3.atBottomCenterOf(var0.above()), var1, var2, new CombatUtil.ObsidianBaseView(mc.level, var0));
   }

   private record ObsidianBaseView(BlockGetter level, BlockPos base) implements BlockGetter {
      public BlockEntity getBlockEntity(BlockPos var1) {
         return this.level.getBlockEntity(var1);
      }

      public int getMinY() {
         return this.level.getMinY();
      }

      public FluidState getFluidState(BlockPos var1) {
         return this.getBlockState(var1).getFluidState();
      }

      public BlockState getBlockState(BlockPos var1) {
         return this.base.equals(var1) ? Blocks.OBSIDIAN.defaultBlockState() : this.level.getBlockState(var1);
      }

      public int getHeight() {
         return this.level.getHeight();
      }
   }

   public record PlacementCandidate(BlockPos support, Direction side, Vec3 aim) {
   }
}
