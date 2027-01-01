package sg.mx;

import baritone.utils.accessor.IRenderType;
import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RenderType.class)
public abstract class RenderTypeMixin implements IRenderType {
   @Shadow
   static RenderType create(String var0, RenderSetup var1) {
      return null;
   }

   @Override
   public RenderType createRenderType(String var1, RenderSetup var2) {
      return create(var1, var2);
   }
}
