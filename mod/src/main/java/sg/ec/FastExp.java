package sg.ec;

import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;
import sg.mx.MinecraftMixin2;
import sg.mx.MultiPlayerGameModeMixin;

public class FastExp extends Module {
   private static final String ACCELERATION = "Ускорение";
   private static final String DROP_BUTTON = "Кнопка бросания";
   private static final String FAST_EXP = "Fast Exp";
   private final NumberSetting delay;
   private int throwDelayTicks;
   private final BooleanSetting acceleration;
   private static final String DELAY = "Задержка";
   private static final String ONLY_WITHOUT_PVP_MODE = "Только без пвп режима";
   private final BooleanSetting onlyWithoutPvpMode;
   private float baseYaw;
   private int swappedInventorySlot;
   private boolean throwing;
   private static final String FAST_XP_BOTTLE_THROW = "Быстро бросает бутылочки опыта по зажатой клавише с ускорением";
   private final KeybindSetting dropButton;
   private int originalSlot;

   private void stopThrowing() {
      if (this.throwing || this.originalSlot != -1) {
         if (mc.player != null && mc.gameMode != null) {
            if (this.swappedInventorySlot != -1 && this.originalSlot != -1) {
               this.swapSlots(this.swappedInventorySlot, this.originalSlot);
               this.closeInventory();
            }

            if (this.originalSlot != -1) {
               this.selectHotbarSlot(this.originalSlot);
            }
         }

         this.throwing = false;
         this.originalSlot = -1;
         this.swappedInventorySlot = -1;
         this.throwDelayTicks = 0;
      }
   }

   private void swapSlots(int var1, int var2) {
      mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, var1, var2, ContainerInput.SWAP, mc.player);
   }

   private void closeInventory() {
      mc.getConnection().send(new ServerboundContainerClosePacket(mc.player.containerMenu.containerId));
   }

   private void selectHotbarSlot(int var1) {
      mc.player.getInventory().setSelectedSlot(var1);
      ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
   }

   private int findBottleSlot() {
      for (int var1 = 0; var1 < 36; var1++) {
         if (var1 != this.swappedInventorySlot && mc.player.getInventory().getItem(var1).is(Items.EXPERIENCE_BOTTLE)) {
            return var1;
         }
      }

      return -1;
   }

   private void tickThrow() {
      if (!this.ensureBottleInHand()) {
         this.stopThrowing();
      } else {
         this.rotateForThrow();
         if (this.acceleration.get()) {
            ((MinecraftMixin2)mc).setRightClickDelay(this.delay.get().intValue());
         }

         if (this.throwDelayTicks > 0) {
            this.throwDelayTicks--;
         } else {
            InteractionHelper.useItemFromInventory(InteractionHand.MAIN_HAND);
            this.throwDelayTicks = this.getThrowDelay();
         }
      }
   }

   public FastExp() {
      super(FAST_EXP, FAST_XP_BOTTLE_THROW, Category.Player);
      this.dropButton = new KeybindSetting(DROP_BUTTON);
      this.onlyWithoutPvpMode = new BooleanSetting(ONLY_WITHOUT_PVP_MODE, false);
      this.acceleration = new BooleanSetting(ACCELERATION, true);
      this.delay = new NumberSetting(DELAY, 1.0F, 0.0F, 3.0F, 1.0F, () -> this.acceleration.get());
      this.originalSlot = -1;
      this.swappedInventorySlot = -1;
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.dropButton, this.onlyWithoutPvpMode, this.acceleration, this.delay);
   }

   private void startThrowing() {
      if (!this.throwing && mc.player != null) {
         if (!this.onlyWithoutPvpMode.get() || !PvpTimerTracker.isPvpActive()) {
            if (InteractionHelper.findItemSlot(Items.EXPERIENCE_BOTTLE) != -1) {
               this.throwing = true;
               this.originalSlot = mc.player.getInventory().getSelectedSlot();
               this.baseYaw = mc.player.getYRot();
               this.throwDelayTicks = 0;
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.stopThrowing();
      super.onDisable();
   }

   public void onKeyInput(KeyInputEvent var1) {
      if (var1.getKeyCode() == this.dropButton.get()) {
         if (var1.setReleased()) {
            this.stopThrowing();
         } else {
            if (var1.isPressed() && mc.gui.screen() == null) {
               this.startThrowing();
            }
         }
      }
   }

   private int getThrowDelay() {
      return this.acceleration.get() ? this.delay.get().intValue() : 4;
   }

   private void swapBottleToHotbar(int var1) {
      if (this.swappedInventorySlot == -1) {
         this.swappedInventorySlot = var1;
      }

      this.selectHotbarSlot(this.originalSlot);
      this.swapSlots(var1, this.originalSlot);
      this.closeInventory();
   }

   private void rotateForThrow() {
      int var1 = mc.player.tickCount;
      float var2 = this.baseYaw + (float)Math.sin(var1 * 0.65) * 1.2F;
      float var3 = 82.0F + (float)Math.cos(var1 * 0.55) * 0.7F;
      this.getRotationManager().rotateTo(new Angle(var2, var3), 45.0F, 90.0F, 8);
   }

   private boolean ensureBottleInHand() {
      if (mc.player.getMainHandItem().is(Items.EXPERIENCE_BOTTLE)) {
         return true;
      } else {
         int var1 = this.findBottleSlot();
         if (var1 == -1) {
            return false;
         } else if (var1 < 9) {
            this.selectHotbarSlot(var1);
            return true;
         } else {
            this.swapBottleToHotbar(var1);
            return true;
         }
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player == null || mc.gameMode == null) {
         this.stopThrowing();
      } else if (this.throwing && mc.gui.screen() != null) {
         this.stopThrowing();
      } else if (this.onlyWithoutPvpMode.get() && PvpTimerTracker.isPvpActive()) {
         this.stopThrowing();
      } else {
         if (this.throwing) {
            this.tickThrow();
         }

         if (this.acceleration.get() && mc.player.getMainHandItem().getItem() == Items.EXPERIENCE_BOTTLE) {
            ((MinecraftMixin2)mc).setRightClickDelay(this.delay.get().intValue());
         }
      }
   }
}
