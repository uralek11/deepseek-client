package sg.ec;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult.Type;
import sg.mx.MultiPlayerGameModeMixin;

public class AutoTool extends Module {
   private int packetSavedSlot;
   private static final String LEGIT = "Легитный";
   private LocalPlayer ownerPlayer;
   private int swappedHotbarSlot;
   private int activeToolSlot;
   private int originalHotbarSlot;
   private int swappedInventorySlot;
   private ItemStack inventoryStack;
   private static final String AUTO_TOOL = "Auto Tool";
   private static final String AUTO_TOOL_SELECT = "Выбирает инструмент под блок и возвращает после копания";
   private static final String PACKET = "Пакетный";
   private ItemStack hotbarStack;
   private static final String MODE = "Режим";
   private static final String TAKE_FROM_INVENTORY = "Брать из инвентаря";
   private int inactiveTicks;
   private final ModeSetting mode;
   private boolean manualSwitch;
   private final BooleanSetting takeFromInventory;

   private void selectSlot(int var1) {
      mc.player.getInventory().setSelectedSlot(var1);
      ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
   }

   private void finishSwitch(boolean var1) {
      if (this.ownerPlayer == mc.player && mc.player != null && mc.gameMode != null) {
         boolean var2 = mc.player.getInventory().getSelectedSlot() == this.activeToolSlot;
         this.restoreInventorySwap();
         if (var1 && var2 && this.originalHotbarSlot >= 0) {
            this.selectSlot(this.originalHotbarSlot);
         }
      }

      this.resetState();
   }

   private void resetState() {
      if (mc.player != null && mc.gameMode != null && this.packetSavedSlot >= 0) {
         mc.player.getInventory().setSelectedSlot(this.packetSavedSlot);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      }

      this.packetSavedSlot = -1;
      this.ownerPlayer = null;
      this.originalHotbarSlot = this.activeToolSlot = this.swappedInventorySlot = this.swappedHotbarSlot = -1;
      this.inactiveTicks = 0;
      this.inventoryStack = this.hotbarStack = ItemStack.EMPTY;
      this.manualSwitch = false;
   }

   @Override
   public void onDisable() {
      this.finishSwitch(true);
      super.onDisable();
   }

   private boolean matchesInventoryStack(ItemStack var1) {
      if (var1.isEmpty()) {
         return true;
      }

      if (!var1.is(this.inventoryStack.getItem())) {
         return false;
      }

      ItemStack var2 = this.inventoryStack.copy();
      if (var2.isDamageableItem()) {
         var2.setDamageValue(var1.getDamageValue());
      }

      return ItemStack.isSameItemSameComponents(var2, var1);
   }

   private void restoreInventorySwap() {
      if (this.swappedInventorySlot >= 0 && this.ownerPlayer == mc.player) {
         if (this.matchesInventoryStack(mc.player.getInventory().getItem(this.swappedHotbarSlot))
            && ItemStack.isSameItemSameComponents(this.hotbarStack, mc.player.getInventory().getItem(this.swappedInventorySlot))) {
            InteractionHelper.moveStackToSlot(this.swappedInventorySlot, this.swappedHotbarSlot);
         }

         this.swappedInventorySlot = this.swappedHotbarSlot = -1;
         this.inventoryStack = this.hotbarStack = ItemStack.EMPTY;
      }
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.gameMode != null && (this.ownerPlayer == null || this.ownerPlayer == mc.player)) {
         if (!this.mode.isMode(PACKET)) {
            if (!mc.options.keyAttack.isDown()) {
               this.manualSwitch = false;
            }

            if (this.activeToolSlot >= 0) {
               if (mc.player.getInventory().getSelectedSlot() != this.activeToolSlot) {
                  this.finishSwitch(false);
                  this.manualSwitch = mc.options.keyAttack.isDown();
               } else if (mc.player.isAlive() && !mc.player.isUsingItem() && mc.gui.screen() == null) {
                  if (!mc.gameMode.isDestroying() && (!mc.options.keyAttack.isDown() || mc.hitResult == null || mc.hitResult.getType() != Type.BLOCK)) {
                     if (++this.inactiveTicks >= 2) {
                        this.finishSwitch(true);
                     }
                  } else {
                     this.inactiveTicks = 0;
                  }
               } else {
                  this.finishSwitch(true);
               }
            }
         }
      } else {
         this.resetState();
      }
   }

   public AutoTool() {
      super(AUTO_TOOL, AUTO_TOOL_SELECT, Category.Player);
      this.mode = new ModeSetting(MODE, LEGIT, LEGIT, PACKET);
      this.takeFromInventory = new BooleanSetting(TAKE_FROM_INVENTORY, true);
      this.originalHotbarSlot = -1;
      this.activeToolSlot = -1;
      this.swappedInventorySlot = -1;
      this.swappedHotbarSlot = -1;
      this.inventoryStack = ItemStack.EMPTY;
      this.hotbarStack = ItemStack.EMPTY;
      this.packetSavedSlot = -1;
      this.takeFromInventory.visibleWhen(() -> this.mode.isMode(LEGIT));
      this.addSettings(this.mode, this.takeFromInventory);
      EventBus.subscribe(this, BlockDamageEvent.class, this::onBlockDamage);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, var1 -> this.resetState());
   }

   public void onBlockDamage(BlockDamageEvent var1) {
      if (mc.player != null && mc.gameMode != null) {
         if (this.mode.isMode(PACKET)) {
            if (var1.getPhase() == BlockDamageEvent.DamagePhase.START) {
               if (this.packetSavedSlot < 0) {
                  this.packetSavedSlot = mc.player.getInventory().getSelectedSlot();
               }

               int var2 = InteractionHelper.findBestFood(var1.getBlockState());
               if (var2 != -1) {
                  mc.player.getInventory().setSelectedSlot(var2);
                  ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
               }
            } else if (this.packetSavedSlot >= 0) {
               mc.player.getInventory().setSelectedSlot(this.packetSavedSlot);
               ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
               this.packetSavedSlot = -1;
            }
         } else if (var1.getPhase() == BlockDamageEvent.DamagePhase.START
            && !mc.player.isCreative()
            && !mc.player.isUsingItem()
            && mc.gui.screen() == null
            && mc.options.keyAttack.isDown()) {
            if (this.ownerPlayer != null && this.ownerPlayer != mc.player) {
               this.resetState();
            }

            if (this.activeToolSlot >= 0 && mc.player.getInventory().getSelectedSlot() != this.activeToolSlot) {
               this.finishSwitch(false);
               this.manualSwitch = true;
            }

            if (!this.manualSwitch && !DeepSeekClient.getInstance().getHandlerManager().getBundleManager().isActive()) {
               BlockState var2_2 = var1.getBlockState();
               if (!var2_2.isAir() && !(var2_2.getDestroyProgress(mc.player, mc.level, var1.getPos()) >= 1.0F)) {
                  int var3 = InteractionHelper.findPotionSlot(var2_2, this.takeFromInventory.get() && mc.player.containerMenu == mc.player.inventoryMenu);
                  int var4 = mc.player.getInventory().getSelectedSlot();
                  if (var3 >= 0 && var3 != var4) {
                     if (this.swappedInventorySlot >= 0) {
                        this.restoreInventorySwap();
                        var3 = InteractionHelper.findPotionSlot(var2_2, this.takeFromInventory.get() && mc.player.containerMenu == mc.player.inventoryMenu);
                        if (var3 < 0) {
                           return;
                        }
                     }

                     if (this.originalHotbarSlot < 0) {
                        this.originalHotbarSlot = var4;
                        this.ownerPlayer = mc.player;
                     }

                     if (var3 >= 9) {
                        this.swappedInventorySlot = var3;
                        this.swappedHotbarSlot = var4;
                        this.inventoryStack = mc.player.getInventory().getItem(this.swappedInventorySlot).copy();
                        this.hotbarStack = mc.player.getInventory().getItem(this.swappedHotbarSlot).copy();
                        InteractionHelper.moveStackToSlot(this.swappedInventorySlot, this.swappedHotbarSlot);
                        if (!ItemStack.matches(this.inventoryStack, mc.player.getInventory().getItem(this.swappedHotbarSlot))
                           || !ItemStack.matches(this.hotbarStack, mc.player.getInventory().getItem(this.swappedInventorySlot))) {
                           this.finishSwitch(true);
                           return;
                        }

                        var3 = this.swappedHotbarSlot;
                     }

                     this.activeToolSlot = var3;
                     this.selectSlot(var3);
                     this.inactiveTicks = 0;
                  } else {
                     this.inactiveTicks = 0;
                  }
               }
            }
         }
      }
   }
}
