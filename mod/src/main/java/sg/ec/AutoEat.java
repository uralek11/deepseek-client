package sg.ec;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

public class AutoEat extends Module {
   private static final String AUTO_EAT = "Auto Eat";
   private static final String AUTO_EAT_DESCRIPTION = "Ест подходящую еду из хотбара при низкой сытости";
   private final NumberSetting hungerAmount;
   private static final String DONT_USE_WITH_ATTACK_AURA = "Не использовать с AttackAura";
   private static final String HUNGER_AMOUNT = "Кол-во голода";
   private boolean eating;
   private final BooleanSetting dontUseWithAttackAura;

   private void stopEating() {
      if (this.eating) {
         if (mc.player != null && mc.player.isUsingItem() && mc.gameMode != null) {
            mc.gameMode.releaseUsingItem(mc.player);
         }

         if (mc.options != null) {
            mc.options.keyUse.setDown(false);
         }

         this.eating = false;
      }
   }

   private boolean isFood(ItemStack var1) {
      return !var1.isEmpty() && var1.has(DataComponents.FOOD);
   }

   public AutoEat() {
      super(AUTO_EAT, AUTO_EAT_DESCRIPTION, Category.Player);
      this.hungerAmount = new NumberSetting(HUNGER_AMOUNT, 10.0F, 1.0F, 20.0F, 0.5F);
      this.dontUseWithAttackAura = new BooleanSetting(DONT_USE_WITH_ATTACK_AURA, false);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.dontUseWithAttackAura, this.hungerAmount);
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && (mc.gui.screen() == null || mc.gui.screen() instanceof InventoryScreen)) {
         AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
         if (this.dontUseWithAttackAura.get() && var2.isEnabled() && var2.findTarget() != null) {
            this.stopEating();
         } else {
            boolean var3 = this.isFood(mc.player.getItemInHand(InteractionHand.OFF_HAND));
            boolean var4 = this.isFood(mc.player.getItemInHand(InteractionHand.MAIN_HAND));
            if ((var3 || var4) && mc.player.getFoodData().getFoodLevel() <= this.hungerAmount.get().intValue()) {
               this.eating = true;
               if (mc.options != null && !mc.options.keyUse.isDown() && mc.gameMode != null) {
                  mc.gameMode.useItem(mc.player, var3 ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
                  mc.options.keyUse.setDown(true);
               }
            } else if (this.eating) {
               this.stopEating();
            }
         }
      } else {
         this.stopEating();
      }
   }

   @Override
   public void onDisable() {
      this.stopEating();
      super.onDisable();
   }
}
