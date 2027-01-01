package baritone.utils.accessor;

import net.minecraft.core.BlockPos;

public interface IPlayerControllerMP {
   void setDestroyDelay(int var1);

   BlockPos getCurrentBlock();

   void setIsHittingBlock(boolean var1);

   boolean isHittingBlock();

   void callSyncCurrentPlayItem();
}
