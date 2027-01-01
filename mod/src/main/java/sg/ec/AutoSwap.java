package sg.ec;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class AutoSwap extends Module {
   private static final String SHIELD_LABEL = "Щит";
   private static final String ITEMS = "Предметы";
   private static final String ANY_FOOD = "Любая еда";
   private static final String AUTO_SWAP = "auto-swap";
   private static final String FIREWORK = "Фейерверк";
   private static final String WHEEL = "Колесо";
   private static final String BALL_SPHERE = "Шар, Cфера";
   private static final String APPLE = "Яблоко";
   private static final String TOTEM = "Тотем";
   private static final String PROTECTIVE_SHELL = "Защитный панцирь";
   private static final String AUTO_SWAP_NAME = "Auto Swap";
   private static final String BYPASS = "Обход";
   private boolean swapRequested;
   private static final String ZEUS_POWER = "Сила Зевса";
   private static final String ARES_TOTEM = "Тотем Ареса";
   private static final String MIDDLE_MOUSE_BUTTON = "Кнопка колеса";
   private static final String[] ITEM_OPTIONS = new String[]{
      SHIELD_LABEL,
      AutoSwap.TOTEM,
      FIREWORK,
      AutoSwap.APPLE,
      AutoSwap.ANY_FOOD,
      BALL_SPHERE,
      AutoSwap.ARES_ARMOR,
      ZEUS_POWER,
      AutoSwap.BASILISK_SCALE,
      PROTECTIVE_SHELL,
      AutoSwap.BASILISK_WING,
      ARES_TOTEM,
      AutoSwap.DIONYSUS_TOTEM,
      AutoSwap.HASTE_TOTEM,
      AutoSwap.WRATH_OF_GODS
   };
   private static final String HASTE_TOTEM = "Тотем спешки";
   private static final String BASILISK_WING = "Крыло Василиска";
   private final ModeSetting bypass;
   private static final String SECOND_ITEM = "Второй предмет";
   private static final String DIONYSUS_TOTEM = "Тотем Диониса";
   private final KeybindSetting middleMouseButton;
   private static final String IGNORE_NORMAL_TOTEMS = "Игнорировать обычные тотемы";
   private static final String WRATH_OF_GODS = "Гнев богов";
   private static final String FIRST_ITEM = "Первый предмет";
   private final ModeSetting firstItem;
   private final BooleanSetting ignoreNormalTotems;
   private static final String ARES_ARMOR = "Доспехи Ареса";
   private final ModeSetting mode;
   private final KeybindSetting swapButton;
   private static final String MODE = "Режим";
   private static final String SWAP_BUTTON = "Кнопка свапа";
   private static final String HOLYWORLD = "HolyWorld";
   private static final String BASILISK_SCALE = "Чешуя Василиска";
   private final ModeSetting secondItem;
   private static final String OFFHAND_ITEM_SWITCH = "Меняет выбранные предметы во второй руке по кнопке или через колесо";

   private InteractionHelper.SlotRef findItemSlot(String var1) {
      WantedItem var2 = this.getWantedItem(var1);
      if (var2 != null) {
         return InteractionHelper.findPotionSlot(var2);
      } else {
         Item var3 = this.getItemForName(var1);
         if (var3 == Items.TOTEM_OF_UNDYING && this.ignoreNormalTotems.get()) {
            return InteractionHelper.findPotionSlot(true);
         } else {
            return var3 == null ? InteractionHelper.findBestFood() : InteractionHelper.findPotionSlot(var3);
         }
      }
   }

   private boolean matchesFilter(ItemStack var1, String var2) {
      WantedItem var3 = this.getWantedItem(var2);
      if (var3 != null) {
         return AuctionItemMatcher.matches(var1, var3);
      }

      Item var4 = this.getItemForName(var2);
      return var4 == null ? var1.has(DataComponents.FOOD) : var4 != Items.AIR && var1.is(var4);
   }

   private BundleManager getBundleManager() {
      HandlerManager var1 = DeepSeekClient.getInstance().getHandlerManager();
      return var1 != null ? var1.getBundleManager() : null;
   }

   public void onKeyInput(KeyInputEvent var1) {
      int var2 = var1.getKeyCode();
      if (this.mode.isMode(WHEEL) && var2 == this.middleMouseButton.get()) {
         if (var1.isPressed()) {
            if (!(mc.gui.screen() instanceof SwapWheelScreen)) {
               mc.gui.setScreen(new SwapWheelScreen());
            }
         } else if (var1.setReleased() && mc.gui.screen() instanceof SwapWheelScreen var3) {
            ItemWheelConfig var4 = this.getWheelConfig();
            int var5 = var3.getHoveredSlot();
            if (var4 != null && var5 >= 0 && !var4.onCloseContainer(var5).isEmpty()) {
               var4.setSelectedSlot(var5);
            }

            mc.gui.setScreen(null);
         }
      } else if (mc.gui.screen() == null && var1.isPressed()) {
         if (this.mode.isMode(ITEMS) && var2 == this.swapButton.get()) {
            this.swapRequested = true;
         }
      }
   }

   public void onUpdate(UpdateEvent var1) {
      BundleManager var2 = this.getBundleManager();
      if (var2 != null && !var2.isBusy(AUTO_SWAP)) {
         if (!this.mode.isMode(ITEMS)) {
            ItemWheelConfig var3 = this.getWheelConfig();
            if (var3 != null) {
               int var4 = var3.getSelectedSlot();
               if (var4 >= 0) {
                  ItemStack var5 = var3.onCloseContainer(var4);
                  boolean var6_2 = var5.isEmpty();
                  boolean var7 = !var6_2 && !this.matchesFilter(mc.player.getOffhandItem(), var5);
                  if (!var3.isChangePending() && (var6_2 || var7)) {
                     var3.setSelectedSlot(-1);
                  }
               }

               if (var3.consumeChange()) {
                  ItemStack var5 = var3.onCloseContainer(var3.getSelectedSlot());
                  if (!var5.isEmpty() && !this.matchesFilter(mc.player.getOffhandItem(), var5)) {
                     WantedItem var6 = new WantedItem(var5.copy(), var5.getHoverName().getString(), InteractionHelper.hasEnchantments(var5));
                     this.matchesFilter(var2, InteractionHelper.findPotionSlot(var6), var6);
                  }
               }
            }
         } else if (this.swapRequested) {
            this.swapRequested = false;
            this.matchesFilter(var2, this.getNextItemName());
         }
      }
   }

   private void matchesFilter(BundleManager var1, InteractionHelper.SlotRef var2, WantedItem var3) {
      var1.startSwap(AUTO_SWAP, var2.slot(), 40, BundleManager.BundleBypassMode.fromSetting(this.bypass), var3, var2.bundleIndex());
   }

   private void matchesFilter(BundleManager var1, String var2) {
      WantedItem var3 = this.getWantedItem(var2);
      Item var4 = this.getItemForName(var2);
      InteractionHelper.SlotRef var5 = this.findItemSlot(var2);
      if (var5.valid()) {
         if (var3 == null && var4 != null && var4 != Items.AIR) {
            var3 = new WantedItem(new ItemStack(var4), "", false);
         }

         this.matchesFilter(var1, var5, var3);
      }
   }

   @Override
   public void onDisable() {
      this.swapRequested = false;
      BundleManager var1 = this.getBundleManager();
      if (var1 != null) {
         var1.cancel(AUTO_SWAP);
      }

      super.onDisable();
   }

   private WantedItem getWantedItem(String var1) {
      return switch (var1) {
         case SHIELD_LABEL, TOTEM, FIREWORK, APPLE, ANY_FOOD, BALL_SPHERE -> null;
         default -> ServerItemsCatalog.findByName(var1);
      };
   }

   private Item getItemForName(String var1) {
      return switch (var1) {
         case TOTEM -> Items.TOTEM_OF_UNDYING;
         case SHIELD_LABEL -> Items.SHIELD;
         case FIREWORK -> Items.FIREWORK_ROCKET;
         case APPLE -> Items.GOLDEN_APPLE;
         case BALL_SPHERE -> Items.PLAYER_HEAD;
         case ANY_FOOD -> null;
         default -> Items.AIR;
      };
   }

   private String getNextItemName() {
      ItemStack var1 = mc.player.getOffhandItem();
      String var2 = this.firstItem.get();
      String var3 = this.secondItem.get();
      if (var1.isEmpty()) {
         InteractionHelper.SlotRef var4 = this.findItemSlot(var2);
         return var4.valid() ? var2 : var3;
      }

      if (this.matchesFilter(var1, var2)) {
         return var3;
      }

      if (this.matchesFilter(var1, var3)) {
         return var2;
      }

      InteractionHelper.SlotRef var4 = this.findItemSlot(var2);
      return var4.valid() ? var2 : var3;
   }

   private boolean matchesFilter(ItemStack var1, ItemStack var2) {
      if (var1 == null || var2 == null || var1.isEmpty() || var2.isEmpty()) {
         return false;
      } else {
         return !ItemStack.isSameItemSameComponents(var1, var2) ? false : var1.getHoverName().getString().equals(var2.getHoverName().getString());
      }
   }

   private ItemWheelConfig getWheelConfig() {
      HandlerManager var1 = DeepSeekClient.getInstance().getHandlerManager();
      return var1 != null ? var1.getItemWheelConfig() : null;
   }

   public AutoSwap() {
      super(AUTO_SWAP_NAME, OFFHAND_ITEM_SWITCH, Category.Combat);
      this.mode = new ModeSetting(MODE, ITEMS, ITEMS, WHEEL);
      this.swapButton = new KeybindSetting(SWAP_BUTTON, () -> this.mode.isMode(ITEMS));
      this.middleMouseButton = new KeybindSetting(MIDDLE_MOUSE_BUTTON, () -> this.mode.isMode(WHEEL));
      this.firstItem = new ModeSetting(FIRST_ITEM, TOTEM, () -> this.mode.isMode(ITEMS), ITEM_OPTIONS);
      this.secondItem = new ModeSetting(SECOND_ITEM, BALL_SPHERE, () -> this.mode.isMode(ITEMS), ITEM_OPTIONS);
      this.ignoreNormalTotems = new BooleanSetting(IGNORE_NORMAL_TOTEMS, true, () -> this.mode.isMode(ITEMS));
      this.bypass = new ModeSetting(BYPASS, HOLYWORLD, BundleManager.BundleBypassMode.MODE_NAMES);
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.mode, this.swapButton, this.middleMouseButton, this.firstItem, this.secondItem, this.ignoreNormalTotems, this.bypass);
   }
}
