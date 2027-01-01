package sg.mx;

import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.DeathScreenEvent;
import sg.ec.EventBus;

@Mixin(DeathScreen.class)
public class DeathScreenMixin {
   @Inject(method = "<init>", at = @At("RETURN"))
   private void onDeathScreen(Component var1, boolean var2, LocalPlayer var3, CallbackInfo var4) {
      EventBus.post(new DeathScreenEvent());
   }
}
