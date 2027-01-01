package sg.mx;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.command.IBaritoneChatControl;
import baritone.api.event.events.ChatEvent;
import baritone.utils.accessor.IGuiScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin implements IGuiScreen {
   @Inject(method = "defaultHandleGameClickEvent", at = @At("HEAD"), cancellable = true)
   private static void handleCustomClickEvent(ClickEvent var0, Minecraft var1, Screen var2, CallbackInfo var3) {
      if (var0 != null) {
         if (var0 instanceof RunCommand var5) {
            String var10000 = var5.command();

            try {
               String var9 = var10000;
            } catch (Throwable var7) {
               throw new MatchException(var7.toString(), var7);
            }

            String var6 = var10000;
            String var4 = var6;
            if (var4.startsWith(IBaritoneChatControl.FORCE_COMMAND_PREFIX)) {
               IBaritone var8 = BaritoneAPI.getProvider().getPrimaryBaritone();
               if (var8 != null) {
                  var8.getGameEventHandler().onSendChatMessage(new ChatEvent(var4));
               }

               var3.cancel();
            }
         }
      }
   }
}
