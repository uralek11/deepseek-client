package baritone.utils;

import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;

public final class BlockStateInterfaceAccessWrapper implements BlockGetter {
   private final BlockStateInterface bsi;

   public FluidState getFluidState(BlockPos var1) {
      return this.getBlockState(var1).getFluidState();
   }

   public int getHeight() {
      return this.bsi.world.getHeight();
   }

   BlockStateInterfaceAccessWrapper(BlockStateInterface var1) {
      this.bsi = var1;
   }

   public int getMinY() {
      return this.bsi.world.getMinY();
   }

   public BlockState getBlockState(BlockPos var1) {
      return this.bsi.get0(var1.getX(), var1.getY(), var1.getZ());
   }

   @Nullable
   public BlockEntity getBlockEntity(BlockPos var1) {
      return null;
   }
}
