package sg.mx;

import net.minecraft.client.OptionInstance;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;
import net.minecraft.client.renderer.state.level.WeatherRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.Ambience;
import sg.ec.EventBus;
import sg.ec.FogShader;
import sg.ec.NoRenderEvent;
import sg.ec.WeatherShader;

@Mixin(WeatherEffectRenderer.class)
public class WeatherEffectRendererMixin2 {
   private static final int CUSTOM_SNOW_RADIUS = 14;

   @Redirect(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getRainLevel(F)F"))
   private float forceGoodRainColumns(ClientLevel var1, float var2) {
      float var3 = var1.getRainLevel(var2);
      return Ambience.hasWeatherEffects() ? Math.max(var3, 1.0F) : var3;
   }

   @Redirect(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;"))
   private Object expandCustomSnowRadius(OptionInstance<?> var1) {
      Object var2 = var1.get();
      return Ambience.isWinterSnowEnabled() && var2 instanceof Integer var3 ? Math.max(var3, 14) : var2;
   }

   @Redirect(
      method = "extractRenderState",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/ClientLevel;getPrecipitationAt(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/biome/Biome$Precipitation;"
      )
   )
   private Precipitation forceGoodRainBiome(ClientLevel var1, BlockPos var2) {
      if (Ambience.isWinterSnowEnabled()) {
         return Precipitation.SNOW;
      } else {
         return Ambience.isRainWeather() ? Precipitation.RAIN : var1.getPrecipitationAt(var2);
      }
   }

   @Inject(method = "render", at = @At("HEAD"), cancellable = true)
   private void cancelRain(Vec3 var1, WeatherRenderState var2, CallbackInfo var3) {
      if (Ambience.isRainWeather()) {
         if (!var2.rainColumns.isEmpty()) {
            WeatherShader.applyWindSway().renderScreenOverlay();
         }

         WeatherShader.applyWindSway().applyWindSway((WeatherEffectRenderer)(Object) this, var1, var2);
         var3.cancel();
      } else if (Ambience.isWinterSnowEnabled()) {
         FogShader.writeVertex().writeVertex(var1, var2);
         var3.cancel();
      } else {
         NoRenderEvent var4 = new NoRenderEvent(NoRenderEvent.NoRenderType.RAIN);
         EventBus.post(var4);
         if (var4.isCancelled()) {
            var3.cancel();
         }
      }
   }
}
