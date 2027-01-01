package sg.ec;

import net.minecraft.client.renderer.fog.FogData;
import org.joml.Vector4f;

public class FogColorEvent extends CancellableEvent {
   private final Vector4f vector4f;
   private final FogData fogData;
   private final int renderDistance;

   @Override
   public String toString() {
      return "EventFog(fogData=" + this.getFogData() + ", fogColor=" + this.getFogColor() + ", renderDistance=" + this.getRenderDistance() + ")";
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getRenderDistance();
      Object var3 = this.getFogData();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getFogColor();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   public FogData getFogData() {
      return this.fogData;
   }

   public Vector4f getFogColor() {
      return this.vector4f;
   }

   public FogColorEvent(FogData var1, Vector4f var2, int var3) {
      this.fogData = var1;
      this.vector4f = var2;
      this.renderDistance = var3;
   }

   public int getRenderDistance() {
      return this.renderDistance;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof FogColorEvent;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof FogColorEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (this.getRenderDistance() != var2.getRenderDistance()) {
         return false;
      } else {
         Object var3 = this.getFogData();
         Object var4 = var2.getFogData();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getFogColor();
            Object var6 = var2.getFogColor();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }
}
