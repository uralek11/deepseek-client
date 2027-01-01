package sg.ec;

import net.minecraft.client.DeltaTracker;
import org.joml.Matrix4f;

public class WorldRenderEvent extends CancellableEvent {
   DeltaTracker deltaTracker;
   Matrix4f projectionMatrix;
   Matrix4f modelViewMatrix;

   @Override
   public String toString() {
      return "EventRender3D(tickCounter="
         + this.getDeltaTracker()
         + ", modelView="
         + this.getModelViewMatrix()
         + ", projection="
         + this.getProjectionMatrix()
         + ")";
   }

   public void setProjectionMatrix(Matrix4f var1) {
      this.projectionMatrix = var1;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof WorldRenderEvent;
   }

   public Matrix4f getProjectionMatrix() {
      return this.projectionMatrix;
   }

   public Matrix4f getModelViewMatrix() {
      return this.modelViewMatrix;
   }

   public WorldRenderEvent(DeltaTracker var1, Matrix4f var2, Matrix4f var3) {
      this.deltaTracker = var1;
      this.modelViewMatrix = var2;
      this.projectionMatrix = var3;
   }

   public void setDeltaTracker(DeltaTracker var1) {
      this.deltaTracker = var1;
   }

   public void setModelViewMatrix(Matrix4f var1) {
      this.modelViewMatrix = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getDeltaTracker();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getModelViewMatrix();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.getProjectionMatrix();
      return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
   }

   public DeltaTracker getDeltaTracker() {
      return this.deltaTracker;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof WorldRenderEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getDeltaTracker();
         Object var4 = var2.getDeltaTracker();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getModelViewMatrix();
            Object var6 = var2.getModelViewMatrix();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.getProjectionMatrix();
               Object var8 = var2.getProjectionMatrix();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }
}
