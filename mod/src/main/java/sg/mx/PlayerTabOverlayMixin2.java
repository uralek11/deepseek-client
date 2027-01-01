package sg.mx;

import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.ChatNameHighlighter;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin2 {
   @Inject(method = "getNameForDisplay", at = @At("RETURN"), cancellable = true)
   private void protectName(PlayerInfo var1, CallbackInfoReturnable<Component> var2) {
      var2.setReturnValue(ChatNameHighlighter.replaceNameInText((Component)var2.getReturnValue()));
   }

   @ModifyVariable(method = "setHeader", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private @Nullable Component protectHeader(@Nullable Component var1) {
      return ChatNameHighlighter.replaceNameInText(var1);
   }

   @ModifyVariable(method = "setFooter", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private @Nullable Component protectFooter(@Nullable Component var1) {
      return ChatNameHighlighter.replaceNameInText(var1);
   }
}
