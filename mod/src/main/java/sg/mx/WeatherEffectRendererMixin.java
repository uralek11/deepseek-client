package sg.mx;

import net.minecraft.client.renderer.WeatherEffectRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(WeatherEffectRenderer.class)
public interface WeatherEffectRendererMixin {
   @Accessor("columnSizeX")
   float[] getColumnSizeX();

   @Accessor("columnSizeZ")
   float[] getColumnSizeZ();
}
