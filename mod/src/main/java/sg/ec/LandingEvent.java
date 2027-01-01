package sg.ec;


public class LandingEvent extends CancellableEvent {
   private boolean landing;

   public LandingEvent(boolean var1) {
      this.landing = var1;
   }

   public boolean isLanding() {
      return this.landing;
   }

   public void setLanding(boolean var1) {
      this.landing = var1;
   }
}
