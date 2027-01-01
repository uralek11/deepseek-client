package sg.ec;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

public class AutoBuy extends Module {
   private int purchaseDelay;
   private static final String FUNTIME = "FunTime";
   private static final String SKIP_GAMEMODE_NULL = "  пропуск: gameMode null";
   private static final String ENABLED_STATE_RESET = "включено (режим=%s) — состояние сброшено";
   private int reopenWaitTicks;
   private static final String ANARCHY_SWITCH_COOLDOWN = "переключение анархии пропущено: кулдаун (%d тиков прошло)";
   private static final String DEBUG = "Debug";
   private static final String REFRESH_TIMEOUT = "таймаут обновления (%d тиков, застой=%d)";
   private boolean refreshPending;
   private int refreshStartTick;
   private int refreshInterval;
   private int nextActionTick;
   private static final String SKIP_NOT_AUCTION_SCREEN = "  пропуск: не экран аукциона (title=%s)";
   private static final String FIND_AFFORDABLE_SLOT = "findAffordableSlot: %d кандидат(ов)";
   public static final ModeSetting mode = new ModeSetting(AutoBuy.MODE, FUNTIME, AutoBuy.HOLYWORLD, AutoBuy.FUNTIME);
   private static final String AUCTION_REOPENED_CONTINUE = "аукцион снова открыт после переключения - продолжаю";
   private static final String SKIP_PLAYER_NULL = "  пропуск: игрок null";
   private static final int MAX_STAGNANT_COUNT = 2;
   private static final String BUY_CLICK_SLOT = "  КУПИТЬ клик по слоту %d (%s)";
   private static final String AUCTION_CANDIDATE = "кандидат: %s x%d цена=%d <= макс=%d (слот %d)";
   private static final String AUTOBUY_PRICE_MENU = "Меню автопокупки с проверкой цены";
   private boolean waitingForAuctionReopen;
   private static final String CONFIRM_BUTTON_ON_SLOT = "  КНОПКА подтверждения на слоте %d";
   private static final String AUTOBUY = "AutoBuy";
   private int switchDelayTicks;
   private static final String SKIP_WAIT_CONFIRM_WINDOW = "  пропуск: ждём окно подтверждения (%d тиков осталось)";
   private static final String HOLYWORLD = "HolyWorld";
   private static final String AUCTION_NOT_OPEN_RETRY = "аукцион ещё не открыт - повторяю /ah";
   private String string;
   private static final String SKIP_WAIT_AUCTION_OPEN = "  пропуск: ожидание открытия аукциона";
   private static final int NO_TICK = Integer.MIN_VALUE;
   private static final String NO_AFFORDABLE_LOT = "  доступный лот не найден";
   private int confirmWaitUntil;
   private static final String SKIP_SCREEN_NOT_CONTAINER = "  пропуск: экран не контейнер (%s)";
   private static final int REFRESH_TIMEOUT_TICKS = 7;
   private static final String CLICK_REFRESH_LOG = "клик по ОБНОВИТЬ на слоте 49 (след. задержка=%d)";
   private static final String SEND_AH_AFTER_SWITCH = "после переключения: отправляю /ah";
   private int lastActionTick;
   private static final int NEVER_TICK = Integer.MIN_VALUE;
   private static final String REFRESH_RESULT = "результат обновления: changed=%s stagnant=%d elapsed=%d";
   private static final String SKIP_MENU_NULL = "  пропуск: меню null";
   private int lastAnarchyId;
   public static final BooleanSetting debug = new BooleanSetting(DEBUG, false);
   private int lastPurchaseTick;
   private int stagnantCount;
   private static final String SWITCHING_ANARCHY = "переключаю анархию %d -> %d";
   private boolean paused = false;
   private static final String AUTOBUY_NAME = "Автопокупка";
   private final ButtonSetting autobuy2;
   private static final String SKIP_PURCHASE_DELAY = "  пропуск: задержка покупки (%d/%d)";
   private static final String MODE = "Mode";
   private static final String OPEN = "Открыть";
   private boolean ahSentAfterSwitch;
   private static final String MENU_OPENED_VIA_SETTINGS = "меню открыто через кнопку настроек";
   private final Random random = new Random();
   private int lastSwitchTick;

   public boolean isPaused() {
      return this.paused;
   }

   private void checkRefreshResult(List<Slot> var1) {
      if (this.refreshPending) {
         int var2 = this.refreshStartTick >= 0 ? mc.player.tickCount - this.refreshStartTick : 0;
         String var3 = AuctionHelper.isAuctionMenu(var1);
         boolean var4 = !var3.equals(this.string);
         if (var4 || var2 >= 7) {
            this.stagnantCount = var4 ? 0 : this.stagnantCount + 1;
            this.string = var3;
            this.refreshPending = false;
            this.refreshStartTick = -1;
            this.debugLog(REFRESH_RESULT, var4, this.stagnantCount, var2);
            if (mode.isMode(FUNTIME) && !var4 && this.stagnantCount >= 2) {
               this.switchAnarchy();
            }
         }
      }
   }

   public void setPaused(boolean var1) {
      this.paused = var1;
   }

   public void onUpdate(UpdateEvent var1) {
      if (!this.paused) {
         if (mc.player != null) {
            if (this.waitingForAuctionReopen) {
               if (!this.ahSentAfterSwitch) {
                  if (this.switchDelayTicks > 0) {
                     this.switchDelayTicks--;
                  } else {
                     this.debugLog(SEND_AH_AFTER_SWITCH);
                     mc.player.connection.sendChat("/ah");
                     this.ahSentAfterSwitch = true;
                     this.reopenWaitTicks = 70;
                  }
               } else if (mc.gui.screen() instanceof AbstractContainerScreen<?> var2 && AuctionHelper.findBuySlot(var2)) {
                  this.debugLog(AUCTION_REOPENED_CONTINUE);
                  this.waitingForAuctionReopen = false;
                  this.ahSentAfterSwitch = false;
                  this.nextActionTick = 0;
                  this.confirmWaitUntil = 0;
                  this.refreshPending = false;
                  this.refreshStartTick = -1;
                  this.lastActionTick = mc.player.tickCount - this.refreshInterval;
               } else if (this.reopenWaitTicks > 0) {
                  this.reopenWaitTicks--;
               } else {
                  this.debugLog(AUCTION_NOT_OPEN_RETRY);
                  mc.player.connection.sendChat("/ah");
                  this.reopenWaitTicks = 70;
               }
            } else if (mc.gameMode != null) {
               if (mc.gui.screen() instanceof AbstractContainerScreen<?> var2) {
                  if (mode.isMode(FUNTIME) && this.refreshPending && this.refreshStartTick >= 0) {
                     int var3_2 = mc.player.tickCount - this.refreshStartTick;
                     if (var3_2 >= 7) {
                        this.refreshPending = false;
                        this.refreshStartTick = -1;
                        this.lastActionTick = mc.player.tickCount - this.refreshInterval;
                        this.stagnantCount++;
                        this.debugLog(REFRESH_TIMEOUT, var3_2, this.stagnantCount);
                        if (this.stagnantCount >= 2) {
                           this.switchAnarchy();
                        }
                     }
                  } else if (mc.player.tickCount >= this.nextActionTick) {
                     long var3 = (long)mc.player.tickCount - this.lastActionTick;
                     if (var3 >= this.refreshInterval) {
                        AbstractContainerMenu var5 = var2.getMenu();
                        if (AuctionHelper.findBuySlot(var2) || AuctionHelper.isAuctionMenu(var5)) {
                           Slot var6 = AuctionHelper.findBuySlot(var5.slots);
                           if (var6 != null) {
                              mc.gameMode.handleContainerInput(var5.containerId, var6.index, 0, ContainerInput.QUICK_MOVE, mc.player);
                              this.nextActionTick = mc.player.tickCount + 4;
                              this.confirmWaitUntil = 0;
                           } else if (this.confirmWaitUntil <= mc.player.tickCount) {
                              this.confirmWaitUntil = 0;
                              if (var5.slots.size() > 49) {
                                 Slot var7 = (Slot)var5.slots.get(49);
                                 if (var7.hasItem()) {
                                    this.string = AuctionHelper.isAuctionMenu(var5.slots);
                                    this.refreshPending = true;
                                    this.refreshStartTick = mc.player.tickCount;
                                    mc.gameMode.handleContainerInput(var5.containerId, var7.index, 0, ContainerInput.PICKUP, mc.player);
                                    this.lastActionTick = mc.player.tickCount;
                                    this.refreshInterval = this.nextRefreshInterval();
                                    this.debugLog(CLICK_REFRESH_LOG, this.refreshInterval);
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private void switchAnarchy() {
      if (mc.player != null) {
         int var1 = mc.player.tickCount - this.lastSwitchTick;
         if (var1 < 600) {
            this.debugLog(ANARCHY_SWITCH_COOLDOWN, var1);
         } else {
            int var2 = AnarchyModeHelper.getCurrentAnarchy();
            int var3 = this.pickAnarchyId(var2, this.lastAnarchyId);
            this.debugLog(SWITCHING_ANARCHY, var2, var3);
            this.lastAnarchyId = var3;
            this.lastSwitchTick = mc.player.tickCount;
            this.stagnantCount = 0;
            this.refreshPending = false;
            this.refreshStartTick = -1;
            this.nextActionTick = 0;
            this.confirmWaitUntil = 0;
            this.string = "";
            this.lastActionTick = mc.player.tickCount;
            this.waitingForAuctionReopen = true;
            this.ahSentAfterSwitch = false;
            this.switchDelayTicks = 70;
            this.reopenWaitTicks = 0;
            mc.player.connection.sendChat("/an" + var3);
         }
      }
   }

   public AutoBuy() {
      super(AUTOBUY, AUTOBUY_PRICE_MENU, Category.Miscellaneous);
      this.string = "";
      this.autobuy2 = new ButtonSetting(AUTOBUY_NAME, () -> {
         if (mc.gui.screen() instanceof AutoBuyScreen var1) {
            var1.onClose();
         } else {
            mc.gui.setScreen(new AutoBuyScreen(this));
            this.debugLog(MENU_OPENED_VIA_SETTINGS);
         }
      });
      EventBus.subscribe(this, ContainerPacketEvent.class, this::onContainerPacket);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.autobuy2.setLabel(OPEN);
      this.addSettings(this.autobuy2);
   }

   private int nextRefreshInterval() {
      return 6 + this.random.nextInt(5);
   }

   private int pickAnarchyId(int var1, int var2) {
      int var3 = 19;

      int var4;
      do {
         var4 = 202 + this.random.nextInt(var3);
      } while (var4 == var1 || var4 == var2);

      return var4;
   }

   public void onContainerPacket(ContainerPacketEvent var1) {
      if (!this.paused) {
         if (mc.player == null) {
            this.debugLog(SKIP_PLAYER_NULL);
         } else if (mc.gameMode == null) {
            this.debugLog(SKIP_GAMEMODE_NULL);
         } else if (var1.getContainerMenu() == null) {
            this.debugLog(SKIP_MENU_NULL);
         } else if (mc.gui.screen() instanceof AbstractContainerScreen<?> var2) {
            if (this.waitingForAuctionReopen) {
               this.debugLog(SKIP_WAIT_AUCTION_OPEN);
            } else {
               AbstractContainerMenu var3 = var1.getContainerMenu();
               int var4 = var1.getContainerId();
               Slot var5 = AuctionHelper.findBuySlot(var3.slots);
               if (var5 != null) {
                  this.debugLog(CONFIRM_BUTTON_ON_SLOT, var5.index);
                  mc.gameMode.handleContainerInput(var4, var5.index, 0, ContainerInput.QUICK_MOVE, mc.player);
                  this.nextActionTick = mc.player.tickCount + 4;
                  this.confirmWaitUntil = 0;
               } else if (this.confirmWaitUntil > mc.player.tickCount) {
                  this.debugLog(SKIP_WAIT_CONFIRM_WINDOW, this.confirmWaitUntil - mc.player.tickCount);
               } else {
                  this.confirmWaitUntil = 0;
                  if (!AuctionHelper.findBuySlot(var2)) {
                     this.debugLog(SKIP_NOT_AUCTION_SCREEN, var2.getTitle().getString());
                  } else {
                     if (var1.getType() != ContainerPacketEvent.ContainerPacketType.TICK) {
                        this.checkRefreshResult(var3.slots);
                     }

                     long var6 = (long)mc.player.tickCount - this.lastPurchaseTick;
                     if (var6 < this.purchaseDelay) {
                        this.debugLog(SKIP_PURCHASE_DELAY, var6, this.purchaseDelay);
                     } else {
                        Slot var8 = this.findAffordableSlot(var3.slots);
                        if (var8 != null) {
                           this.debugLog(BUY_CLICK_SLOT, var8.index, var8.getItem().getHoverName().getString());
                           mc.gameMode.handleContainerInput(var4, var8.index, 0, ContainerInput.QUICK_MOVE, mc.player);
                           this.lastPurchaseTick = mc.player.tickCount;
                           this.purchaseDelay = this.nextPurchaseDelay();
                           this.stagnantCount = 0;
                           int var9 = 5;
                           int var10 = Math.max(this.purchaseDelay, 6);
                           this.nextActionTick = mc.player.tickCount + var10;
                           this.confirmWaitUntil = mc.player.tickCount + var9;
                        } else {
                           this.debugLog(NO_AFFORDABLE_LOT);
                        }
                     }
                  }
               }
            }
         } else {
            this.debugLog(SKIP_SCREEN_NOT_CONTAINER, mc.gui.screen());
         }
      }
   }

   private Slot findAffordableSlot(List<Slot> var1) {
      AuctionSlotPicker.SlotPickResult var2 = AuctionSlotPicker.pickSlot(
         var1,
         ServerItemsCatalog.getAllItems(),
         this.random,
         (var1x, var2x, var3x, var5, var7) -> this.debugLog(AUCTION_CANDIDATE, var1x.getDisplayName(), var2x, var3x, var5, var7)
      );
      Slot var3 = var2.slot();
      if (var3 == null) {
         return null;
      }

      this.debugLog(FIND_AFFORDABLE_SLOT, var2.candidateCount());
      return var3;
   }

   private void debugLog(String var1, Object... var2) {
      if (debug.get()) {
         ChatUtil.sendPrefixedMessage("[Автопокупка] " + var1, var2);
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.lastActionTick = NO_TICK;
      this.refreshInterval = this.nextRefreshInterval();
      this.lastPurchaseTick = NEVER_TICK;
      this.purchaseDelay = this.nextPurchaseDelay();
      this.nextActionTick = 0;
      this.refreshStartTick = -1;
      this.confirmWaitUntil = 0;
      this.switchDelayTicks = 0;
      this.reopenWaitTicks = 0;
      this.lastSwitchTick = -600;
      this.refreshPending = false;
      this.waitingForAuctionReopen = false;
      this.ahSentAfterSwitch = false;
      this.lastAnarchyId = -1;
      this.stagnantCount = 0;
      this.string = "";
      this.debugLog(ENABLED_STATE_RESET, mode.get());
   }

   private int nextPurchaseDelay() {
      return 8 + this.random.nextInt(7);
   }
}
