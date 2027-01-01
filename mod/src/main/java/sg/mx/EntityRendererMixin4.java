package sg.mx;

import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.ChatNameHighlighter;

@Mixin(EntityRenderer.class)
public class EntityRendererMixin4 {
   @Inject(method = "getNameTag", at = @At("RETURN"), cancellable = true)
   private void protectNameTag(Entity var1, CallbackInfoReturnable<Component> var2) {
      var2.setReturnValue(ChatNameHighlighter.replaceNameInText((Component)var2.getReturnValue()));
   }
}
