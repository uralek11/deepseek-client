package sg.ec;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.projectile.FishingHook;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import sg.mx.FishingHookMixin2;

public class AutoFish extends Module {
   private static final String THROW_DELAY = "Задержка заброса";
   private static final String TROPICAL_FISH_LABEL = "Тропическая рыба";
   private static final String TRIPWIRE = "Натяжной датчик";
   private static final String BOWL_LABEL = "Миска";
   private static final String NAUTILUS_SHELL_LABEL = "Раковина наутилуса";
   private boolean pendingThrow;
   private static final String SALMON_LABEL = "Лосось";
   private static final String FISHING_ROD_LABEL = "Удочка";
   private final NumberSetting throwDelay;
   private static final String NAMETAG = "Бирка";
   private static final String BOOK_LABEL = "Книга";
   private static final String INK_SAC_LABEL = "Чернильный мешок";
   private static final String LEATHER_BOOTS_LABEL = "Кожаные ботинки";
   private final BooleanGroupSetting junkItems;
   private static final String WATER_POTION = "Зелье воды";
   private final Stopwatch throwStopwatch;
   private static final String SADDLE_LABEL = "Седло";
   private static final String AUTO_THROW = "Автозаброс";
   private static final String BAMBOO_LABEL = "Бамбук";
   private static final String STICK_LABEL = "Палка";
   private final BooleanSetting dropJunk;
   private final NumberSetting tripDelay;
   private static final String PUFFERFISH_LABEL = "Иглобрюх";
   private static final String STRING_LABEL = "Нить";
   private static final String LEATHER_LABEL = "Кожа";
   private static final String LILY_PAD_LABEL = "Кувшинка";
   private final BooleanSetting autoThrow;
   private static final String DROP_JUNK = "Выкидывать ненужное";
   private static final String BONE_LABEL = "Кость";
   private static final String TRIP_DELAY = "Задержка подсечки";
   private static final String ROTTEN_FLESH_LABEL = "Гнилая плоть";
   private static final String ITEMS = "Предметы";
   private static final String AUTOFISH = "Подсекание, новый заброс удочки и выкидывание ненужного улова";
   private final Stopwatch biteStopwatch;
   private static final String AUTO_FISH = "Auto Fish";

   private int toMenuSlot(int var1) {
      return var1 < 9 ? var1 + 36 : var1;
   }

   private void dropJunkItems() {
      if (this.dropJunk.get()) {
         for (int var1 = 0; var1 < 36; var1++) {
            ItemStack var2 = mc.player.getInventory().getItem(var1);
            if (!var2.isEmpty() && this.isJunk(var2)) {
               int var3 = this.toMenuSlot(var1);
               mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, var3, 1, ContainerInput.THROW, mc.player);
               return;
            }
         }
      }
   }

   @Override
   public void onDisable() {
      this.pendingThrow = false;
      super.onDisable();
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.pendingThrow = false;
      this.biteStopwatch.reset();
      this.throwStopwatch.reset();
   }

   public AutoFish() {
      super(AUTO_FISH, AUTOFISH, Category.Player);
      this.autoThrow = new BooleanSetting(AUTO_THROW, true);
      this.dropJunk = new BooleanSetting(DROP_JUNK, false);
      this.junkItems = new BooleanGroupSetting(
         ITEMS,
         () -> this.dropJunk.get(),
         new BooleanSetting(LILY_PAD_LABEL, true),
         new BooleanSetting(LEATHER_BOOTS_LABEL, true),
         new BooleanSetting(LEATHER_LABEL, true),
         new BooleanSetting(BONE_LABEL, true),
         new BooleanSetting(WATER_POTION, true),
         new BooleanSetting(STRING_LABEL, true),
         new BooleanSetting(FISHING_ROD_LABEL, false),
         new BooleanSetting(BOWL_LABEL, true),
         new BooleanSetting(STICK_LABEL, true),
         new BooleanSetting(INK_SAC_LABEL, true),
         new BooleanSetting(TRIPWIRE, true),
         new BooleanSetting(ROTTEN_FLESH_LABEL, true),
         new BooleanSetting(BAMBOO_LABEL, true),
         new BooleanSetting(NAMETAG, false),
         new BooleanSetting(SADDLE_LABEL, false),
         new BooleanSetting("Лук", false),
         new BooleanSetting(BOOK_LABEL, false),
         new BooleanSetting(NAUTILUS_SHELL_LABEL, false),
         new BooleanSetting("Треска", false),
         new BooleanSetting(SALMON_LABEL, false),
         new BooleanSetting(TROPICAL_FISH_LABEL, false),
         new BooleanSetting(PUFFERFISH_LABEL, false)
      );
      this.tripDelay = new NumberSetting(TRIP_DELAY, 120.0F, 0.0F, 600.0F, 10.0F);
      this.throwDelay = new NumberSetting(THROW_DELAY, 550.0F, 100.0F, 2500.0F, 10.0F, () -> this.autoThrow.get());
      this.biteStopwatch = new Stopwatch();
      this.throwStopwatch = new Stopwatch();
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.autoThrow, this.dropJunk, this.junkItems, this.tripDelay, this.throwDelay);
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null) {
         if (mc.gui.screen() == null) {
            this.dropJunkItems();
            InteractionHand var2 = this.getFishingRodHand();
            if (var2 == null) {
               this.pendingThrow = false;
            } else {
               FishingHook var3 = mc.player.fishing;
               if (var3 != null && !var3.isRemoved()) {
                  if (((FishingHookMixin2)var3).isBiting() && this.biteStopwatch.hasElapsed(this.tripDelay.get().longValue())) {
                     InteractionHelper.useItemFromInventory(var2);
                     this.biteStopwatch.reset();
                     this.pendingThrow = this.autoThrow.get();
                     if (this.pendingThrow) {
                        this.throwStopwatch.reset();
                     }
                  }
               } else if (this.autoThrow.get() && this.pendingThrow) {
                  if (this.throwStopwatch.hasElapsed(this.throwDelay.get().longValue())) {
                     InteractionHelper.useItemFromInventory(var2);
                     this.pendingThrow = false;
                     this.biteStopwatch.reset();
                  }
               }
            }
         }
      }
   }

   private InteractionHand getFishingRodHand() {
      boolean var1 = mc.player.getItemInHand(InteractionHand.MAIN_HAND).is(Items.FISHING_ROD);
      if (var1) {
         return InteractionHand.MAIN_HAND;
      }

      boolean var2 = mc.player.getItemInHand(InteractionHand.OFF_HAND).is(Items.FISHING_ROD);
      return var2 ? InteractionHand.OFF_HAND : null;
   }

   private boolean isJunk(ItemStack var1) {
      Item var2 = var1.getItem();
      if (var2 == Items.POTION) {
         PotionContents var3 = (PotionContents)var1.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
         return var3.is(Potions.WATER) && Boolean.TRUE.equals(this.junkItems.enabledFor(WATER_POTION));
      } else if (var2 == Items.COD) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor("Треска"));
      } else if (var2 == Items.SALMON) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(SALMON_LABEL));
      } else if (var2 == Items.TROPICAL_FISH) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(TROPICAL_FISH_LABEL));
      } else if (var2 == Items.PUFFERFISH) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(PUFFERFISH_LABEL));
      } else if (var2 == Items.NAME_TAG) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(NAMETAG));
      } else if (var2 == Items.SADDLE) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(SADDLE_LABEL));
      } else if (var2 == Items.BOW) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor("Лук"));
      } else if (var2 == Items.BOOK) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(BOOK_LABEL));
      } else if (var2 == Items.NAUTILUS_SHELL) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(NAUTILUS_SHELL_LABEL));
      } else if (var2 == Items.LEATHER_BOOTS) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(LEATHER_BOOTS_LABEL));
      } else if (var2 == Items.LEATHER) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(LEATHER_LABEL));
      } else if (var2 == Items.BONE) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(BONE_LABEL));
      } else if (var2 == Items.STRING) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(STRING_LABEL));
      } else if (var2 == Items.FISHING_ROD) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(FISHING_ROD_LABEL));
      } else if (var2 == Items.BOWL) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(BOWL_LABEL));
      } else if (var2 == Items.STICK) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(STICK_LABEL));
      } else if (var2 == Items.INK_SAC) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(INK_SAC_LABEL));
      } else if (var2 == Items.ROTTEN_FLESH) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(ROTTEN_FLESH_LABEL));
      } else if (var2 == Items.LILY_PAD) {
         return Boolean.TRUE.equals(this.junkItems.enabledFor(LILY_PAD_LABEL));
      } else {
         return var2 == Items.TRIPWIRE_HOOK
            ? Boolean.TRUE.equals(this.junkItems.enabledFor(TRIPWIRE))
            : var2 == Items.BAMBOO && Boolean.TRUE.equals(this.junkItems.enabledFor(BAMBOO_LABEL));
      }
   }
}
