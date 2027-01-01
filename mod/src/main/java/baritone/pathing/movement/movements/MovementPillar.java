package baritone.pathing.movement.movements;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.pathing.movement.MovementStatus;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.VecUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.Movement;
import baritone.pathing.movement.MovementHelper;
import baritone.pathing.movement.MovementState;
import baritone.utils.BlockStateInterface;
import com.google.common.collect.ImmutableSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.phys.Vec3;

public class MovementPillar extends Movement {
   @Override
   protected Set<BetterBlockPos> calculateValidPositions() {
      return ImmutableSet.of(this.src, this.dest);
   }

   @Override
   protected boolean prepared(MovementState var1) {
      if (this.ctx.playerFeet().equals(this.src) || this.ctx.playerFeet().equals(this.src.below())) {
         Block var2 = BlockStateInterface.getBlock(this.ctx, this.src.below());
         if (var2 == Blocks.LADDER || var2 == Blocks.VINE) {
            var1.setInput(Input.SNEAK, true);
         }
      }

      return MovementHelper.isWater(this.ctx, this.dest.above()) ? true : super.prepared(var1);
   }

   public static boolean hasAgainst(CalculationContext var0, int var1, int var2, int var3) {
      return MovementHelper.isBlockNormalCube(var0.get(var1 + 1, var2, var3))
         || MovementHelper.isBlockNormalCube(var0.get(var1 - 1, var2, var3))
         || MovementHelper.isBlockNormalCube(var0.get(var1, var2, var3 + 1))
         || MovementHelper.isBlockNormalCube(var0.get(var1, var2, var3 - 1));
   }

   public static double cost(CalculationContext var0, int var1, int var2, int var3) {
      BlockState var4 = var0.get(var1, var2, var3);
      Block var5 = var4.getBlock();
      boolean var6 = var5 == Blocks.LADDER || var5 == Blocks.VINE;
      BlockState var7 = var0.get(var1, var2 - 1, var3);
      if (!var6) {
         if (var7.getBlock() == Blocks.LADDER || var7.getBlock() == Blocks.VINE) {
            return 1000000.0;
         }

         if (var7.getBlock() instanceof SlabBlock && var7.getValue(SlabBlock.TYPE) == SlabType.BOTTOM) {
            return 1000000.0;
         }
      }

      if (var5 == Blocks.VINE && !hasAgainst(var0, var1, var2, var3)) {
         return 1000000.0;
      }

      BlockState var8 = var0.get(var1, var2 + 2, var3);
      Block var9 = var8.getBlock();
      if (var9 instanceof FenceGateBlock) {
         return 1000000.0;
      }

      BlockState var10 = null;
      if (MovementHelper.isWater(var8) && MovementHelper.isWater(var4)) {
         var10 = var0.get(var1, var2 + 1, var3);
         if (MovementHelper.isWater(var10)) {
            return 8.51063829787234;
         }
      }

      double var11 = 0.0;
      if (!var6) {
         var11 = var0.costOfPlacingAt(var1, var2, var3, var4);
         if (var11 >= 1000000.0) {
            return 1000000.0;
         }

         if (var7.getBlock() instanceof AirBlock) {
            var11 += 0.1;
         }
      }

      if (MovementHelper.isLiquid(var4) && !MovementHelper.canPlaceAgainst(var0.bsi, var1, var2 - 1, var3, var7)
         || MovementHelper.isLiquid(var7) && var0.assumeWalkOnWater) {
         return 1000000.0;
      }

      if ((var5 == Blocks.LILY_PAD || var5 instanceof CarpetBlock) && !var7.getFluidState().isEmpty()) {
         return 1000000.0;
      }

      double var13 = MovementHelper.getMiningDurationTicks(var0, var1, var2 + 2, var3, var8, true);
      if (var13 >= 1000000.0) {
         return 1000000.0;
      }

      if (var13 != 0.0) {
         if (var9 != Blocks.LADDER && var9 != Blocks.VINE) {
            BlockState var15 = var0.get(var1, var2 + 3, var3);
            if (var15.getBlock() instanceof FallingBlock) {
               if (var10 == null) {
                  var10 = var0.get(var1, var2 + 1, var3);
               }

               if (!(var9 instanceof FallingBlock) || !(var10.getBlock() instanceof FallingBlock)) {
                  return 1000000.0;
               }
            }
         } else {
            var13 = 0.0;
         }
      }

      return var6 ? 8.51063829787234 + var13 * 5.0 : JUMP_ONE_BLOCK_COST + var11 + var0.jumpPenalty + var13;
   }

   public static BlockPos getAgainst(CalculationContext var0, BetterBlockPos var1) {
      if (MovementHelper.isBlockNormalCube(var0.get(var1.north()))) {
         return var1.north();
      } else if (MovementHelper.isBlockNormalCube(var0.get(var1.south()))) {
         return var1.south();
      } else if (MovementHelper.isBlockNormalCube(var0.get(var1.east()))) {
         return var1.east();
      } else {
         return MovementHelper.isBlockNormalCube(var0.get(var1.west())) ? var1.west() : null;
      }
   }

   @Override
   public MovementState updateState(MovementState var1) {
      super.updateState(var1);
      if (var1.getStatus() != MovementStatus.RUNNING) {
         return var1;
      }

      if (this.ctx.playerFeet().y < this.src.y) {
         return var1.setStatus(MovementStatus.UNREACHABLE);
      }

      BlockState var2 = BlockStateInterface.get(this.ctx, this.src);
      if (MovementHelper.isWater(var2) && MovementHelper.isWater(this.ctx, this.dest)) {
         var1.setTarget(
            new MovementState.MovementTarget(
               RotationUtils.calcRotationFromVec3d(this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.dest), this.ctx.playerRotations()), false
            )
         );
         Vec3 var3 = VecUtils.getBlockPosCenter(this.dest);
         if (Math.abs(this.ctx.player().position().x - var3.x) > 0.2 || Math.abs(this.ctx.player().position().z - var3.z) > 0.2) {
            var1.setInput(Input.MOVE_FORWARD, true);
         }

         return this.ctx.playerFeet().equals(this.dest) ? var1.setStatus(MovementStatus.SUCCESS) : var1;
      } else {
         boolean var3_2 = var2.getBlock() == Blocks.LADDER || var2.getBlock() == Blocks.VINE;
         boolean var4 = var2.getBlock() == Blocks.VINE;
         Rotation var5 = RotationUtils.calcRotationFromVec3d(
            this.ctx.playerHead(), VecUtils.getBlockPosCenter(this.positionToPlace), this.ctx.playerRotations()
         );
         if (!var3_2) {
            var1.setTarget(new MovementState.MovementTarget(this.ctx.playerRotations().withPitch(var5.getPitch()), true));
         }

         boolean var6 = MovementHelper.canWalkOn(this.ctx, this.src) || var3_2;
         if (var3_2) {
            BlockPos var7 = var4
               ? getAgainst(new CalculationContext(this.baritone), this.src)
               : this.src.relative(((Direction)var2.getValue(LadderBlock.FACING)).getOpposite());
            if (var7 == null) {
               this.logDirect("Unable to climb vines. Consider disabling allowVines.");
               return var1.setStatus(MovementStatus.UNREACHABLE);
            }

            if (!this.ctx.playerFeet().equals(var7.above()) && !this.ctx.playerFeet().equals(this.dest)) {
               if (MovementHelper.isBottomSlab(BlockStateInterface.get(this.ctx, this.src.below()))) {
                  var1.setInput(Input.JUMP, true);
               }

               MovementHelper.moveTowards(this.ctx, var1, var7);
               return var1;
            } else {
               return var1.setStatus(MovementStatus.SUCCESS);
            }
         } else {
            if (!((Baritone)this.baritone).getInventoryBehavior().selectThrowawayForLocation(true, this.src.x, this.src.y, this.src.z)) {
               return var1.setStatus(MovementStatus.UNREACHABLE);
            }

            var1.setInput(Input.SNEAK, this.ctx.player().position().y > this.dest.getY() || this.ctx.player().position().y < this.src.getY() + 0.2);
            double var7_2 = this.ctx.player().position().x - (this.dest.getX() + 0.5);
            double var9 = this.ctx.player().position().z - (this.dest.getZ() + 0.5);
            double var11 = Math.sqrt(var7_2 * var7_2 + var9 * var9);
            double var13 = Math.sqrt(
               this.ctx.player().getDeltaMovement().x * this.ctx.player().getDeltaMovement().x
                  + this.ctx.player().getDeltaMovement().z * this.ctx.player().getDeltaMovement().z
            );
            if (var11 > 0.17) {
               var1.setInput(Input.MOVE_FORWARD, true);
               var1.setTarget(new MovementState.MovementTarget(var5, true));
            } else if (var13 < 0.05) {
               var1.setInput(Input.JUMP, this.ctx.player().position().y < this.dest.getY());
            }

            if (!var6) {
               BlockState var15 = BlockStateInterface.get(this.ctx, this.src);
               Block var16 = var15.getBlock();
               if (!(var16 instanceof AirBlock) && !var15.canBeReplaced()) {
                  RotationUtils.reachable(this.ctx, this.src, this.ctx.playerController().getBlockReachDistance())
                     .map(var0 -> new MovementState.MovementTarget(var0, true))
                     .ifPresent(var1::setTarget);
                  var1.setInput(Input.JUMP, false);
                  var1.setInput(Input.CLICK_LEFT, true);
                  var6 = false;
               } else if (this.ctx.player().isCrouching()
                  && (this.ctx.isLookingAt(this.src.below()) || this.ctx.isLookingAt(this.src))
                  && this.ctx.player().position().y > this.dest.getY() + 0.1) {
                  var1.setInput(Input.CLICK_RIGHT, true);
               }
            }

            return this.ctx.playerFeet().equals(this.dest) && var6 ? var1.setStatus(MovementStatus.SUCCESS) : var1;
         }
      }
   }

   @Override
   public double calculateCost(CalculationContext var1) {
      return cost(var1, this.src.x, this.src.y, this.src.z);
   }

   public MovementPillar(IBaritone var1, BetterBlockPos var2, BetterBlockPos var3) {
      super(var1, var2, var3, new BetterBlockPos[]{var2.above(2)}, var2);
   }
}
