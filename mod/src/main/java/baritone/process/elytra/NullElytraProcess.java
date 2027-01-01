package baritone.process.elytra;

import baritone.Baritone;
import baritone.api.pathing.goals.Goal;
import baritone.api.process.IElytraProcess;
import baritone.api.process.PathingCommand;
import baritone.utils.BaritoneProcessHelper;
import net.minecraft.core.BlockPos;

public final class NullElytraProcess extends BaritoneProcessHelper implements IElytraProcess {
   @Override
   public PathingCommand onTick(boolean var1, boolean var2) {
      throw new UnsupportedOperationException("Called onTick on NullElytraProcess");
   }

   @Override
   public boolean isActive() {
      return false;
   }

   @Override
   public void repackChunks() {
      throw new UnsupportedOperationException("Called repackChunks() on NullElytraBehavior");
   }

   @Override
   public boolean isSafeToCancel() {
      return true;
   }

   @Override
   public void pathTo(BlockPos var1) {
      throw new UnsupportedOperationException("Called pathTo() on NullElytraBehavior");
   }

   @Override
   public void pathTo(Goal var1) {
      throw new UnsupportedOperationException("Called pathTo() on NullElytraBehavior");
   }

   @Override
   public String displayName0() {
      return "NullElytraProcess";
   }

   @Override
   public boolean isLoaded() {
      return false;
   }

   @Override
   public BlockPos currentDestination() {
      return null;
   }

   @Override
   public void onLostControl() {
   }

   public NullElytraProcess(Baritone var1) {
      super(var1);
   }

   @Override
   public void resetState() {
   }
}
