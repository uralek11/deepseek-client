package sg.mx;

import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.GuiItemAtlas.SlotView;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ItemIconRenderer;

@Mixin(GuiRenderer.class)
public final class GuiRendererMixin {
   @Inject(method = "submitBlitFromItemAtlas", at = @At("HEAD"), cancellable = true)
   private void callDeepSeekcapturecosmeticitem2(GuiItemRenderState var1, SlotView var2, CallbackInfo var3) {
      ItemIconRenderer.IconRenderParams var4 = ItemIconRenderer.takePendingBounds(var1.itemStackRenderState());
      if (var4 != null) {
         if (var4.captureTextureRegion(var2.textureView(), var2.u0(), var2.v0(), var2.u1(), var2.v1())) {
            var3.cancel();
         }
      }
   }
}
