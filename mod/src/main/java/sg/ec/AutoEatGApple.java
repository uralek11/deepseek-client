package sg.ec;

import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Items;

public class AutoEatGApple extends Module {
   private static final String HEALTH = "Здоровье";
   private boolean eating;
   private static final String AUTO_GAPPLE_LOW_HP = "Автоматически есть золотое яблоко при падении HP ниже порога";
   private static final String AUTO_EAT_GAPPLE = "Auto Eat GApple";
   private final NumberSetting health;

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && (mc.gui.screen() == null || mc.gui.screen() instanceof InventoryScreen)) {
         if (mc.player.getItemInHand(InteractionHand.OFF_HAND).is(Items.GOLDEN_APPLE) && mc.player.getHealth() <= this.health.get()) {
            this.eating = true;
            if (mc.options != null && !mc.options.keyUse.isDown() && mc.gameMode != null) {
               mc.gameMode.useItem(mc.player, InteractionHand.OFF_HAND);
               mc.options.keyUse.setDown(true);
            }
         } else if (this.eating) {
            this.stopEating();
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

   public AutoEatGApple() {
      super(AUTO_EAT_GAPPLE, AUTO_GAPPLE_LOW_HP, Category.Player);
      this.health = new NumberSetting(HEALTH, 10.0F, 1.0F, 20.0F, 0.5F);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.health);
   }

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
}
