package sg.ec;

import java.util.function.Predicate;
import net.minecraft.client.multiplayer.prediction.BlockStatePredictionHandler;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult.Success;
import net.minecraft.world.InteractionResult.SwingSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.component.BundleContents;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.state.BlockState;
import sg.mx.ClientLevelMixin2;

public class InteractionHelper implements MinecraftAccess {
   private static final String CHESTPLATE = "chestplate";

   private static void sendUseItem(InteractionHand var0) {
      BlockStatePredictionHandler var1 = ((ClientLevelMixin2)mc.level).getBlockStatePredictionHandler().startPredicting();

      try {
         mc.getConnection().send(new ServerboundUseItemPacket(var0, var1.currentSequence(), mc.player.getYRot(), mc.player.getXRot()));
      } catch (Throwable var5) {
         if (var1 != null) {
            try {
               var1.close();
            } catch (Throwable var4) {
               var5.addSuppressed(var4);
            }
         }

         throw var5;
      }

      if (var1 != null) {
         var1.close();
      }
   }

   public static int findEmptyContainerSlot() {
      int var0 = findEmptySlot(-1);
      return var0 == -1 ? -1 : toContainerSlot(var0);
   }

   public static InteractionHelper.SlotRef findBestFood() {
      if (mc != null && mc.player != null) {
         int var0 = -1;
         int var1 = 0;

         for (int var2 = 0; var2 < 36; var2++) {
            ItemStack var3 = mc.player.getInventory().getItem(var2);
            if (!var3.isEmpty() && var3.has(DataComponents.FOOD) && var3.getCount() > var1) {
               var0 = var2;
               var1 = var3.getCount();
            }
         }

         InteractionHelper.SlotRef var2_2 = findBestBundleFood();
         if (!var2_2.valid()) {
            return var0 == -1 ? InteractionHelper.SlotRef.none() : InteractionHelper.SlotRef.direct(var0);
         } else if (var0 == -1) {
            return var2_2;
         } else {
            return findBestFood(var2_2.slot(), var2_2.bundleIndex()).getCount() > var1 ? var2_2 : InteractionHelper.SlotRef.direct(var0);
         }
      } else {
         return InteractionHelper.SlotRef.none();
      }
   }

   public static boolean useItemFromInventory(Item var0) {
      if (mc.player != null && mc.level != null && mc.gameMode != null && mc.getConnection() != null && var0 != null) {
         int var1 = findItemSlot(var0);
         if (var1 == -1) {
            return false;
         }

         if (mc.player.isUsingItem() && !mc.player.isBlocking()) {
            moveToOffhand(var1);
            sendUseItem(InteractionHand.OFF_HAND);
            moveToOffhand(var1);
            return true;
         }

         int var2 = mc.player.getInventory().getSelectedSlot();
         int var3 = var1;
         boolean var4 = var1 >= 9;
         if (var4) {
            var3 = (var2 + 1) % 9;
            moveStackToSlot(var1, var3);
         }

         if (var3 != var2) {
            mc.getConnection().send(new ServerboundSetCarriedItemPacket(var3));
         }

         sendUseItem(InteractionHand.MAIN_HAND);
         if (var3 != var2) {
            mc.getConnection().send(new ServerboundSetCarriedItemPacket(var2));
         }

         if (var4) {
            moveStackToSlot(var1, var3);
         }

         return true;
      } else {
         return false;
      }
   }

   private static boolean isEnchantedTotem(ItemStack var0) {
      return !var0.isEmpty() && var0.is(Items.TOTEM_OF_UNDYING) && hasEnchantments(var0);
   }

   public static InteractionHelper.SlotRef findPotionSlot(WantedItem var0) {
      if (mc != null && mc.player != null && var0 != null) {
         int var1 = findItemSlot(var0);
         if (var1 != -1) {
            return InteractionHelper.SlotRef.direct(var1);
         }

         for (int var2 = 0; var2 < 36; var2++) {
            if (hasBundleItems(var2)) {
               BundleContents var3 = (BundleContents)getStack(var2).get(DataComponents.BUNDLE_CONTENTS);
               int var4 = findPotionSlot(var3, var0);
               if (var4 != -1) {
                  return InteractionHelper.SlotRef.bundle(var2, var4);
               }
            }
         }

         return InteractionHelper.SlotRef.none();
      } else {
         return InteractionHelper.SlotRef.none();
      }
   }

   public static int findChestplateSlot() {
      if (mc.player == null) {
         return -1;
      }

      for (int var0 = 0; var0 < 36; var0++) {
         ItemStack var1 = mc.player.getInventory().getItem(var0);
         if (!var1.isEmpty() && var1.getItem().getDescriptionId().contains(CHESTPLATE)) {
            return var0;
         }
      }

      return -1;
   }

   public static boolean hasBundleItems(int var0) {
      ItemStack var1 = getStack(var0);
      if (var1.isEmpty()) {
         return false;
      }

      BundleContents var2 = (BundleContents)var1.get(DataComponents.BUNDLE_CONTENTS);
      return var2 != null && !var2.isEmpty();
   }

   public static void moveItem(int var0, int var1) {
      if (var1 == 40 || var1 == 45) {
         moveToOffhand(var0);
      } else if (var1 >= 5 && var1 <= 8) {
         swapViaHotbar(var0, var1);
      } else if (var1 >= 0 && var1 < 9) {
         moveStackToSlot(var0, var1);
      }
   }

   public static void useItemFromInventory(InteractionHand var0) {
      if (mc.player != null && mc.gameMode != null) {
         if (mc.gameMode.useItem(mc.player, var0) instanceof Success var2 && var2.swingSource() == SwingSource.CLIENT) {
            mc.player.swing(var0);
         }
      }
   }

   public static int moveItem(WantedItem var0) {
      InteractionHelper.SlotRef var1 = findPotionSlot(var0);
      return var1.valid() ? var1.slot() : -1;
   }

   public static boolean hasEnchantments(ItemStack var0) {
      ItemEnchantments var1 = (ItemEnchantments)var0.get(DataComponents.ENCHANTMENTS);
      return var1 != null && !var1.isEmpty();
   }

   public static InteractionHelper.SlotRef findPotionSlot(boolean var0) {
      if (mc != null && mc.player != null) {
         if (var0) {
            InteractionHelper.SlotRef var1 = findPotionSlot(InteractionHelper::isEnchantedTotem);
            if (var1.valid()) {
               return var1;
            }

            for (int var2 = 0; var2 < 36; var2++) {
               if (isEnchantedTotem(mc.player.getInventory().getItem(var2))) {
                  return InteractionHelper.SlotRef.direct(var2);
               }
            }
         }

         return findPotionSlot(Items.TOTEM_OF_UNDYING);
      } else {
         return InteractionHelper.SlotRef.none();
      }
   }

   public static int findItemSlot(Item var0) {
      if (mc != null && mc.player != null && var0 != null) {
         for (int var1 = 0; var1 < 36; var1++) {
            ItemStack var2 = mc.player.getInventory().getItem(var1);
            if (!var2.isEmpty() && var2.is(var0)) {
               return var1;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   private static int findItemSlot(WantedItem var0) {
      if (mc != null && mc.player != null && var0 != null) {
         for (int var1 = 0; var1 < 36; var1++) {
            ItemStack var2 = mc.player.getInventory().getItem(var1);
            if (!var2.isEmpty() && AuctionItemMatcher.matches(var2, var0)) {
               return var1;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static int findEmptySlot(int var0) {
      if (mc != null && mc.player != null) {
         for (int var1 = 0; var1 < 36; var1++) {
            if (var1 != var0 && mc.player.getInventory().getItem(var1).isEmpty()) {
               return var1;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static ItemStack getStack(int var0) {
      if (mc == null || mc.player == null) {
         return ItemStack.EMPTY;
      } else if (var0 == 45) {
         return mc.player.getOffhandItem();
      } else {
         return var0 >= 0 && var0 < 36 ? mc.player.getInventory().getItem(var0) : ItemStack.EMPTY;
      }
   }

   private static InteractionHelper.SlotRef findPotionSlot(Predicate<ItemStack> var0) {
      for (int var1 = 0; var1 < 36; var1++) {
         if (hasBundleItems(var1)) {
            BundleContents var2 = (BundleContents)getStack(var1).get(DataComponents.BUNDLE_CONTENTS);
            int var3 = 0;

            for (ItemStack var5 : var2.itemCopyStream().toList()) {
               if (var0.test(var5)) {
                  return InteractionHelper.SlotRef.bundle(var1, var3);
               }

               var3++;
            }
         }
      }

      return InteractionHelper.SlotRef.none();
   }

   public static int findPotionSlot(BlockState var0, boolean var1) {
      if (mc.player == null) {
         return -1;
      }

      int var2 = mc.player.getInventory().getSelectedSlot();
      int var3 = var2;
      ItemStack var4 = mc.player.getInventory().getItem(var2);

      for (int var5 = 0; var5 < (var1 ? 36 : 9); var5++) {
         ItemStack var6 = mc.player.getInventory().getItem(var5);
         if (!var6.isEmpty() && findPotionSlot(var6, var4, var0)) {
            var3 = var5;
            var4 = var6;
         }
      }

      return var3;
   }

   public static void moveToOffhand(int var0) {
      moveStackToSlot(var0, 40);
   }

   private static float findPotionSlot(ItemStack var0) {
      if (var0.isEmpty()) {
         return 0.0F;
      }

      double[] var1 = new double[]{((Attribute)Attributes.MINING_EFFICIENCY.value()).getDefaultValue(), 0.0, 1.0};
      var0.forEachModifier(EquipmentSlot.MAINHAND, (var1x, var2) -> {
         if (var1x.equals(Attributes.MINING_EFFICIENCY)) {
            switch (var2.operation()) {
               case ADD_VALUE:
                  var1[0] += var2.amount();
                  break;
               case ADD_MULTIPLIED_BASE:
                  var1[1] += var2.amount();
                  break;
               case ADD_MULTIPLIED_TOTAL:
                  var1[2] *= 1.0 + var2.amount();
            }
         }
      });
      return (float)((Attribute)Attributes.MINING_EFFICIENCY.value()).sanitizeValue(var1[0] * (1.0 + var1[1]) * var1[2]);
   }

   public static void getItemCount(int var0, int var1) {
      if (var0 != var1 && mc.player != null && mc.gameMode != null) {
         int var2 = toContainerSlot(var0);
         int var3 = mc.player.containerMenu.containerId;
         mc.gameMode.handleContainerInput(var3, var2, var1, ContainerInput.SWAP, mc.player);
         mc.gameMode.handleContainerInput(var3, var1, 0, ContainerInput.SWAP, mc.player);
         mc.gameMode.handleContainerInput(var3, var2, var1, ContainerInput.SWAP, mc.player);
      }
   }

   public static InteractionHelper.SlotRef findPotionSlot(Item var0) {
      if (mc != null && mc.player != null && var0 != null) {
         int var1 = findItemSlot(var0);
         return var1 != -1 ? InteractionHelper.SlotRef.direct(var1) : findPotionSlot(var1x -> !var1x.isEmpty() && var1x.is(var0));
      } else {
         return InteractionHelper.SlotRef.none();
      }
   }

   private static void swapViaHotbar(int var0, int var1) {
      if (mc.player != null && mc.gameMode != null) {
         int var2 = mc.player.containerMenu.containerId;
         int var3 = toContainerSlot(var0);
         mc.gameMode.handleContainerInput(var2, var3, 0, ContainerInput.SWAP, mc.player);
         mc.gameMode.handleContainerInput(var2, var1, 0, ContainerInput.SWAP, mc.player);
         mc.gameMode.handleContainerInput(var2, var3, 0, ContainerInput.SWAP, mc.player);
      }
   }

   public static int getItemCount(WantedItem var0) {
      if (mc.player != null && var0 != null) {
         int var1 = 0;

         for (int var2 = 0; var2 < 36; var2++) {
            ItemStack var3 = mc.player.getInventory().getItem(var2);
            if (!var3.isEmpty() && AuctionItemMatcher.matches(var3, var0)) {
               var1 += var3.getCount();
            }
         }

         return var1;
      } else {
         return 0;
      }
   }

   private static void useMainHand() {
      useItemFromInventory(InteractionHand.MAIN_HAND);
   }

   public static int findBestFood(BlockState var0) {
      return findPotionSlot(var0, false);
   }

   private static void useFromSlot(int var0, int var1) {
      if (mc.player != null && mc.gameMode != null) {
         mc.player.getInventory().setSelectedSlot(var0);
         useItemFromInventory(InteractionHand.MAIN_HAND);
         mc.player.getInventory().setSelectedSlot(var1);
      }
   }

   public static int findPotionSlot(BundleContents var0, WantedItem var1) {
      if (var0 != null && var1 != null) {
         int var2 = 0;

         for (ItemStack var4 : var0.itemCopyStream().toList()) {
            if (AuctionItemMatcher.matches(var4, var1)) {
               return var2;
            }

            var2++;
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static float findPotionSlot(ItemStack var0, BlockState var1) {
      float var2 = var0.isEmpty() ? 1.0F : var0.getDestroySpeed(var1);
      if (var2 > 1.0F) {
         var2 += findPotionSlot(var0);
      }

      return var2 / (var1.requiresCorrectToolForDrops() && !var0.isCorrectToolForDrops(var1) ? 100 : 30);
   }

   public static void findItemSlot(int var0, int var1) {
      if (mc.player != null && mc.gameMode != null) {
         int var2 = mc.player.containerMenu.containerId;
         mc.gameMode.handleContainerInput(var2, var0, var1, ContainerInput.PICKUP, mc.player);
      }
   }

   private static InteractionHelper.SlotRef findBestBundleFood() {
      int var0 = -1;
      int var1 = -1;
      int var2 = 0;

      for (int var3 = 0; var3 < 36; var3++) {
         if (hasBundleItems(var3)) {
            BundleContents var4 = (BundleContents)getStack(var3).get(DataComponents.BUNDLE_CONTENTS);
            int var5 = 0;

            for (ItemStack var7 : var4.itemCopyStream().toList()) {
               if (!var7.isEmpty() && var7.has(DataComponents.FOOD) && var7.getCount() > var2) {
                  var0 = var3;
                  var1 = var5;
                  var2 = var7.getCount();
               }

               var5++;
            }
         }
      }

      return var0 == -1 ? InteractionHelper.SlotRef.none() : InteractionHelper.SlotRef.bundle(var0, var1);
   }

   private static ItemStack findBestFood(int var0, int var1) {
      BundleContents var2 = (BundleContents)getStack(var0).get(DataComponents.BUNDLE_CONTENTS);
      if (var2 == null) {
         return ItemStack.EMPTY;
      }

      int var3 = 0;

      for (ItemStack var5 : var2.itemCopyStream().toList()) {
         if (var3++ == var1) {
            return var5;
         }
      }

      return ItemStack.EMPTY;
   }

   private static boolean findPotionSlot(ItemStack var0, ItemStack var1, BlockState var2) {
      float var3 = findPotionSlot(var0, var2) - findPotionSlot(var1, var2);
      if (Math.abs(var3) > 1.0E-4F) {
         return var3 > 0.0F;
      }

      boolean var4 = var0.isCorrectToolForDrops(var2);
      boolean var5 = var1.isCorrectToolForDrops(var2);
      if (var4 != var5) {
         return var4;
      }

      float var6 = findPotionSlot(var0);
      float var7 = findPotionSlot(var1);
      return var6 != var7 ? var6 > var7 : var1.is(Items.SHEARS) && var7 <= 0.0F && !var0.is(Items.SHEARS);
   }

   public static int findAxeSlot() {
      if (mc != null && mc.player != null) {
         for (int var0 = 0; var0 < 36; var0++) {
            ItemStack var1 = mc.player.getInventory().getItem(var0);
            if (!var1.isEmpty() && var1.getItem() instanceof AxeItem) {
               return var0;
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static int findPotionSlot(Holder<MobEffect> var0) {
      if (mc != null && mc.player != null && var0 != null) {
         for (int var1 = 0; var1 < 9; var1++) {
            ItemStack var2 = mc.player.getInventory().getItem(var1);
            if (!var2.isEmpty() && var2.is(Items.SPLASH_POTION)) {
               PotionContents var3 = (PotionContents)var2.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
               if (var3.hasEffects()) {
                  for (MobEffectInstance var5 : var3.getAllEffects()) {
                     if (var5.getEffect().is(var0)) {
                        return var1;
                     }
                  }
               }
            }
         }

         return -1;
      } else {
         return -1;
      }
   }

   public static int toContainerSlot(int var0) {
      return var0 == 45 ? 45 : toInventoryIndex(var0);
   }

   public static void findBestFood(Item var0) {
      if (mc.player != null && mc.gameMode != null && var0 != null) {
         int var1 = findItemSlot(var0);
         if (var1 != -1) {
            int var2 = mc.player.getInventory().getSelectedSlot();
            boolean var3 = var1 < 9;
            if (var3 && var1 == var2) {
               useMainHand();
            } else if (var3) {
               useFromSlot(var1, var2);
            } else {
               int var4 = (var2 + 1) % 9;
               moveStackToSlot(var1, var4);
               useFromSlot(var4, var2);
               moveStackToSlot(var1, var4);
            }
         }
      }
   }

   public static int swapViaHotbar(Item var0) {
      if (mc.player != null && var0 != null) {
         int var1 = 0;

         for (int var2 = 0; var2 < 36; var2++) {
            ItemStack var3 = mc.player.getInventory().getItem(var2);
            if (!var3.isEmpty() && var3.is(var0)) {
               var1 += var3.getCount();
            }
         }

         return var1;
      } else {
         return 0;
      }
   }

   public static void closeContainer() {
      if (mc != null && mc.getConnection() != null && mc.player != null) {
         mc.getConnection().send(new ServerboundContainerClosePacket(mc.player.containerMenu.containerId));
      }
   }

   public static void moveStackToSlot(int var0, int var1) {
      if (mc != null && mc.player != null && mc.gameMode != null) {
         int var2 = var0 == 45 ? 40 : var0;

         for (Slot var4 : mc.player.containerMenu.slots) {
            if (var4.container == mc.player.getInventory() && var4.getContainerSlot() == var2) {
               mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, var4.index, var1, ContainerInput.SWAP, mc.player);
               return;
            }
         }
      }
   }

   private static int toInventoryIndex(int var0) {
      return var0 < 9 ? var0 + 36 : var0;
   }

   public record SlotRef(int slot, int bundleIndex) {
      public static InteractionHelper.SlotRef direct(int var0) {
         return new InteractionHelper.SlotRef(var0, -1);
      }

      public boolean valid() {
         return this.slot >= 0;
      }

      public static InteractionHelper.SlotRef bundle(int var0, int var1) {
         return new InteractionHelper.SlotRef(var0, var1);
      }

      public static InteractionHelper.SlotRef none() {
         return new InteractionHelper.SlotRef(-1, -1);
      }
   }
}
