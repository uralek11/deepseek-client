package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public final class FunPayOrderHandler {
   private static final String ENTER_MINECRAFT_NICK = "Начнём заново. Напишите ник Minecraft.";
   private static final String BUYER_ORDER_REGEX = "Покупатель\\s+([^\\s]+).*?заказ\\s+#([A-Z0-9]{8}).*?(\\d+)\\s*шт\\.";
   private static final String A_ZA_Z0_9_3_16 = "[A-Za-z0-9_]{3,16}";
   private static final String ENTER_ANARCHY_NUMBER = "Напишите номер анархии.";
   private static final String WAITING_PREVIOUS_ORDER = "ждёт предыдущий заказ";
   private static final Pattern ORDER_PATTERN = Pattern.compile(BUYER_ORDER_REGEX, 34);
   private static final Pattern ID_PATTERN = Pattern.compile(A_ZA_Z0_9_3_16);
   private static final String NICK_BLACKLISTED = "Этот ник находится в чёрном списке. Напишите другой ник.";
   private final Map<String, Queue<FunPayOrderHandler.OrderDraft>> pendingOrders = new ConcurrentHashMap<>();
   private final FunPayConfig config;
   private static final String ANARCHY_NUMBER_POSITIVE = "Номер анархии должен быть положительным числом.";
   private static final String ORDER_QUEUED = "Данные приняты. Заказ добавлен в очередь на выдачу.";
   private static final String NICKNAME_VALIDATION = "Ник должен содержать 3–16 латинских букв, цифр или _.";

   public FunPayOrderHandler.OrderReply handleOrderMessage(String var1, String var2) {
      Matcher var3 = ORDER_PATTERN.matcher(var2);
      if (!var3.find()) {
         return null;
      }

      FunPayOrderHandler.OrderDraft var4 = new FunPayOrderHandler.OrderDraft(var3.group(2), (long)Integer.parseInt(var3.group(3)) * this.config.unitAmount);
      Queue<FunPayOrderHandler.OrderDraft> var5 = this.pendingOrders.computeIfAbsent(var1, var0 -> new ConcurrentLinkedQueue<>());
      var5.add(var4);
      String var6 = var5.size() == 1
         ? "Заказ #" + var4.orderId + " принят. Напишите ник Minecraft."
         : "Заказ #" + var4.orderId + " принят и ожидает заполнения после предыдущего заказа.";
      return new FunPayOrderHandler.OrderReply(var6, null);
   }

   public FunPayOrderHandler.OrderReply handleReply(String var1, String var2) {
      Queue<FunPayOrderHandler.OrderDraft> var3 = this.pendingOrders.get(var1);
      FunPayOrderHandler.OrderDraft var4 = var3 == null ? null : var3.peek();
      if (var4 == null) {
         return null;
      }

      String var5 = var2.trim();
      if (var4.step == FunPayOrderHandler.OrderStep.NICK) {
         if (!ID_PATTERN.matcher(var5).matches()) {
            return new FunPayOrderHandler.OrderReply(NICKNAME_VALIDATION, null);
         }

         if (this.config.isBlacklisted(var5)) {
            return new FunPayOrderHandler.OrderReply(NICK_BLACKLISTED, null);
         }

         var4.nick = var5;
         var4.step = FunPayOrderHandler.OrderStep.ANARCHY;
         return new FunPayOrderHandler.OrderReply(ENTER_ANARCHY_NUMBER, null);
      } else if (var4.step != FunPayOrderHandler.OrderStep.ANARCHY) {
         if (!var5.equalsIgnoreCase("да") && !var5.equals("+")) {
            var4.step = FunPayOrderHandler.OrderStep.NICK;
            return new FunPayOrderHandler.OrderReply(ENTER_MINECRAFT_NICK, null);
         }

         var3.poll();
         FunPayOrderHandler.OrderDraft var6_2 = var3.peek();
         if (var6_2 == null) {
            this.pendingOrders.remove(var1, var3);
         }

         String var7 = ORDER_QUEUED;
         if (var6_2 != null) {
            var7 = var7 + "\n\nДля заказа #" + var6_2.orderId + " напишите ник Minecraft.";
         }

         return new FunPayOrderHandler.OrderReply(var7, new FunPayOrderHandler.DeliveryTask(var1, var4.orderId, var4.nick, var4.anarchy, var4.amount));
      } else {
         try {
            var4.anarchy = Integer.parseInt(var5);
            if (var4.anarchy <= 0) {
               throw new NumberFormatException();
            }
         } catch (NumberFormatException var6) {
            return new FunPayOrderHandler.OrderReply(ANARCHY_NUMBER_POSITIVE, null);
         }

         var4.step = FunPayOrderHandler.OrderStep.CONFIRM;
         return new FunPayOrderHandler.OrderReply(
            "Проверьте данные:\nНик: " + var4.nick + "\nАнархия: " + var4.anarchy + "\nСумма: " + var4.amount + "\n\nНапишите «да» для подтверждения.", null
         );
      }
   }

   public List<FunPayOrderHandler.QueuedOrderView> listActiveOrders() {
      List<FunPayOrderHandler.QueuedOrderView> var1 = new ArrayList<>();
      this.pendingOrders
         .forEach(
            (var1x, var2) -> {
               boolean var3 = true;

               for (FunPayOrderHandler.OrderDraft var5 : var2) {
                  var1.add(
                     new FunPayOrderHandler.QueuedOrderView(
                        var1x,
                        var5.orderId,
                        var5.nick == null ? "" : var5.nick,
                        var5.anarchy,
                        var5.amount,
                        var3 ? var5.step.statusLabel : WAITING_PREVIOUS_ORDER
                     )
                  );
                  var3 = false;
               }
            }
         );
      return var1;
   }

   public FunPayOrderHandler(FunPayConfig var1) {
      this.config = var1;
   }

   public record DeliveryTask(String chatId, String orderId, String nick, int anarchy, long amount) {
   }

   private static final class OrderDraft {
      private final String orderId;
      private FunPayOrderHandler.OrderStep step = FunPayOrderHandler.OrderStep.NICK;
      private String nick;
      private int anarchy;
      private final long amount;

      private OrderDraft(String var1, long var2) {
         this.orderId = var1;
         this.amount = var2;
      }
   }

   public record OrderReply(String text, FunPayOrderHandler.DeliveryTask task) {
   }

   private enum OrderStep {
      NICK("ждёт ник"),
      ANARCHY("ждёт анархию"),
      CONFIRM("ждёт подтверждение");

      private final String statusLabel;

      OrderStep(String var3) {
         this.statusLabel = var3;
      }
   }

   public record QueuedOrderView(String chatId, String orderId, String nick, int anarchy, long amount, String status) {
   }
}
