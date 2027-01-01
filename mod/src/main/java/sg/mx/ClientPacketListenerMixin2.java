package sg.mx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ChatCommandDispatcher;
import sg.ec.CommandSafe;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin2 {
   @Inject(method = "sendChat", at = @At("HEAD"), cancellable = true)
   private void sendChatMessageHook(String var1, CallbackInfo var2) {
      if (ChatCommandDispatcher.executeCommand(var1, true)) {
         var2.cancel();
      } else {
         if (CommandSafe.matchesAny(Minecraft.getInstance(), var1)) {
            var2.cancel();
         }
      }
   }
}
