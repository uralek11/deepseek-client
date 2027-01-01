package sg.ec;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.ConfirmScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import sg.mx.PauseScreenMixin;

public class AntiLeaveInPvP extends Module {
   private static final String CONFIRM_EXIT_PVP_MODE = "У вас активен PvP режим. Вы уверены, что хотите выйти?";
   private static final String ANTILEAVEINPVP = "AntiLeaveInPvP";
   private static final String EXIT = "Выйти";
   private static final String SERVER_DISCONNECT = "Выход из сервера";
   private static boolean exitConfirmed;
   private static final String CONFIRM_DISCONNECT_PVP = "Запрашивает подтверждение перед выходом с сервера в PvP режиме";

   private static boolean shouldConfirmExit(Minecraft var0) {
      AntiLeaveInPvP var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AntiLeaveInPvP.class);
      return var1 != null
         && var1.isEnabled()
         && PvpTimerTracker.isPvpActive()
         && var0.player != null
         && var0.level != null
         && !var0.isLocalServer()
         && var0.gui.screen() instanceof PauseScreen;
   }

   public AntiLeaveInPvP() {
      super(ANTILEAVEINPVP, CONFIRM_DISCONNECT_PVP, Category.Player);
   }

   public static boolean shouldConfirmExit(Minecraft var0, Component var1) {
      if (!exitConfirmed && shouldConfirmExit(var0)) {
         Screen var2 = var0.gui.screen();
         var0.gui.setScreen(new ConfirmScreen(var3 -> {
            if (var3) {
               exitConfirmed = true;
               var0.disconnectFromWorld(var1);
            } else {
               var0.gui.setScreen(var2);
               shouldConfirmExit(var2);
            }
         }, Component.literal(SERVER_DISCONNECT), Component.literal(CONFIRM_EXIT_PVP_MODE), Component.literal(EXIT), CommonComponents.GUI_CANCEL));
         return true;
      } else {
         exitConfirmed = false;
         return false;
      }
   }

   private static void shouldConfirmExit(Screen var0) {
      if (var0 instanceof PauseScreen var1) {
         Button var2 = ((PauseScreenMixin)var1).getDisconnectButton();
         if (var2 != null) {
            var2.active = true;
         }
      }
   }
}
