package baritone.api.pathing.calc;

import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.movement.IMovement;
import baritone.api.utils.BetterBlockPos;
import java.util.HashSet;
import java.util.List;

public interface IPath {
   default IPath cutoffAtLoadedChunks$A1(Object var1) {
      throw new UnsupportedOperationException();
   }

   int getNumNodesConsidered();

   Goal getGoal();

   default BetterBlockPos getDest() {
      List<BetterBlockPos> var1 = this.positions();
      return var1.get(var1.size() - 1);
   }

   default IPath postProcess() {
      throw new UnsupportedOperationException();
   }

   default void sanityCheck() {
      List<BetterBlockPos> var1 = this.positions();
      List<IMovement> var2 = this.movements();
      if (!this.getSrc().equals(var1.get(0))) {
         throw new IllegalStateException("Start node does not equal first path element");
      }

      if (!this.getDest().equals(var1.get(var1.size() - 1))) {
         throw new IllegalStateException("End node does not equal last path element");
      }

      if (var1.size() != var2.size() + 1) {
         throw new IllegalStateException("Size of path array is unexpected");
      }

      HashSet<BetterBlockPos> var3 = new HashSet<>();

      for (int var4 = 0; var4 < var1.size() - 1; var4++) {
         BetterBlockPos var5 = var1.get(var4);
         BetterBlockPos var6 = var1.get(var4 + 1);
         IMovement var7 = var2.get(var4);
         if (!var5.equals(var7.getSrc())) {
            throw new IllegalStateException("Path source is not equal to the movement source");
         }

         if (!var6.equals(var7.getDest())) {
            throw new IllegalStateException("Path destination is not equal to the movement destination");
         }

         if (var3.contains(var5)) {
            throw new IllegalStateException("Path doubles back on itself, making a loop");
         }

         var3.add(var5);
      }
   }

   List<BetterBlockPos> positions();

   default int length() {
      return this.positions().size();
   }

   default BetterBlockPos getSrc() {
      return this.positions().get(0);
   }

   default double ticksRemainingFrom(int var1) {
      double var2 = 0.0;
      List<IMovement> var4 = this.movements();

      for (int var5 = var1; var5 < var4.size(); var5++) {
         var2 += var4.get(var5).getCost();
      }

      return var2;
   }

   default IPath staticCutoff$A1(Goal var1) {
      throw new UnsupportedOperationException();
   }

   List<IMovement> movements();
}
