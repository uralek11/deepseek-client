package sg.mx;

import net.minecraft.client.gui.Hud;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import sg.ec.ChatNameHighlighter;

@Mixin(Hud.class)
public class HudMixin {
   @ModifyVariable(method = "setTitle", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private Component protectTitle(Component var1) {
      return ChatNameHighlighter.replaceNameInText(var1);
   }

   @ModifyVariable(method = "setSubtitle", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private Component protectSubtitle(Component var1) {
      return ChatNameHighlighter.replaceNameInText(var1);
   }

   @ModifyVariable(method = "setOverlayMessage", at = @At("HEAD"), argsOnly = true, ordinal = 0)
   private Component protectOverlay(Component var1) {
      return ChatNameHighlighter.replaceNameInText(var1);
   }
}
