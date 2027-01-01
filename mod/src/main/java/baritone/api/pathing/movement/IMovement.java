package baritone.api.pathing.movement;

import baritone.api.utils.BetterBlockPos;
import net.minecraft.core.BlockPos;

public interface IMovement {
   double getCost();

   BlockPos getDirection();

   BetterBlockPos getDest();

   void reset();

   MovementStatus update();

   void resetBlockCache();

   boolean calculatedWhileLoaded();

   BetterBlockPos getSrc();

   boolean safeToCancel();
}
