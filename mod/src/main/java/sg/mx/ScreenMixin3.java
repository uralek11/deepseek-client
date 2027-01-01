package sg.mx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.Action;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ChatCommandDispatcher;
import sg.ec.CommandClickEvent;

@Mixin(Screen.class)
public abstract class ScreenMixin3 {
   @Inject(method = "defaultHandleGameClickEvent", at = @At("HEAD"), cancellable = true)
   private static void runClientClickEvent(ClickEvent var0, Minecraft var1, @Nullable Screen var2, CallbackInfo var3) {
      if (var0 instanceof CommandClickEvent var8) {
         if (var8.action() == Action.RUN_COMMAND) {
            ChatCommandDispatcher.executeCommand(var8.getValue(), false);
         }

         var3.cancel();
      } else {
         if (var0 instanceof RunCommand var4) {
            String var10000 = var4.command();

            try {
               String var9 = var10000;
            } catch (Throwable var7) {
               throw new MatchException(var7.toString(), var7);
            }

            String var6 = var10000;
            String var5 = var6;
            if (ChatCommandDispatcher.executeCommand(var5, true)) {
               var3.cancel();
            }
         }
      }
   }
}
