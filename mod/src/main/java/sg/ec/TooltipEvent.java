package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public class TooltipEvent extends CancellableEvent {
   private final GuiGraphicsExtractor graphics;
   private final int mouseY;
   private final ItemStack stack;
   private final int mouseX;

   public int getMouseY() {
      return this.mouseY;
   }

   public GuiGraphicsExtractor getGraphics() {
      return this.graphics;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public TooltipEvent(GuiGraphicsExtractor var1, ItemStack var2, int var3, int var4) {
      this.graphics = var1;
      this.stack = var2;
      this.mouseX = var3;
      this.mouseY = var4;
   }

   public int getMouseX() {
      return this.mouseX;
   }
}
