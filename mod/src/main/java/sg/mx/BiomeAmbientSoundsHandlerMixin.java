package sg.mx;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.resources.sounds.BiomeAmbientSoundsHandler;
import net.minecraft.world.attribute.AmbientSounds;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import sg.ec.AmbientSoundEvent;
import sg.ec.EventBus;

@Mixin(BiomeAmbientSoundsHandler.class)
public class BiomeAmbientSoundsHandlerMixin {
   @ModifyExpressionValue(
      method = "tick",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/attribute/EnvironmentAttributeSystem;getValue(Lnet/minecraft/world/attribute/EnvironmentAttribute;Lnet/minecraft/world/phys/Vec3;)Ljava/lang/Object;"
      )
   )
   private Object dispatchAmbientSounds(Object var1) {
      if (var1 instanceof AmbientSounds var2) {
         AmbientSoundEvent var3 = new AmbientSoundEvent(var2);
         EventBus.post(var3);
         return var3.getAmbientSounds();
      } else {
         return var1;
      }
   }
}
