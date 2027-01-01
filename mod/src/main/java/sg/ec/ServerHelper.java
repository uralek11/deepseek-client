package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemLore;

public class ServerHelper extends Module {
   private boolean windChargeAimPending;
   private static final String HOLYWORLD = "HolyWorld";
   private static final String EXPLOSIVE_THING = "Взрывная штучка";
   private static final String EXPOSED_DUST = "[★] Явная пыль";
   private static final String EXPLOSIVE_TRAP = "Взрывная трапка";
   private static final String POTION_OF_WRATH = "[★] Зелье Гнева";
   private static final String WHEEL = "Колесо";
   private static final String REGEX_COLOR_CODES = "(?i)§[0-9a-fk-or]";
   private static final String BLOCK_EXPLOSION = "Взрыв блоков";
   private static final String ANTI_FLY = "Анти полет";
   private static final String SERVER_HELPER = "server-helper";
   private static final String GRINCH_POTION = "Зелье Гринча";
   private final KeybindSetting[][] serverBinds;
   private static final String DISORIENTATION = "[★] Дезориентация";
   private int windChargeAimTicks;
   private static final String FAREWELL_HUM = "Прощальный гул";
   private static final String BINDS = "Бинды";
   private static final String TRAP = "Трапка";
   private static final String PALADIN_POTION = "[★] Зелье Палладина";
   private static final String ASSASSIN_POTION = "[★] Зелье Ассасина";
   private static final String RADIATION_POTION = "[★] Зелье Радиации";
   private static final String DARK_ESSENCE = "Эссенция кромешника";
   private final ModeSetting buffMode;
   private static final String SLEEPING_POTION = "[★] Снотворное";
   private static final String HOLY_WATER = "[★] Святая вода";
   private static final String FIRE_CHARGE_LABEL = "Огненный шар";
   private static final String INVENTORY_FULL_NO_JUNK = "Server Helper: инвентарь полон, нет мусора для освобождения слота.";
   private final ModeSetting bypass;
   private static final String CONFIGURE = "Настроить";
   private static final String TRAP_LABEL = "Ловушка";
   private static final String WIND_CHARGE_LABEL = "Заряд ветра";
   private static final String FREEZE_SNOWBALL = "[★] Снежок заморозка";
   private static final String FIREBALL = "[★] Огненный шар";
   private static final String SLICE = "[★] Пласт";
   private static final String NEW_YEAR_HORROR = "Новогодний ужас";
   private static final String SNOWBALL = "Снежок";
   private static final String[] STRING_TABLE = new String[]{
      ServerHelper.FUNTIME, ServerHelper.SPOOKYTIME, ServerHelper.HOLYWORLD, ServerHelper.REALLYWORLD
   };
   private static final String[][] serverItemNames = new String[][]{
      {
            ServerHelper.WIND_CHARGE_LABEL,
            ServerHelper.HOLY_WATER,
            ServerHelper.DISORIENTATION,
            ServerHelper.EXPOSED_DUST,
            ServerHelper.TRAP_MARKER,
            ServerHelper.SLICE,
            ServerHelper.GOD_AURA,
            FREEZE_SNOWBALL,
            FIREBALL,
            ServerHelper.SLEEPING_POTION,
            PALADIN_POTION,
            ServerHelper.ASSASSIN_POTION,
            POTION_OF_WRATH,
            ServerHelper.RADIATION_POTION
      },
      {
            WIND_CHARGE_LABEL,
            HOLY_WATER,
            DISORIENTATION,
            EXPOSED_DUST,
            ServerHelper.TRAP_MARKER,
            SLICE,
            ServerHelper.GOD_AURA,
            ServerHelper.FREEZE_SNOWBALL,
            ServerHelper.FIREBALL,
            SLEEPING_POTION,
            PALADIN_POTION,
            ASSASSIN_POTION,
            POTION_OF_WRATH,
            RADIATION_POTION
      },
      {ServerHelper.BOTTLE_OF_ENCHANTING, TRAP, EXPLOSIVE_TRAP, FAREWELL_HUM, EXPLOSIVE_THING, ServerHelper.STUN, ServerHelper.SNOWBALL_LABEL},
      {ServerHelper.ANTI_FLY, GRINCH_POTION, NEW_YEAR_HORROR, ServerHelper.DARK_ESSENCE, SNOWBALL, ServerHelper.TRAP_LABEL}
   };
   private static final String STUN = "Стан";
   private static final String MIDDLE_MOUSE_BUTTON = "Кнопка колеса";
   private static final String REALLYWORLD = "ReallyWorld";
   private static final String CAST = "Каст:";
   private boolean buffAimPending;
   private final ModeSetting server;
   private static final Set<String> selfSplashPotions = Set.of(
      SLEEPING_POTION,
      ServerHelper.PALADIN_POTION,
      ServerHelper.ASSASSIN_POTION,
      POTION_OF_WRATH,
      ServerHelper.RADIATION_POTION,
      ServerHelper.HOLY_WATER
   );
   private int buffAimTicks;
   private static final String MAX_HEIGHT = "Максимальная высота";
   private final BooleanSetting maxHeight;
   private static final String FUNTIME = "FunTime";
   private static final String SERVER_ITEMS_BY_BIND = "Использует серверные предметы по биндам или через колесо";
   private static final String KNOCKBACK = "Отбрасывание";
   private static final String BYPASS = "Обход";
   private static final String SPOOKYTIME = "SpookyTime";
   private static final String GRINCH_PATTERN = "гринч";
   private static final String BUFF_MODE = "Режим бафов";
   private static final String SNOWBALL_LABEL = "Ком снега";
   private static final Set<String> SPECIAL_ITEM_NAMES = Set.of(
      ServerHelper.PALADIN_POTION, ASSASSIN_POTION, ServerHelper.POTION_OF_WRATH, ServerHelper.HOLY_WATER
   );
   private static final String TRAP_MARKER = "[★] Трапка";
   private static final String BOTTLE_OF_ENCHANTING = "Пузырёк опыта";
   private static final String NEGATIVE_EFFECTS = "Слабость, медлительность, тошнота";
   private static final String ARMOR_DURABILITY_DAMAGE = "Урон по прочности брони";
   private static final String GOD_AURA = "[★] Божья аура";
   private static final String BLOCKS_5_LABEL = "5 блоков";
   private static final String IGNITE = "Поджог";
   private static final String TRAP_KEYWORD = "ловушк";
   private final ButtonSetting configure;
   private static final String ENEMY_EFFECTS = "Эффекты для противников:";
   private static final String SERVER = "Сервер";
   private final KeybindSetting middleMouseButton;
   private WantedItem pendingItem;
   private static final String SERVER_HELPER_NAME = "Server Helper";
   private static final String EXPLOSION_RADIUS = "Радиус взрыва:";

   private int findItemSlot(WantedItem var1) {
      if (!this.server.isMode(REALLYWORLD)) {
         return InteractionHelper.moveItem(var1);
      }

      if (var1 != null && mc.player != null) {
         if (var1.getDisplayName().equals(ANTI_FLY)) {
            return InteractionHelper.findItemSlot(Items.FIREWORK_STAR);
         }

         String var2 = var1.getItemName().toLowerCase(Locale.ROOT);

         for (int var3 = 0; var3 < 36; var3++) {
            ItemStack var4 = InteractionHelper.getStack(var3);
            if (!var4.isEmpty()) {
               if (this.requiresAimDown(var4.getHoverName().getString(), var2)) {
                  return var3;
               }

               ItemLore var5 = (ItemLore)var4.get(DataComponents.LORE);
               if (var5 != null && var5.lines().stream().anyMatch(var2x -> this.requiresAimDown(var2x.getString(), var2))) {
                  return var3;
               }
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public BooleanSetting getMaxHeight() {
      return this.maxHeight;
   }

   private void restoreRotation() {
      this.getRotationManager().rotateTo(new Angle(RotationHandler.getYaw(), RotationHandler.getPitch()), 360.0F, 360.0F, 12.0F, 5.5F, 0, 999);
   }

   public boolean isSelfSplashPotion(WantedItem var1) {
      return var1 != null && selfSplashPotions.contains(var1.getDisplayName());
   }

   @Override
   public void onDisable() {
      this.pendingItem = null;
      this.windChargeAimPending = false;
      this.windChargeAimTicks = 0;
      this.buffAimPending = false;
      this.buffAimTicks = 0;
      ServerKitManager var1 = this.getKitManager();
      if (var1 != null) {
         var1.reset();
      }

      BundleManager var2 = DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
      if (var2 != null) {
         var2.cancel(SERVER_HELPER);
      }

      if (mc.gui.screen() instanceof ItemWheelScreen || mc.gui.screen() instanceof InventoryScreen) {
         mc.gui.setScreen(null);
      }

      super.onDisable();
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.gameMode != null) {
         BundleManager var2 = DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
         if (this.buffAimPending) {
            if (var2 != null && var2.isBusy(SERVER_HELPER)) {
               this.aimDownForBuff();
               return;
            }

            this.buffAimPending = false;
         }

         if (this.windChargeAimPending) {
            if (var2 != null && var2.isBusy(SERVER_HELPER)) {
               this.aimDownForWindCharge();
               return;
            }

            this.windChargeAimPending = false;
         }

         if (this.pendingItem == null) {
            this.buffAimTicks = 0;
         } else if (var2 != null && !var2.isBusy(SERVER_HELPER)) {
            boolean var3 = this.requiresAimDown(this.pendingItem);
            boolean var4 = SPECIAL_ITEM_NAMES.contains(this.pendingItem.getDisplayName());
            int var5 = this.findItemSlot(this.pendingItem);
            if (var5 == -1 || this.isOnCooldown(this.pendingItem)) {
               this.pendingItem = null;
               this.buffAimTicks = 0;
            } else if (!var3 || this.aimDownForWindCharge()) {
               if (!var4 || this.aimDownForBuff()) {
                  Runnable var6 = var3 ? this::jump : null;
                  if (var4) {
                     var6 = this::aimDownForBuff;
                  } else if (this.isSelfSplashPotion(this.pendingItem)) {
                     var6 = this::restoreRotation;
                  }

                  var2.startSwap(
                     SERVER_HELPER,
                     var5,
                     mc.player.getInventory().getSelectedSlot(),
                     InteractionHand.MAIN_HAND,
                     BundleManager.BundleBypassMode.fromSetting(this.bypass),
                     this.server.isMode(REALLYWORLD) ? null : this.pendingItem,
                     var6,
                     this::freeSlot
                  );
                  this.windChargeAimPending = var3 && var2.isBusy(SERVER_HELPER);
                  this.buffAimPending = var4 && var2.isBusy(SERVER_HELPER);
                  this.buffAimTicks = 0;
                  this.pendingItem = null;
               }
            }
         }
      }
   }

   public List<WantedItem> collectItems(int var1) {
      List<WantedItem> var2 = new ArrayList<>();
      if (var1 <= 0) {
         return var2;
      }

      String[] var3 = serverItemNames[this.getServerIndex()];

      for (String var7 : var3) {
         WantedItem var8 = this.createBindSettings(var7);
         if (var8 != null) {
            var2.add(var8);
            if (var2.size() >= var1) {
               break;
            }
         }
      }

      return var2;
   }

   private boolean requiresAimDown(WantedItem var1) {
      return this.maxHeight.get() && this.isWindCharge(var1);
   }

   private KeybindSetting[] createBindSettings(String[] var1) {
      KeybindSetting[] var2 = new KeybindSetting[var1.length];

      for (int var3 = 0; var3 < var1.length; var3++) {
         String var4 = var1[var3];
         var2[var3] = new KeybindSetting(var4, () -> false).withChord();
      }

      return var2;
   }

   private WantedItem createBindSettings(String var1) {
      if (this.server.isMode(SPOOKYTIME) && FIREBALL.equals(var1)) {
         return new WantedItem(Items.FIRE_CHARGE.getDefaultInstance(), var1, false)
            .setItemName(FIRE_CHARGE_LABEL)
            .addLore(
               CAST, FIRE_CHARGE_LABEL, EXPLOSION_RADIUS, BLOCKS_5_LABEL, ENEMY_EFFECTS, IGNITE, NEGATIVE_EFFECTS, ARMOR_DURABILITY_DAMAGE, KNOCKBACK, BLOCK_EXPLOSION
            );
      }

      if (!this.server.isMode(REALLYWORLD)) {
         return ServerItemsCatalog.findByName(var1);
      }

      return switch (var1) {
         case ANTI_FLY -> new WantedItem(Items.FIREWORK_STAR.getDefaultInstance(), var1, false);
         case GRINCH_POTION -> new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), var1, false)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .setItemName(GRINCH_PATTERN);
         case NEW_YEAR_HORROR, DARK_ESSENCE, SNOWBALL -> new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), var1, false)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .setItemName(var1);
         case TRAP_LABEL -> new WantedItem(Items.SPLASH_POTION.getDefaultInstance(), var1, false)
            .withCategory(WantedItem.WantedItemCategory.POTIONS)
            .setItemName(TRAP_KEYWORD);
         default -> null;
      };
   }

   private void jump() {
      if (mc.player != null && mc.player.onGround()) {
         mc.player.jumpFromGround();
      }
   }

   public void cycleServer() {
      this.server.setValue(STRING_TABLE[(this.getServerIndex() + 1) % STRING_TABLE.length]);
   }

   private WantedItem findBoundItem(int var1) {
      int var2 = this.getServerIndex();
      KeybindSetting[] var3 = this.serverBinds[var2];
      String[] var4 = serverItemNames[var2];

      for (int var5 = 0; var5 < var3.length; var5++) {
         if (this.createBindSettings(var3[var5].get(), var1)) {
            WantedItem var6 = this.createBindSettings(var4[var5]);
            if (!this.isSelfSplashPotion(var6) || this.buffMode.isMode(BINDS)) {
               return var6;
            }
         }
      }

      return null;
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.pendingItem = null;
      this.windChargeAimPending = false;
      this.windChargeAimTicks = 0;
      this.buffAimPending = false;
      this.buffAimTicks = 0;
      BundleManager var2 = DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
      if (var2 != null) {
         var2.cancel(SERVER_HELPER);
      }
   }

   public String getServerName() {
      return STRING_TABLE[this.getServerIndex()];
   }

   private boolean requiresAimDown(String var1, String var2) {
      return var1.replaceAll(REGEX_COLOR_CODES, "").toLowerCase(Locale.ROOT).contains(var2);
   }

   public boolean onWorldLoad(WantedItem var1) {
      return this.buffMode.isMode(WHEEL) && this.isSelfSplashPotion(var1);
   }

   private boolean isOnCooldown(WantedItem var1) {
      int var2 = this.findItemSlot(var1);
      return var2 >= 0 && mc.player.getCooldowns().isOnCooldown(InteractionHelper.getStack(var2));
   }

   public List<ServerHelper.ItemKeyEntry> onUpdate() {
      List<ServerHelper.ItemKeyEntry> var1 = new ArrayList<>();
      if (!this.isEnabled()) {
         return var1;
      }

      KeybindSetting[] var2 = this.serverBinds[this.getServerIndex()];
      String[] var3 = serverItemNames[this.getServerIndex()];

      for (int var4 = 0; var4 < var2.length; var4++) {
         int var5 = var2[var4].get();
         if (var5 != -1 && var5 != -100) {
            WantedItem var6 = this.createBindSettings(var3[var4]);
            if (var6 != null && (!this.isSelfSplashPotion(var6) || this.buffMode.isMode(BINDS))) {
               var1.add(new ServerHelper.ItemKeyEntry(var6, var5));
            }
         }
      }

      return var1;
   }

   private boolean createBindSettings(int var1, int var2) {
      if (!KeybindSetting.isChordKey(var1)) {
         return var1 == var2;
      }

      boolean var3 = KeybindSetting.getPrimaryKey(var1) == var2 || KeybindSetting.getSecondaryKey(var1) == var2;
      return var3 && KeyName.isKeyDown(var1);
   }

   private boolean isWindCharge(WantedItem var1) {
      return var1.getStack().getItem() == Items.WIND_CHARGE;
   }

   private ServerKitManager getKitManager() {
      HandlerManager var1 = DeepSeekClient.getInstance().getHandlerManager();
      return var1 != null ? var1.getServerKitManager() : null;
   }

   private boolean aimDownForWindCharge() {
      Angle var1 = new Angle(mc.player.getYRot(), 90.0F);
      this.getRotationManager().rotateTo(var1, 0.0F, 15.0F, 0.0F, 15.0F, 0.0F, 15.0F, 999);
      boolean var2 = Math.abs(mc.player.getXRot() - 90.0F) <= 2.0F;
      this.windChargeAimTicks = var2 ? this.windChargeAimTicks + 1 : 0;
      return this.windChargeAimTicks >= 2;
   }

   public void requiresAimDown(KeyInputEvent var1) {
      if (mc.player != null && !(mc.gui.screen() instanceof BindScreen)) {
         int var2 = var1.getKeyCode();
         ServerKitManager var3 = this.getKitManager();
         if (var3 != null) {
            if (this.buffMode.isMode(WHEEL) && var2 == this.middleMouseButton.get()) {
               if (var1.isPressed()) {
                  if (!(mc.gui.screen() instanceof ItemWheelScreen)) {
                     var3.openWheel(this);
                  }
               } else if (var1.setReleased() && mc.gui.screen() instanceof ItemWheelScreen var4_2) {
                  WantedItem var5 = var3.findSlotByItem(var4_2.getHoveredSlot());
                  if (var5 != null && (!this.requiresAimDown(var5) || mc.player.onGround()) && !this.isOnCooldown(var5) && this.findItemSlot(var5) != -1) {
                     this.pendingItem = var5;
                  }

                  mc.gui.setScreen(null);
               }
            } else if (mc.gui.screen() == null && var1.isPressed() && this.pendingItem == null) {
               WantedItem var4 = this.findBoundItem(var2);
               if (var4 != null && !this.isOnCooldown(var4)) {
                  if (!this.requiresAimDown(var4) || mc.player.onGround()) {
                     if (this.findItemSlot(var4) != -1) {
                        this.pendingItem = var4;
                     }
                  }
               }
            }
         }
      }
   }

   private boolean aimDownForBuff() {
      this.getRotationManager().rotateTo(new Angle(mc.player.getYRot(), 90.0F), 0.0F, 15.0F, 12.0F, 5.5F, 1, 999);
      boolean var1 = Math.abs(mc.player.getXRot() - 90.0F) <= 2.0F;
      this.buffAimTicks = var1 ? this.buffAimTicks + 1 : 0;
      return this.buffAimTicks >= 2;
   }

   private int freeSlot(int var1) {
      if (mc.player != null && mc.gameMode != null && mc.player.containerMenu == mc.player.inventoryMenu && mc.player.containerMenu.getCarried().isEmpty()) {
         int var2 = InteractionHelper.findEmptySlot(var1);
         if (var2 != -1) {
            return var2;
         }

         List<ItemStack> var3 = new ArrayList<>(36);

         for (int var4 = 0; var4 < 36; var4++) {
            var3.add(InteractionHelper.getStack(var4));
         }

         int var4 = BlockPicker.findJunkSlot(var3, var1);
         if (var4 == -1) {
            ChatUtil.sendPrefixedMessage(INVENTORY_FULL_NO_JUNK);
            return -1;
         } else {
            mc.gameMode.handleContainerInput(mc.player.inventoryMenu.containerId, InteractionHelper.toContainerSlot(var4), 1, ContainerInput.THROW, mc.player);
            return InteractionHelper.getStack(var4).isEmpty() ? var4 : -1;
         }
      } else {
         return -1;
      }
   }

   public List<ServerHelper.ItemBindEntry> getItemBinds() {
      int var1 = this.getServerIndex();
      List<ServerHelper.ItemBindEntry> var2 = new ArrayList<>();

      for (int var3 = 0; var3 < serverItemNames[var1].length; var3++) {
         WantedItem var4 = this.createBindSettings(serverItemNames[var1][var3]);
         if (var4 != null) {
            var2.add(new ServerHelper.ItemBindEntry(var4, this.serverBinds[var1][var3]));
         }
      }

      return List.copyOf(var2);
   }

   public ServerHelper() {
      super(SERVER_HELPER_NAME, SERVER_ITEMS_BY_BIND, Category.Miscellaneous);
      this.server = new ModeSetting(SERVER, STRING_TABLE[0], STRING_TABLE);
      this.buffMode = new ModeSetting(BUFF_MODE, BINDS, BINDS, WHEEL);
      this.bypass = new ModeSetting(BYPASS, HOLYWORLD, BundleManager.BundleBypassMode.MODE_NAMES);
      this.middleMouseButton = new KeybindSetting(MIDDLE_MOUSE_BUTTON, () -> this.buffMode.isMode(WHEEL));
      this.serverBinds = new KeybindSetting[STRING_TABLE.length][];
      this.maxHeight = new BooleanSetting(MAX_HEIGHT, true, () -> false);
      this.configure = new ButtonSetting(CONFIGURE, () -> mc.gui.setScreen(new BindScreen(mc.gui.screen(), this)));
      EventBus.subscribe(this, KeyInputEvent.class, this::requiresAimDown);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.server, this.buffMode, this.bypass, this.middleMouseButton);
      this.serverBinds[0] = this.createBindSettings(serverItemNames[0]);
      this.addSettings(this.serverBinds[0]);
      this.serverBinds[1] = this.createBindSettings(serverItemNames[1]);
      this.addSettings(this.serverBinds[1]);
      this.serverBinds[2] = this.createBindSettings(serverItemNames[2]);
      this.addSettings(this.serverBinds[2]);
      this.addSettings(this.configure, this.maxHeight);
      this.serverBinds[3] = this.createBindSettings(serverItemNames[3]);
      this.addSettings(this.serverBinds[3]);
   }

   private int getServerIndex() {
      for (int var1 = 0; var1 < STRING_TABLE.length; var1++) {
         if (this.server.isMode(STRING_TABLE[var1])) {
            return var1;
         }
      }

      return 0;
   }

   public record ItemBindEntry(WantedItem item, KeybindSetting bind) {
      public boolean assigned() {
         return this.bind.get() >= 0;
      }
   }

   public static final class ItemKeyEntry {
      private final int keyCode;
      private final WantedItem item;

      public int getKeyCode() {
         return this.keyCode;
      }

      public ItemKeyEntry(WantedItem var1, int var2) {
         this.item = var1;
         this.keyCode = var2;
      }

      public WantedItem getItem() {
         return this.item;
      }
   }
}
