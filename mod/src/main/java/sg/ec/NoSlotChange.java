package sg.ec;

import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.ShulkerBoxScreen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundSetHeldSlotPacket;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.equipment.Equippable;

public class NoSlotChange extends Module {
   private static final String KEEP_ELYTRA = "Не выкидать элитру";
   private static final String CUSTOMMODELDATA = "CustomModelData";
   private static final String KEEP_BALL = "Не выкидать шар";
   private static final String KEEP_SHARDS = "Не выкидать осколки";
   private static final String KEEP_CHESTPLATE = "Не выкидать нагрудник";
   private static final String WORK_TARGET = "На что работать";
   private static final String DISPLAY = "display";
   private static final String NO_SLOT_SWAP = "Не свапать слоты";
   private static final String PUBLICBUKKITVALUES = "PublicBukkitValues";
   private static final String NO_SLOT_CHANGE = "No Slot Change";
   private static final String BLOCK_SLOT_CHANGE_DROP = "Блокирует смену слота и выбрасывание выбранных предметов";
   private final BooleanGroupSetting settings;

   public void onPacketDirection(PacketDirectionEvent var1) {
      if (this.settings.enabledFor(NO_SLOT_SWAP)) {
         if (mc.player != null && mc.getConnection() != null) {
            if (var1.getPacket() instanceof ClientboundSetHeldSlotPacket var2 && var1.isReceive()) {
               int var3 = mc.player.getInventory().getSelectedSlot();
               if (var2.slot() != var3) {
                  int var4 = Mth.clamp(var3 >= 8 ? var3 - 1 : var3 + 1, 0, 8);
                  mc.getConnection().send(new ServerboundSetCarriedItemPacket(var4));
                  mc.getConnection().send(new ServerboundSetCarriedItemPacket(var3));
                  var1.setCancelled(true);
               }
            }
         }
      }
   }

   public NoSlotChange() {
      super(NO_SLOT_CHANGE, BLOCK_SLOT_CHANGE_DROP, Category.Combat);
      this.settings = new BooleanGroupSetting(
         WORK_TARGET,
         new BooleanSetting(NO_SLOT_SWAP, true),
         new BooleanSetting(KEEP_ELYTRA, false),
         new BooleanSetting(KEEP_CHESTPLATE, false),
         new BooleanSetting(KEEP_BALL, false),
         new BooleanSetting(KEEP_SHARDS, false)
      );
      EventBus.subscribe(this, SlotInteractEvent.class, this::onSlotInteract);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacketDirection);
      this.addSettings(this.settings);
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.gameMode != null) {
         if (!(mc.gui.screen() instanceof ContainerScreen)
            && !(mc.gui.screen() instanceof CreativeModeInventoryScreen)
            && !(mc.gui.screen() instanceof ShulkerBoxScreen)) {
            ItemStack var2 = mc.player.containerMenu.getCarried();
            int var3 = InteractionHelper.findEmptyContainerSlot();
            boolean var4 = var3 != -1;
            if (this.settings.enabledFor(KEEP_ELYTRA) && InteractionHelper.findItemSlot(Items.ELYTRA) == -1 && var4 && var2.is(Items.ELYTRA)) {
               mc.gameMode.handleContainerInput(0, var3, 1, ContainerInput.PICKUP, mc.player);
            }

            if (this.settings.enabledFor(KEEP_CHESTPLATE) && InteractionHelper.findChestplateSlot() == -1 && var4) {
               Equippable var5 = (Equippable)var2.get(DataComponents.EQUIPPABLE);
               if (var5 != null && var5.slot() == EquipmentSlot.CHEST && !var2.is(Items.ELYTRA)) {
                  mc.gameMode.handleContainerInput(0, var3, 1, ContainerInput.PICKUP, mc.player);
               }
            }

            if (this.settings.enabledFor(KEEP_BALL) && InteractionHelper.findItemSlot(Items.PLAYER_HEAD) == -1 && var4 && var2.is(Items.PLAYER_HEAD)) {
               mc.gameMode.handleContainerInput(0, var3, 1, ContainerInput.PICKUP, mc.player);
            }

            if (this.settings.enabledFor(KEEP_SHARDS) && this.isShard(var2)) {
               mc.gameMode.handleContainerInput(0, var3, 1, ContainerInput.PICKUP, mc.player);
            }
         }
      }
   }

   public void onSlotInteract(SlotInteractEvent var1) {
      Slot var2 = var1.getSlot();
      ContainerInput var3 = var1.getContainerInput();
      if (var2 != null
         && var3 != ContainerInput.SWAP
         && var3 != ContainerInput.QUICK_MOVE
         && !(mc.gui.screen() instanceof ContainerScreen)
         && !(mc.gui.screen() instanceof CreativeModeInventoryScreen)
         && !(mc.gui.screen() instanceof ShulkerBoxScreen)) {
         Item var4 = var2.getItem().getItem();
         if (this.settings.settingAt(1).get() && var4 == Items.ELYTRA) {
            var1.setCancelled(true);
         }

         Equippable var5 = (Equippable)var2.getItem().get(DataComponents.EQUIPPABLE);
         if (this.settings.settingAt(2).get() && var5 != null && var5.slot() == EquipmentSlot.CHEST && !var2.getItem().is(Items.ELYTRA)) {
            var1.setCancelled(true);
         }

         if (this.settings.settingAt(3).get() && var4 == Items.PLAYER_HEAD) {
            var1.setCancelled(true);
         }

         if (this.settings.enabledFor(KEEP_SHARDS) && this.isShard(var2.getItem())) {
            var1.setCancelled(true);
         }
      }
   }

   private boolean isShard(ItemStack var1) {
      if (var1.isEmpty()) {
         return false;
      } else {
         CustomData var2 = (CustomData)var1.get(DataComponents.CUSTOM_DATA);
         if (var2 != null && !var2.isEmpty()) {
            CompoundTag var3 = var2.copyTag();
            boolean var4 = var3.contains(PUBLICBUKKITVALUES);
            boolean var5 = var3.contains(DISPLAY);
            boolean var6 = var3.contains(CUSTOMMODELDATA) || var5 && var3.getCompoundOrEmpty(DISPLAY).contains(CUSTOMMODELDATA);
            return var4 && var5 && var6;
         } else {
            return false;
         }
      }
   }
}
