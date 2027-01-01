package sg.ec;

import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public class ContainerPacketEvent extends Event {
   private int slot;
   private @Nullable AbstractContainerMenu containerMenu;
   private int dataId;
   private ContainerPacketEvent.ContainerPacketType type;
   private @Nullable Packet<?> packet;
   private int containerId;
   private @Nullable ItemStack slotStack;
   private @Nullable ItemStack carriedItem;
   private int stateId;
   private @Nullable MenuType<?> menuType;
   private @Nullable List<ItemStack> items;
   private @Nullable Component message;
   private int dataValue;

   public @Nullable Packet<?> getPacket() {
      return this.packet;
   }

   public void setType(ContainerPacketEvent.ContainerPacketType var1) {
      this.type = var1;
   }

   public void setCarriedItem(@Nullable ItemStack var1) {
      this.carriedItem = var1;
   }

   public @Nullable ItemStack getCarriedItem() {
      return this.carriedItem;
   }

   public ContainerPacketEvent.ContainerPacketType getType() {
      return this.type;
   }

   public @Nullable ItemStack getSlotStack() {
      return this.slotStack;
   }

   public void setDataValue(int var1) {
      this.dataValue = var1;
   }

   public static ContainerPacketEvent content(int var0, @Nullable AbstractContainerMenu var1, int var2, List<ItemStack> var3, ItemStack var4, Packet<?> var5) {
      return new ContainerPacketEvent(ContainerPacketEvent.ContainerPacketType.CONTENT, var0, var1, var5, var2, -1, null, var3, var4, -1, -1, null, null);
   }

   public void setSlot(int var1) {
      this.slot = var1;
   }

   public void setContainerId(int var1) {
      this.containerId = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getContainerId();
      var2 = var2 * 59 + this.getStateId();
      var2 = var2 * 59 + this.getSlot();
      var2 = var2 * 59 + this.getDataId();
      var2 = var2 * 59 + this.getDataValue();
      Object var3 = this.getType();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getContainerMenu();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.getPacket();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      Object var6 = this.getSlotStack();
      var2 = var2 * 59 + (var6 == null ? 43 : var6.hashCode());
      Object var7 = this.getItems();
      var2 = var2 * 59 + (var7 == null ? 43 : var7.hashCode());
      Object var8 = this.getCarriedItem();
      var2 = var2 * 59 + (var8 == null ? 43 : var8.hashCode());
      Object var9 = this.getMenuType();
      var2 = var2 * 59 + (var9 == null ? 43 : var9.hashCode());
      Object var10 = this.getMessage();
      return var2 * 59 + (var10 == null ? 43 : var10.hashCode());
   }

   public @Nullable MenuType<?> getMenuType() {
      return this.menuType;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ContainerPacketEvent;
   }

   public static ContainerPacketEvent tick(int var0, @Nullable AbstractContainerMenu var1) {
      return new ContainerPacketEvent(ContainerPacketEvent.ContainerPacketType.TICK, var0, var1, null, -1, -1, null, null, null, -1, -1, null, null);
   }

   public static ContainerPacketEvent close(int var0, @Nullable AbstractContainerMenu var1, Packet<?> var2) {
      return new ContainerPacketEvent(ContainerPacketEvent.ContainerPacketType.CLOSE, var0, var1, var2, -1, -1, null, null, null, -1, -1, null, null);
   }

   public int getDataId() {
      return this.dataId;
   }

   public @Nullable List<ItemStack> getItems() {
      return this.items;
   }

   public static ContainerPacketEvent slot(int var0, @Nullable AbstractContainerMenu var1, int var2, int var3, ItemStack var4, Packet<?> var5) {
      return new ContainerPacketEvent(ContainerPacketEvent.ContainerPacketType.SLOT, var0, var1, var5, var2, var3, var4, null, null, -1, -1, null, null);
   }

   public int getContainerId() {
      return this.containerId;
   }

   public void setStateId(int var1) {
      this.stateId = var1;
   }

   public int getStateId() {
      return this.stateId;
   }

   public void setItems(@Nullable List<ItemStack> var1) {
      this.items = var1;
   }

   public void setSlotStack(@Nullable ItemStack var1) {
      this.slotStack = var1;
   }

   public void setPacket(@Nullable Packet<?> var1) {
      this.packet = var1;
   }

   public void setDataId(int var1) {
      this.dataId = var1;
   }

   public ContainerPacketEvent(
      ContainerPacketEvent.ContainerPacketType var1,
      int var2,
      @Nullable AbstractContainerMenu var3,
      @Nullable Packet<?> var4,
      int var5,
      int var6,
      @Nullable ItemStack var7,
      @Nullable List<ItemStack> var8,
      @Nullable ItemStack var9,
      int var10,
      int var11,
      @Nullable MenuType<?> var12,
      @Nullable Component var13
   ) {
      this.type = var1;
      this.containerId = var2;
      this.containerMenu = var3;
      this.packet = var4;
      this.stateId = var5;
      this.slot = var6;
      this.slotStack = var7;
      this.items = var8;
      this.carriedItem = var9;
      this.dataId = var10;
      this.dataValue = var11;
      this.menuType = var12;
      this.message = var13;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ContainerPacketEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (this.getContainerId() != var2.getContainerId()) {
            return false;
         }

         if (this.getStateId() != var2.getStateId()) {
            return false;
         }

         if (this.getSlot() != var2.getSlot()) {
            return false;
         }

         if (this.getDataId() != var2.getDataId()) {
            return false;
         }

         if (this.getDataValue() != var2.getDataValue()) {
            return false;
         }

         Object var3 = this.getType();
         Object var4 = var2.getType();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getContainerMenu();
            Object var6 = var2.getContainerMenu();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.getPacket();
               Object var8 = var2.getPacket();
               if (var7 == null ? var8 == null : var7.equals(var8)) {
                  Object var9 = this.getSlotStack();
                  Object var10 = var2.getSlotStack();
                  if (var9 == null ? var10 == null : var9.equals(var10)) {
                     Object var11 = this.getItems();
                     Object var12 = var2.getItems();
                     if (var11 == null ? var12 == null : var11.equals(var12)) {
                        Object var13 = this.getCarriedItem();
                        Object var14 = var2.getCarriedItem();
                        if (var13 == null ? var14 == null : var13.equals(var14)) {
                           Object var15 = this.getMenuType();
                           Object var16 = var2.getMenuType();
                           if (var15 == null ? var16 == null : var15.equals(var16)) {
                              Object var17 = this.getMessage();
                              Object var18 = var2.getMessage();
                              return var17 == null ? var18 == null : var17.equals(var18);
                           } else {
                              return false;
                           }
                        } else {
                           return false;
                        }
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public void setMenuType(@Nullable MenuType<?> var1) {
      this.menuType = var1;
   }

   public int getDataValue() {
      return this.dataValue;
   }

   public int getSlot() {
      return this.slot;
   }

   public @Nullable AbstractContainerMenu getContainerMenu() {
      return this.containerMenu;
   }

   public @Nullable Component getMessage() {
      return this.message;
   }

   public static ContainerPacketEvent data(int var0, @Nullable AbstractContainerMenu var1, int var2, int var3, Packet<?> var4) {
      return new ContainerPacketEvent(ContainerPacketEvent.ContainerPacketType.DATA, var0, var1, var4, -1, -1, null, null, null, var2, var3, null, null);
   }

   @Override
   public String toString() {
      return "EventContainerUpdate(type="
         + this.getType()
         + ", containerId="
         + this.getContainerId()
         + ", menu="
         + this.getContainerMenu()
         + ", packet="
         + this.getPacket()
         + ", stateId="
         + this.getStateId()
         + ", slot="
         + this.getSlot()
         + ", stack="
         + this.getSlotStack()
         + ", items="
         + this.getItems()
         + ", carriedItem="
         + this.getCarriedItem()
         + ", dataId="
         + this.getDataId()
         + ", dataValue="
         + this.getDataValue()
         + ", menuType="
         + this.getMenuType()
         + ", title="
         + this.getMessage()
         + ")";
   }

   public void setContainerMenu(@Nullable AbstractContainerMenu var1) {
      this.containerMenu = var1;
   }

   public static ContainerPacketEvent open(int var0, @Nullable AbstractContainerMenu var1, MenuType<?> var2, Component var3, Packet<?> var4) {
      return new ContainerPacketEvent(ContainerPacketEvent.ContainerPacketType.OPEN, var0, var1, var4, -1, -1, null, null, null, -1, -1, var2, var3);
   }

   public void setTitle(@Nullable Component var1) {
      this.message = var1;
   }

   public enum ContainerPacketType {
      TICK,
      OPEN,
      SLOT,
      CONTENT,
      DATA,
      CLOSE;
   }
}
