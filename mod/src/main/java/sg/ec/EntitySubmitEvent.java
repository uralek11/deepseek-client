package sg.ec;

import net.minecraft.client.renderer.state.level.CameraRenderState;

public class EntitySubmitEvent extends Event {
   private final CameraRenderState cameraRenderState;
   private final boolean beginning;

   public EntitySubmitEvent(CameraRenderState var1, boolean var2) {
      this.cameraRenderState = var1;
      this.beginning = var2;
   }

   public boolean isBeginning() {
      return this.beginning;
   }

   public CameraRenderState getCameraRenderState() {
      return this.cameraRenderState;
   }
}
