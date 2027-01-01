package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.inventory.AbstractContainerMenu;

public class ContainerRenderEvent extends CancellableEvent {
   private AbstractContainerMenu abstractContainerMenu;
   private int topPos;
   private GuiGraphicsExtractor graphics;
   private int leftPos;

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      var2 = var2 * 59 + this.getLeftPos();
      var2 = var2 * 59 + this.getTopPos();
      Object var3 = this.getGraphics();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getMenu();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   @Override
   public String toString() {
      return "EventContainerRender(guiGraphics="
         + this.getGraphics()
         + ", guiLeft="
         + this.getLeftPos()
         + ", guiTop="
         + this.getTopPos()
         + ", container="
         + this.getMenu()
         + ")";
   }

   public AbstractContainerMenu getMenu() {
      return this.abstractContainerMenu;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ContainerRenderEvent;
   }

   public void setTopPos(int var1) {
      this.topPos = var1;
   }

   public void setMenu(AbstractContainerMenu var1) {
      this.abstractContainerMenu = var1;
   }

   public void setGraphics(GuiGraphicsExtractor var1) {
      this.graphics = var1;
   }

   public void canEqual(int var1) {
      this.leftPos = var1;
   }

   public int getLeftPos() {
      return this.leftPos;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ContainerRenderEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else if (this.getLeftPos() != var2.getLeftPos()) {
         return false;
      } else if (this.getTopPos() != var2.getTopPos()) {
         return false;
      } else {
         Object var3 = this.getGraphics();
         Object var4 = var2.getGraphics();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getMenu();
            Object var6 = var2.getMenu();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   public ContainerRenderEvent(GuiGraphicsExtractor var1, int var2, int var3, AbstractContainerMenu var4) {
      this.graphics = var1;
      this.leftPos = var2;
      this.topPos = var3;
      this.abstractContainerMenu = var4;
   }

   public GuiGraphicsExtractor getGraphics() {
      return this.graphics;
   }

   public int getTopPos() {
      return this.topPos;
   }

   public static class ContainerRenderPostEvent extends ContainerRenderEvent {
      public ContainerRenderPostEvent(GuiGraphicsExtractor var1, int var2, int var3, AbstractContainerMenu var4) {
         super(var1, var2, var3, var4);
      }
   }

   public static class ContainerRenderPreEvent extends ContainerRenderEvent {
      public ContainerRenderPreEvent(GuiGraphicsExtractor var1, int var2, int var3, AbstractContainerMenu var4) {
         super(var1, var2, var3, var4);
      }
   }
}
