package sg.mx;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.MinecraftAccess;

@Mixin(KeyMapping.class)
public class KeyMappingMixin {
   @Inject(method = "isDown", at = @At("RETURN"), cancellable = true)
   private void callDeepSeeklegacysprintkey2(CallbackInfoReturnable<Boolean> var1) {
      if (MinecraftAccess.mc.player != null && (Object)this == MinecraftAccess.mc.options.keySprint) {
         var1.setReturnValue(((LocalPlayerMixin2)MinecraftAccess.mc.player).deepseek$invokeLegacySprintKey((Boolean)var1.getReturnValue()));
      }
   }
}
