package sg.ec;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ClickPearl extends Module {
   private static final String DROP_BUTTON = "Кнопка бросания";
   private static final String CLICK_PEARL = "Click Pearl";
   private final ModeSetting bypass;
   private static final String CLICK_PEARL_ID = "click-pearl";
   private static final String DIRECT = "Прямой";
   private boolean pendingThrow;
   private final KeybindSetting dropButton;
   private static final String THROW_PEARL_FROM_INVENTORY = "Бросает эндер-жемчуг из инвентаря по нажатию кнопки";
   private static final String BYPASS = "Обход";

   public void onKeyInput(KeyInputEvent var1) {
      if (mc.gui.screen() == null && var1.isPressed()) {
         if (this.dropButton.get() == var1.getKeyCode()) {
            this.pendingThrow = !mc.player.getCooldowns().isOnCooldown(new ItemStack(Items.ENDER_PEARL))
               && InteractionHelper.findItemSlot(Items.ENDER_PEARL) != -1;
         }
      }
   }

   public ClickPearl() {
      super(CLICK_PEARL, THROW_PEARL_FROM_INVENTORY, Category.Player);
      this.dropButton = new KeybindSetting(DROP_BUTTON);
      this.bypass = new ModeSetting(BYPASS, DIRECT, BundleManager.BundleBypassMode.MODE_NAMES);
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.dropButton, this.bypass);
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.pendingThrow) {
         BundleManager var2 = this.getBundleManager();
         if (var2 != null && !var2.isBusy(CLICK_PEARL_ID)) {
            int var3 = InteractionHelper.findItemSlot(Items.ENDER_PEARL);
            if (var3 == -1) {
               this.pendingThrow = false;
            } else if (!this.isRotationPending()) {
               var2.startSwap(
                  CLICK_PEARL_ID,
                  var3,
                  mc.player.getInventory().getSelectedSlot(),
                  InteractionHand.MAIN_HAND,
                  BundleManager.BundleBypassMode.fromSetting(this.bypass)
               );
               this.pendingThrow = false;
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.pendingThrow = false;
      BundleManager var1 = this.getBundleManager();
      var1.cancel(CLICK_PEARL_ID);
      super.onDisable();
   }

   private BundleManager getBundleManager() {
      return DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
   }

   private boolean isRotationPending() {
      if (!this.getRotationManager().isRotating()) {
         return false;
      }

      RotationHandler var1 = this.getRotationHandler();
      this.getRotationManager().rotateTo(new Angle(var1.resetRotation().x, var1.resetRotation().y), 360.0F, 1000);
      return new Angle(mc.player).lerpVector(Angle.fromVector()) > 1.0;
   }
}
