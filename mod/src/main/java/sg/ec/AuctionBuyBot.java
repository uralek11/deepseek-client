package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntSupplier;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundContainerSetSlotPacket;
import net.minecraft.network.protocol.game.ClientboundDisguisedChatPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerChatPacket;
import net.minecraft.network.protocol.game.ClientboundSetActionBarTextPacket;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.util.StringUtil;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class AuctionBuyBot implements MinecraftAccess {
   private static final String LOTS_ABOVE_PRICE = "Лоты дороже заданной цены";
   private static final String SEARCHING_AUCTION = "Ищу на аукционе: %s";
   private IntSupplier amountSupplier;
   private int intValue;
   private boolean pageReceived;
   private static final String LOT_NOT_WON = "Лот не достался";
   private int nextPageAttempts;
   private static final String EMPTY_SEARCH_QUERY = "Пустой запрос поиска";
   private int confirmReadyTick;
   private static final int CONFIRM_DELAY_TICKS = 5;
   private int confirmRetries;
   private AuctionBuyBot.AuctionPhase state;
   private static final String AUCTION_NOT_OPENED = "Аукцион не открылся";
   private static final String BOUGHT_ITEM_MARKET = "Куплено %s — %d (рынок %d)";
   private AuctionBuyBot.PurchaseOutcome result;
   private int intValue2;
   private static final String NO_MATCHING_LOTS = "Подходящих лотов нет";
   private static final String NOT_ENOUGH = "недостаточно";
   private static final String PURCHASE_ALREADY_RUNNING = "Покупка уже идёт: %s";
   private AuctionBuyBot.PurchaseResult response;
   private static final String WINDOW_NOT_CLOSING = "Окно не закрывается";
   private final List<Integer> unitPrices;
   private static final int MAX_PRICE = Integer.MAX_VALUE;
   private static final String PURCHASE_NO_RESPONSE = "Сервер не ответил на покупку";
   private static final String PURCHASE_SUCCESS = "успешно купили";
   private int purchasedCount;
   private static final int MAX_COUNT = Integer.MAX_VALUE;
   private static final String NOT_RELEVANT = "не актуален";
   private int lotCount;
   private final Stopwatch stopwatch = new Stopwatch();
   private static final String NO_LOTS = "Лотов нет";
   private static final String TOO_FAST = "слишком быстро";
   private int goneRetries;
   private int maxUnitPrice;
   private int closeAttempts;
   private static final String ALREADY_BOUGHT = "уже купили";
   private static final String NOT_SO_FAST = "не так быстро";
   private int averageMarketPrice;
   private WantedItem wantedItem;
   private int targetAmount;
   private int previousPageAttempts;

   private void sendSearchQuery() {
      String var1 = clickSlot(this.wantedItem);
      if (var1.isBlank()) {
         this.fail(EMPTY_SEARCH_QUERY);
      } else {
         mc.player.connection.sendChat("/ah search " + var1);
         this.pageReceived = false;
      }
   }

   private int getTargetAmount() {
      int var1 = this.amountSupplier == null ? this.targetAmount : this.amountSupplier.getAsInt();
      return Math.max(0, var1);
   }

   private void beginPageWait() {
      this.stopwatch.reset();
      this.pageReceived = false;
      this.state = AuctionBuyBot.AuctionPhase.PAGE_WAIT;
   }

   private void onPurchaseSucceeded() {
      this.purchasedCount = this.purchasedCount + Math.max(1, this.lotCount);
      ChatUtil.sendPrefixedMessage(BOUGHT_ITEM_MARKET, this.wantedItem.getDisplayName(), this.intValue, this.averageMarketPrice);
      this.stopwatch.reset();
      this.state = AuctionBuyBot.AuctionPhase.SETTLE;
      this.response = AuctionBuyBot.PurchaseResult.NONE;
   }

   private void handleConfirmState() {
      int var1 = this.getTargetAmount();
      if (var1 <= 0) {
         this.finish(true);
      } else {
         this.targetAmount = var1;
         this.nextPageAttempts = 4;
         this.previousPageAttempts = 1;
         this.closeContainerScreen();
         this.stopwatch.reset();
         this.state = AuctionBuyBot.AuctionPhase.CLOSING;
      }
   }

   private void closeContainerScreen() {
      if (mc.player != null && this.isContainerScreenOpen()) {
         mc.player.closeContainer();
      }
   }

   private void clickSlot(int var1, int var2, ContainerInput var3) {
      if (mc.player != null && mc.gameMode != null && mc.player.containerMenu != null) {
         mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, var1, var2, var3, mc.player);
      }
   }

   private boolean tryPickupSlot(int var1) {
      AbstractContainerMenu var2 = this.getContainerMenu();
      if (var2 == null || var1 < 0 || var1 >= var2.slots.size()) {
         return false;
      }

      if (var2.getSlot(var1).getItem().isEmpty()) {
         return false;
      }

      this.clickSlot(var1, 0, ContainerInput.PICKUP);
      return true;
   }

   public void onPacketDirection(PacketDirectionEvent var1) {
      if (this.isActive() && var1.isReceive()) {
         Component var2 = switch (var1.getPacket()) {
            case ClientboundSystemChatPacket var5 -> var5.content();
            case ClientboundDisguisedChatPacket var6 -> var6.message();
            case ClientboundPlayerChatPacket var7 -> var7.unsignedContent();
            case ClientboundSetActionBarTextPacket var8 -> var8.text();
            default -> null;
         };
         if (var2 != null) {
            this.handleChatMessage(var2);
         }

         if (this.state == AuctionBuyBot.AuctionPhase.SEARCH || this.state == AuctionBuyBot.AuctionPhase.PAGE_WAIT) {
            if (var1.getPacket() instanceof ClientboundContainerSetSlotPacket var3 && var3.getSlot() != 0) {
               this.pageReceived = true;
               if (this.state == AuctionBuyBot.AuctionPhase.PAGE_WAIT && this.isAuctionScreenOpen()) {
                  this.stopwatch.reset();
               }
            } else if (var1.getPacket() instanceof ClientboundSystemChatPacket) {
               this.pageReceived = true;
            }
         }
      }
   }

   private boolean hasPurchaseProgressed() {
      return this.getTargetAmount() < this.intValue2;
   }

   public void startPurchase(WantedItem var1, int var2, int var3, IntSupplier var4) {
      if (var1 != null && mc.player != null && mc.player.connection != null) {
         if (this.state != AuctionBuyBot.AuctionPhase.IDLE) {
            ChatUtil.sendPrefixedMessage(PURCHASE_ALREADY_RUNNING, this.wantedItem.getDisplayName());
         } else {
            this.wantedItem = var1;
            this.targetAmount = Math.max(1, var2);
            this.maxUnitPrice = Math.max(0, var3);
            this.amountSupplier = var4;
            this.purchasedCount = 0;
            this.nextPageAttempts = 4;
            this.previousPageAttempts = 1;
            this.closeAttempts = 0;
            this.confirmRetries = 0;
            this.goneRetries = 0;
            this.response = AuctionBuyBot.PurchaseResult.NONE;
            this.pageReceived = false;
            this.unitPrices.clear();
            this.result = null;
            this.closeContainerScreen();
            this.stopwatch.reset();
            this.state = AuctionBuyBot.AuctionPhase.CLOSING;
            ChatUtil.sendPrefixedMessage(SEARCHING_AUCTION, clickSlot(var1));
         }
      }
   }

   private boolean isContainerScreenOpen() {
      return mc.gui.screen() instanceof AbstractContainerScreen;
   }

   private boolean isOwnItem(ItemStack var1) {
      if (mc.player == null) {
         return false;
      }

      String var2 = AuctionItemParser.findMaxAmount(var1);
      return var2 != null && var2.equalsIgnoreCase(mc.player.getGameProfile().name());
   }

   private static int averageLowestPrices(List<Integer> var0) {
      if (var0.isEmpty()) {
         return 0;
      }

      List<Integer> var1 = new ArrayList<>(var0);
      var1.sort(Integer::compareTo);
      int var2 = Math.min(3, var1.size());
      int var3 = 0;

      for (int var4 = 0; var4 < var2; var4++) {
         var3 += var1.get(var4);
      }

      return var3 / var2;
   }

   private String getNoLotReason() {
      if (this.unitPrices.isEmpty()) {
         return NO_LOTS;
      } else {
         return this.maxUnitPrice > 0 ? LOTS_ABOVE_PRICE : NO_MATCHING_LOTS;
      }
   }

   private AbstractContainerMenu getContainerMenu() {
      return mc.player == null ? null : mc.player.containerMenu;
   }

   public AuctionBuyBot.PurchaseOutcome startPurchase() {
      AuctionBuyBot.PurchaseOutcome var1 = this.result;
      this.result = null;
      return var1;
   }

   private void handleChatMessage(Component var1) {
      String var2 = NicknameNormalizer.normalizeComponent(var1);
      if (var2.contains(PURCHASE_SUCCESS)) {
         this.response = AuctionBuyBot.PurchaseResult.OK;
      } else if (var2.contains(NOT_SO_FAST) || var2.contains(TOO_FAST)) {
         this.response = AuctionBuyBot.PurchaseResult.SLOW;
      } else if (var2.contains(ALREADY_BOUGHT) || var2.contains(NOT_RELEVANT) || var2.contains(NOT_ENOUGH)) {
         this.response = AuctionBuyBot.PurchaseResult.GONE;
      }
   }

   private void finish(boolean var1) {
      this.closeContainerScreen();
      this.result = this.wantedItem == null ? null : new AuctionBuyBot.PurchaseOutcome(this.wantedItem, var1);
      this.wantedItem = null;
      this.amountSupplier = null;
      this.state = AuctionBuyBot.AuctionPhase.IDLE;
      this.response = AuctionBuyBot.PurchaseResult.NONE;
      this.pageReceived = false;
      this.unitPrices.clear();
   }

   private ItemStack findBestInventoryStack() {
      ItemStack var1 = ItemStack.EMPTY;
      if (mc.player == null) {
         return var1;
      }

      for (int var2 = 0; var2 < 36; var2++) {
         ItemStack var3 = mc.player.getInventory().getItem(var2);
         if (!var3.isEmpty()
            && var3.getMaxStackSize() > 1
            && AuctionItemMatcher.hasEffect(var3, this.wantedItem)
            && (var1.isEmpty() || var3.getCount() > var1.getCount())) {
            var1 = var3;
         }
      }

      return var1;
   }

   private static String clickSlot(WantedItem var0) {
      String var1 = var0.getItemName();
      if (var1 == null || var1.isBlank()) {
         var1 = var0.getDisplayName();
      }

      return var1 == null ? "" : StringUtil.stripColor(var1).replaceAll("(?i)&.", "").replaceAll("\\s+", " ").trim();
   }

   private void tick() {
      if (this.isActive() && mc.player != null) {
         switch (this.state) {
            case CLOSING:
               if (!this.stopwatch.hasElapsed(500L)) {
                  return;
               }

               if (this.isContainerScreenOpen()) {
                  this.closeContainerScreen();
                  this.stopwatch.reset();
                  if (++this.closeAttempts > 10) {
                     this.fail(WINDOW_NOT_CLOSING);
                  }

                  return;
               }

               this.stopwatch.reset();
               this.state = AuctionBuyBot.AuctionPhase.SEARCH;
               this.sendSearchQuery();
               break;
            case SEARCH:
               if (this.pageReceived && this.isAuctionScreenOpen()) {
                  this.beginPageWait();
                  return;
               }

               if (this.stopwatch.hasElapsed(4000L)) {
                  this.fail(AUCTION_NOT_OPENED);
               }
               break;
            case PAGE_WAIT:
               if (!this.isAuctionScreenOpen()) {
                  this.fail(AUCTION_NOT_OPENED);
                  return;
               }

               if (!this.stopwatch.hasElapsed(2000L)) {
                  return;
               }

               this.state = AuctionBuyBot.AuctionPhase.PAGE;
               this.selectLot();
            case PAGE:
            default:
               break;
            case CONFIRM:
               this.handlePageWait();
               break;
            case SETTLE:
               this.handleConfirmState();
         }
      }
   }

   private void retryConfirmation() {
      this.response = AuctionBuyBot.PurchaseResult.NONE;
      if (this.getTargetAmount() <= 0) {
         this.finish(true);
      } else if (++this.confirmRetries > 3) {
         this.fail(LOT_NOT_WON);
      } else {
         this.nextPageAttempts = 4;
         this.previousPageAttempts = 1;
         if (this.tryPickupSlot(49)) {
            this.beginPageWait();
         } else {
            this.fail(LOT_NOT_WON);
         }
      }
   }

   public AuctionBuyBot() {
      this.unitPrices = new ArrayList<>();
      this.state = AuctionBuyBot.AuctionPhase.IDLE;
      this.response = AuctionBuyBot.PurchaseResult.NONE;
      this.nextPageAttempts = 4;
      this.previousPageAttempts = 1;
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, ContainerPacketEvent.class, this::averageLowestPrices);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacketDirection);
   }

   private void handlePageWait() {
      if (this.response != AuctionBuyBot.PurchaseResult.OK && !this.hasPurchaseProgressed()) {
         switch (this.response) {
            case SLOW:
               if (!this.stopwatch.hasElapsed(1000L)) {
                  return;
               }

               this.response = AuctionBuyBot.PurchaseResult.NONE;
               if (++this.goneRetries > 3) {
                  this.fail(AUCTION_NOT_OPENED);
                  return;
               }

               this.stopwatch.reset();
               this.state = AuctionBuyBot.AuctionPhase.SEARCH;
               this.sendSearchQuery();
               break;
            case GONE:
               this.retryConfirmation();
               break;
            default:
               if (this.hasPurchaseProgressed()) {
                  this.onPurchaseSucceeded();
                  return;
               }

               if (this.stopwatch.hasElapsed(3000L)) {
                  if (this.getTargetAmount() <= 0) {
                     this.finish(true);
                  } else {
                     this.fail(PURCHASE_NO_RESPONSE);
                  }
               }
         }
      } else {
         this.onPurchaseSucceeded();
      }
   }

   public void averageLowestPrices(ContainerPacketEvent var1) {
      if (this.isActive() && mc.player != null && mc.gameMode != null && var1.getContainerMenu() != null) {
         if (this.state == AuctionBuyBot.AuctionPhase.CONFIRM && mc.player.tickCount >= this.confirmReadyTick) {
            Slot var2 = AuctionHelper.findBuySlot(var1.getContainerMenu().slots);
            if (var2 != null) {
               mc.gameMode.handleContainerInput(var1.getContainerId(), var2.index, 0, ContainerInput.QUICK_MOVE, mc.player);
               this.stopwatch.reset();
               return;
            }
         }

         if (this.state == AuctionBuyBot.AuctionPhase.SEARCH && this.pageReceived && this.isAuctionScreenOpen()) {
            this.beginPageWait();
         }

         this.tick();
      }
   }

   private boolean isAuctionScreenOpen() {
      return mc.gui.screen() instanceof AbstractContainerScreen<?> var1 && AuctionHelper.findBuySlot(var1);
   }

   public void cancel() {
      this.finish(false);
   }

   public void onUpdate(UpdateEvent var1) {
      this.tick();
   }

   public boolean isActive() {
      return this.state != AuctionBuyBot.AuctionPhase.IDLE;
   }

   private void fail(String var1) {
      if (this.purchasedCount == 0) {
         ChatUtil.sendPrefixedMessage("%s: %s", this.wantedItem.getDisplayName(), var1);
      }

      this.finish(this.purchasedCount > 0);
   }

   private void selectLot() {
      AbstractContainerMenu var1 = this.getContainerMenu();
      if (var1 != null && this.isAuctionScreenOpen() && var1.slots.size() >= 45) {
         this.unitPrices.clear();
         ItemStack var2 = this.findBestInventoryStack();
         int var3 = -1;
         int var4 = MAX_PRICE;
         int var5 = MAX_COUNT;
         int var6 = 0;

         for (int var7 = 0; var7 < 45; var7++) {
            ItemStack var8 = var1.getSlot(var7).getItem();
            if (!var8.isEmpty()
               && !AuctionItemParser.isUnavailable(var8)
               && AuctionItemMatcher.hasEffect(var8, this.wantedItem)
               && (var2.isEmpty() || ItemStack.isSameItemSameComponents(var2, var8))) {
               long var9 = AuctionItemParser.getPrice(var8);
               if (var9 > 0L) {
                  int var11 = (int)(var9 / Math.max(1, var8.getCount()));
                  this.unitPrices.add(var11);
                  if (!this.isOwnItem(var8) && (this.maxUnitPrice <= 0 || var11 <= this.maxUnitPrice)) {
                     int var12 = this.targetAmount > 0 ? Math.max(0, var8.getCount() - this.targetAmount) : 0;
                     int var13 = Math.max(this.targetAmount / 2, 4);
                     boolean var14 = var3 < 0
                        || var12 <= var13 != var5 <= var13
                        || var12 <= var13 && var11 < var4
                        || var12 > var13 && (var12 < var5 || var12 == var5 && var11 < var4);
                     if (var14) {
                        var3 = var7;
                        var4 = var11;
                        var5 = var12;
                        var6 = var8.getCount();
                     }
                  }
               }
            }
         }

         if (var3 >= 0) {
            this.lotCount = var6;
            this.intValue = var4;
            this.averageMarketPrice = averageLowestPrices(this.unitPrices);
            this.intValue2 = this.getTargetAmount();
            this.response = AuctionBuyBot.PurchaseResult.NONE;
            this.confirmReadyTick = mc.player.tickCount + 5;
            this.clickSlot(var3, 0, ContainerInput.QUICK_MOVE);
            this.stopwatch.reset();
            this.state = AuctionBuyBot.AuctionPhase.CONFIRM;
         } else if (this.nextPageAttempts > 0 && this.tryPickupSlot(51)) {
            this.nextPageAttempts--;
            this.beginPageWait();
         } else if (this.previousPageAttempts > 0 && this.tryPickupSlot(49)) {
            this.previousPageAttempts--;
            this.beginPageWait();
         } else {
            this.fail(this.getNoLotReason());
         }
      } else {
         this.fail(AUCTION_NOT_OPENED);
      }
   }

   private enum AuctionPhase {
      IDLE,
      CLOSING,
      SEARCH,
      PAGE_WAIT,
      PAGE,
      CONFIRM,
      SETTLE;
   }

   public record PurchaseOutcome(WantedItem setting, boolean bought) {
   }

   private enum PurchaseResult {
      NONE,
      OK,
      SLOW,
      GONE;
   }
}
