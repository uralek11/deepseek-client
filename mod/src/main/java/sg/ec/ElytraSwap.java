package sg.ec;

import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ElytraSwap extends Module {
   private static final String ELYTRA_SWAP = "elytra-swap";
   private static final String ELYTRA_SWAP_FIREWORK = "elytra-swap-firework";
   private static final String BYPASS = "Обход";
   private final BooleanSetting useFireworks;
   private static final String DIRECT = "Прямой";
   private static final String LEGIT = "Легитный";
   private final ModeSetting bypass;
   private static final String PACKET = "Пакетный";
   private static final int CHEST_SLOT = 6;
   private static final String TASK_FIREWORK = "elytra-swap-firework";
   private boolean fireworkPending;
   private boolean swapPending;
   private static final String ELYTRA_SWAP_NAME = "Elytra Swap";
   private static final String SWAP_BUTTON = "Кнопка свапа";
   private static final String HOLYWORLD = "HolyWorld";
   private final BooleanSetting fireworkAfterStart;
   private static final String FIREWORK_BYPASS = "Обход фейерверка";
   private final KeybindSetting fireworkButton;
   private static final String AUTO_TAKEOFF = "Автоматически взлетать";
   private static final String FIREWORK_USAGE = "Использование фейерверка";
   private static final String FIREWORK_AFTER_START = "Фейерверк после старта";
   private static final String TASK_ELYTRA_SWAP = "elytra-swap";
   private final ModeSetting fireworkUsage;
   private static final String USE_FIREWORKS = "Использовать фейерверки";
   private static final String FIREWORK_BUTTON = "Кнопка фейерверка";
   private final KeybindSetting swapButton;
   private static final String ELYTRA_ARMOR_SWAP = "Меняет элитры и броню местами по кнопке, использует фейерверки по кнопке в полёте";
   private final BooleanSetting autoTakeoff;
   private final ModeSetting fireworkBypass;

   private void usePendingFirework() {
      if (this.fireworkPending) {
         this.fireworkPending = false;
         if (this.useFireworks.get() && mc.player.isFallFlying()) {
            int var1 = InteractionHelper.findItemSlot(Items.FIREWORK_ROCKET);
            if (var1 >= 0 && !mc.player.getCooldowns().isOnCooldown(InteractionHelper.getStack(var1))) {
               if (this.fireworkUsage.isMode(PACKET)) {
                  InteractionHelper.useItemFromInventory(Items.FIREWORK_ROCKET);
               } else {
                  BundleManager var2 = this.onKeyInput();
                  if (var2 != null && !var2.isBusy(ELYTRA_SWAP_FIREWORK)) {
                     var2.startSwap(
                        ELYTRA_SWAP_FIREWORK,
                        var1,
                        mc.player.getInventory().getSelectedSlot(),
                        InteractionHand.MAIN_HAND,
                        BundleManager.BundleBypassMode.fromSetting(this.fireworkBypass)
                     );
                  }
               }
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.swapPending = false;
      this.fireworkPending = false;
      BundleManager var1 = this.onKeyInput();
      if (var1 != null) {
         var1.cancel(ELYTRA_SWAP);
         var1.cancel(ELYTRA_SWAP_FIREWORK);
      }

      super.onDisable();
   }

   private void performPendingSwap() {
      if (this.swapPending) {
         BundleManager var1 = this.onKeyInput();
         if (var1 != null && !var1.isBusy(ELYTRA_SWAP)) {
            ItemStack var2 = mc.player.getItemBySlot(EquipmentSlot.CHEST);
            boolean var3 = !var2.is(Items.ELYTRA);
            int var4 = !var3 ? InteractionHelper.findChestplateSlot() : InteractionHelper.findItemSlot(Items.ELYTRA);
            if (var4 < 0) {
               this.swapPending = false;
            } else {
               this.swapPending = false;
               var1.startSwap(ELYTRA_SWAP, var4, 6, BundleManager.BundleBypassMode.fromSetting(this.bypass));
            }
         }
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.gameMode != null && mc.gui.screen() == null) {
         this.usePendingFirework();
         this.performPendingSwap();
         this.tryAutoTakeoff();
      }
   }

   private void tryAutoTakeoff() {
      if (this.autoTakeoff.get() && mc.player != null && mc.getConnection() != null) {
         BundleManager var1 = this.onKeyInput();
         if (var1 == null || !var1.isBusy(ELYTRA_SWAP)) {
            ItemStack var2 = mc.player.getItemBySlot(EquipmentSlot.CHEST);
            if (var2.is(Items.ELYTRA) && !mc.player.isFallFlying()) {
               if (mc.player.onGround()) {
                  mc.player.jumpFromGround();
               } else if (!mc.player.isInWater() && !mc.player.isInLava() && !mc.player.isPassenger() && !mc.player.getAbilities().flying) {
                  mc.player.tryToStartFallFlying();
                  mc.getConnection().send(new ServerboundPlayerCommandPacket(mc.player, Action.START_FALL_FLYING));
                  if (this.fireworkAfterStart.get()) {
                     this.fireworkPending = true;
                  }
               }
            }
         }
      }
   }

   public void onKeyInput(KeyInputEvent var1) {
      if (mc.gui.screen() == null && var1.isPressed()) {
         if (var1.getKeyCode() == this.swapButton.get()) {
            this.swapPending = true;
         }

         if (this.useFireworks.get() && var1.getKeyCode() == this.fireworkButton.get()) {
            this.fireworkPending = true;
         }
      }
   }

   private BundleManager onKeyInput() {
      return DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
   }

   public ElytraSwap() {
      super(ELYTRA_SWAP_NAME, ELYTRA_ARMOR_SWAP, Category.Player);
      this.bypass = new ModeSetting(BYPASS, HOLYWORLD, BundleManager.BundleBypassMode.MODE_NAMES);
      this.swapButton = new KeybindSetting(SWAP_BUTTON);
      this.autoTakeoff = new BooleanSetting(AUTO_TAKEOFF, true);
      this.useFireworks = new BooleanSetting(USE_FIREWORKS, true);
      this.fireworkAfterStart = new BooleanSetting(FIREWORK_AFTER_START, false, () -> this.autoTakeoff.get() && this.useFireworks.get());
      this.fireworkButton = new KeybindSetting(FIREWORK_BUTTON, () -> this.useFireworks.get());
      this.fireworkUsage = new ModeSetting(FIREWORK_USAGE, LEGIT, () -> this.useFireworks.get(), LEGIT, PACKET);
      this.fireworkBypass = new ModeSetting(
         FIREWORK_BYPASS, DIRECT, () -> this.useFireworks.get() && this.fireworkUsage.isMode(LEGIT), BundleManager.BundleBypassMode.MODE_NAMES
      );
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(
         this.bypass,
         this.swapButton,
         this.autoTakeoff,
         this.useFireworks,
         this.fireworkAfterStart,
         this.fireworkButton,
         this.fireworkUsage,
         this.fireworkBypass
      );
   }
}
