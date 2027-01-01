package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GameRenderer.class)
public interface GameRendererMixin2 {
   @Invoker("bobHurt")
   void invokeBobHurt(CameraRenderState var1, PoseStack var2);

   @Invoker("bobView")
   void invokeBobView(CameraRenderState var1, PoseStack var2);
}
