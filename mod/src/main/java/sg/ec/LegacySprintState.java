package sg.ec;

import java.util.function.BooleanSupplier;

public final class LegacySprintState {
   private boolean resolved;
   private boolean active;
   private boolean cachedSprinting;

   public void beginTick(boolean var1) {
      this.active = var1;
      this.resolved = false;
   }

   public void endTick() {
      this.active = false;
      this.resolved = false;
   }

   public boolean resolveSprinting(boolean var1, BooleanSupplier var2) {
      if (!this.active) {
         return var1;
      }

      if (!this.resolved) {
         this.resolved = true;
         this.cachedSprinting = var1;
         this.cachedSprinting = var2.getAsBoolean();
      }

      return this.cachedSprinting;
   }
}
