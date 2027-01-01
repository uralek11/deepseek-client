package sg.ec;

import net.minecraft.network.protocol.game.ServerboundContainerClickPacket;
import net.minecraft.world.inventory.ContainerInput;

public class ContainerClickEvent extends CancellableEvent {
   private final int slotNum;
   private final ContainerInput containerInput;
   private final int buttonNum;
   private final ServerboundContainerClickPacket packet;
   private final int containerId;

   public ServerboundContainerClickPacket getPacket() {
      return this.packet;
   }

   public ContainerClickEvent(int var1, int var2, int var3, ContainerInput var4, ServerboundContainerClickPacket var5) {
      this.containerId = var1;
      this.slotNum = var2;
      this.buttonNum = var3;
      this.containerInput = var4;
      this.packet = var5;
   }

   public int getSlotNum() {
      return this.slotNum;
   }

   public int getButtonNum() {
      return this.buttonNum;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ContainerClickEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (this.getContainerId() != var2.getContainerId()) {
         return false;
      } else if (this.getSlotNum() != var2.getSlotNum()) {
         return false;
      } else if (this.getButtonNum() != var2.getButtonNum()) {
         return false;
      } else {
         Object var3 = this.getContainerInput();
         Object var4 = var2.getContainerInput();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getPacket();
            Object var6 = var2.getPacket();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   public int getContainerId() {
      return this.containerId;
   }

   @Override
   public String toString() {
      return "EventWindowClick(windowId="
         + this.getContainerId()
         + ", slotId="
         + this.getSlotNum()
         + ", mouseButton="
         + this.getButtonNum()
         + ", type="
         + this.getContainerInput()
         + ", packet="
         + this.getPacket()
         + ")";
   }

   public ContainerInput getContainerInput() {
      return this.containerInput;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ContainerClickEvent;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getContainerId();
      var2 = var2 * 59 + this.getSlotNum();
      var2 = var2 * 59 + this.getButtonNum();
      Object var3 = this.getContainerInput();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getPacket();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }
}
