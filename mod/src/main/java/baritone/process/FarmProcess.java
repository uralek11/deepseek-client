package baritone.process;

import baritone.Baritone;
import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalComposite;
import baritone.api.pathing.goals.GoalGetToBlock;
import baritone.api.process.IFarmProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.RayTraceUtils;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.MovementHelper;
import baritone.utils.BaritoneProcessHelper;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Plane;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.BambooStalkBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.CactusBlock;
import net.minecraft.world.level.block.CocoaBlock;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.NetherWartBlock;
import net.minecraft.world.level.block.SugarCaneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class FarmProcess extends BaritoneProcessHelper implements IFarmProcess {
   private boolean active;
   private List<BlockPos> locations;
   private int tickCount;
   private int range;
   private BlockPos center;
   private static final List<Item> FARMLAND_PLANTABLE = Arrays.asList(
      Items.BEETROOT_SEEDS, Items.MELON_SEEDS, Items.WHEAT_SEEDS, Items.PUMPKIN_SEEDS, Items.POTATO, Items.CARROT
   );
   private static final List<Item> PICKUP_DROPPED = Arrays.asList(
      Items.BEETROOT_SEEDS,
      Items.BEETROOT,
      Items.MELON_SEEDS,
      Items.MELON_SLICE,
      Blocks.MELON.asItem(),
      Items.WHEAT_SEEDS,
      Items.WHEAT,
      Items.PUMPKIN_SEEDS,
      Blocks.PUMPKIN.asItem(),
      Items.POTATO,
      Items.CARROT,
      Items.NETHER_WART,
      Items.COCOA_BEANS,
      Blocks.SUGAR_CANE.asItem(),
      Blocks.BAMBOO.asItem(),
      Blocks.CACTUS.asItem()
   );

   private boolean isBoneMeal(ItemStack var1) {
      return !var1.isEmpty() && var1.getItem().equals(Items.BONE_MEAL);
   }

   private boolean isCocoa(ItemStack var1) {
      return !var1.isEmpty() && var1.getItem().equals(Items.COCOA_BEANS);
   }

   public FarmProcess(Baritone var1) {
      super(var1);
   }

   @Override
   public String displayName0() {
      return "Farming";
   }

   private boolean isPlantable(ItemStack var1) {
      return FARMLAND_PLANTABLE.contains(var1.getItem());
   }

   private boolean readyForHarvest(Level var1, BlockPos var2, BlockState var3) {
      for (FarmProcess.Harvest var7 : FarmProcess.Harvest.values()) {
         if (var7.block == var3.getBlock()) {
            return var7.readyToHarvest(var1, var2, var3);
         }
      }

      return false;
   }

   @Override
   public PathingCommand onTick(boolean var1, boolean var2) {
      if (Baritone.settings().mineGoalUpdateInterval.value != 0 && this.tickCount++ % Baritone.settings().mineGoalUpdateInterval.value == 0) {
         ArrayList<Block> var3 = new ArrayList<>();

         for (FarmProcess.Harvest var7 : FarmProcess.Harvest.values()) {
            var3.add(var7.block);
         }

         if (Baritone.settings().replantCrops.value) {
            var3.add(Blocks.FARMLAND);
            var3.add(Blocks.JUNGLE_LOG);
            if (Baritone.settings().replantNetherWart.value) {
               var3.add(Blocks.SOUL_SAND);
            }
         }

         Baritone.getExecutor()
            .execute(
               () -> this.locations = BaritoneAPI.getProvider()
                  .getWorldScanner()
                  .scanChunkRadius(this.ctx, var3, Baritone.settings().farmMaxScanSize.value, 10, 10)
            );
      }

      if (this.locations == null) {
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      }

      List<BlockPos> var3_2 = new ArrayList<>();
      List<BlockPos> var4 = new ArrayList<>();
      List<BlockPos> var5 = new ArrayList<>();
      List<BlockPos> var6 = new ArrayList<>();
      List<BlockPos> var7_2 = new ArrayList<>();

      for (BlockPos var9_2 : this.locations) {
         if (this.range == 0 || !(var9_2.distSqr(this.center) > this.range * this.range)) {
            BlockState var10 = this.ctx.world().getBlockState(var9_2);
            boolean var11_2 = this.ctx.world().getBlockState(var9_2.above()).getBlock() instanceof AirBlock;
            if (var10.getBlock() == Blocks.FARMLAND) {
               if (var11_2) {
                  var4.add(var9_2);
               }
            } else if (var10.getBlock() == Blocks.SOUL_SAND) {
               if (var11_2) {
                  var6.add(var9_2);
               }
            } else if (var10.getBlock() == Blocks.JUNGLE_LOG) {
               for (Direction var13 : Plane.HORIZONTAL) {
                  if (this.ctx.world().getBlockState(var9_2.relative(var13)).getBlock() instanceof AirBlock) {
                     var7_2.add(var9_2);
                     break;
                  }
               }
            } else if (this.readyForHarvest(this.ctx.world(), var9_2, var10)) {
               var3_2.add(var9_2);
            } else if (var10.getBlock() instanceof BonemealableBlock) {
               BonemealableBlock var12_3 = (BonemealableBlock)var10.getBlock();
               if (var12_3.isValidBonemealTarget(this.ctx.world(), var9_2, var10)
                  && var12_3.isBonemealSuccess(this.ctx.world(), this.ctx.world().getRandom(), var9_2, var10)) {
                  var5.add(var9_2);
               }
            }
         }
      }

      this.baritone.getInputOverrideHandler().clearAllKeys();
      BetterBlockPos var8 = this.ctx.playerFeet();
      double var9 = this.ctx.playerController().getBlockReachDistance();

      for (BlockPos var12 : var3_2) {
         if (!(var8.distSqr(var12) > var9 * var9)) {
            Optional<Rotation> var13_2 = RotationUtils.reachable(this.ctx, var12);
            if (var13_2.isPresent() && var2) {
               this.baritone.getLookBehavior().updateTarget(var13_2.get(), true);
               MovementHelper.switchToBestToolFor(this.ctx, this.ctx.world().getBlockState(var12));
               if (this.ctx.isLookingAt(var12)) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_LEFT, true);
               }

               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
         }
      }

      ArrayList<BlockPos> var11 = new ArrayList<>(var4);
      var11.addAll(var6);

      for (BlockPos var13_3 : var11) {
         if (!(var8.distSqr(var13_3) > var9 * var9)) {
            boolean var14_2 = var6.contains(var13_3);
            Optional<Rotation> var15_2 = RotationUtils.reachableOffset(
               this.ctx, var13_3, new Vec3(var13_3.getX() + 0.5, var13_3.getY() + 1, var13_3.getZ() + 0.5), var9, false
            );
            if (var15_2.isPresent() && var2 && this.baritone.getInventoryBehavior().throwaway(true, var14_2 ? this::isNetherWart : this::isPlantable)) {
               HitResult var16 = RayTraceUtils.rayTraceTowards(this.ctx.player(), var15_2.get(), var9);
               if (var16 instanceof BlockHitResult && ((BlockHitResult)var16).getDirection() == Direction.UP) {
                  this.baritone.getLookBehavior().updateTarget(var15_2.get(), true);
                  if (this.ctx.isLookingAt(var13_3)) {
                     this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
                  }

                  return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
               }
            }
         }
      }

      for (BlockPos var13_3 : var7_2) {
         if (!(var8.distSqr(var13_3) > var9 * var9)) {
            for (Direction var15_3 : Plane.HORIZONTAL) {
               if (this.ctx.world().getBlockState(var13_3.relative(var15_3)).getBlock() instanceof AirBlock) {
                  Vec3 var16_3 = Vec3.atCenterOf(var13_3).add(Vec3.atLowerCornerOf(var15_3.getUnitVec3i()).scale(0.5));
                  Optional<Rotation> var17 = RotationUtils.reachableOffset(this.ctx, var13_3, var16_3, var9, false);
                  if (var17.isPresent() && var2 && this.baritone.getInventoryBehavior().throwaway(true, this::isCocoa)) {
                     HitResult var18 = RayTraceUtils.rayTraceTowards(this.ctx.player(), var17.get(), var9);
                     if (var18 instanceof BlockHitResult && ((BlockHitResult)var18).getDirection() == var15_3) {
                        this.baritone.getLookBehavior().updateTarget(var17.get(), true);
                        if (this.ctx.isLookingAt(var13_3)) {
                           this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
                        }

                        return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
                     }
                  }
               }
            }
         }
      }

      for (BlockPos var13_3 : var5) {
         if (!(var8.distSqr(var13_3) > var9 * var9)) {
            Optional<Rotation> var14_3 = RotationUtils.reachable(this.ctx, var13_3);
            if (var14_3.isPresent() && var2 && this.baritone.getInventoryBehavior().throwaway(true, this::isBoneMeal)) {
               this.baritone.getLookBehavior().updateTarget(var14_3.get(), true);
               if (this.ctx.isLookingAt(var13_3)) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.CLICK_RIGHT, true);
               }

               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }
         }
      }

      if (var1) {
         this.logDirect("Farm failed");
         if (Baritone.settings().notificationOnFarmFail.value) {
            this.logNotification("Farm failed", true);
         }

         this.onLostControl();
         return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
      } else {
         List<Goal> var12_2 = new ArrayList<>();

         for (BlockPos var14 : var3_2) {
            var12_2.add(new BuilderProcess.GoalBreak(var14));
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, this::isPlantable)) {
            for (BlockPos var14 : var4) {
               var12_2.add(new GoalBlock(var14.above()));
            }
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, this::isNetherWart)) {
            for (BlockPos var14 : var6) {
               var12_2.add(new GoalBlock(var14.above()));
            }
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, this::isCocoa)) {
            for (BlockPos var14 : var7_2) {
               for (Direction var16_2 : Plane.HORIZONTAL) {
                  if (this.ctx.world().getBlockState(var14.relative(var16_2)).getBlock() instanceof AirBlock) {
                     var12_2.add(new GoalGetToBlock(var14.relative(var16_2)));
                  }
               }
            }
         }

         if (this.baritone.getInventoryBehavior().throwaway(false, this::isBoneMeal)) {
            for (BlockPos var14 : var5) {
               var12_2.add(new GoalBlock(var14));
            }
         }

         for (Entity var14_4 : this.ctx.entities()) {
            if (var14_4 instanceof ItemEntity && var14_4.onGround()) {
               ItemEntity var15 = (ItemEntity)var14_4;
               if (PICKUP_DROPPED.contains(var15.getItem().getItem())) {
                  var12_2.add(new GoalBlock(new BetterBlockPos(var14_4.position().x, var14_4.position().y + 0.1, var14_4.position().z)));
               }
            }
         }

         if (var12_2.isEmpty()) {
            this.logDirect("Farm failed");
            if (Baritone.settings().notificationOnFarmFail.value) {
               this.logNotification("Farm failed", true);
            }

            this.onLostControl();
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         } else {
            return new PathingCommand(new GoalComposite(var12_2.toArray(new Goal[0])), PathingCommandType.SET_GOAL_AND_PATH);
         }
      }
   }

   @Override
   public void farm(int var1, BlockPos var2) {
      if (var2 == null) {
         this.center = this.baritone.getPlayerContext().playerFeet();
      } else {
         this.center = var2;
      }

      this.range = var1;
      this.active = true;
      this.locations = null;
   }

   @Override
   public boolean isActive() {
      return this.active;
   }

   private boolean isNetherWart(ItemStack var1) {
      return !var1.isEmpty() && var1.getItem().equals(Items.NETHER_WART);
   }

   @Override
   public void onLostControl() {
      this.active = false;
   }

   private enum Harvest {
      WHEAT((CropBlock)Blocks.WHEAT),
      CARROTS((CropBlock)Blocks.CARROTS),
      POTATOES((CropBlock)Blocks.POTATOES),
      BEETROOT((CropBlock)Blocks.BEETROOTS),
      PUMPKIN(Blocks.PUMPKIN, var0 -> true),
      MELON(Blocks.MELON, var0 -> true),
      NETHERWART(Blocks.NETHER_WART, var0 -> (Integer)var0.getValue(NetherWartBlock.AGE) >= 3),
      COCOA(Blocks.COCOA, var0 -> (Integer)var0.getValue(CocoaBlock.AGE) >= 2),
      SUGARCANE(Blocks.SUGAR_CANE, null) {
         @Override
         public boolean readyToHarvest(Level var1, BlockPos var2, BlockState var3) {
            return Baritone.settings().replantCrops.value ? var1.getBlockState(var2.below()).getBlock() instanceof SugarCaneBlock : true;
         }
      },
      BAMBOO(Blocks.BAMBOO, null) {
         @Override
         public boolean readyToHarvest(Level var1, BlockPos var2, BlockState var3) {
            return Baritone.settings().replantCrops.value ? var1.getBlockState(var2.below()).getBlock() instanceof BambooStalkBlock : true;
         }
      },
      CACTUS(Blocks.CACTUS, null) {
         @Override
         public boolean readyToHarvest(Level var1, BlockPos var2, BlockState var3) {
            return Baritone.settings().replantCrops.value ? var1.getBlockState(var2.below()).getBlock() instanceof CactusBlock : true;
         }
      };

      public final Block block;
      public final Predicate<BlockState> readyToHarvest;

      Harvest(CropBlock var3) {
         this(var3, var3::isMaxAge);
      }

      Harvest(Block var3, Predicate<BlockState> var4) {
         this.block = var3;
         this.readyToHarvest = var4;
      }

      public boolean readyToHarvest(Level var1, BlockPos var2, BlockState var3) {
         return this.readyToHarvest.test(var3);
      }
   }
}
