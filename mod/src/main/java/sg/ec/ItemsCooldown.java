package sg.ec;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public class ItemsCooldown extends Module {
   private static final String APPLY_TO = "Применять на";
   private final BooleanSetting onlyInPvp;
   private final NumberSetting enderPearlDelay;
   private final BooleanGroupSetting applyTo;
   private static final String GOLDEN_ENCHANTED_APPLE = "Золотое зачарованное яблоко";
   private final NumberSetting gappleDelay;
   private static final String ENCHANTED_GAPPLE_DELAY = "Задержка золотого зачарованного яблока";
   private static final String CHORUS_DELAY = "Задержка хоруса";
   private final NumberSetting chorusDelay;
   private final NumberSetting healDelay;
   private static final String ENDER_PEARL_DELAY = "Задержка эндер жемчуга";
   private static final String CUSTOM_DELAYS = "Свои задержки для яблок, жемчуга и хоруса";
   private static final String GOLDEN_APPLE_LABEL = "Золотое яблоко";
   private static final String ONLY_IN_PVP = "Только при пвп";
   private final Map<Item, Stopwatch> stopwatches;
   private static final String CHORUS_LABEL = "Хорус";
   private static final String ENDER_PEARL_LABEL = "Эндер жемчуг";
   private static final String GAPPLE_DELAY = "Задержка золотого яблока";
   private static final String ITEMS_COOLDOWN = "Items Cooldown";
   private static final String HEAL_DELAY = "Задержка исцеления";
   private final NumberSetting enchantedGappleDelay;

   public void onCooldownStart(ItemCooldownStartEvent var1) {
      if (!this.isBlockedByPvp()) {
         Item var2 = var1.getItemStack().getItem();
         Stopwatch var3 = this.stopwatches.get(var2);
         if (var3 != null) {
            ItemsCooldown.CooldownItem var4 = ItemsCooldown.CooldownItem.fromItem(var2);
            if (var4 != null && this.isTracked(var4)) {
               float var5 = this.getDelaySeconds(var4) * 1000.0F;
               long var6 = var3.getElapsed();
               if ((float)var6 >= var5) {
                  this.stopwatches.remove(var2);
               } else {
                  int var8 = Math.max(1, (int)Math.ceil(var5 / 50.0F));
                  int var9 = Math.max(1, (int)Math.ceil((var5 - (float)var6) / 50.0F));
                  var1.setTotalTicks(var8);
                  var1.setRemainingTicks(var9);
                  var1.setCooldownPercent((float)var6 / var5);
               }
            }
         }
      }
   }

   private void onCooldownStart(Item var1) {
      if (!this.isBlockedByPvp()) {
         ItemsCooldown.CooldownItem var2 = ItemsCooldown.CooldownItem.fromItem(var1);
         if (var2 != null && this.isTracked(var2)) {
            this.stopwatches.put(var1, new Stopwatch());
         }
      }
   }

   private float getDelaySeconds(ItemsCooldown.CooldownItem var1) {
      return switch (var1) {
         case GOLDEN_APPLE -> this.gappleDelay.get();
         case ENC_GOLDEN_APPLE -> this.enchantedGappleDelay.get();
         case PEARL -> this.enderPearlDelay.get();
         case CHORUS -> this.chorusDelay.get();
      };
   }

   private boolean isBlockedByPvp() {
      return this.onlyInPvp.get() && !PvpTimerTracker.isPvpActive();
   }

   private boolean isTracked(ItemsCooldown.CooldownItem var1) {
      return Boolean.TRUE.equals(this.applyTo.settingAt(var1.ordinal()).get());
   }

   public ItemsCooldown() {
      super(ITEMS_COOLDOWN, CUSTOM_DELAYS, Category.Player);
      this.applyTo = new BooleanGroupSetting(
         APPLY_TO,
         new BooleanSetting(GOLDEN_APPLE_LABEL, true),
         new BooleanSetting(GOLDEN_ENCHANTED_APPLE, true),
         new BooleanSetting(ENDER_PEARL_LABEL, true),
         new BooleanSetting(CHORUS_LABEL, true)
      );
      this.gappleDelay = new NumberSetting(GAPPLE_DELAY, 30.0F, 0.5F, 60.0F, 0.05F, () -> Boolean.TRUE.equals(this.applyTo.settingAt(0).get()));
      this.enchantedGappleDelay = new NumberSetting(
         ENCHANTED_GAPPLE_DELAY, 150.0F, 0.5F, 180.0F, 0.05F, () -> Boolean.TRUE.equals(this.applyTo.settingAt(1).get())
      );
      this.enderPearlDelay = new NumberSetting(ENDER_PEARL_DELAY, 30.0F, 0.5F, 60.0F, 0.05F, () -> Boolean.TRUE.equals(this.applyTo.settingAt(2).get()));
      this.chorusDelay = new NumberSetting(CHORUS_DELAY, 15.0F, 0.5F, 30.0F, 0.05F, () -> Boolean.TRUE.equals(this.applyTo.settingAt(3).get()));
      this.healDelay = new NumberSetting(HEAL_DELAY, 20.0F, 0.5F, 30.0F, 0.05F, () -> Boolean.TRUE.equals(this.applyTo.settingAt(3).get()));
      this.onlyInPvp = new BooleanSetting(ONLY_IN_PVP, true);
      this.stopwatches = new HashMap<>();
      EventBus.subscribe(this, ItemUseFinishEvent.class, this::onCooldownStart);
      EventBus.subscribe(this, ItemCooldownCancelEvent.class, this::onCooldownStart);
      EventBus.subscribe(this, ItemCooldownStartEvent.class, this::onCooldownStart);
      EventBus.subscribe(this, ItemUseEvent.class, this::onCooldownStart);
      this.addSettings(this.applyTo, this.gappleDelay, this.enchantedGappleDelay, this.enderPearlDelay, this.chorusDelay, this.onlyInPvp);
   }

   public void onCooldownStart(ItemCooldownCancelEvent var1) {
      this.onCooldownStart(var1.getItemStack().getItem());
   }

   public void onCooldownStart(ItemUseEvent var1) {
      if (!this.isBlockedByPvp()) {
         Item var2 = var1.getStack().getItem();
         ItemsCooldown.CooldownItem var3 = ItemsCooldown.CooldownItem.fromItem(var2);
         if (var3 != null && this.isTracked(var3)) {
            Stopwatch var4 = this.stopwatches.get(var2);
            if (var4 != null && (float)var4.getElapsed() < this.getDelaySeconds(var3) * 1000.0F) {
               var1.setCancelled(true);
            }
         }
      }
   }

   public void onCooldownStart(ItemUseFinishEvent var1) {
      this.onCooldownStart(var1.getItemStack().getItem());
   }

   private enum CooldownItem {
      GOLDEN_APPLE(Items.GOLDEN_APPLE),
      ENC_GOLDEN_APPLE(Items.ENCHANTED_GOLDEN_APPLE),
      PEARL(Items.ENDER_PEARL),
      CHORUS(Items.CHORUS_FRUIT);

      private final Item item;
      private static final ItemsCooldown.CooldownItem[] ALL_VALUES = values();

      public static ItemsCooldown.CooldownItem fromItem(Item var0) {
         for (ItemsCooldown.CooldownItem var4 : ALL_VALUES) {
            if (var4.item == var0) {
               return var4;
            }
         }

         return null;
      }

      public Item getItem() {
         return this.item;
      }

      CooldownItem(Item var3) {
         this.item = var3;
      }
   }
}
