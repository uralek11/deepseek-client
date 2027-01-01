package sg.mx;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.NoRenderEvent;

@Mixin(Hud.class)
public class HudMixin4 {
   @Inject(method = "extractScoreboardSidebar", at = @At("HEAD"), cancellable = true)
   private void cancelScoreboard(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      NoRenderEvent var4 = new NoRenderEvent(NoRenderEvent.NoRenderType.SCOREBOARD);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var3.cancel();
      }
   }

   @Inject(method = "extractTitle", at = @At("HEAD"), cancellable = true)
   private void cancelTitle(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      NoRenderEvent var4 = new NoRenderEvent(NoRenderEvent.NoRenderType.TITLE);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var3.cancel();
      }
   }

   @Inject(method = "extractBossOverlay", at = @At("HEAD"), cancellable = true)
   private void cancelBossbar(GuiGraphicsExtractor var1, DeltaTracker var2, CallbackInfo var3) {
      NoRenderEvent var4 = new NoRenderEvent(NoRenderEvent.NoRenderType.BOSSBAR);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var3.cancel();
      }
   }
}
