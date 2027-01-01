package sg.ec;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundSwingPacket;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.PiercingWeapon;
import net.minecraft.world.item.enchantment.Enchantments;
import sg.mx.LivingEntityMixin3;
import sg.mx.MultiPlayerGameModeMixin;

public class AutoSpear extends Module {
   private static final String PACKET = "Пакетный";
   private static final String AUTO = "Авто";
   private static final String AUTO_SPEAR_UNAVAILABLE = "Auto Spear: рывок недоступен в воде, на транспорте и в полёте на элитрах";
   private boolean dashRequested;
   private static final String LEGIT = "Легит";
   private static final String BY_BIND = "По бинду";
   private final KeybindSetting dashKey;
   private String lastWarning;
   private final BooleanSetting restoreSlot;
   private static final String AUTO_SPEAR_NOT_ENOUGH_HUNGER = "Auto Spear: для рывка нужно больше 6 единиц голода";
   private static final String SPEAR_DASH_DESCRIPTION = "Делает рывок копьём из хотбара автоматически или по бинду";
   private int intValue;
   private static final String AUTO_SPEAR = "Auto Spear";
   private static final String RESTORE_SLOT = "Возвращать слот";
   private boolean packetSwap;
   private final ModeSetting swapMode;
   private int chargeTicks;
   private int intValue2;
   private static final String SWAP_MODE = "Режим свапа";
   private static final String AUTO_SPEAR_NO_SPEAR_MESSAGE = "Auto Spear: в хотбаре нет пригодного копья с зачарованием «Рывок»";
   private static final String MODE = "Режим";
   private final ModeSetting mode;
   private AutoSpear.SpearState state;
   private static final String DASH_KEY = "Кнопка рывка";

   private boolean isReady() {
      return mc.player != null && mc.level != null && mc.gameMode != null && mc.getConnection() != null;
   }

   private void notifyWarningOnce(String var1) {
      if (!var1.equals(this.lastWarning)) {
         NotificationManager.showRoundedColored(NotificationType.WARNING, var1);
         this.lastWarning = var1;
      }
   }

   private boolean isAttackCharged(ItemStack var1) {
      if (this.packetSwap && this.intValue2 != this.intValue) {
         float var2 = (Float)var1.getOrDefault(DataComponents.MINIMUM_ATTACK_CHARGE, 0.0F);
         ItemAttributeModifiers var3 = (ItemAttributeModifiers)var1.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
         double var4 = var3.compute(Attributes.ATTACK_SPEED, mc.player.getAttributeBaseValue(Attributes.ATTACK_SPEED), EquipmentSlot.MAINHAND);
         if (var4 <= 0.0) {
            return false;
         }

         int var6 = ((LivingEntityMixin3)mc.player).getAttackStrengthTicker();
         return Math.min(var6, Math.max(0, this.chargeTicks - 1)) >= Math.ceil(var2 * 20.0 / var4);
      } else {
         return !mc.player.cannotAttackWithItem(var1, 0);
      }
   }

   public AutoSpear() {
      super(AUTO_SPEAR, SPEAR_DASH_DESCRIPTION, Category.Movement);
      this.mode = new ModeSetting(MODE, BY_BIND, AUTO, BY_BIND);
      this.swapMode = new ModeSetting(SWAP_MODE, LEGIT, LEGIT, PACKET);
      this.dashKey = new KeybindSetting(DASH_KEY, () -> this.mode.isMode(BY_BIND));
      this.restoreSlot = new BooleanSetting(RESTORE_SLOT, true, () -> this.swapMode.isMode(LEGIT));
      this.state = AutoSpear.SpearState.IDLE;
      this.intValue2 = -1;
      this.intValue = -1;
      this.lastWarning = "";
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.mode, this.dashKey, this.swapMode, this.restoreSlot);
      this.mode.setOnChange(this::abortDash);
      this.swapMode.setOnChange(this::abortDash);
   }

   private boolean isValidSpear(ItemStack var1) {
      return !var1.isEmpty()
         && var1.is(ItemTags.SPEARS)
         && var1.has(DataComponents.PIERCING_WEAPON)
         && !var1.nextDamageWillBreak()
         && var1.isItemEnabled(mc.level.enabledFeatures())
         && var1.getEnchantments().entrySet().stream().anyMatch(var0 -> ((Holder)var0.getKey()).is(Enchantments.LUNGE) && var0.getIntValue() > 0);
   }

   private void restorePreviousSlot() {
      if (this.isReady() && this.intValue2 >= 0 && this.intValue2 < 9) {
         if (this.packetSwap) {
            ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
            mc.getConnection().send(new ServerboundSetCarriedItemPacket(mc.player.getInventory().getSelectedSlot()));
         } else if (this.restoreSlot.get() && this.intValue != this.intValue2 && mc.player.getInventory().getSelectedSlot() == this.intValue) {
            this.selectSlot(this.intValue2);
         }
      }
   }

   public void onKeyInput(KeyInputEvent var1) {
      if (this.isEnabled()
         && this.mode.isMode(BY_BIND)
         && var1.setKeyCode()
         && this.dashKey.get() >= 0
         && var1.getKeyCode() == this.dashKey.get()
         && this.isReady()
         && mc.gui.screen() == null
         && this.state == AutoSpear.SpearState.IDLE
         && !this.dashRequested) {
         if (this.findSpearSlot() == -1) {
            this.failNoSpear();
         } else if (!mc.player.isUsingItem() && !mc.gameMode.isDestroying() && this.canDash()) {
            this.dashRequested = true;
         }
      }
   }

   private int findSpearSlot() {
      int var1 = mc.player.getInventory().getSelectedSlot();
      if (this.isValidSpear(mc.player.getInventory().getItem(var1))) {
         return var1;
      }

      for (int var2 = 0; var2 < 9; var2++) {
         if (this.isValidSpear(mc.player.getInventory().getItem(var2))) {
            return var2;
         }
      }

      return -1;
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.resetState();
      this.setEnabled(false);
   }

   private void abortDash() {
      this.restorePreviousSlot();
      this.resetState();
   }

   private void failNoSpear() {
      NotificationManager.showRoundedColored(NotificationType.WARNING, AUTO_SPEAR_NO_SPEAR_MESSAGE);
      this.setEnabled(false);
   }

   private void selectSlot(int var1) {
      mc.player.getInventory().setSelectedSlot(var1);
      ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.isEnabled()) {
         if (!this.mode.isMode(BY_BIND)) {
            this.dashRequested = false;
         }

         if (!this.isReady()) {
            this.resetState();
         } else if (this.state == AutoSpear.SpearState.RESTORING) {
            this.restorePreviousSlot();
            this.resetState();
         } else if (this.findSpearSlot() == -1) {
            this.failNoSpear();
         } else if (mc.gui.screen() != null || mc.player.isUsingItem() || mc.gameMode.isDestroying() || !mc.player.isAlive() || mc.player.isSpectator()) {
            this.abortDash();
         } else if (this.state != AutoSpear.SpearState.IDLE) {
            if (mc.player.getInventory().getSelectedSlot() != (this.packetSwap ? this.intValue2 : this.intValue)) {
               this.abortDash();
            } else {
               this.chargeTicks++;
               ItemStack var2 = mc.player.getInventory().getItem(this.intValue);
               if (!this.isValidSpear(var2)) {
                  this.failNoSpear();
               } else if (!this.canDash()) {
                  this.abortDash();
               } else if (!mc.player.getCooldowns().isOnCooldown(var2) && this.isAttackCharged(var2)) {
                  mc.gameMode.piercingAttack((PiercingWeapon)var2.get(DataComponents.PIERCING_WEAPON));
                  if (this.packetSwap) {
                     mc.getConnection().send(new ServerboundSwingPacket(InteractionHand.MAIN_HAND));
                  } else {
                     mc.player.swing(InteractionHand.MAIN_HAND);
                  }

                  this.state = AutoSpear.SpearState.RESTORING;
               }
            }
         } else if (this.mode.isMode(AUTO) || this.mode.isMode(BY_BIND) && this.dashRequested) {
            this.dashRequested = false;
            if (this.canDash()) {
               this.intValue2 = mc.player.getInventory().getSelectedSlot();
               this.intValue = this.findSpearSlot();
               this.packetSwap = this.swapMode.isMode(PACKET);
               this.chargeTicks = 0;
               if (this.packetSwap) {
                  ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
                  mc.getConnection().send(new ServerboundSetCarriedItemPacket(this.intValue));
               } else {
                  this.selectSlot(this.intValue);
               }

               this.state = AutoSpear.SpearState.WAITING;
            }
         }
      }
   }

   private boolean canDash() {
      if (!mc.player.isPassenger() && !mc.player.isFallFlying() && !mc.player.isInWater()) {
         if (!mc.player.getAbilities().instabuild && mc.player.getFoodData().getFoodLevel() <= 6) {
            this.notifyWarningOnce(AUTO_SPEAR_NOT_ENOUGH_HUNGER);
            return false;
         } else {
            this.lastWarning = "";
            return true;
         }
      } else {
         this.notifyWarningOnce(AUTO_SPEAR_UNAVAILABLE);
         return false;
      }
   }

   private void resetState() {
      this.state = AutoSpear.SpearState.IDLE;
      this.dashRequested = false;
      this.intValue2 = -1;
      this.intValue = -1;
      this.packetSwap = false;
      this.chargeTicks = 0;
   }

   @Override
   public void onDisable() {
      this.abortDash();
      super.onDisable();
   }

   @Override
   public void onEnable() {
      this.resetState();
      this.lastWarning = "";
      super.onEnable();
      if (this.isReady() && this.findSpearSlot() == -1) {
         this.failNoSpear();
      }
   }

   private enum SpearState {
      IDLE,
      WAITING,
      RESTORING;
   }
}
