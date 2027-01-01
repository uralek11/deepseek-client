package baritone.api.process;

import baritone.api.pathing.goals.Goal;
import net.minecraft.core.BlockPos;

public interface IElytraProcess extends IBaritoneProcess {
   BlockPos currentDestination();

   void pathTo(BlockPos var1);

   void repackChunks();

   void pathTo(Goal var1);

   boolean isSafeToCancel();

   void resetState();

   boolean isLoaded();
}
