package sg.ec;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.jspecify.annotations.Nullable;

public class SlotClickEvent extends CancellableEvent {
   private final @Nullable Slot slot;
   private final int slotIndex;
   private final int button;
   private final AbstractContainerMenu abstractContainerMenu;
   private final SlotClickEvent.SlotClickType phase;
   private final boolean shiftDown;

   @Override
   public String toString() {
      return "EventItemScroller(hoveredSlot="
         + this.getSlot()
         + ", slotId="
         + this.getSlotIndex()
         + ", mouseButton="
         + this.getButton()
         + ", shiftDown="
         + this.hasShiftDown()
         + ", phase="
         + this.getPhase()
         + ", menu="
         + this.getMenu()
         + ")";
   }

   public AbstractContainerMenu getMenu() {
      return this.abstractContainerMenu;
   }

   public int getButton() {
      return this.button;
   }

   public SlotClickEvent.SlotClickType getPhase() {
      return this.phase;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof SlotClickEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         if (this.getSlotIndex() != var2.getSlotIndex()) {
            return false;
         }

         if (this.getButton() != var2.getButton()) {
            return false;
         }

         if (this.hasShiftDown() != var2.hasShiftDown()) {
            return false;
         }

         Object var3 = this.getSlot();
         Object var4 = var2.getSlot();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getPhase();
            Object var6 = var2.getPhase();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.getMenu();
               Object var8 = var2.getMenu();
               return var7 == null ? var8 == null : var7.equals(var8);
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public SlotClickEvent(@Nullable Slot var1, int var2, int var3, boolean var4, SlotClickEvent.SlotClickType var5, AbstractContainerMenu var6) {
      this.slot = var1;
      this.slotIndex = var2;
      this.button = var3;
      this.shiftDown = var4;
      this.phase = var5;
      this.abstractContainerMenu = var6;
   }

   public @Nullable Slot getSlot() {
      return this.slot;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getSlotIndex();
      var2 = var2 * 59 + this.getButton();
      var2 = var2 * 59 + (this.hasShiftDown() ? 79 : 97);
      Object var3 = this.getSlot();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getPhase();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.getMenu();
      return var2 * 59 + (var5 == null ? 43 : var5.hashCode());
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof SlotClickEvent;
   }

   public int getSlotIndex() {
      return this.slotIndex;
   }

   public boolean hasShiftDown() {
      return this.shiftDown;
   }

   public enum SlotClickType {
      CLICK,
      DRAG,
      RELEASE;
   }
}
