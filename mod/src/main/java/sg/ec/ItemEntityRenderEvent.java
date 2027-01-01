package sg.ec;

import net.minecraft.client.renderer.entity.state.ItemEntityRenderState;

public class ItemEntityRenderEvent extends Event {
   private final ItemEntityRenderState itemEntityRenderState;
   private boolean physicsEnabled;
   private boolean shrinkEnabled;

   public ItemEntityRenderState getRenderState() {
      return this.itemEntityRenderState;
   }

   public boolean isShrinkEnabled() {
      return this.shrinkEnabled;
   }

   public void setPhysicsEnabled(boolean var1) {
      this.physicsEnabled = var1;
   }

   public void setShrinkEnabled(boolean var1) {
      this.shrinkEnabled = var1;
   }

   public ItemEntityRenderEvent(ItemEntityRenderState var1) {
      this.itemEntityRenderState = var1;
   }

   public boolean isPhysicsEnabled() {
      return this.physicsEnabled;
   }
}
