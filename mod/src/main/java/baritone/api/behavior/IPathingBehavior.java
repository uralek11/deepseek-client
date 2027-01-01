package baritone.api.behavior;

import baritone.api.pathing.calc.IPath;
import baritone.api.pathing.calc.IPathFinder;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.path.IPathExecutor;
import java.util.Optional;

public interface IPathingBehavior extends IBehavior {
   Optional<Double> estimatedTicksToGoal();

   default Optional<Double> ticksRemainingInSegment(boolean var1) {
      IPathExecutor var2 = this.getCurrent();
      if (var2 == null) {
         return Optional.empty();
      }

      int var3 = var1 ? var2.getPosition() : var2.getPosition() + 1;
      return Optional.of(var2.getPath().ticksRemainingFrom(var3));
   }

   IPathExecutor getCurrent();

   default boolean hasPath() {
      return this.getCurrent() != null;
   }

   default Optional<Double> ticksRemainingInSegment() {
      return this.ticksRemainingInSegment(true);
   }

   boolean cancelEverything();

   void forceCancel();

   boolean isPathing();

   Optional<? extends IPathFinder> getInProgress();

   default Optional<IPath> getPath() {
      return Optional.ofNullable(this.getCurrent()).map(IPathExecutor::getPath);
   }

   IPathExecutor getNext();

   Goal getGoal();
}
