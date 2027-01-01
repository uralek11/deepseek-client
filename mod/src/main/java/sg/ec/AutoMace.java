package sg.ec;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MaceItem;
import sg.mx.MultiPlayerGameModeMixin;

public class AutoMace extends Module {
   private static final String PIERCING = "Пробитие";
   private static final String AUTO_MACE_RESTORE = "auto-mace-restore";
   private static final String MODE = "Режим";
   private int maceInventorySlot;
   private static final String VANILLA = "Ванилла";
   private static final String FUNTIME = "Фантайм";
   private static final String AUTO_MACE_EQUIP = "auto-mace-equip";
   private static final String SWAP_MODE = "Режим свапа";
   private static final String MACE_AUTO_EQUIP_DESCRIPTION = "Автоматически экипирует булаву для сильной атаки и возвращает предыдущий слот";
   private static final String MACE_HOLD_TICKS = "Тики удержания булавы";
   private boolean swapInProgress;
   private int previousSlot;
   private static final String SWAP = "Свап";
   private boolean equipPending;
   private static final String AUTO_MACE = "Auto Mace";
   private final ModeSetting mode;
   private int intValue2;
   private LivingEntity target;
   private int equipWaitTicks;
   private boolean restorePending;
   private final NumberSetting maceHoldTicks;
   private final ModeSetting swapMode;

   @Override
   public void onDisable() {
      this.cancelTasks();
      super.onDisable();
   }

   private void cancelTasks() {
      BundleManager var1 = this.getBundleManager();
      if (var1 != null) {
         var1.cancel(AUTO_MACE_EQUIP);
         var1.cancel(AUTO_MACE_RESTORE);
      }

      this.resetState();
   }

   private boolean hasMaceInSlot() {
      return mc.player != null && this.previousSlot >= 0 && this.previousSlot < 9 && mc.player.getInventory().getItem(this.previousSlot).is(Items.MACE);
   }

   private void resetState() {
      this.target = null;
      this.equipPending = false;
      this.restorePending = false;
      this.swapInProgress = false;
      this.intValue2 = -1;
      this.previousSlot = -1;
      this.maceInventorySlot = -1;
      this.equipWaitTicks = 0;
   }

   public void onAttack(AttackEvent var1) {
      if (mc.player != null && mc.gameMode != null && mc.gui.screen() == null) {
         if (var1.getTarget() instanceof LivingEntity) {
            if (!this.equipPending && !this.restorePending) {
               if (mc.player.getMainHandItem().is(Items.MACE)) {
                  if (mc.player.fallDistance < 1.5) {
                     var1.setCancelled(true);
                  }
               } else if (MaceItem.canSmashAttack(mc.player)) {
                  int var2 = InteractionHelper.findItemSlot(Items.MACE);
                  if (var2 >= 0) {
                     int var3 = mc.player.getInventory().getSelectedSlot();
                     if (var2 != var3) {
                        if (var2 < 9) {
                           this.previousSlot = var3;
                           this.swapInProgress = true;
                           this.intValue2 = mc.player.tickCount + this.getHoldTicks();
                           mc.player.getInventory().setSelectedSlot(var2);
                           ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
                        } else {
                           BundleManager var4 = this.getBundleManager();
                           if (var4 != null && !var4.isBusy(AUTO_MACE_EQUIP) && !var4.isBusy(AUTO_MACE_RESTORE)) {
                              var1.setCancelled(true);
                              this.target = (LivingEntity)var1.getTarget();
                              this.previousSlot = var3;
                              this.maceInventorySlot = var2;
                              this.equipPending = true;
                              this.equipWaitTicks = 0;
                              var4.startSwap(AUTO_MACE_EQUIP, var2, var3, this.getSwapMode());
                           } else {
                              var1.setCancelled(true);
                           }
                        }
                     }
                  }
               }
            } else {
               var1.setCancelled(true);
            }
         }
      }
   }

   private BundleManager getBundleManager() {
      return DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
   }

   private void restorePreviousSlot() {
      this.swapInProgress = false;
      if (mc.player != null && mc.gameMode != null && this.previousSlot >= 0) {
         mc.player.getInventory().setSelectedSlot(this.previousSlot);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      }

      this.resetState();
   }

   public AutoMace() {
      super(AUTO_MACE, MACE_AUTO_EQUIP_DESCRIPTION, Category.Combat);
      this.mode = new ModeSetting(MODE, PIERCING, PIERCING, SWAP);
      this.maceHoldTicks = new NumberSetting(MACE_HOLD_TICKS, 2.0F, 1.0F, 5.0F, 1.0F, () -> this.mode.isMode(PIERCING));
      this.swapMode = new ModeSetting(SWAP_MODE, VANILLA, () -> this.mode.isMode(SWAP), VANILLA, FUNTIME);
      this.previousSlot = -1;
      this.maceInventorySlot = -1;
      this.intValue2 = -1;
      this.addSettings(this.mode, this.maceHoldTicks, this.swapMode);
      EventBus.subscribe(this, AttackEvent.class, this::onAttack);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
   }

   private int getHoldTicks() {
      return this.mode.isMode(PIERCING) ? this.maceHoldTicks.get().intValue() : 1;
   }

   private BundleManager.BundleBypassMode getSwapMode() {
      return this.swapMode.isMode(FUNTIME) ? BundleManager.BundleBypassMode.HOLY_WORLD : BundleManager.BundleBypassMode.DIRECT;
   }

   private void getSwapMode(BundleManager var1) {
      if (var1 != null && this.maceInventorySlot >= 9 && this.previousSlot >= 0) {
         this.target = null;
         this.restorePending = true;
         var1.startSwap(AUTO_MACE_RESTORE, this.maceInventorySlot, this.previousSlot, this.getSwapMode());
      } else {
         this.resetState();
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.swapInProgress) {
         if (mc.player != null && mc.player.tickCount >= this.intValue2) {
            this.restorePreviousSlot();
         }
      } else {
         BundleManager var2 = this.getBundleManager();
         if (var2 == null) {
            this.cancelTasks();
         } else if (this.restorePending) {
            if (!var2.isBusy(AUTO_MACE_RESTORE)) {
               this.resetState();
            }
         } else if (this.intValue2 >= 0 && mc.player.tickCount >= this.intValue2 && this.hasMaceInSlot()) {
            this.getSwapMode(var2);
         } else if (this.equipPending) {
            if (!var2.isBusy(AUTO_MACE_EQUIP)) {
               if (mc.player == null || mc.gameMode == null) {
                  this.cancelTasks();
               } else if (this.target != null && this.target.isAlive()) {
                  if (!mc.player.getMainHandItem().is(Items.MACE)) {
                     this.equipWaitTicks++;
                     if (this.equipWaitTicks >= 20) {
                        if (this.hasMaceInSlot()) {
                           this.getSwapMode(var2);
                        } else {
                           this.cancelTasks();
                        }
                     }
                  } else {
                     this.equipPending = false;
                     mc.gameMode.attack(mc.player, this.target);
                     mc.player.swing(InteractionHand.MAIN_HAND);
                     this.intValue2 = mc.player.tickCount + this.getHoldTicks();
                  }
               } else {
                  if (this.hasMaceInSlot()) {
                     this.getSwapMode(var2);
                  } else {
                     this.cancelTasks();
                  }
               }
            }
         }
      }
   }
}
