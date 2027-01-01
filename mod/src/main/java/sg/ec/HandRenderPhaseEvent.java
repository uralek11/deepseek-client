package sg.ec;


public class HandRenderPhaseEvent extends CancellableEvent {
   private float partialTick;

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof HandRenderPhaseEvent var2)) {
         return false;
      } else {
         return !var2.canEqual(this) ? false : Float.compare(this.getPartialTick(), var2.getPartialTick()) == 0;
      }
   }

   @Override
   public String toString() {
      return "EventHandsRender(partialTick=" + this.getPartialTick() + ")";
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      return var2 * 59 + Float.floatToIntBits(this.getPartialTick());
   }

   public HandRenderPhaseEvent(float var1) {
      this.partialTick = var1;
   }

   public void setPartialTick(float var1) {
      this.partialTick = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof HandRenderPhaseEvent;
   }

   public float getPartialTick() {
      return this.partialTick;
   }

   public static class PostHandRenderEvent extends HandRenderPhaseEvent {
      public PostHandRenderEvent(float var1) {
         super(var1);
      }
   }

   public static class PreHandRenderEvent extends HandRenderPhaseEvent {
      public PreHandRenderEvent(float var1) {
         super(var1);
      }
   }
}
