package sg.ec;

import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

public class SlotInteractEvent extends CancellableEvent {
   private final Slot slot;
   private final ContainerInput containerInput;
   private final int slotId;
   private final int button;

   public ContainerInput getContainerInput() {
      return this.containerInput;
   }

   @Override
   public String toString() {
      return "EventHandleMouseClick(slotIn="
         + this.getSlot()
         + ", slotId="
         + this.getSlotId()
         + ", mouseButton="
         + this.getButton()
         + ", type="
         + this.getContainerInput()
         + ")";
   }

   public SlotInteractEvent(Slot var1, int var2, int var3, ContainerInput var4) {
      this.slot = var1;
      this.slotId = var2;
      this.button = var3;
      this.containerInput = var4;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof SlotInteractEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (this.getSlotId() != var2.getSlotId()) {
         return false;
      } else if (this.getButton() != var2.getButton()) {
         return false;
      } else {
         Object var3 = this.getSlot();
         Object var4 = var2.getSlot();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getContainerInput();
            Object var6 = var2.getContainerInput();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   public Slot getSlot() {
      return this.slot;
   }

   public int getButton() {
      return this.button;
   }

   public int getSlotId() {
      return this.slotId;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof SlotInteractEvent;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getSlotId();
      var2 = var2 * 59 + this.getButton();
      Object var3 = this.getSlot();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getContainerInput();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }
}
