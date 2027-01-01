package sg.mx;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.LerpingBossEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ChatNameHighlighter;

@Mixin(BossHealthOverlay.class)
public class BossHealthOverlayMixin2 {
   @Inject(method = "extractRenderState", at = @At("HEAD"))
   private void protectBossNames(GuiGraphicsExtractor var1, CallbackInfo var2) {
      for (LerpingBossEvent var4 : ((BossHealthOverlayMixin)(Object) this).getEvents().values()) {
         var4.setName(ChatNameHighlighter.replaceNameInText(var4.getName()));
      }
   }
}
