package baritone.api.process;

public interface IBaritoneProcess {
   double DEFAULT_PRIORITY = -1.0;

   boolean isTemporary();

   default double priority() {
      return -1.0;
   }

   PathingCommand onTick(boolean var1, boolean var2);

   default String displayName() {
      return !this.isActive() ? "INACTIVE" : this.displayName0();
   }

   String displayName0();

   boolean isActive();

   void onLostControl();
}
