package sg.ec;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;

public class WantedItem {
   private String note;
   private String texture;
   private boolean skipNameCheck;
   private String price;
   private WantedItem.WantedItemCategory wantedItemCategory;
   private Integer integer;
   private final ItemStack stack;
   private final List<String> loreLines = new ArrayList<>();
   private final List<String> customDataKeys = new ArrayList<>();
   private String itemName;
   private boolean enabled;
   private boolean unbreakableRequired;
   private final Map<ResourceKey<Enchantment>, Integer> enchantLevels;
   private final boolean enchanted;
   private final String displayName;
   private WantedItem.WantedServerScope origin;
   private final List<MobEffectInstance> potionEffects;
   private final List<Integer> customModelData = new ArrayList<>();

   public WantedItem.WantedServerScope getOrigin() {
      return this.origin;
   }

   public Integer getPotionColor() {
      return this.integer;
   }

   public String getTexture() {
      return this.texture;
   }

   public WantedItem(ItemStack var1, String var2, boolean var3) {
      this.origin = WantedItem.WantedServerScope.HOLYWORLD;
      this.wantedItemCategory = WantedItem.WantedItemCategory.ITEMS;
      this.enabled = false;
      this.price = "";
      this.note = "";
      this.enchantLevels = new LinkedHashMap<>();
      this.potionEffects = new ArrayList<>();
      this.stack = var1;
      this.displayName = var2;
      this.enchanted = var3;
   }

   public boolean isNameCheckSkipped() {
      return this.skipNameCheck;
   }

   public String getDisplayName() {
      return this.displayName;
   }

   public String getItemName() {
      return this.itemName;
   }

   public WantedItem setItemName(String var1) {
      this.itemName = var1;
      return this;
   }

   public void setNote(String var1) {
      this.note = var1 == null ? "" : var1;
   }

   public List<MobEffectInstance> getPotionEffects() {
      return this.potionEffects;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public WantedItem addCustomDataKey(String var1) {
      this.customDataKeys.add(var1);
      return this;
   }

   public List<String> setNote() {
      return this.loreLines;
   }

   public WantedItem addPotionEffects(int var1, MobEffectInstance... var2) {
      this.integer = var1;
      this.potionEffects.addAll(Arrays.asList(var2));
      this.stack.set(DataComponents.POTION_CONTENTS, new PotionContents(Optional.empty(), Optional.of(var1), List.of(var2), Optional.empty()));
      return this;
   }

   public WantedItem ignoreNameCheck() {
      this.skipNameCheck = true;
      return this;
   }

   public List<Integer> getCustomModelData() {
      return this.customModelData;
   }

   public String getPrice() {
      return this.price;
   }

   public WantedItem addCustomModelData(int... var1) {
      for (int var5 : var1) {
         this.customModelData.add(var5);
      }

      return this;
   }

   public List<String> getCustomDataKeys() {
      return this.customDataKeys;
   }

   public WantedItem addEnchantment(ResourceKey<Enchantment> var1, int var2) {
      this.enchantLevels.put(var1, var2);
      return this;
   }

   public boolean hasPotionEffects() {
      return !this.potionEffects.isEmpty();
   }

   public WantedItem withCategory(WantedItem.WantedItemCategory var1) {
      this.wantedItemCategory = var1 == null ? WantedItem.WantedItemCategory.ITEMS : var1;
      return this;
   }

   public Map<ResourceKey<Enchantment>, Integer> getEnchantments() {
      return this.enchantLevels;
   }

   public String getNote() {
      return this.note;
   }

   public WantedItem withServerScope(WantedItem.WantedServerScope var1) {
      this.origin = var1 == null ? WantedItem.WantedServerScope.HOLYWORLD : var1;
      return this;
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public WantedItem setItemName() {
      this.unbreakableRequired = true;
      return this;
   }

   public WantedItem addLore(String... var1) {
      this.loreLines.addAll(Arrays.asList(var1));
      return this;
   }

   public WantedItem ignoreNameCheck(String var1) {
      this.texture = var1;
      return this;
   }

   public WantedItem.WantedItemCategory getCategory() {
      return this.wantedItemCategory;
   }

   public boolean isUnbreakableRequired() {
      return this.unbreakableRequired;
   }

   public boolean isEnchanted() {
      return this.enchanted;
   }

   @Override
   public String toString() {
      String var1 = BuiltInRegistries.ITEM.getKey(this.stack.getItem()).toString();
      return "ItemSetting{name='" + this.displayName + "', item=" + var1 + "}";
   }

   public void setPrice(String var1) {
      this.price = var1 == null ? "" : var1;
   }

   public enum WantedItemCategory {
      ITEMS("Предметы"),
      POTIONS("Зелья"),
      FOOD("Еда"),
      WEAPON("Оружие"),
      ARMOR("Броня");

      private final String displayName;

      WantedItemCategory(String var3) {
         this.displayName = var3;
      }

      public String getDisplayName() {
         return this.displayName;
      }
   }

   public enum WantedServerScope {
      BOTH,
      HOLYWORLD,
      FUNTIME;
   }
}
