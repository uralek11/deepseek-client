package sg.ec;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.goals.GoalXZ;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.component.ItemContainerContents;

public class CollectorLayoutBot implements MinecraftAccess {
   private boolean waitingForAuction;
   private int pairSecondSlot;
   private long actionDelayMs;
   private boolean walkingAway;
   private final Stopwatch actionStopwatch;
   private final Stopwatch purchaseStopwatch = new Stopwatch();
   private boolean running;
   private int pairFirstSlot;
   private int shulkerAttempts;
   private static final String BUILD_STOPPED = "Сборка остановлена";
   private final Map<WantedItem, Integer> itemPriorities;
   private boolean shulkerPickupPending;
   private static final String BUILDING_LAYOUT = "Собираю раскладку";
   private final Set<Integer> handledShulkerSlots;
   private boolean purchaseGaveUp;
   private int pendingShulkerSlot;
   private static final String JOIN_LAYOUT_SERVER = "Зайдите на сервер раскладки";
   private static final String FOREIGN_ITEMS_IN_LAYOUT = "Предметов другого сервера в раскладке: %d";
   private final Stopwatch shulkerOpenStopwatch;
   private final Stopwatch delayStopwatch;
   private static final String PLAYER_NOT_FOUND = "Игрок не найден";
   private static final String COLLECTOR_LAYOUT_EMPTY = "Раскладка сборщика пуста";
   private static final String SOME_ITEMS_NOT_FOUND = "Часть предметов не нашлась";
   private final Stopwatch slotPairStopwatch;
   private final Stopwatch wanderStopwatch;
   private final Stopwatch transferStopwatch;
   private static final String AUCTION_BUSY = "Аукцион сейчас занят другой задачей";
   private static final String COLLECTOR_LAYOUT_READY = "Раскладка собрана";

   private void rememberSlotPair(int var1, int var2) {
      this.pairFirstSlot = var1;
      this.pairSecondSlot = var2;
      this.slotPairStopwatch.reset();
   }

   private void moveStackToSlot(int var1, int var2, int var3) {
      if (var3 == 40) {
         this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
         this.moveStackToSlot(var2, 40, ContainerInput.SWAP);
      } else if (var3 >= 27 && var3 < 36) {
         this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
         this.moveStackToSlot(var2, var3 - 27, ContainerInput.SWAP);
      } else {
         this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
         this.moveStackToSlot(var2, 0, ContainerInput.PICKUP);
         this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
      }
   }

   private boolean pickupShulkerToOpen(CollectorManager var1) {
      if (this.shulkerPickupPending) {
         if (!this.shulkerOpenStopwatch.hasElapsed(10000L)) {
            if (!this.delayStopwatch.hasElapsed(this.actionDelayMs)) {
               return true;
            }

            return false;
         }

         this.shulkerPickupPending = false;
         this.pendingShulkerSlot = -1;
      }

      Map<WantedItem, Integer> var2 = this.moveStackToSlot(var1, true);
      if (!this.hasShulkerToProcess(var1) && !this.countBundleItems(var1, var2)) {
         return false;
      }

      if (!this.shulkerOpenStopwatch.hasElapsed(5000L)) {
         return false;
      }

      int var3 = this.findShulkerSlotToOpen(var1, var2);
      if (var3 < 0) {
         if (++this.shulkerAttempts >= 3) {
            this.shulkerAttempts = 0;
         }

         return false;
      } else {
         this.shulkerPickupPending = true;
         this.pendingShulkerSlot = var3;
         this.shulkerAttempts = 0;
         this.shulkerOpenStopwatch.reset();
         this.transferStopwatch.reset();
         this.moveStackToSlot(var3, 1, ContainerInput.PICKUP);
         this.scheduleNextAction();
         return true;
      }
   }

   private static int countBundleItems(ItemStack var0, WantedItem var1) {
      BundleContents var2 = (BundleContents)var0.get(DataComponents.BUNDLE_CONTENTS);
      if (var2 == null) {
         return 0;
      }

      int var3 = 0;

      for (ItemStack var5 : var2.itemCopyStream().toList()) {
         if (moveStackToSlot(var1, var5)) {
            var3 += var5.getCount();
         }
      }

      return var3;
   }

   public void stopBuilding(String var1) {
      if (this.running) {
         this.running = false;
         this.walkingAway = false;
         this.shulkerPickupPending = false;
         this.waitingForAuction = false;
         this.pendingShulkerSlot = -1;
         this.cancelPathing();
         this.closeContainerScreen();
         this.itemPriorities.clear();
         this.handledShulkerSlots.clear();
         if (var1 != null && !var1.isBlank()) {
            ChatUtil.sendPrefixedMessage(var1);
         }
      }
   }

   private void cancelPathing() {
      IBaritone var1 = BaritoneAPI.getProvider().getPrimaryBaritone();
      if (var1 != null) {
         var1.getPathingBehavior().cancelEverything();
      }
   }

   private boolean startRandomWalk() {
      if (mc.player == null) {
         return false;
      }

      ThreadLocalRandom var1 = ThreadLocalRandom.current();
      int var2 = var1.nextBoolean() ? 1 : -1;
      int var3 = var1.nextBoolean() ? 1 : -1;
      int var4 = (int)mc.player.getX() + var2 * var1.nextInt(4, 8);
      int var5 = (int)mc.player.getZ() + var3 * var1.nextInt(4, 8);
      IBaritone var6 = BaritoneAPI.getProvider().getPrimaryBaritone();
      if (var6 == null) {
         return false;
      }

      this.walkingAway = true;
      this.wanderStopwatch.reset();
      var6.getCustomGoalProcess().setGoalAndPath(new GoalXZ(var4, var5));
      return true;
   }

   private boolean isCarryingItem() {
      return mc.player != null && !mc.player.containerMenu.getCarried().isEmpty();
   }

   private void moveStackToSlot(AuctionBuyBot.PurchaseOutcome var1) {
      this.waitingForAuction = true;
      this.actionStopwatch.reset();
      if (var1.bought()) {
         this.itemPriorities.remove(var1.setting());
      } else {
         this.itemPriorities.merge(var1.setting(), 1, Integer::sum);
         if (this.itemPriorities.getOrDefault(var1.setting(), 0) >= 3) {
            this.purchaseGaveUp = true;
         }
      }
   }

   private void transferPartialStack(int var1, int var2, int var3, int var4) {
      this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
      if (var3 <= var4) {
         for (int var5 = 0; var5 < var3; var5++) {
            this.moveStackToSlot(var1, 1, ContainerInput.PICKUP);
         }

         this.moveStackToSlot(var2, 0, ContainerInput.PICKUP);
      } else {
         for (int var5 = 0; var5 < var4; var5++) {
            this.moveStackToSlot(var2, 1, ContainerInput.PICKUP);
         }

         this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
      }
   }

   private static boolean isShulkerBox(ItemStack var0) {
      return var0 != null && !var0.isEmpty() && var0.is(ItemTags.SHULKER_BOXES);
   }

   private boolean hasRequiredTotems(CollectorManager var1, Map<WantedItem, Integer> var2) {
      for (Entry<WantedItem, Integer> var4 : var2.entrySet()) {
         if (var4.getKey().getStack().is(Items.TOTEM_OF_UNDYING) && this.moveStackToSlot(var1, var4.getKey()) < var4.getValue()) {
            return false;
         }
      }

      return true;
   }

   private boolean transferPartialStack(CollectorManager var1) {
      if (!this.delayStopwatch.hasElapsed(this.actionDelayMs)) {
         return true;
      }

      if (this.isCarryingItem()) {
         int var2_2 = this.findEmptyLayoutSlot(var1);
         if (var2_2 < 0) {
            return false;
         }

         this.placeCarriedItem(var2_2);
         return true;
      } else {
         Set<Integer> var2 = this.collectSatisfiedSlots(var1);

         for (int var3 = 0; var3 < 41; var3++) {
            CollectorManager.CollectorSlot var4 = var1.getSlot(var3);
            if (!var4.isEmpty()) {
               int var5 = ContainerSlotUtil.inventorySlotToMenu(var3);
               if (!var2.contains(var5)) {
                  ItemStack var6 = this.moveStackToSlot(var5);
                  if (!moveStackToSlot(var4.getItem(), var6) || var6.getCount() < var4.getCount()) {
                     int var7 = this.moveStackToSlot(var4.getItem(), var2, var5);
                     if (var7 >= 0) {
                        if (moveStackToSlot(var4.getItem(), var6)) {
                           this.swapSlots(var7, var5);
                        } else {
                           this.moveStackToSlot(var7, var5, var3);
                        }

                        this.rememberSlotPair(var7, var5);
                        this.scheduleNextAction();
                        return true;
                     }
                  }
               }
            }
         }

         return false;
      }
   }

   private static int rememberSlotPair(WantedItem var0) {
      if (CollectorManager.isTotem(var0)) {
         return 0;
      } else if (var0.getCategory() == WantedItem.WantedItemCategory.WEAPON) {
         return 1;
      } else {
         return var0.getStack().getMaxStackSize() > 1 ? 2 : 3;
      }
   }

   private int countBundleItems(CollectorManager var1, WantedItem var2) {
      int var3 = 0;

      for (int var4 = 0; var4 < 41; var4++) {
         CollectorManager.CollectorSlot var5 = var1.getSlot(var4);
         if (!var5.isEmpty()) {
            int var6 = ContainerSlotUtil.inventorySlotToMenu(var4);
            ItemStack var7 = this.countBundleItems(var6);
            if (var5.getItem() == var2 && moveStackToSlot(var2, var7)) {
               var3 += var7.getCount();
            }

            if (var5.isTotem()) {
               var3 += countBundleItems(var7, var2);
            }
         }
      }

      return var3;
   }

   private Map<WantedItem, Integer> moveStackToSlot(CollectorManager var1, boolean var2) {
      Map<WantedItem, Integer> var3 = new LinkedHashMap<>();

      for (int var4 = 0; var4 < 41; var4++) {
         CollectorManager.CollectorSlot var5 = var1.getSlot(var4);
         if (!var5.isEmpty() && !var1.isOtherServerOnly(var5.getItem())) {
            var3.merge(var5.getItem(), var5.getCount(), Integer::sum);
            if (var2) {
               for (CollectorManager.BundleItemEntry var7 : var5.getBundle()) {
                  if (!var1.isOtherServerOnly(var7.getItem())) {
                     var3.merge(var7.getItem(), var7.getCount(), Integer::sum);
                  }
               }
            }
         }
      }

      return var3;
   }

   private void placeCarriedItem(int var1) {
      if (var1 == 45) {
         this.moveStackToSlot(var1, 40, ContainerInput.SWAP);
      } else {
         int var2 = ContainerSlotUtil.menuSlotToInventory(var1);
         if (var2 >= 27 && var2 < 36) {
            this.moveStackToSlot(var1, var2 - 27, ContainerInput.SWAP);
         } else {
            this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
            this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
         }
      }
   }

   private boolean isAuctionScreen() {
      return mc.gui.screen() instanceof AbstractContainerScreen<?> var1 && AuctionHelper.findBuySlot(var1);
   }

   public void startLayoutBuild() {
      CollectorManager var1 = this.moveStackToSlot();
      if (var1 == null || mc.player == null) {
         ChatUtil.sendPrefixedMessage(PLAYER_NOT_FOUND);
      } else if (!var1.hasAnyItem()) {
         ChatUtil.sendPrefixedMessage(COLLECTOR_LAYOUT_EMPTY);
      } else if (!this.isOnLayoutServer()) {
         ChatUtil.sendPrefixedMessage(JOIN_LAYOUT_SERVER);
      } else if (this.isAuctionBusy()) {
         ChatUtil.sendPrefixedMessage(AUCTION_BUSY);
      } else {
         this.running = true;
         this.walkingAway = false;
         this.shulkerPickupPending = false;
         this.waitingForAuction = false;
         this.purchaseGaveUp = false;
         this.pendingShulkerSlot = -1;
         this.shulkerAttempts = 0;
         this.itemPriorities.clear();
         this.handledShulkerSlots.clear();
         this.closeContainerScreen();
         this.purchaseStopwatch.reset();
         this.actionStopwatch.reset();
         this.transferStopwatch.reset();
         this.shulkerOpenStopwatch.reset();
         this.delayStopwatch.reset();
         this.wanderStopwatch.reset();
         ChatUtil.sendPrefixedMessage(BUILDING_LAYOUT);
         int var2 = var1.countOtherServerItems();
         if (var2 > 0) {
            ChatUtil.sendPrefixedMessage(FOREIGN_ITEMS_IN_LAYOUT, var2);
         }
      }
   }

   private int moveStackToSlot(WantedItem var1, Set<Integer> var2, int var3) {
      AbstractContainerMenu var4 = mc.player.containerMenu;

      for (int var5 = 5; var5 < var4.slots.size(); var5++) {
         if (var5 != var3 && !var2.contains(var5) && !isShulkerBox(var4.getSlot(var5).getItem()) && moveStackToSlot(var1, var4.getSlot(var5).getItem())) {
            return var5;
         }
      }

      return -1;
   }

   private int pickupShulkerToOpen(WantedItem var1) {
      int var2 = 0;

      for (int var3_2 = 0; var3_2 < 36; var3_2++) {
         ItemStack var4 = mc.player.getInventory().getItem(var3_2);
         if (!var4.isEmpty()) {
            if (isShulkerBox(var4)) {
               var2 += this.moveStackToSlot(var4, var1);
            } else if (isFilledBundle(var4)) {
               var2 += countBundleItems(var4, var1);
            } else if (moveStackToSlot(var1, var4)) {
               var2 += var4.getCount();
            }
         }
      }

      for (EquipmentSlot var6 : CollectorManager.EQUIPMENTSLOT_TABLE) {
         ItemStack var7 = mc.player.getItemBySlot(var6);
         if (moveStackToSlot(var1, var7)) {
            var2 += Math.max(1, var7.getCount());
         }
      }

      ItemStack var3 = mc.player.getOffhandItem();
      if (moveStackToSlot(var1, var3)) {
         var2 += Math.max(1, var3.getCount());
      }

      return var2;
   }

   private AuctionBuyBot countBundleItems() {
      DeepSeekClient var1 = DeepSeekClient.getInstance();
      return var1 == null ? null : var1.getHandlerManager().getAuctionBuyBot();
   }

   private int transferPartialStack(WantedItem var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < 36; var3++) {
         ItemStack var4 = mc.player.getInventory().getItem(var3);
         if (isShulkerBox(var4)) {
            var2 += this.moveStackToSlot(var4, var1);
         }
      }

      return var2;
   }

   private void closeContainerScreen() {
      if (mc.player != null && this.isContainerScreen()) {
         mc.player.closeContainer();
      }
   }

   private boolean moveStackToSlot(CollectorManager var1, Map<WantedItem, Integer> var2, ItemStack var3) {
      WantedItem var4 = this.moveStackToSlot(var2, var3);
      if (var4 == null) {
         return false;
      }

      int var5 = var2.getOrDefault(var4, 0);
      return this.moveStackToSlot(var1, var4) < var5;
   }

   private int moveStackToSlot(ItemStack var1, WantedItem var2) {
      ItemContainerContents var3 = (ItemContainerContents)var1.get(DataComponents.CONTAINER);
      if (var3 == null) {
         return 0;
      }

      int var4 = 0;

      for (ItemStack var6 : var3.nonEmptyItemCopyStream().toList()) {
         if (moveStackToSlot(var2, var6)) {
            var4 += var6.getCount();
         }
      }

      return var4;
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.running && mc.player != null) {
         CollectorManager var2 = this.moveStackToSlot();
         if (var2 != null && this.isOnLayoutServer()) {
            AuctionBuyBot var3 = this.countBundleItems();
            if (var3 != null) {
               AuctionBuyBot.PurchaseOutcome var4_2 = var3.startPurchase();
               if (var4_2 != null) {
                  this.moveStackToSlot(var4_2);
               }

               if (var3.isActive()) {
                  return;
               }
            }

            if (this.isAuctionScreen()) {
               this.closeContainerScreen();
            }

            if (this.waitingForAuction) {
               if (!this.actionStopwatch.hasElapsed(3000L)) {
                  return;
               }

               this.waitingForAuction = false;
            }

            if (this.walkingAway) {
               if (this.wanderStopwatch.hasElapsed(3000L)) {
                  this.walkingAway = false;
                  this.cancelPathing();
               }
            } else if (!this.actionStopwatch.hasElapsed(500L) || !this.countBundleItems(var2)) {
               if (this.isContainerScreen() || !this.actionStopwatch.hasElapsed(500L) || !this.transferPartialStack(var2) && !this.rememberSlotPair(var2)) {
                  if (this.isAuctionBusy()) {
                     this.waitingForAuction = true;
                     this.actionStopwatch.reset();
                  } else if (!this.waitingForAuction) {
                     if (this.purchaseStopwatch.hasElapsed(3000L)) {
                        CollectorLayoutBot.ItemShortage var4 = this.selectPurchaseTarget(var2);
                        if (var4 == null) {
                           if (!this.hasShulkerToProcess(var2) && !this.isCarryingItem()) {
                              this.stopBuilding(this.hasMissingItems(var2) ? SOME_ITEMS_NOT_FOUND : COLLECTOR_LAYOUT_READY);
                           }
                        } else if (!this.isAuctionScreen() || !this.startRandomWalk()) {
                           int var5 = var2.serializeConfig(var4.setting());
                           this.countBundleItems().startPurchase(var4.setting(), var4.need(), var5, () -> this.transferPartialStack(var2, var4.setting()));
                           this.purchaseStopwatch.reset();
                        }
                     }
                  }
               }
            }
         } else {
            this.abortBuilding();
         }
      }
   }

   private void scheduleNextAction() {
      this.actionDelayMs = ThreadLocalRandom.current().nextInt(140, 321);
      this.delayStopwatch.reset();
      this.actionStopwatch.reset();
   }

   private Set<Integer> collectSatisfiedSlots(CollectorManager var1) {
      Set<Integer> var2 = new HashSet<>();

      for (int var3 = 0; var3 < 41; var3++) {
         CollectorManager.CollectorSlot var4 = var1.getSlot(var3);
         if (!var4.isEmpty()) {
            int var5 = ContainerSlotUtil.inventorySlotToMenu(var3);
            ItemStack var6 = this.countBundleItems(var5);
            if (moveStackToSlot(var4.getItem(), var6) && var6.getCount() >= var4.getCount()) {
               var2.add(var5);
            }
         }
      }

      return var2;
   }

   private boolean isAuctionBusy() {
      AuctionBuyBot var1 = this.countBundleItems();
      if (var1 != null && var1.isActive()) {
         return true;
      }

      DeepSeekClient var2 = DeepSeekClient.getInstance();
      if (var2 == null) {
         return false;
      }

      AutoBuy var3 = var2.getModuleManager().getModuleByName(AutoBuy.class);
      return var3 != null && var3.isEnabled() && !var3.isPaused();
   }

   private boolean isOnLayoutServer() {
      return AnarchyModeHelper.getCurrentAnarchy() > 0;
   }

   private boolean moveStackToSlot(CollectorManager var1, Map<WantedItem, Integer> var2, AbstractContainerMenu var3, int var4, int var5) {
      int var6 = ContainerSlotUtil.findFirstEmptySlot(var3, 0, var4 - 1);
      if (var6 < 0) {
         return false;
      }

      for (int var7 = var4; var7 <= var5; var7++) {
         ItemStack var8 = var3.getSlot(var7).getItem();
         if (!var8.isEmpty() && !isShulkerBox(var8)) {
            WantedItem var9 = this.moveStackToSlot(var2, var8);
            if (var9 != null) {
               int var10 = var2.getOrDefault(var9, 0);
               int var11 = this.pickupShulkerToOpen(var1, var9) + this.countBundleItems(var1, var9);
               int var12 = var11 - var10;
               if (var12 > 0) {
                  int var13 = Math.min(var12, var8.getCount());
                  int var14 = var8.getCount() - var13;
                  if (var14 == 0) {
                     this.moveStackToSlot(var7, 0, ContainerInput.QUICK_MOVE);
                     this.scheduleNextAction();
                     return true;
                  }

                  if (Math.min(var14, var13) <= 16) {
                     this.transferPartialStack(var7, var6, var14, var13);
                     this.scheduleNextAction();
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   public boolean isRunning() {
      return this.running;
   }

   private boolean isShulkerScreen() {
      return mc.gui.screen() instanceof ShulkerBoxScreen;
   }

   public CollectorLayoutBot() {
      this.actionStopwatch = new Stopwatch();
      this.transferStopwatch = new Stopwatch();
      this.shulkerOpenStopwatch = new Stopwatch();
      this.delayStopwatch = new Stopwatch();
      this.wanderStopwatch = new Stopwatch();
      this.slotPairStopwatch = new Stopwatch();
      this.itemPriorities = new IdentityHashMap<>();
      this.handledShulkerSlots = new HashSet<>();
      this.pendingShulkerSlot = -1;
      this.actionDelayMs = 200L;
      this.pairFirstSlot = -1;
      this.pairSecondSlot = -1;
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
   }

   private static boolean moveStackToSlot(WantedItem var0, ItemStack var1) {
      return AuctionItemMatcher.hasEffect(var1, var0);
   }

   private CollectorManager moveStackToSlot() {
      DeepSeekClient var1 = DeepSeekClient.getInstance();
      return var1 == null ? null : var1.getCollectorManager();
   }

   private boolean isRecentSlotPair(int var1, int var2) {
      return var1 == this.pairFirstSlot && var2 == this.pairSecondSlot && !this.slotPairStopwatch.hasElapsed(1000L);
   }

   private boolean countBundleItems(CollectorManager var1) {
      if (!this.isShulkerScreen()) {
         if (this.shulkerPickupPending) {
            this.shulkerPickupPending = false;
            this.pendingShulkerSlot = -1;
         }

         return this.pickupShulkerToOpen(var1);
      } else {
         if (!this.transferStopwatch.hasElapsed(1500L) && this.shulkerPickupPending) {
            return true;
         }

         AbstractContainerMenu var2 = mc.player.containerMenu;
         int var3 = ContainerSlotUtil.findFirstEmptySlot(var2);
         int var4 = var2.slots.size() - 1;
         Map<WantedItem, Integer> var5 = this.moveStackToSlot(var1, true);
         int var6 = ContainerSlotUtil.findFirstEmptySlot(var2, var3, var4);
         if (var6 >= 0) {
            for (int var7 = 0; var7 < var3; var7++) {
               ItemStack var8 = var2.getSlot(var7).getItem();
               if (!var8.isEmpty() && this.moveStackToSlot(var1, var5, var8)) {
                  this.moveStackToSlot(var7, 0, ContainerInput.QUICK_MOVE);
                  this.scheduleNextAction();
                  return true;
               }
            }
         }

         if (this.moveStackToSlot(var1, var5, var2, var3, var4)) {
            return true;
         }

         this.shulkerPickupPending = false;
         this.pendingShulkerSlot = -1;
         this.closeContainerScreen();
         this.shulkerOpenStopwatch.reset();
         return true;
      }
   }

   private int moveStackToSlot(CollectorManager var1, WantedItem var2) {
      int var3 = this.pickupShulkerToOpen(var2);
      var3 += this.transferPartialStack(var2);
      return var3 + this.countBundleItems(var1, var2);
   }

   private boolean rememberSlotPair(CollectorManager var1) {
      if (!this.delayStopwatch.hasElapsed(this.actionDelayMs)) {
         return true;
      }

      Set<Integer> var2 = this.collectSatisfiedSlots(var1);

      for (int var3 = 0; var3 < 41; var3++) {
         CollectorManager.CollectorSlot var4 = var1.getSlot(var3);
         if (var4.isTotem() && !var4.getBundle().isEmpty()) {
            int var5 = ContainerSlotUtil.inventorySlotToMenu(var3);
            ItemStack var6 = this.moveStackToSlot(var5);
            if (isFilledBundle(var6)) {
               Map<WantedItem, Integer> var7 = new LinkedHashMap<>();

               for (CollectorManager.BundleItemEntry var9_2 : var4.getBundle()) {
                  var7.merge(var9_2.getItem(), var9_2.getCount(), Integer::sum);
               }

               for (Entry<WantedItem, Integer> var9 : var7.entrySet()) {
                  int var10 = countBundleItems(var6, var9.getKey());
                  if (var10 < var9.getValue()) {
                     int var11 = this.moveStackToSlot(var9.getKey(), var2, var5);
                     if (var11 >= 0 && !this.isRecentSlotPair(var11, var5)) {
                        this.moveStackToSlot(var11, 0, ContainerInput.PICKUP);
                        this.moveStackToSlot(var5, 0, ContainerInput.PICKUP);
                        this.rememberSlotPair(var11, var5);
                        this.scheduleNextAction();
                        return true;
                     }
                  }
               }
            }
         }
      }

      return false;
   }

   private void moveStackToSlot(int var1, int var2, ContainerInput var3) {
      if (mc.player != null && mc.gameMode != null) {
         mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, var1, var2, var3, mc.player);
      }
   }

   private ItemStack moveStackToSlot(int var1) {
      if (this.isContainerScreen() && !this.isAuctionScreen()) {
         AbstractContainerMenu var2 = mc.player.containerMenu;
         if (var1 >= 0 && var1 < var2.slots.size()) {
            return var2.getSlot(var1).getItem();
         }
      }

      return this.countBundleItems(var1);
   }

   private int findShulkerSlotToOpen(CollectorManager var1, Map<WantedItem, Integer> var2) {
      if (this.shulkerAttempts >= 3) {
         return -1;
      }

      AbstractContainerMenu var3 = mc.player.containerMenu;
      boolean var4 = this.countBundleItems(var1, var2);
      boolean var5 = var2.entrySet().stream().anyMatch(var2x -> this.moveStackToSlot(var1, (WantedItem)var2x.getKey()) < (Integer)var2x.getValue());

      for (int var6 = 9; var6 <= 44 && var6 < var3.slots.size(); var6++) {
         ItemStack var7 = var3.getSlot(var6).getItem();
         if (isShulkerBox(var7)) {
            ItemContainerContents var8 = (ItemContainerContents)var7.get(DataComponents.CONTAINER);
            int var9 = 0;
            if (var8 != null) {
               for (ItemStack var11 : var8.nonEmptyItemCopyStream().toList()) {
                  var9++;
               }
            }

            if (var4 && var9 < 27) {
               return var6;
            }

            if (var5 && var9 > 0 && !this.handledShulkerSlots.contains(var6)) {
               return var6;
            }
         }
      }

      return -1;
   }

   public void abortBuilding() {
      this.stopBuilding(null);
   }

   private void swapSlots(int var1, int var2) {
      this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
      this.moveStackToSlot(var2, 0, ContainerInput.PICKUP);
      this.moveStackToSlot(var1, 0, ContainerInput.PICKUP);
   }

   private boolean countBundleItems(CollectorManager var1, Map<WantedItem, Integer> var2) {
      for (Entry<WantedItem, Integer> var4 : var2.entrySet()) {
         if (this.pickupShulkerToOpen(var4.getKey()) + this.countBundleItems(var1, var4.getKey()) > var4.getValue()) {
            return true;
         }
      }

      return false;
   }

   private WantedItem moveStackToSlot(Map<WantedItem, Integer> var1, ItemStack var2) {
      for (WantedItem var4 : var1.keySet()) {
         if (moveStackToSlot(var4, var2)) {
            return var4;
         }
      }

      return null;
   }

   private static boolean isFilledBundle(ItemStack var0) {
      if (var0 != null && !var0.isEmpty()) {
         BundleContents var1 = (BundleContents)var0.get(DataComponents.BUNDLE_CONTENTS);
         return var1 != null && !var1.isEmpty();
      } else {
         return false;
      }
   }

   private boolean hasShulkerToProcess(CollectorManager var1) {
      return this.findShulkerSlotToOpen(var1, this.moveStackToSlot(var1, true)) >= 0;
   }

   public void toggle() {
      if (this.running) {
         this.stopBuilding(BUILD_STOPPED);
      } else {
         this.startLayoutBuild();
      }
   }

   private ItemStack countBundleItems(int var1) {
      if (mc.player == null) {
         return ItemStack.EMPTY;
      } else if (var1 == 45) {
         return mc.player.getOffhandItem();
      } else if (var1 >= 5 && var1 <= 8) {
         EquipmentSlot[] var2 = CollectorManager.EQUIPMENTSLOT_TABLE;
         return mc.player.getItemBySlot(var2[var1 - 5]);
      } else if (var1 >= 36 && var1 <= 44) {
         return mc.player.getInventory().getItem(var1 - 36);
      } else {
         return var1 >= 9 && var1 <= 35 ? mc.player.getInventory().getItem(var1) : ItemStack.EMPTY;
      }
   }

   private boolean hasMissingItems(CollectorManager var1) {
      if (!this.purchaseGaveUp && this.itemPriorities.isEmpty()) {
         Map<WantedItem, Integer> var2 = this.moveStackToSlot(var1, true);
         if (!this.hasRequiredTotems(var1, var2)) {
            var2 = this.moveStackToSlot(var1, false);
         }

         for (Entry<WantedItem, Integer> var4 : var2.entrySet()) {
            if (var4.getValue() - this.moveStackToSlot(var1, var4.getKey()) > 0) {
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private CollectorLayoutBot.ItemShortage selectPurchaseTarget(CollectorManager var1) {
      Map<WantedItem, Integer> var2 = this.moveStackToSlot(var1, true);
      if (!this.hasRequiredTotems(var1, var2)) {
         var2 = this.moveStackToSlot(var1, false);
      }

      CollectorLayoutBot.ItemShortage var3 = null;

      for (Entry<WantedItem, Integer> var5 : var2.entrySet()) {
         int var6 = var5.getValue() - this.moveStackToSlot(var1, var5.getKey());
         if (var6 > 0) {
            if (this.itemPriorities.getOrDefault(var5.getKey(), 0) >= 3) {
               this.purchaseGaveUp = true;
            } else {
               CollectorLayoutBot.ItemShortage var7 = new CollectorLayoutBot.ItemShortage(var5.getKey(), var6);
               if (var3 == null || rememberSlotPair(var5.getKey()) < rememberSlotPair(var3.setting())) {
                  var3 = var7;
               }
            }
         }
      }

      return var3;
   }

   private int transferPartialStack(CollectorManager var1, WantedItem var2) {
      Map<WantedItem, Integer> var3 = this.moveStackToSlot(var1, true);
      int var4 = var3.getOrDefault(var2, 0);
      return Math.max(0, var4 - this.moveStackToSlot(var1, var2));
   }

   private int pickupShulkerToOpen(CollectorManager var1, WantedItem var2) {
      if (mc.player == null) {
         return 0;
      }

      int var3 = 0;
      AbstractContainerMenu var4 = mc.player.containerMenu;
      int var5 = ContainerSlotUtil.findFirstEmptySlot(var4);

      for (int var6 = var5; var6 < var4.slots.size(); var6++) {
         ItemStack var7 = var4.getSlot(var6).getItem();
         if (moveStackToSlot(var2, var7)) {
            var3 += var7.getCount();
         }
      }

      return var3;
   }

   private boolean isContainerScreen() {
      return mc.gui.screen() instanceof AbstractContainerScreen;
   }

   private int findEmptyLayoutSlot(CollectorManager var1) {
      for (int var2 = 0; var2 < 41; var2++) {
         if (!var1.getSlot(var2).isEmpty()) {
            int var3 = ContainerSlotUtil.inventorySlotToMenu(var2);
            if (this.countBundleItems(var3).isEmpty()) {
               return var3;
            }
         }
      }

      return -1;
   }

   private record ItemShortage(WantedItem setting, int need) {
   }
}
