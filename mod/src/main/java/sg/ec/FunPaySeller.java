package sg.ec;

import java.util.concurrent.CompletableFuture;

public class FunPaySeller extends Module {
   private final NumberSetting pricePerUnitSetting;
   private long nextPollTime;
   private static final String PRICE_PER_UNIT = "Сумма за единицу";
   private static final String NOT_INITIALIZED = "Не инициализирован";
   private CompletableFuture<Void> pendingTask;
   private FunPayConfig config;
   private static final String FUNPAY_AUTO_ORDER_DELIVERY = "Автоматическая выдача заказов FunPay";
   private final ButtonSetting connect;
   private int unitAmount;
   private static final String CONNECT = "Подключиться";
   private static final String FUNPAY_SELLER = "FunPay Seller";
   private FunPayDelivery delivery;

   private void connectDelivery() {
      if (this.delivery != null && this.config != null) {
         this.applyUnitAmount();
         if (!this.config.isValid()) {
            ChatUtil.sendPrefixedMessage("[FunPay] Укажите goldenKey и userAgent в " + FunPayConfig.getConfigPath());
         } else if (this.pendingTask == null || this.pendingTask.isDone()) {
            this.pendingTask = CompletableFuture.runAsync(() -> {
               this.delivery.connect();
               mc.execute(() -> ChatUtil.sendPrefixedMessage("[FunPay] " + this.delivery.getStatus()));
            });
         }
      }
   }

   public FunPaySeller() {
      super(FUNPAY_SELLER, FUNPAY_AUTO_ORDER_DELIVERY, Category.Miscellaneous);
      this.pricePerUnitSetting = new NumberSetting(PRICE_PER_UNIT, 1000000.0F, 100000.0F, 1.0E7F, 100000.0F);
      this.connect = new ButtonSetting(CONNECT, this::connectDelivery);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.pricePerUnitSetting, this.connect);
   }

   public String getDeliveryStatus() {
      return this.delivery == null ? NOT_INITIALIZED : this.delivery.getStatus();
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.config = FunPayConfig.load();
      this.pricePerUnitSetting.setClamped((float)this.config.unitAmount);
      this.unitAmount = this.config.unitAmount;
      this.config.enabled = true;
      this.config.save();
      this.delivery = new FunPayDelivery(this.config, mc);
      if (this.config.isValid()) {
         this.connectDelivery();
      } else {
         ChatUtil.sendPrefixedMessage("[FunPay] Заполните goldenKey и userAgent в " + FunPayConfig.getConfigPath());
      }
   }

   private void applyUnitAmount() {
      if (this.config != null) {
         this.config.unitAmount = Math.round(this.pricePerUnitSetting.get());
         this.unitAmount = this.config.unitAmount;
         this.config.save();
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.config != null && this.delivery != null) {
         int var2 = Math.round(this.pricePerUnitSetting.get());
         if (var2 != this.unitAmount) {
            this.applyUnitAmount();
         }

         long var3 = System.currentTimeMillis();
         if (var3 >= this.nextPollTime && (this.pendingTask == null || this.pendingTask.isDone())) {
            this.nextPollTime = var3 + Math.max(1, this.config.pollSeconds) * 1000L;
            this.pendingTask = CompletableFuture.runAsync(this.delivery::pollOrders);
         }
      }
   }

   @Override
   public void onDisable() {
      if (this.config != null) {
         this.config.enabled = false;
         this.applyUnitAmount();
      }

      if (this.delivery != null) {
         this.delivery.shutdown();
      }

      this.delivery = null;
      this.pendingTask = null;
      super.onDisable();
   }
}
