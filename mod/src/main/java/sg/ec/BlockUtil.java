package sg.ec;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class BlockUtil implements MinecraftAccess {
   private static final double maxDistanceSq = Double.MAX_VALUE;
   private static final float infiniteBreakTime = Float.MAX_VALUE;

   public static float getBreakTime(BlockPos var0) {
      BlockState var1 = mc.level.getBlockState(var0);
      float var2 = var1.getDestroyProgress(mc.player, mc.level, var0);
      float var3 = InteractionHelper.findPotionSlot(mc.player.getMainHandItem(), var1);
      float var4 = InteractionHelper.findPotionSlot(mc.player.getInventory().getItem(canPlaceBlock(var1)), var1);
      if (var3 > 0.0F && var4 > 0.0F) {
         var2 *= var4 / var3;
      }

      return var2 <= 0.0F ? infiniteBreakTime : 1.0F / var2;
   }

   public static boolean canPlaceBlock(BlockPos var0, Item var1) {
      if (!(var1 instanceof BlockItem var2)) {
         return false;
      } else {
         BlockState var3 = var2.getBlock().defaultBlockState();
         return mc.level.getWorldBorder().isWithinBounds(var0)
            && !mc.level.isOutsideBuildHeight(var0)
            && mc.level.getBlockState(var0).canBeReplaced()
            && mc.level.isUnobstructed(var3, var0, CollisionContext.empty());
      }
   }

   public static BlockUtil.PlacementTarget canPlaceBlock(BlockPos var0, Vec3 var1, double var2) {
      return canPlaceBlock(var0, var1, var2, List.of());
   }

   public static double distanceToBoxSq(Vec3 var0, AABB var1) {
      return var0.distanceToSqr(
         new Vec3(Math.clamp(var0.x, var1.minX, var1.maxX), Math.clamp(var0.y, var1.minY, var1.maxY), Math.clamp(var0.z, var1.minZ, var1.maxZ))
      );
   }

   public static boolean isBreakableBlock(BlockPos var0) {
      BlockState var1 = mc.level.getBlockState(var0);
      return !var1.isAir()
         && !(var1.getBlock() instanceof LiquidBlock)
         && !var1.is(Blocks.COBWEB)
         && !var1.is(Blocks.SWEET_BERRY_BUSH)
         && var1.getDestroySpeed(mc.level, var0) >= 0.0F;
   }

   public static BlockUtil.PlacementTarget canPlaceBlock(BlockPos var0, Vec3 var1, double var2, List<BlockPos> var4) {
      BlockUtil.PlacementTarget var5 = null;
      double var6 = var2 * var2;

      for (Direction var11 : Direction.values()) {
         BlockPos var12 = var0.relative(var11.getOpposite());
         BlockState var13 = mc.level.getBlockState(var12);
         boolean var14 = var13.is(Blocks.COBWEB);
         if (!var4.contains(var12) && !var13.canBeReplaced() && (var14 || var13.isFaceSturdy(mc.level, var12, var11))) {
            VoxelShape var15 = var13.getCollisionShape(mc.level, var12);
            AABB var16 = var15.isEmpty() ? new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0) : var15.bounds();
            Vec3 var17 = new Vec3(
                  var11 == Direction.WEST ? var16.minX : (var11 == Direction.EAST ? var16.maxX : (var16.minX + var16.maxX) / 2.0),
                  var11 == Direction.DOWN ? var16.minY : (var11 == Direction.UP ? var16.maxY : (var16.minY + var16.maxY) / 2.0),
                  var11 == Direction.NORTH ? var16.minZ : (var11 == Direction.SOUTH ? var16.maxZ : (var16.minZ + var16.maxZ) / 2.0)
               )
               .add(var12.getX(), var12.getY(), var12.getZ());
            var17 = var17.add(
               var11.getAxis() == Axis.X ? 0.0 : randomJitter(),
               var11.getAxis() == Axis.Y ? 0.0 : randomJitter(),
               var11.getAxis() == Axis.Z ? 0.0 : randomJitter()
            );
            Vec3 var18 = new Vec3(var11.getStepX(), var11.getStepY(), var11.getStepZ());
            double var19 = var1.distanceToSqr(var17);
            if (!(var1.subtract(var17).dot(var18) <= 0.0) && !(var19 > var6)) {
               var6 = var19;
               var5 = new BlockUtil.PlacementTarget(var12, var11, var17);
            }
         }
      }

      return var5;
   }

   public static boolean canPlaceBlock(Vec3 var0, Vec3 var1) {
      return mc.level.clip(new ClipContext(var0, var1, Block.COLLIDER, Fluid.NONE, mc.player)).getType() == Type.MISS;
   }

   public static Vec3 getTopCenter(BlockPos var0) {
      return Vec3.atBottomCenterOf(var0.above());
   }

   public static Vec3 getRandomizedCenter(BlockPos var0) {
      return Vec3.atCenterOf(var0).add(randomJitter(), randomJitter(), randomJitter());
   }

   private BlockUtil() {
   }

   public static float canPlaceBlock(Vec3 var0, LivingEntity var1) {
      return canPlaceBlock(var0, var1, var1.getBoundingBox());
   }

   private static double randomJitter() {
      return ThreadLocalRandom.current().nextDouble(-0.03, 0.03);
   }

   public static boolean isBlockOccupied(BlockPos var0) {
      AABB var1 = new AABB(var0.getX(), var0.getY(), var0.getZ(), var0.getX() + 1, var0.getY() + 2, var0.getZ() + 1);
      return !mc.level.getEntities((Entity)null, var1, var0x -> var0x.isAlive() && !var0x.isSpectator()).isEmpty();
   }

   public static int canPlaceBlock(BlockState var0) {
      return InteractionHelper.findPotionSlot(var0, false);
   }

   public static boolean isObsidianOrBedrock(BlockPos var0) {
      BlockState var1 = mc.level.getBlockState(var0);
      return var1.is(Blocks.OBSIDIAN) || var1.is(Blocks.BEDROCK);
   }

   public static List<Player> canPlaceBlock(double var0, boolean var2) {
      List<Player> var3 = new ArrayList<>();
      AntiBot var4 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AntiBot.class);

      for (Player var6 : mc.level.players()) {
         if (var6 != mc.player
            && var6.isAlive()
            && !var6.isSpectator()
            && !var6.isCreative()
            && !(distanceToBoxSq(mc.player.getEyePosition(), var6.getBoundingBox()) > var0 * var0)
            && DeepSeekClient.getInstance().getFriendManager().isFriend(var6.getName().getString()) == var2
            && (var2 || var4 == null || !var4.isEnabled() || !var4.isBot(var6))) {
            var3.add(var6);
         }
      }

      var3.sort(Comparator.comparingDouble(var0x -> distanceToBoxSq(mc.player.getEyePosition(), var0x.getBoundingBox())));
      return var3;
   }

   public static float canPlaceBlock(Vec3 var0, List<Player> var1) {
      float var2 = 0.0F;

      for (Player var4 : var1) {
         var2 = Math.max(var2, canPlaceBlock(var0, var4));
      }

      return var2;
   }

   public static Vec3 canPlaceBlock(Entity var0, double var1) {
      Vec3 var3 = mc.player.getEyePosition();
      Vec3 var4 = var0.position().add(randomJitter(), 0.5 + randomJitter(), randomJitter());
      if (canPlaceBlock(var3, var4)) {
         return var4;
      }

      Vec3 var5 = null;
      double var6 = maxDistanceSq;
      AABB var8 = var0.getBoundingBox();

      for (double var12 : new double[]{0.5, 0.05, 0.95}) {
         for (double var17 : new double[]{0.5, 0.05, 0.95}) {
            for (double var22 : new double[]{0.5, 0.05, 0.95}) {
               Vec3 var24 = new Vec3(Mth.lerp(var12, var8.minX, var8.maxX), Mth.lerp(var17, var8.minY, var8.maxY), Mth.lerp(var22, var8.minZ, var8.maxZ));
               if (!(var3.distanceToSqr(var24) > var1 * var1) && !(var24.distanceToSqr(var4) >= var6) && canPlaceBlock(var3, var24)) {
                  var5 = var24;
                  var6 = var24.distanceToSqr(var4);
               }
            }
         }
      }

      return var5 == null ? var4 : var5;
   }

   public static int findHotbarSlot(Item var0) {
      for (int var1 = 0; var1 < 9; var1++) {
         if (mc.player.getInventory().getItem(var1).is(var0)) {
            return var1;
         }
      }

      return -1;
   }

   public static float canPlaceBlock(Vec3 var0, LivingEntity var1, AABB var2) {
      return canPlaceBlock(var0, var1, var2, -1.0F);
   }

   public static float canPlaceBlock(Vec3 var0, AABB var1, AABB var2, List<BlockPos> var3) {
      double var4 = 1.0 / (var1.getXsize() * 2.0 + 1.0);
      double var6 = 1.0 / (var1.getYsize() * 2.0 + 1.0);
      double var8 = 1.0 / (var1.getZsize() * 2.0 + 1.0);
      double var10 = (1.0 - Math.floor(1.0 / var4) * var4) / 2.0;
      double var12 = (1.0 - Math.floor(1.0 / var8) * var8) / 2.0;
      BlockGetter var14 = (BlockGetter)(var3.isEmpty() ? mc.level : new BlockUtil.RemovedBlockView(var3));
      int var15 = 0;
      int var16 = 0;

      for (double var17 = 0.0; var17 <= 1.0; var17 += var4) {
         for (double var19 = 0.0; var19 <= 1.0; var19 += var6) {
            for (double var21 = 0.0; var21 <= 1.0; var21 += var8) {
               Vec3 var23 = new Vec3(
                  Mth.lerp(var17, var1.minX, var1.maxX) + var10, Mth.lerp(var19, var1.minY, var1.maxY), Mth.lerp(var21, var1.minZ, var1.maxZ) + var12
               );
               if ((var2 == null || var2.clip(var23, var0).isEmpty())
                  && var14.clip(new ClipContext(var23, var0, Block.COLLIDER, Fluid.NONE, mc.player)).getType() == Type.MISS) {
                  var15++;
               }

               var16++;
            }
         }
      }

      return var16 == 0 ? 0.0F : (float)var15 / var16;
   }

   public static boolean randomJitter(BlockPos var0) {
      return canPlaceBlock(var0, Items.OBSIDIAN);
   }

   public static float canPlaceBlock(Vec3 var0, LivingEntity var1, AABB var2, float var3) {
      if (var1 != null && var1.isAlive()) {
         Vec3 var4 = new Vec3((var2.minX + var2.maxX) / 2.0, var2.minY, (var2.minZ + var2.maxZ) / 2.0);
         double var5 = var4.distanceTo(var0);
         if (var5 > 12.0) {
            return 0.0F;
         }

         double var7 = (1.0 - var5 / 12.0) * (var3 >= 0.0F ? var3 : canPlaceBlock(var0, var2, null, List.of()));
         float var9 = (float)((var7 * var7 + var7) / 2.0 * 7.0 * 12.0 + 1.0);
         float var10 = var1.getArmorValue();
         float var11 = (float)var1.getAttributeValue(Attributes.ARMOR_TOUGHNESS);
         var9 *= 1.0F - Mth.clamp(var10 - var9 / (2.0F + var11 / 4.0F), var10 * 0.2F, 20.0F) / 25.0F;
         int var12 = 0;

         for (EquipmentSlot var16 : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack var17 = var1.getItemBySlot(var16);

            for (Holder<Enchantment> var19 : var17.getEnchantments().keySet()) {
               int var20 = var17.getEnchantments().getLevel(var19);
               if (var19.is(Enchantments.PROTECTION)) {
                  var12 += var20;
               }

               if (var19.is(Enchantments.BLAST_PROTECTION)) {
                  var12 += var20 * 2;
               }
            }
         }

         var9 *= 1.0F - Math.clamp(var12, 0, 20) / 25.0F;
         if (var1.hasEffect(MobEffects.RESISTANCE)) {
            var9 *= Math.max(0.0F, 1.0F - (var1.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 0.2F);
         }

         return Math.max(0.0F, var9);
      } else {
         return 0.0F;
      }
   }

   public record PlacementTarget(BlockPos support, Direction side, Vec3 aim) {
   }

   public record RemovedBlockView(List<BlockPos> removed) implements BlockGetter {
      public FluidState getFluidState(BlockPos var1) {
         return this.getBlockState(var1).getFluidState();
      }

      public int getMinY() {
         return MinecraftAccess.mc.level.getMinY();
      }

      public int getHeight() {
         return MinecraftAccess.mc.level.getHeight();
      }

      public BlockEntity getBlockEntity(BlockPos var1) {
         return this.removed.contains(var1) ? null : MinecraftAccess.mc.level.getBlockEntity(var1);
      }

      public BlockState getBlockState(BlockPos var1) {
         return this.removed.contains(var1) ? Blocks.AIR.defaultBlockState() : MinecraftAccess.mc.level.getBlockState(var1);
      }
   }
}
