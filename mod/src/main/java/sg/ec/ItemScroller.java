package sg.ec;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;

public class ItemScroller extends Module {
   private static final String SHIFT_DRAG_QUICK_MOVE = "Shift+перетаскивание для быстрого перемещения стаков в контейнере";
   private final NumberSetting delay;
   private static final String ITEM_SCROLLER = "Item Scroller";
   private final Stopwatch clickStopwatch;
   private static final String DELAY = "Задержка";

   private void handleSlotClick(SlotClickEvent var1) {
      if (mc.player != null && mc.gameMode != null && mc.gui.screen() instanceof AbstractContainerScreen) {
         if (var1.getButton() == 0 && var1.getPhase() == SlotClickEvent.SlotClickType.DRAG) {
            if (var1.hasShiftDown() && var1.getMenu().getCarried().isEmpty()) {
               Slot var2 = var1.getSlot();
               if (var2 != null && var2.hasItem() && this.clickStopwatch.hasElapsed(this.delay.get().intValue())) {
                  var1.setCancelled(true);
                  mc.gameMode.handleContainerInput(mc.player.containerMenu.containerId, var1.getSlotIndex(), 0, ContainerInput.QUICK_MOVE, mc.player);
                  this.clickStopwatch.reset();
               }
            }
         }
      }
   }

   public ItemScroller() {
      super(ITEM_SCROLLER, SHIFT_DRAG_QUICK_MOVE, Category.Player);
      this.delay = new NumberSetting(DELAY, 50.0F, 0.0F, 500.0F, 1.0F);
      this.clickStopwatch = new Stopwatch();
      EventBus.subscribe(this, SlotClickEvent.class, this::handleSlotClick);
      this.addSettings(this.delay);
   }
}
