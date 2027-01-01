package baritone.pathing.precompute;

import baritone.pathing.movement.MovementHelper;
import baritone.utils.BlockStateInterface;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class PrecomputedData {
   private final int[] data = new int[Block.BLOCK_STATE_REGISTRY.size()];
   private static final int COMPLETED_MASK = 1;
   private static final int CAN_WALK_ON_MASK = 2;
   private static final int CAN_WALK_ON_SPECIAL_MASK = 4;
   private static final int CAN_WALK_THROUGH_MASK = 8;
   private static final int CAN_WALK_THROUGH_SPECIAL_MASK = 16;
   private static final int FULLY_PASSABLE_MASK = 32;
   private static final int FULLY_PASSABLE_SPECIAL_MASK = 64;

   private int fillData(int var1, BlockState var2) {
      int var3 = 0;
      Ternary var4 = MovementHelper.canWalkOnBlockState(var2);
      if (var4 == Ternary.YES) {
         var3 |= 2;
      }

      if (var4 == Ternary.MAYBE) {
         var3 |= 4;
      }

      Ternary var5 = MovementHelper.canWalkThroughBlockState(var2);
      if (var5 == Ternary.YES) {
         var3 |= 8;
      }

      if (var5 == Ternary.MAYBE) {
         var3 |= 16;
      }

      Ternary var6 = MovementHelper.fullyPassableBlockState(var2);
      if (var6 == Ternary.YES) {
         var3 |= 32;
      }

      if (var6 == Ternary.MAYBE) {
         var3 |= 64;
      }

      var3 |= 1;
      this.data[var1] = var3;
      return var3;
   }

   public boolean canWalkThrough(BlockStateInterface var1, int var2, int var3, int var4, BlockState var5) {
      int var6 = Block.BLOCK_STATE_REGISTRY.getId(var5);
      int var7 = this.data[var6];
      if ((var7 & 1) == 0) {
         var7 = this.fillData(var6, var5);
      }

      return (var7 & 16) != 0 ? MovementHelper.canWalkThroughPosition(var1, var2, var3, var4, var5) : (var7 & 8) != 0;
   }

   public boolean fullyPassable(BlockStateInterface var1, int var2, int var3, int var4, BlockState var5) {
      int var6 = Block.BLOCK_STATE_REGISTRY.getId(var5);
      int var7 = this.data[var6];
      if ((var7 & 1) == 0) {
         var7 = this.fillData(var6, var5);
      }

      return (var7 & 64) != 0 ? MovementHelper.fullyPassablePosition(var1, var2, var3, var4, var5) : (var7 & 32) != 0;
   }

   public boolean canWalkOn(BlockStateInterface var1, int var2, int var3, int var4, BlockState var5) {
      int var6 = Block.BLOCK_STATE_REGISTRY.getId(var5);
      int var7 = this.data[var6];
      if ((var7 & 1) == 0) {
         var7 = this.fillData(var6, var5);
      }

      return (var7 & 4) != 0 ? MovementHelper.canWalkOnPosition(var1, var2, var3, var4, var5) : (var7 & 2) != 0;
   }
}
