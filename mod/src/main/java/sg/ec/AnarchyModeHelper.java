package sg.ec;

import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.network.chat.Component;
import sg.mx.PlayerTabOverlayMixin;

public class AnarchyModeHelper implements MinecraftAccess {
   private static final Pattern anarchyPattern = Pattern.compile(AnarchyModeHelper.MODE_ANARCHY_REGEX, 2);
   private static final Stopwatch transferTimer = new Stopwatch();
   private static AnarchyModeHelper.SwitchPhase transferState = AnarchyModeHelper.SwitchPhase.IDLE;
   private static final String MODE_ANARCHY_REGEX = "Режим:\\s*Анархия-(\\d+)";
   private static int currentAnarchy = -1;
   private static int pendingAnarchy = -1;

   public static void sendHubTransfer() {
      if (mc.player != null) {
         if (currentAnarchy > 0) {
            pendingAnarchy = currentAnarchy;
            transferState = AnarchyModeHelper.SwitchPhase.SENT_HUB;
            mc.player.connection.sendChat("/hub");
            transferTimer.reset();
         }
      }
   }

   public static void switchToAnarchy(int var0) {
      if (mc.player != null && var0 > 0) {
         transferState = AnarchyModeHelper.SwitchPhase.IDLE;
         pendingAnarchy = var0;
         mc.player.connection.sendChat("/an" + var0);
      }
   }

   public void onUpdate(UpdateEvent var1) {
      updateCurrentAnarchy();
      if (transferState == AnarchyModeHelper.SwitchPhase.SENT_HUB && mc.player != null) {
         if (transferTimer.hasElapsed(1200L)) {
            mc.player.connection.sendChat("/an" + pendingAnarchy);
            transferState = AnarchyModeHelper.SwitchPhase.IDLE;
            transferTimer.reset();
         }
      }
   }

   public static int getCurrentAnarchy() {
      return currentAnarchy;
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      currentAnarchy = -1;
   }

   public AnarchyModeHelper() {
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
   }

   private static void updateCurrentAnarchy() {
      if (mc.gui != null) {
         PlayerTabOverlay var0 = mc.gui.hud.getTabList();
         if (var0 != null) {
            Component var1 = ((PlayerTabOverlayMixin)var0).getHeader();
            if (var1 != null) {
               Matcher var2 = anarchyPattern.matcher(var1.getString());
               if (var2.find()) {
                  try {
                     currentAnarchy = Integer.parseInt(var2.group(1));
                  } catch (NumberFormatException var3) {
                     currentAnarchy = -1;
                  }
               } else {
                  currentAnarchy = -1;
               }
            }
         }
      }
   }

   private enum SwitchPhase {
      IDLE,
      SENT_HUB;
   }
}
