package sg.ec;

import net.minecraft.ChatFormatting;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.HoverEvent.ShowText;

public class GpsJoinNotifier implements MinecraftAccess {
   private static final String CLICK_TO_ADD_GPS = "Нажмите для добавления точки GPS";
   private LocalPlayer lastNotifiedPlayer;

   public void resetNotifiedPlayer(UpdateEvent var1) {
      if (mc.player == null || !mc.player.isDeadOrDying()) {
         this.lastNotifiedPlayer = null;
      }
   }

   public void onDeathScreen(DeathScreenEvent var1) {
      LocalPlayer var2 = mc.player;
      if (var2 != null && var2 != this.lastNotifiedPlayer) {
         this.lastNotifiedPlayer = var2;
         BlockPos var3 = var2.blockPosition();
         String var4 = var3.getX() + " " + var3.getY() + " " + var3.getZ();
         String var5 = ".gps " + var3.getX() + " " + var3.getZ();
         Component var6 = Component.literal("Координаты смерти: " + var4)
            .setStyle(
               Style.EMPTY
                  .withColor(ChatFormatting.GRAY)
                  .withClickEvent(new CommandClickEvent(var5))
                  .withHoverEvent(new ShowText(Component.literal(CLICK_TO_ADD_GPS).withStyle(ChatFormatting.WHITE)))
            );
         ChatUtil.sendPrefixedMessage(var6);
      }
   }

   public GpsJoinNotifier() {
      EventBus.subscribe(this, UpdateEvent.class, this::resetNotifiedPlayer);
      EventBus.subscribe(this, DeathScreenEvent.class, this::onDeathScreen);
   }
}
