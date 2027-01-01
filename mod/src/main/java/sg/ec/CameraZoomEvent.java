package sg.ec;

public class CameraZoomEvent extends Event {
   private double zoom;

   public CameraZoomEvent(double var1) {
      this.zoom = var1;
   }

   public void setZoom(double var1) {
      this.zoom = var1;
   }

   public double getZoom() {
      return this.zoom;
   }
}
