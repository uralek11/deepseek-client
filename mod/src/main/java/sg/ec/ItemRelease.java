package sg.ec;

import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TridentItem;

public class ItemRelease extends Module {
   private static final String ITEMS = "Предметы";
   private static final String CROSSBOW = "Арбалет";
   private final BooleanSetting trident;
   private final BooleanSetting crossbow;
   private static final String ITEM_RELEASE = "Item Release";
   private final BooleanSetting textBow;
   private final NumberSetting shotPower;
   private static final String AUTO_RELEASE_BOW = "Сам отпускает лук, трезубец и арбалет при достаточном натяжении";
   private static final String TRIDENT = "Трезубец";
   private final BooleanGroupSetting items;
   private static final String SHOT_POWER = "Сила выстрела";

   public ItemRelease() {
      super(ITEM_RELEASE, AUTO_RELEASE_BOW, Category.Player);
      this.trident = new BooleanSetting(TRIDENT, false);
      this.textBow = new BooleanSetting("Лук", false);
      this.crossbow = new BooleanSetting(CROSSBOW, false);
      this.items = new BooleanGroupSetting(ITEMS, this.trident, this.textBow, this.crossbow);
      this.shotPower = new NumberSetting(SHOT_POWER, 3.0F, 1.0F, 20.0F, 0.5F, () -> this.textBow.get());
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.items, this.shotPower);
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.gameMode != null && mc.player.isUsingItem()) {
         ItemStack var2 = mc.player.getUseItem();
         if (!var2.isEmpty()) {
            int var3 = mc.player.getTicksUsingItem();
            if (this.textBow.get() && var2.getItem() instanceof BowItem) {
               if (var3 >= this.shotPower.get()) {
                  mc.gameMode.releaseUsingItem(mc.player);
               }
            } else if (this.trident.get() && var2.getItem() instanceof TridentItem) {
               if (var3 >= 10) {
                  mc.gameMode.releaseUsingItem(mc.player);
               }
            } else if (this.crossbow.get() && var2.getItem() instanceof CrossbowItem && var3 >= CrossbowItem.getChargeDuration(var2, mc.player)) {
               mc.gameMode.releaseUsingItem(mc.player);
            }
         }
      }
   }
}
