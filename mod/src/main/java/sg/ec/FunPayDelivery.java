package sg.ec;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import net.minecraft.client.Minecraft;

public final class FunPayDelivery {
   private static final String FUNPAY_CONNECT_FAILED = "Подключение FunPay не удалось";
   private volatile long nextRetryTime;
   private volatile boolean shutdown;
   private final FunPayOrderHandler funPayOrderHandler;
   private static final String FUNPAY_POLL_ERROR = "Ошибка опроса FunPay";
   private final Minecraft minecraft;
   private final Set<String> sentMessages;
   private static final String CONNECTING = "Подключение...";
   private static final String DEEPSEEK_FUNPAY_DELIVERY = "DeepSeek-FunPay-Delivery";
   private final FunPayConfig config;
   private static final String NOT_CONNECTED = "Не подключён";
   private static final String DISABLED = "Отключён";
   private volatile boolean connecting;
   private final ExecutorService deliveryExecutor;
   private volatile String status;
   private volatile FunPayParser parser;
   private final Map<String, Long> deliveryTimestamps = new ConcurrentHashMap<>();
   private static final String CONNECTED_WAITING_ORDERS = "Подключён; ожидание заказов";
   private final Set<Long> handledMessageIds = ConcurrentHashMap.newKeySet();
   private static final String PLAYER_NOT_IN_WORLD = "игрок не находится в мире";

   private static String formatError(Exception var0) {
      String var1 = var0.getMessage();
      if (var1 == null || var1.isBlank()) {
         var1 = var0.getClass().getSimpleName();
      }

      return var1.length() > 100 ? var1.substring(0, 100) : var1;
   }

   public boolean isConnecting() {
      return this.connecting;
   }

   public boolean isConnected() {
      return this.parser != null;
   }

   public void shutdown() {
      this.shutdown = true;
      this.parser = null;
      this.deliveryExecutor.shutdownNow();
      this.status = DISABLED;
   }

   private void formatError(FunPayOrderHandler.DeliveryTask var1) {
      try {
         FunPayLogger.info("Выдача #" + var1.orderId() + ": " + var1.nick() + ", анархия " + var1.anarchy());
         formatError(this.config.startDelayMs);
         this.formatError("an" + var1.anarchy());
         formatError(this.config.anarchyDelayMs);
         this.formatError("pay " + var1.nick() + " " + var1.amount());
         formatError(this.config.secondPayDelayMs);
         this.formatError("an" + this.config.returnAnarchy);
         FunPayLogger.info("Выдача #" + var1.orderId() + " завершена");
      } catch (InterruptedException var2_2) {
         Thread.currentThread().interrupt();
         FunPayLogger.warn("Выдача #" + var1.orderId() + " отменена");
      } catch (Exception var2) {
         FunPayLogger.error("Ошибка выдачи #" + var1.orderId(), var2);
      }
   }

   public FunPayOrderHandler getOrderHandler() {
      return this.funPayOrderHandler;
   }

   private static void formatError(int var0) throws InterruptedException {
      if (var0 > 0) {
         Thread.sleep(var0);
      }
   }

   public void pollOrders() {
      if (!this.shutdown) {
         FunPayParser var1 = this.parser;
         if (var1 == null) {
            if (System.currentTimeMillis() >= this.nextRetryTime) {
               this.connect();
            }
         } else {
            try {
               List<FunPayParser.FunPayChatSummary> var2_2 = var1.fetchChats();

               for (FunPayParser.FunPayChatSummary var4 : var2_2) {
                  Long var5 = this.deliveryTimestamps.putIfAbsent(var4.id(), var4.lastMessageId());
                  if ((var5 == null || var5 < var4.lastMessageId()) && (var5 != null || var4.unread())) {
                     long var6 = var5 == null ? Math.max(0L, var4.lastMessageId() - 10L) : var5;

                     for (FunPayParser.ChatMessage var9 : var1.fetchMessages(var4, var6)) {
                        if (var9.id() > var6 && this.handledMessageIds.add(var9.id())) {
                           String var10 = var4.id() + "\u0000" + var9.text();
                           if (var9.authorId() != var1.getOwnUserId() && !this.sentMessages.remove(var10)) {
                              FunPayOrderHandler.OrderReply var11 = var9.authorId() == 0L
                                 ? this.funPayOrderHandler.handleOrderMessage(var4.id(), var9.text())
                                 : this.funPayOrderHandler.handleReply(var4.id(), var9.text());
                              if (var11 != null) {
                                 var1.sendMessage(var4.id(), var11.text());
                                 this.sentMessages.add(var4.id() + "\u0000" + var11.text());
                                 if (var11.task() != null) {
                                    this.deliveryExecutor.execute(() -> this.formatError(var11.task()));
                                 }
                              }
                           }
                        }
                     }

                     this.deliveryTimestamps.put(var4.id(), var4.lastMessageId());
                  }
               }

               this.status = "Подключён; отслеживается чатов: " + var2_2.size();
            } catch (Exception var2) {
               this.parser = null;
               this.nextRetryTime = System.currentTimeMillis() + 60000L;
               this.status = "Ошибка polling: " + formatError(var2);
               FunPayLogger.error(FUNPAY_POLL_ERROR, var2);
            }
         }
      }
   }

   private void formatError(String var1) throws Exception {
      CompletableFuture<Void> var2 = new CompletableFuture<>();
      this.minecraft.execute(() -> {
         if (this.minecraft.player != null && this.minecraft.player.connection != null) {
            try {
               this.minecraft.player.connection.sendCommand(var1);
               FunPayLogger.info("Выполнено: /" + var1);
               var2.complete(null);
            } catch (Exception var3) {
               var2.completeExceptionally(var3);
            }
         } else {
            var2.completeExceptionally(new IllegalStateException(PLAYER_NOT_IN_WORLD));
         }
      });
      var2.get(5L, TimeUnit.SECONDS);
   }

   public FunPayDelivery(FunPayConfig var1, Minecraft var2) {
      this.sentMessages = ConcurrentHashMap.newKeySet();
      this.deliveryExecutor = Executors.newSingleThreadExecutor(var0 -> {
         Thread var1x = new Thread(var0, DEEPSEEK_FUNPAY_DELIVERY);
         var1x.setDaemon(true);
         return var1x;
      });
      this.status = NOT_CONNECTED;
      this.config = var1;
      this.minecraft = var2;
      this.funPayOrderHandler = new FunPayOrderHandler(var1);
   }

   public String getStatus() {
      return this.status;
   }

   public synchronized void connect() {
      if (!this.shutdown && this.config.isValid() && !this.connecting && this.parser == null) {
         this.connecting = true;
         this.status = CONNECTING;

         try {
            FunPayParser var1 = new FunPayParser(this.config);
            var1.connect();
            if (!this.shutdown) {
               this.parser = var1;
               this.deliveryTimestamps.clear();
               this.handledMessageIds.clear();
               this.sentMessages.clear();
               this.nextRetryTime = 0L;
               this.status = CONNECTED_WAITING_ORDERS;
               return;
            }
         } catch (Exception var1_2) {
            this.parser = null;
            this.nextRetryTime = System.currentTimeMillis() + 60000L;
            this.status = "Ошибка подключения: " + formatError(var1_2);
            FunPayLogger.error(FUNPAY_CONNECT_FAILED, var1_2);
            return;
         } finally {
            this.connecting = false;
         }
      }
   }
}
