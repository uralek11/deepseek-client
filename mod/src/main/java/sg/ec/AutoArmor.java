package sg.ec;

import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.component.ItemAttributeModifiers.Entry;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;

public class AutoArmor extends Module {
   private static final String AUTO_EQUIP_BEST_ARMOR = "Снимает хуже броню и надевает лучшую из инвентаря с задержкой";
   private final NumberSetting delay;
   private final int[] slotOrder;
   private static final String AUTO_ARMOR = "Auto Armor";
   private final int[] bestScores;
   private final int[] bestSlots;
   private static final String DELAY = "Задержка";
   private final Stopwatch stopwatch;
   private static final EquipmentSlot[] ARMOR_SLOTS = new EquipmentSlot[]{EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD};

   private int getArmorScore(ItemStack var1) {
      int var2 = 0;
      if (mc.level != null) {
         var2 = EnchantmentHelper.getItemEnchantmentLevel(
            mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.PROTECTION), var1
         );
      }

      float var3 = 0.0F;
      float var4 = 0.0F;
      ItemAttributeModifiers var5 = (ItemAttributeModifiers)var1.get(DataComponents.ATTRIBUTE_MODIFIERS);
      if (var5 != null) {
         for (Entry var7 : var5.modifiers()) {
            if (var7.attribute().is(Attributes.ARMOR)) {
               var3 += (float)var7.modifier().amount();
            }

            if (var7.attribute().is(Attributes.ARMOR_TOUGHNESS)) {
               var4 += (float)var7.modifier().amount();
            }
         }
      }

      int var6 = (int)var3;
      return (int)((var6 * 20 + var2 * 12 + var4 * 2.0F + var6 * 5) / 8.0F);
   }

   private static void shuffle(int[] var0) {
      ThreadLocalRandom var1 = ThreadLocalRandom.current();

      for (int var2 = var0.length - 1; var2 > 0; var2--) {
         int var3 = var1.nextInt(var2 + 1);
         int var4 = var0[var2];
         var0[var2] = var0[var3];
         var0[var3] = var4;
      }
   }

   private int findEmptySlot() {
      if (mc.player == null) {
         return -1;
      }

      for (int var1 = 0; var1 < 36; var1++) {
         if (mc.player.getInventory().getItem(var1).isEmpty()) {
            return var1;
         }
      }

      return -1;
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.gameMode != null && mc.gui.screen() == null) {
         if (this.stopwatch.hasElapsed(this.delay.get().longValue())) {
            for (int var2 = 0; var2 < 4; var2++) {
               this.bestSlots[var2] = -1;
               ItemStack var3 = mc.player.getItemBySlot(ARMOR_SLOTS[var2]);
               this.bestScores[var2] = this.isArmorItem(var3) ? this.getArmorScore(var3) : 0;
            }

            for (int var2 = 0; var2 < 36; var2++) {
               ItemStack var3 = mc.player.getInventory().getItem(var2);
               if (!var3.isEmpty() && !var3.is(Items.ELYTRA)) {
                  Equippable var4 = (Equippable)var3.get(DataComponents.EQUIPPABLE);
                  if (var4 != null && var4.slot().isArmor()) {
                     int var5 = shuffle(var4.slot());
                     if (var5 >= 0) {
                        int var6_2 = this.getArmorScore(var3);
                        if (var6_2 > this.bestScores[var5]) {
                           this.bestSlots[var5] = var2;
                           this.bestScores[var5] = var6_2;
                        }
                     }
                  }
               }
            }

            shuffle(this.slotOrder);

            for (int var5 : this.slotOrder) {
               ModuleManager var6 = DeepSeekClient.getInstance().getModuleManager();
               ElytraJump var7 = var6.getModuleByName(ElytraJump.class);
               if (var5 != 2 || !mc.player.isFallFlying() && (var7 == null || !var7.canElytraJump())) {
                  ItemStack var8 = mc.player.getItemBySlot(ARMOR_SLOTS[var5]);
                  int var9 = this.bestSlots[var5];
                  if (var9 != -1 && (!this.isArmorItem(var8) || this.findEmptySlot() != -1)) {
                     int var10 = var9 < 9 ? var9 + 36 : var9;
                     int var11 = mc.player.containerMenu.containerId;
                     if (this.isArmorItem(var8)) {
                        mc.gameMode.handleContainerInput(var11, 8 - var5, 0, ContainerInput.QUICK_MOVE, mc.player);
                     }

                     mc.gameMode.handleContainerInput(var11, var10, 0, ContainerInput.QUICK_MOVE, mc.player);
                     this.stopwatch.reset();
                     break;
                  }
               }
            }
         }
      }
   }

   private boolean isArmorItem(ItemStack var1) {
      if (!var1.isEmpty() && !var1.is(Items.ELYTRA)) {
         Equippable var2 = (Equippable)var1.get(DataComponents.EQUIPPABLE);
         return var2 != null && var2.slot().isArmor();
      } else {
         return false;
      }
   }

   private static int shuffle(EquipmentSlot var0) {
      return switch (var0) {
         case FEET -> 0;
         case LEGS -> 1;
         case CHEST -> 2;
         case HEAD -> 3;
         default -> -1;
      };
   }

   public AutoArmor() {
      super(AUTO_ARMOR, AUTO_EQUIP_BEST_ARMOR, Category.Player);
      this.delay = new NumberSetting(DELAY, 150.0F, 0.0F, 1000.0F, 5.0F);
      this.stopwatch = new Stopwatch();
      this.bestSlots = new int[4];
      this.bestScores = new int[4];
      this.slotOrder = new int[]{0, 1, 2, 3};
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.delay);
   }
}
