package sg.ec;


public class MoveSpeedEvent extends Event {
   private final double speed;

   public double getSpeed() {
      return this.speed;
   }

   public MoveSpeedEvent(double var1) {
      this.speed = var1;
   }
}
