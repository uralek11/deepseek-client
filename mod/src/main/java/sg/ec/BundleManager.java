package sg.ec;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.IntUnaryOperator;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundSelectBundleItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BundleContents;
import sg.mx.MultiPlayerGameModeMixin;

public class BundleManager implements MinecraftAccess {
   private final Map<String, BundleManager.BundleActionState> actionStates = new HashMap<>();
   private static final int SWAP_DELAY_TICKS = 2;

   public BundleManager() {
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
   }

   public void cancel(String var1) {
      this.actionStates.remove(var1);
      this.releaseInputLock(var1);
   }

   public void startSwap(String var1, int var2, int var3, InteractionHand var4, BundleManager.BundleBypassMode var5, WantedItem var6) {
      this.startSwap(var1, var2, var3, var4, var5, var6, null);
   }

   private void clearPendingSlots(BundleManager.BundleActionState var1) {
      var1.bundleSlot = -1;
      var1.tempBundleSlot = -1;
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.gameMode != null && !this.actionStates.isEmpty()) {
         Iterator<Entry<String, BundleManager.BundleActionState>> var2 = this.actionStates.entrySet().iterator();

         while (var2.hasNext()) {
            Entry<String, BundleManager.BundleActionState> var3 = var2.next();
            BundleManager.BundleActionState var4 = var3.getValue();
            if (var4.delayTicks > 0) {
               var4.delayTicks--;
            } else if (this.processState(var3.getKey(), var4)) {
               var2.remove();
            }
         }
      }
   }

   private void executeSwap(BundleManager.BundleActionState var1) {
      if (var1.usesMoveItem) {
         InteractionHelper.moveItem(var1.sourceSlot, var1.destinationSlot);
      } else if (var1.hand == InteractionHand.OFF_HAND) {
         InteractionHelper.moveToOffhand(var1.sourceSlot);
      } else {
         InteractionHelper.moveStackToSlot(var1.sourceSlot, var1.restoreSlot);
      }
   }

   private boolean moveBundleToFreeSlot(BundleManager.BundleActionState var1) {
      if (mc.player.containerMenu == mc.player.inventoryMenu && mc.player.containerMenu.getCarried().isEmpty()) {
         int var2 = InteractionHelper.findEmptySlot(var1.bundleSlot);
         if (var2 == -1 && var1.slotFallback != null) {
            var2 = var1.slotFallback.applyAsInt(var1.bundleSlot);
         }

         if (var2 < 0 || var2 >= 36 || var2 == var1.bundleSlot || !InteractionHelper.getStack(var2).isEmpty()) {
            return false;
         }

         if (!this.dispatchSlotAction(var1.bundleSlot, var2)) {
            return false;
         }

         var1.tempBundleSlot = var2;
         return true;
      } else {
         return false;
      }
   }

   private void selectSlotDirect(int var1) {
      this.selectInventorySlot(var1);
   }

   private void startSwap(String var1, BundleManager.BundleActionState var2, int var3, BundleManager.BundleBypassMode var4) {
      var2.bundleSlot = var3;
      var2.step = BundleManager.BundleStep.BUNDLE_PREP;
      this.startSwap(var1, var4);
      this.actionStates.put(var1, var2);
   }

   private void runCompletion(BundleManager.BundleActionState var1) {
      if (!var1.hasRunCompletion && var1.completion != null) {
         var1.hasRunCompletion = true;
         var1.completion.run();
      }

      InteractionHelper.useItemFromInventory(var1.hand);
   }

   public void startSwap(String var1, int var2, int var3, BundleManager.BundleBypassMode var4, WantedItem var5, int var6) {
      if (this.selectInventorySlot(var1) && var2 >= 0) {
         BundleManager.BundleActionState var7 = new BundleManager.BundleActionState(InteractionHand.MAIN_HAND, var4, var3, var5, true, var6, null, null);
         if (var6 < 0 && !InteractionHelper.hasBundleItems(var2)) {
            this.startSwap(var1, var7, var2);
         } else {
            this.startSwap(var1, var7, var2, var4);
         }
      }
   }

   private void startSwap(BundleManager.BundleActionState var1, int var2, int var3, boolean var4) {
      if (var1.usesMoveItem) {
         InteractionHelper.moveItem(var2, var1.destinationSlot);
         InteractionHelper.closeContainer();
      } else {
         if (var1.hand == InteractionHand.OFF_HAND) {
            InteractionHelper.moveToOffhand(var2);

            try {
               this.runCompletion(var1);
            } finally {
               InteractionHelper.moveToOffhand(var2);
            }
         } else if (var2 < 9) {
            this.selectSlotDirect(var2);

            try {
               this.runCompletion(var1);
            } finally {
               this.selectSlotDirect(var3);
            }
         } else {
            InteractionHelper.moveStackToSlot(var2, var3);

            try {
               this.runCompletion(var1);
            } finally {
               InteractionHelper.moveStackToSlot(var2, var3);
            }
         }

         if (var4) {
            InteractionHelper.closeContainer();
         }
      }
   }

   private boolean startSwap(String var1, BundleManager.BundleActionState var2, int var3) {
      return this.processState(var3, var2.destinationSlot) ? this.runCompletion(var1, var2) : this.startSwap(var1, var2, var3, -1, true);
   }

   private void selectInventorySlot(int var1) {
      mc.player.getInventory().setSelectedSlot(var1);
      ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
   }

   private void releaseInputLock(String var1) {
      InputLockManager.releaseLock(var1);
   }

   private void insertItemIntoBundle(BundleManager.BundleActionState var1) {
      if (var1.bundleSlot != -1 && var1.tempBundleSlot != -1 && mc.player != null && mc.gameMode != null) {
         ItemStack var2 = InteractionHelper.getStack(var1.tempBundleSlot);
         if (!var2.isEmpty() && mc.player.containerMenu.getCarried().isEmpty()) {
            InteractionHelper.findItemSlot(InteractionHelper.toContainerSlot(var1.tempBundleSlot), 0);
            if (mc.player.containerMenu.getCarried().isEmpty()) {
               InteractionHelper.closeContainer();
               this.clearPendingSlots(var1);
            } else {
               InteractionHelper.findItemSlot(InteractionHelper.toContainerSlot(var1.bundleSlot), 0);
               if (!mc.player.containerMenu.getCarried().isEmpty()) {
                  InteractionHelper.findItemSlot(InteractionHelper.toContainerSlot(var1.tempBundleSlot), 0);
               }

               InteractionHelper.closeContainer();
               this.clearPendingSlots(var1);
            }
         } else {
            this.clearPendingSlots(var1);
         }
      }
   }

   private boolean dispatchSlotAction(String var1, BundleManager.BundleActionState var2, int var3) {
      if (var2.hand == InteractionHand.OFF_HAND) {
         return this.processState(var1, var2, var3);
      } else {
         int var4 = var2.destinationSlot;
         if (var3 == var4) {
            this.runCompletion(var2);
            return this.runCompletion(var1, var2);
         } else if (var2.bypassMode == BundleManager.BundleBypassMode.DIRECT) {
            this.startSwap(var2, var3, var4, var3 >= 9);
            return this.runCompletion(var1, var2);
         } else if (var2.bypassMode == BundleManager.BundleBypassMode.GRIM) {
            this.beginGrimSwap(var1, var2, var3, var4);
            return false;
         } else if (var3 < 9) {
            this.selectInventorySlot(var3);
            var2.restoreSlot = var4;
            var2.step = BundleManager.BundleStep.HOTBAR_USE;
            this.actionStates.put(var1, var2);
            return false;
         } else {
            return this.beginInventorySwap(var1, var2, var3, var4);
         }
      }
   }

   private boolean processState(String var1, BundleManager.BundleActionState var2) {
      return switch (var2.step) {
         case BUNDLE_PREP -> this.startSwap(var1, var2);
         case GRIM_BUNDLE_WAIT -> var2.usesMoveItem
            ? this.startSwap(var1, var2, var2.tempBundleSlot)
            : this.dispatchSlotAction(var1, var2, var2.tempBundleSlot);
         case GRIM_PAUSE -> {
            this.restoreHotbar(var2);
            yield this.runCompletion(var1, var2);
         }
         case HOTBAR_USE -> {
            this.runCompletion(var2);
            this.startSwap(var2, BundleManager.BundleStep.HOTBAR_RESTORE, 2);
            yield false;
         }
         case HOTBAR_RESTORE -> {
            this.selectInventorySlot(var2.restoreSlot);
            var2.restoreSlot = -1;
            yield this.runCompletion(var1, var2);
         }
         case INV_WAIT -> {
            var2.step = BundleManager.BundleStep.INV_SWAP;
            yield false;
         }
         case INV_SWAP -> {
            this.executeSwap(var2);
            InteractionHelper.closeContainer();
            if (var2.usesMoveItem) {
               var2.sourceSlot = -1;
               var2.restoreSlot = -1;
               yield this.runCompletion(var1, var2);
            } else {
               this.runCompletion(var2);
               this.startSwap(var2, BundleManager.BundleStep.INV_RESTORE, 2);
               yield false;
            }
         }
         case INV_USE -> {
            this.runCompletion(var2);
            this.startSwap(var2, BundleManager.BundleStep.INV_RESTORE, 2);
            yield false;
         }
         case INV_RESTORE -> {
            this.executeSwap(var2);
            InteractionHelper.closeContainer();
            var2.sourceSlot = -1;
            var2.restoreSlot = -1;
            yield this.runCompletion(var1, var2);
         }
         case BUNDLE_RESTORE -> {
            this.insertItemIntoBundle(var2);
            this.startSwap(var2, BundleManager.BundleStep.RELEASE, 2);
            yield false;
         }
         case RELEASE -> {
            this.releaseInputLock(var1);
            yield true;
         }
      };
   }

   private void beginGrimSwap(String var1, BundleManager.BundleActionState var2, int var3, int var4) {
      var2.sourceSlot = var3;
      var2.restoreSlot = var4;
      var2.step = BundleManager.BundleStep.GRIM_PAUSE;
      this.lockInput(var1);
      this.actionStates.put(var1, var2);
   }

   public void startSwap(String var1, int var2, int var3, InteractionHand var4, BundleManager.BundleBypassMode var5, WantedItem var6, Runnable var7) {
      this.startSwap(var1, var2, var3, var4, var5, var6, var7, null);
   }

   private void startSwap(BundleManager.BundleActionState var1, BundleManager.BundleStep var2, int var3) {
      var1.step = var2;
      var1.delayTicks = var3;
   }

   public boolean isBusy(String var1) {
      return this.actionStates.containsKey(var1);
   }

   private boolean beginInventorySwap(String var1, BundleManager.BundleActionState var2, int var3, int var4) {
      var2.sourceSlot = var3;
      var2.restoreSlot = var4;
      var2.step = BundleManager.BundleStep.INV_WAIT;
      var2.delayTicks = var2.usesMoveItem && !this.hasTempBundle(var2) ? 2 : 0;
      this.lockInput(var1);
      this.actionStates.put(var1, var2);
      return false;
   }

   private void restoreHotbar(BundleManager.BundleActionState var1) {
      this.startSwap(var1, var1.sourceSlot, var1.restoreSlot, true);
      var1.sourceSlot = -1;
      var1.restoreSlot = -1;
   }

   private void lockInput(String var1) {
      InputLockManager.onHotbarScroll(var1, true, true);
   }

   private boolean dispatchSlotAction(String var1, BundleManager.BundleActionState var2) {
      if (var2.bypassMode == BundleManager.BundleBypassMode.GRIM) {
         this.startSwap(var2, BundleManager.BundleStep.GRIM_BUNDLE_WAIT, 1);
         this.lockInput(var1);
         this.actionStates.put(var1, var2);
         return false;
      } else {
         return var2.usesMoveItem ? this.startSwap(var1, var2, var2.tempBundleSlot) : this.dispatchSlotAction(var1, var2, var2.tempBundleSlot);
      }
   }

   private boolean processState(String var1, BundleManager.BundleActionState var2, int var3) {
      if (var3 == 45) {
         this.runCompletion(var2);
         return this.runCompletion(var1, var2);
      } else {
         return this.startSwap(var1, var2, var3, 40, true);
      }
   }

   private boolean dispatchSlotAction(int var1, int var2) {
      if (!mc.player.containerMenu.getCarried().isEmpty()) {
         return false;
      } else {
         InteractionHelper.findItemSlot(InteractionHelper.toContainerSlot(var1), 1);
         if (mc.player.containerMenu.getCarried().isEmpty()) {
            InteractionHelper.closeContainer();
            return false;
         } else {
            InteractionHelper.findItemSlot(InteractionHelper.toContainerSlot(var2), 0);
            InteractionHelper.closeContainer();
            return mc.player.containerMenu.getCarried().isEmpty() && !InteractionHelper.getStack(var2).isEmpty();
         }
      }
   }

   private boolean selectInventorySlot(String var1) {
      return mc.player != null && mc.gameMode != null && var1 != null && !var1.isEmpty() && !this.isBusy(var1);
   }

   private boolean processState(int var1, int var2) {
      return var2 != 40 && var2 != 45 ? var1 == var2 : var1 == 45;
   }

   private boolean startSwap(String var1, BundleManager.BundleActionState var2) {
      if (var2.bypassMode != BundleManager.BundleBypassMode.HOLY_WORLD) {
         if (var2.prepPhase == 0) {
            if (!this.selectBundleContent(var2)) {
               this.releaseInputLock(var1);
               return true;
            }

            var2.prepPhase = 1;
         }

         if (var2.prepPhase == 1) {
            if (!this.moveBundleToFreeSlot(var2)) {
               this.releaseInputLock(var1);
               return true;
            }

            var2.prepPhase = 2;
         }

         return this.dispatchSlotAction(var1, var2);
      } else {
         return switch (var2.prepPhase++) {
            case 0 -> {
               this.startSwap(var2, BundleManager.BundleStep.BUNDLE_PREP, 2);
               yield false;
            }
            case 1 -> {
               if (!this.selectBundleContent(var2)) {
                  this.releaseInputLock(var1);
                  yield true;
               } else if (!this.moveBundleToFreeSlot(var2)) {
                  this.releaseInputLock(var1);
                  yield true;
               } else {
                  this.lockInput(var1);
                  this.startSwap(var2, BundleManager.BundleStep.BUNDLE_PREP, 2);
                  yield false;
               }
            }
            default -> this.dispatchSlotAction(var1, var2);
         };
      }
   }

   private void startSwap(String var1, BundleManager.BundleBypassMode var2) {
      if (var2 == BundleManager.BundleBypassMode.HOLY_WORLD) {
         this.lockInput(var1);
      }
   }

   private void startSwap(int var1, ItemStack var2, int var3) {
      if (mc.getConnection() != null && BundleItem.getSelectedItemIndex(var2) != var3) {
         BundleItem.toggleSelectedItem(var2, var3);
         mc.getConnection().send(new ServerboundSelectBundleItemPacket(InteractionHelper.toContainerSlot(var1), var3));
      }
   }

   private boolean startSwap(String var1, BundleManager.BundleActionState var2, int var3, int var4, boolean var5) {
      if (var2.bypassMode == BundleManager.BundleBypassMode.DIRECT) {
         this.startSwap(var2, var3, var4, var5);
         return this.runCompletion(var1, var2);
      } else if (var2.bypassMode == BundleManager.BundleBypassMode.GRIM) {
         this.beginGrimSwap(var1, var2, var3, var4);
         return false;
      } else {
         return this.beginInventorySwap(var1, var2, var3, var4);
      }
   }

   public void startSwap(String var1, int var2, int var3, InteractionHand var4, BundleManager.BundleBypassMode var5) {
      this.startSwap(var1, var2, var3, var4, var5, null);
   }

   private boolean selectBundleContent(BundleManager.BundleActionState var1) {
      ItemStack var2 = InteractionHelper.getStack(var1.bundleSlot);
      BundleContents var3 = (BundleContents)var2.get(DataComponents.BUNDLE_CONTENTS);
      if (var3 == null || var3.isEmpty()) {
         return false;
      }

      if (var1.wantedItem == null && var1.contentIndex < 0) {
         return true;
      }

      int var4 = var1.contentIndex >= 0 ? var1.contentIndex : InteractionHelper.findPotionSlot(var3, var1.wantedItem);
      if (var4 == -1) {
         return false;
      }

      this.startSwap(var1.bundleSlot, var2, var4);
      return true;
   }

   private boolean runCompletion(String var1, BundleManager.BundleActionState var2) {
      if (this.hasTempBundle(var2)) {
         this.insertItemIntoBundle(var2);
      }

      this.releaseInputLock(var1);
      return true;
   }

   public boolean isActive() {
      return !this.actionStates.isEmpty();
   }

   private boolean hasTempBundle(BundleManager.BundleActionState var1) {
      return var1.bundleSlot != -1 && var1.tempBundleSlot != -1;
   }

   public void startSwap(
      String var1, int var2, int var3, InteractionHand var4, BundleManager.BundleBypassMode var5, WantedItem var6, Runnable var7, IntUnaryOperator var8
   ) {
      if (this.selectInventorySlot(var1)) {
         BundleManager.BundleActionState var9 = new BundleManager.BundleActionState(var4, var5, var3, var6, false, -1, var7, var8);
         if (InteractionHelper.hasBundleItems(var2)) {
            this.startSwap(var1, var9, var2, var5);
         } else {
            this.dispatchSlotAction(var1, var9, var2);
         }
      }
   }

   public void startSwap(String var1, int var2, int var3, BundleManager.BundleBypassMode var4) {
      this.startSwap(var1, var2, var3, var4, null, -1);
   }

   private static class BundleActionState {
      private int prepPhase;
      private int delayTicks;
      private int restoreSlot;
      private boolean hasRunCompletion;
      private int bundleSlot;
      private final BundleManager.BundleBypassMode bypassMode;
      private final boolean usesMoveItem;
      private final int destinationSlot;
      private final IntUnaryOperator slotFallback;
      private BundleManager.BundleStep step = BundleManager.BundleStep.BUNDLE_PREP;
      private final WantedItem wantedItem;
      private final Runnable completion;
      private final int contentIndex;
      private final InteractionHand hand;
      private int sourceSlot;
      private int tempBundleSlot;

      private BundleActionState(
         InteractionHand var1, BundleManager.BundleBypassMode var2, int var3, WantedItem var4, boolean var5, int var6, Runnable var7, IntUnaryOperator var8
      ) {
         this.restoreSlot = -1;
         this.sourceSlot = -1;
         this.bundleSlot = -1;
         this.tempBundleSlot = -1;
         this.hand = var1;
         this.bypassMode = var2;
         this.destinationSlot = var3;
         this.wantedItem = var4;
         this.usesMoveItem = var5;
         this.contentIndex = var6;
         this.completion = var7;
         this.slotFallback = var8;
      }
   }

   public enum BundleBypassMode {
      HOLY_WORLD,
      DIRECT,
      GRIM;

      public static final String[] MODE_NAMES = new String[]{"Прямой", "HolyWorld", "Grim"};

      public static BundleManager.BundleBypassMode fromSetting(ModeSetting var0) {
         if (var0.isMode("HolyWorld") || var0.isMode("ХолиВорлд")) {
            return HOLY_WORLD;
         } else {
            return !var0.isMode("Grim") && !var0.isMode("Грим") ? DIRECT : GRIM;
         }
      }
   }

   private enum BundleStep {
      BUNDLE_PREP,
      GRIM_BUNDLE_WAIT,
      GRIM_PAUSE,
      HOTBAR_USE,
      HOTBAR_RESTORE,
      INV_WAIT,
      INV_SWAP,
      INV_USE,
      INV_RESTORE,
      BUNDLE_RESTORE,
      RELEASE;
   }
}
