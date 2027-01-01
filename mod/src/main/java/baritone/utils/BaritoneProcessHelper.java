package baritone.utils;

import baritone.Baritone;
import baritone.api.process.IBaritoneProcess;
import baritone.api.utils.Helper;
import baritone.api.utils.IPlayerContext;

public abstract class BaritoneProcessHelper implements Helper, IBaritoneProcess {
   protected final Baritone baritone;
   protected final IPlayerContext ctx;

   @Override
   public boolean isTemporary() {
      return false;
   }

   public BaritoneProcessHelper(Baritone var1) {
      this.baritone = var1;
      this.ctx = var1.getPlayerContext();
   }
}
