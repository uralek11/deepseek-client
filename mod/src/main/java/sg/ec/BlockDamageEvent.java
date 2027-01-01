package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockDamageEvent extends Event {
   private final BlockState blockState;
   private final BlockDamageEvent.DamagePhase damagePhase;
   private final BlockPos pos;

   public BlockState getBlockState() {
      return this.blockState;
   }

   public BlockDamageEvent(BlockState var1, BlockPos var2, BlockDamageEvent.DamagePhase var3) {
      this.blockState = var1;
      this.pos = var2;
      this.damagePhase = var3;
   }

   public BlockPos getPos() {
      return this.pos;
   }

   public BlockDamageEvent.DamagePhase getPhase() {
      return this.damagePhase;
   }

   public enum DamagePhase {
      START,
      STOP;
   }
}
