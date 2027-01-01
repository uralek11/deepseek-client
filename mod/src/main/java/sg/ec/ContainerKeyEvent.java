package sg.ec;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

public class ContainerKeyEvent extends CancellableEvent {
   private final AbstractContainerScreen<?> abstractContainerScreen;
   private final int keyCode;

   public int getKeyCode() {
      return this.keyCode;
   }

   public AbstractContainerScreen<?> getScreen() {
      return this.abstractContainerScreen;
   }

   public ContainerKeyEvent(AbstractContainerScreen<?> var1, int var2) {
      this.abstractContainerScreen = var1;
      this.keyCode = var2;
   }
}
