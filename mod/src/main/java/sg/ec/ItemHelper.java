package sg.ec;

import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.CustomData;
import sg.mx.ItemCooldownsCooldownInstanceMixin;
import sg.mx.ItemCooldownsMixin;

public class ItemHelper extends Module {
   private final Animation highlightAnimation;
   private static final String LIST = "list";
   private static final String REDUCE_ITEM_DELAY = "Уменьшать задержку на предметы";
   private static final String COMPOUND = "compound";
   private final StringSetting health;
   private final BooleanSetting highlightHealingPotion;
   private static final String DELAY_ON_PREFIX = "Задержка на ";
   private final BooleanSetting showCooldown;
   private static final String STRING = "string";
   private boolean pulseDirection;
   private static final String GOLDEN_APPLE_HIGHLIGHT_COLOR = "Цвет подсветки золотого яблока";
   private final BooleanSetting highlightEnchantedBooks;
   private static final String COLOR_E7EB56 = "#E7EB56";
   private final IntSetting healingPotionHighlightColor;
   private static final String HIGHLIGHT_ENCHANTED_BOOKS = "Подсвечивать чарки";
   private final IntSetting goldenAppleHighlightColor;
   private static final String CONST_BYTE = "byte";
   private static final String ITEM_HELPER = "Item Helper";
   private static final String SHOW_ITEM_NBT = "Отображать nbt предметов";
   private static final String HEALTH = "Здоровье";
   private static final String CONST_LONG = "long";
   private static final String SHOW_COOLDOWN = "Показывать кд";
   private final BooleanSetting reduceItemDelay;
   private final BooleanSetting highlightGoldenApples;
   private final IntSetting enchantHighlightColor;
   private static final String HIGHLIGHT_GOLDEN_APPLES = "Подсвечивать золотые яблоки";
   private final BooleanSetting showItemNbt;
   private static final String HIGHLIGHT_HEALING_POTION = "Подсвечивать зелье исцеления";
   private static final String CONST_FLOAT = "float";
   private static final String LONG_ARRAY_NAME = "long[]";
   private static final String CONST_DOUBLE = "double";
   private static final String UNKNOWN = "unknown";
   private static final String HEALING_POTION_HIGHLIGHT_COLOR = "Цвет подсветки зелья исцеления";
   private static final String OTHER = "Остальное";
   private static final String COLOR_FFAC93 = "#FFAC93";
   private static final String ENCHANT_HIGHLIGHT_COLOR = "Цвет подсветки чарки";
   private final StringSetting stringSetting;
   private static final String CONST_SHORT = "short";
   private static final String ITEM_HIGHLIGHT_FOOD_COOLDOWN_NBT = "Подсветка важных предметов, короткий кд на еду и показ NBT";
   private static final String COLOR_FF2AB9 = "#FF2AB9";
   private static final String BYTE_ARRAY_NAME = "byte[]";

   public ItemHelper() {
      super(ITEM_HELPER, ITEM_HIGHLIGHT_FOOD_COOLDOWN_NBT, Category.Miscellaneous);
      this.health = new StringSetting(HEALTH);
      this.highlightHealingPotion = new BooleanSetting(HIGHLIGHT_HEALING_POTION, false);
      this.healingPotionHighlightColor = new IntSetting(
         HEALING_POTION_HIGHLIGHT_COLOR, true, ColorUtil.parseHex(COLOR_FF2AB9), this.highlightHealingPotion::get
      );
      this.highlightEnchantedBooks = new BooleanSetting(HIGHLIGHT_ENCHANTED_BOOKS, false);
      this.enchantHighlightColor = new IntSetting(ENCHANT_HIGHLIGHT_COLOR, true, ColorUtil.parseHex(COLOR_FFAC93), this.highlightEnchantedBooks::get);
      this.highlightGoldenApples = new BooleanSetting(HIGHLIGHT_GOLDEN_APPLES, false);
      this.goldenAppleHighlightColor = new IntSetting(GOLDEN_APPLE_HIGHLIGHT_COLOR, true, ColorUtil.parseHex(COLOR_E7EB56), this.highlightGoldenApples::get);
      this.stringSetting = new StringSetting(OTHER);
      this.reduceItemDelay = new BooleanSetting(REDUCE_ITEM_DELAY, false);
      this.showCooldown = new BooleanSetting(SHOW_COOLDOWN, true);
      this.showItemNbt = new BooleanSetting(SHOW_ITEM_NBT, false);
      this.highlightAnimation = new Animation(0.0F, 4.0F);
      this.pulseDirection = true;
      EventBus.subscribe(this, ItemCooldownEvent.class, this::onHotbarItemRender);
      EventBus.subscribe(this, ContainerRenderEvent.ContainerRenderPreEvent.class, this::onHotbarItemRender);
      EventBus.subscribe(this, HotbarItemRenderEvent.class, this::onHotbarItemRender);
      EventBus.subscribe(this, TooltipEvent.class, this::onHotbarItemRender);
      this.addSettings(
         this.health,
         this.highlightHealingPotion,
         this.healingPotionHighlightColor,
         this.highlightEnchantedBooks,
         this.enchantHighlightColor,
         this.highlightGoldenApples,
         this.goldenAppleHighlightColor,
         this.stringSetting,
         this.reduceItemDelay,
         this.showCooldown,
         this.showItemNbt
      );
   }

   private ItemHelper.CooldownTicks resolveItemCooldown(ItemStack var1) {
      if (!var1.isEmpty() && mc.player != null) {
         ItemHelper.CooldownTicks var2 = this.getVanillaCooldown(var1);
         if (var2 != null) {
            return var2;
         }

         ItemCooldownStartEvent var3 = new ItemCooldownStartEvent(var1, 0.0F);
         EventBus.post(var3);
         return var3.getRemainingTicks() > 0 && var3.getTotalTicks() > 0 ? new ItemHelper.CooldownTicks(var3.getRemainingTicks(), var3.getTotalTicks()) : null;
      } else {
         return null;
      }
   }

   private boolean isHealingPotion(ItemStack var1) {
      PotionContents var2 = (PotionContents)var1.get(DataComponents.POTION_CONTENTS);
      if (var2 == null) {
         return false;
      }

      for (MobEffectInstance var4 : var2.getAllEffects()) {
         if (var4.getEffect().is(MobEffects.INSTANT_HEALTH)) {
            return true;
         }
      }

      return false;
   }

   public void onHotbarItemRender(HotbarItemRenderEvent var1) {
      if (!(mc.gui.screen() instanceof CreativeModeInventoryScreen)) {
         if (var1.getPhase() == HotbarItemRenderEvent.ItemRenderPhase.POST) {
            if (this.showCooldown.get()) {
               this.onHotbarItemRender(var1.getGraphics(), var1.getItemStack(), var1.getX(), var1.getY());
            }
         } else {
            float var2 = this.pulseDirection ? 0.0F : 1.0F;
            this.highlightAnimation.update(var2);
            if (this.highlightAnimation.isFinished()) {
               this.pulseDirection = !this.pulseDirection;
            }

            int var3 = this.getHighlightColor(var1.getItemStack());
            if (var3 != 0) {
               int var4 = (int)(105.0F + this.highlightAnimation.getValue() * 120.0F);
               var1.getGraphics().fill(var1.getX(), var1.getY(), var1.getX() + 16, var1.getY() + 16, ColorUtil.withAlpha(var3, var4));
            }
         }
      }
   }

   private int getHighlightColor(ItemStack var1) {
      if (this.highlightEnchantedBooks.get() && var1.is(Items.ENCHANTED_GOLDEN_APPLE)) {
         return this.enchantHighlightColor.get();
      } else if (this.highlightGoldenApples.get() && var1.is(Items.GOLDEN_APPLE)) {
         return this.goldenAppleHighlightColor.get();
      } else {
         return this.highlightHealingPotion.get() && this.isHealingPotion(var1) ? this.healingPotionHighlightColor.get() : 0;
      }
   }

   public void onHotbarItemRender(ContainerRenderEvent.ContainerRenderPreEvent var1) {
      if (!(mc.gui.screen() instanceof CreativeModeInventoryScreen) && var1.getMenu() instanceof InventoryMenu) {
         float var2 = this.pulseDirection ? 0.0F : 1.0F;
         this.highlightAnimation.update(var2);
         if (this.highlightAnimation.isFinished()) {
            this.pulseDirection = !this.pulseDirection;
         }

         for (Slot var4 : var1.getMenu().slots) {
            if (var4 != null && var4.hasItem()) {
               this.onHotbarItemRender(var1, var4.getItem(), var1.getLeftPos() + var4.x, var1.getTopPos() + var4.y);
            }
         }
      }
   }

   private void onHotbarItemRender(ContainerRenderEvent.ContainerRenderPreEvent var1, ItemStack var2, int var3, int var4) {
      int var5 = this.getHighlightColor(var2);
      if (var5 != 0) {
         int var6 = (int)(105.0F + this.highlightAnimation.getValue() * 120.0F);
         var1.getGraphics().fill(var3, var4, var3 + 16, var4 + 16, ColorUtil.withAlpha(var5, var6));
      }
   }

   private String onHotbarItemRender(Tag var1) {
      return switch (var1.getId()) {
         case 1 -> CONST_BYTE;
         case 2 -> CONST_SHORT;
         case 3 -> "int";
         case 4 -> CONST_LONG;
         case 5 -> CONST_FLOAT;
         case 6 -> CONST_DOUBLE;
         case 7 -> BYTE_ARRAY_NAME;
         case 8 -> STRING;
         case 9 -> LIST;
         case 10 -> COMPOUND;
         case 11 -> "int[]";
         case 12 -> LONG_ARRAY_NAME;
         default -> UNKNOWN;
      };
   }

   private String onHotbarItemRender(int var1) {
      int var2 = (int)Math.ceil(var1 / 20.0);
      return var2 > 99 ? "99+" : Integer.toString(var2);
   }

   private int onHotbarItemRender(ItemHelper.CooldownTicks var1) {
      if (var1.totalTicks() <= 0) {
         return -1;
      }

      float var2 = Mth.clamp((float)var1.remainingTicks() / var1.totalTicks(), 0.0F, 1.0F);
      float var3 = 1.0F - var2;
      return ColorUtil.rgb(ColorUtil.rgb(255, 60, 60), ColorUtil.rgb(60, 255, 60), var3);
   }

   private ItemHelper.CooldownTicks getVanillaCooldown(ItemStack var1) {
      ItemCooldownsMixin var2 = (ItemCooldownsMixin)mc.player.getCooldowns();
      Identifier var3 = BuiltInRegistries.ITEM.getKey(var1.getItem());
      if (var2.getCooldowns().get(var3) instanceof ItemCooldownsCooldownInstanceMixin var5) {
         int var6 = var5.callEndTime() - var5.callStartTime();
         int var7 = var5.callEndTime() - var2.getTickCount();
         return var6 > 0 && var7 > 0 ? new ItemHelper.CooldownTicks(var7, var6) : null;
      } else {
         return null;
      }
   }

   public void onHotbarItemRender(TooltipEvent var1) {
      if (this.showItemNbt.get()) {
         if (var1.getStack().has(DataComponents.CUSTOM_DATA)) {
            if (mc.gui.screen() != null) {
               var1.setCancelled(true);
               List<Component> var2 = var1.getStack()
                  .getTooltipLines(TooltipContext.of(mc.level), mc.player, mc.options.advancedItemTooltips ? TooltipFlag.ADVANCED : TooltipFlag.NORMAL);
               var2.add(Component.empty());
               CompoundTag var3 = ((CustomData)var1.getStack().get(DataComponents.CUSTOM_DATA)).copyTag();
               this.onHotbarItemRender(var2, var3, 0);
               var1.getGraphics().setTooltipForNextFrame(mc.font, var2, Optional.empty(), var1.getMouseX(), var1.getMouseY());
            }
         }
      }
   }

   public void onHotbarItemRender(ItemCooldownEvent var1) {
      ItemStack var2 = var1.getItemStack();
      if (this.reduceItemDelay.get() && var2.has(DataComponents.FOOD) && !var2.is(Items.DRIED_KELP)) {
         int var3 = 32;
         int var4 = var1.getCooldownTicks();
         if (var4 > var3) {
            var1.setCooldownTicks(var4 - var3);
            MutableComponent var5 = Component.literal(DELAY_ON_PREFIX)
               .append(Component.literal(var2.getHoverName().getString()))
               .append(Component.literal(" уменьшена на ~" + var3 / 20.0 + " секунды"))
               .withStyle(ChatFormatting.GRAY);
            ChatUtil.sendPrefixedMessage(var5);
         }
      }
   }

   private void onHotbarItemRender(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4) {
      ItemHelper.CooldownTicks var5 = this.resolveItemCooldown(var2);
      if (var5 != null && var5.remainingTicks() > 0) {
         String var6 = this.onHotbarItemRender(var5.remainingTicks());
         int var7 = this.onHotbarItemRender(var5);
         var1.nextStratum();
         int var8 = mc.font.width(var6);
         var1.textWithBackdrop(mc.font, Component.literal(var6), var3 + 1, var4 + 1, var8, var7);
      }
   }

   private void onHotbarItemRender(List<Component> var1, CompoundTag var2, int var3) {
      String var4 = "  ".repeat(var3);

      for (String var6 : var2.keySet()) {
         Tag var7 = var2.get(var6);
         String var8 = this.onHotbarItemRender(var7);
         var1.add(Component.literal(var4 + "- " + var8 + ": " + var6).withStyle(ChatFormatting.DARK_GRAY));
      }
   }

   private record CooldownTicks(int remainingTicks, int totalTicks) {
   }
}
