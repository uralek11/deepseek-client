package sg.ec;

import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class NotificationManager {
   private static final int MAX_NOTIFICATIONS = 8;
   private static final String NOTIFICATIONS = "Уведомления";
   private final List<NotificationBase> notifications = new LinkedList<>();
   private static NotificationManager notificationManager;

   public NotificationManager() {
      EventBus.subscribe(this, HudRenderEvent.class, this::renderNotifications);
      notificationManager = this;
   }

   public void renderNotifications(HudRenderEvent var1) {
      Interface var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(Interface.class);
      if (var2.isEnabled() && Interface.windowsGroup.enabledFor(NOTIFICATIONS)) {
         List<NotificationBase> var3;
         synchronized (this.notifications) {
            if (this.notifications.isEmpty()) {
               return;
            }

            this.notifications.removeIf(var0 -> var0.isExpired() && var0.initSlideAnimation().isFinished());
            if (this.notifications.isEmpty()) {
               return;
            }

            var3 = new ArrayList<>(this.notifications);
         }

         GuiGraphicsExtractor var4 = var1.getGraphics();
         float var5 = GuiScaleHelper.getScaledWidth();
         float var6 = renderNotifications();
         int var7 = 0;

         for (int var8 = var3.size(); var7 < var8; var7++) {
            NotificationBase var9 = var3.get(var7);
            float var10 = var9.getWidth();
            float var11 = (var5 - var10) * 0.5F;
            float var12 = var6 + var7 * 16.0F;
            var9.render(var4, var11, var12);
         }
      }
   }

   public static void showRoundedColored(String var0, Component var1, int var2) {
      notificationManager.showRoundedColored(new RoundedNotification(var0, var1, var2));
   }

   public static void showRoundedColored(Identifier var0, Component var1, int var2) {
      showRoundedColored(var0.toString(), var1, var2);
   }

   public static NotificationManager showRoundedColored() {
      return notificationManager;
   }

   public static void showRounded(String var0, Component var1) {
      notificationManager.showRoundedColored(new RoundedNotification(var0, var1));
   }

   public static void renderNotifications(String var0, Component var1) {
      notificationManager.showRoundedColored(new IconNotification(var0, var1));
   }

   private void showRoundedColored(NotificationBase var1) {
      synchronized (this.notifications) {
         var1.getSlideAnimation().snapTo(renderNotifications());
         this.notifications.addFirst(var1);

         for (int var3 = 8; var3 < this.notifications.size(); var3++) {
            this.notifications.get(var3).dismiss();
         }
      }
   }

   public static void showRoundedColored(NotificationType var0, String var1) {
      notificationManager.showRoundedColored(new TextNotification(var0, var1));
   }

   private static float renderNotifications() {
      return GuiScaleHelper.getScaledHeight() / 2.0F + 21.0F;
   }

   public static void showRounded(String var0, String var1) {
      renderNotifications(var0, Component.literal(var1));
   }

   public static void showRoundedColored(Identifier var0, Component var1) {
      showRounded(var0.toString(), var1);
   }

   public static void showRoundedColored(NotificationType var0, Component var1) {
      notificationManager.showRoundedColored(new TextNotification(var0, var1));
   }

   public static void showRoundedColored(NotificationType var0, String var1, String var2, int var3, int var4, int var5, float var6) {
      notificationManager.showRoundedColored(new TextNotification(var0, var1, var2, var3, var4, var5, var6));
   }
}
