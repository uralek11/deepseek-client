package sg.ec;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public class UpPearl extends Module {
   private UpPearl.UpPearlState state;
   private int pearlThrowTick;
   private static final String UP_PEARL = "up-pearl";
   private static final String UP_PEARL_NEEDS_WIND_CHARGE = "Up Pearl: нужны заряд ветра и жемчуг без перезарядки.";
   private static final String DIRECT = "Прямой";
   private WantedItem pearlItem;
   private static final String THROW_UP = "Бросить вверх";
   private static final String UP_PEARL_NAME = "Up Pearl";
   private final KeybindSetting throwUp;
   private static final String WIND_CHARGE_LABEL = "Заряд ветра";
   private static final String BYPASS = "Обход";
   private final ModeSetting bypass;
   private final NumberSetting chargeDelayTicks;
   private static final String PEARL_UP_THEN_WIND_CHARGE = "Бросает жемчуг вверх, затем заряд ветра по бинду";
   private WantedItem windChargeItem;
   private static final String PERK = "Перка";
   private static final String CHARGE_DELAY_TICKS = "Задержка заряда (тики)";
   private int startTick;

   private boolean isItemReady(WantedItem var1) {
      return InteractionHelper.moveItem(var1) >= 0 && !mc.player.getCooldowns().isOnCooldown(var1.getStack());
   }

   public void onKeyInput(KeyInputEvent var1) {
      if (mc.player != null
         && mc.gui.screen() == null
         && var1.setKeyCode()
         && this.throwUp.get() >= 0
         && var1.getKeyCode() == this.throwUp.get()
         && this.state == UpPearl.UpPearlState.IDLE) {
         if (this.windChargeItem == null) {
            this.windChargeItem = new WantedItem(Items.WIND_CHARGE.getDefaultInstance(), WIND_CHARGE_LABEL, false).ignoreNameCheck();
         }

         if (this.pearlItem == null) {
            this.pearlItem = new WantedItem(Items.ENDER_PEARL.getDefaultInstance(), PERK, false).ignoreNameCheck();
         }

         if (this.isItemReady(this.windChargeItem) && this.isItemReady(this.pearlItem)) {
            this.startTick = mc.player.tickCount;
            this.pearlThrowTick = -1;
            this.state = UpPearl.UpPearlState.AIM;
         } else {
            ChatUtil.sendPrefixedMessage(UP_PEARL_NEEDS_WIND_CHARGE);
         }
      }
   }

   private BundleManager getBundleManager() {
      return DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.state != UpPearl.UpPearlState.IDLE) {
         if (mc.player != null && mc.level != null && mc.gameMode != null) {
            if (mc.player.tickCount - this.startTick <= 80 && mc.player.isAlive()) {
               BundleManager var2 = this.getBundleManager();
               if (var2 == null) {
                  this.resetState();
               } else {
                  this.getRotationManager().rotateTo(new Angle(mc.player.getYRot(), -90.0F), 180.0F, 180.0F, 998);
                  if (!var2.isBusy(UP_PEARL)) {
                     if (this.state == UpPearl.UpPearlState.AIM) {
                        this.state = UpPearl.UpPearlState.PEARL;
                        this.useItem(var2, this.pearlItem, () -> this.pearlThrowTick = mc.player.tickCount);
                     } else if (this.state == UpPearl.UpPearlState.PEARL) {
                        if (this.pearlThrowTick < 0) {
                           this.resetState();
                           return;
                        }

                        if (mc.player.tickCount - this.pearlThrowTick < this.chargeDelayTicks.get()) {
                           return;
                        }

                        this.state = UpPearl.UpPearlState.WIND;
                        this.useItem(var2, this.windChargeItem, null);
                     } else {
                        this.resetState();
                     }
                  }
               }
            } else {
               this.resetState();
            }
         } else {
            this.resetState();
         }
      }
   }

   @Override
   public void onDisable() {
      this.resetState();
      super.onDisable();
   }

   private void useItem(BundleManager var1, WantedItem var2, Runnable var3) {
      if (!this.isItemReady(var2)) {
         this.resetState();
      } else {
         var1.startSwap(
            UP_PEARL,
            InteractionHelper.moveItem(var2),
            mc.player.getInventory().getSelectedSlot(),
            InteractionHand.MAIN_HAND,
            BundleManager.BundleBypassMode.fromSetting(this.bypass),
            var2,
            () -> {
               mc.player.setXRot(-90.0F);
               if (var3 != null) {
                  var3.run();
               }
            }
         );
      }
   }

   private void resetState() {
      this.state = UpPearl.UpPearlState.IDLE;
      this.pearlThrowTick = -1;
      if (this.getBundleManager() != null) {
         this.getBundleManager().cancel(UP_PEARL);
      }
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.resetState();
   }

   public UpPearl() {
      super(UP_PEARL_NAME, PEARL_UP_THEN_WIND_CHARGE, Category.Player);
      this.throwUp = new KeybindSetting(THROW_UP);
      this.chargeDelayTicks = new NumberSetting(CHARGE_DELAY_TICKS, 1.0F, 0.0F, 10.0F, 1.0F);
      this.bypass = new ModeSetting(BYPASS, DIRECT, BundleManager.BundleBypassMode.MODE_NAMES);
      this.state = UpPearl.UpPearlState.IDLE;
      this.pearlThrowTick = -1;
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.throwUp, this.chargeDelayTicks, this.bypass);
   }

   private enum UpPearlState {
      IDLE,
      AIM,
      WIND,
      PEARL;
   }
}
