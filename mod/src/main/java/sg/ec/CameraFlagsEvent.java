package sg.ec;


public class CameraFlagsEvent extends CancellableEvent {
   private final boolean spectator;
   private boolean smartCullDisabled;

   public boolean isSpectator() {
      return this.spectator;
   }

   public void setSmartCullDisabled(boolean var1) {
      this.smartCullDisabled = var1;
   }

   public CameraFlagsEvent(boolean var1) {
      this.spectator = var1;
   }

   public boolean isSmartCullDisabled() {
      return this.smartCullDisabled;
   }
}
