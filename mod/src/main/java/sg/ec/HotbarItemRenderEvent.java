package sg.ec;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public class HotbarItemRenderEvent extends CancellableEvent {
   DeltaTracker deltaTracker;
   ItemStack itemStack;
   int x;
   int y;
   GuiGraphicsExtractor graphics;
   HotbarItemRenderEvent.ItemRenderPhase phase;

   public DeltaTracker getDeltaTracker() {
      return this.deltaTracker;
   }

   public int getX() {
      return this.x;
   }

   public HotbarItemRenderEvent.ItemRenderPhase getPhase() {
      return this.phase;
   }

   public HotbarItemRenderEvent(GuiGraphicsExtractor var1, DeltaTracker var2, int var3, int var4, ItemStack var5, HotbarItemRenderEvent.ItemRenderPhase var6) {
      this.graphics = var1;
      this.deltaTracker = var2;
      this.x = var3;
      this.y = var4;
      this.itemStack = var5;
      this.phase = var6;
   }

   public GuiGraphicsExtractor getGraphics() {
      return this.graphics;
   }

   public int getY() {
      return this.y;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public enum ItemRenderPhase {
      PRE,
      POST;
   }
}
