package sg.mx;

import net.minecraft.client.gui.components.PlayerTabOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import sg.ec.EventBus;
import sg.ec.TabListSizeEvent;

@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin3 {
   @ModifyConstant(method = "extractRenderState", constant = @Constant(intValue = 20))
   private int modifyMaxRowsPerColumn(int var1) {
      TabListSizeEvent var2 = new TabListSizeEvent(var1);
      EventBus.post(var2);
      return var2.getSize();
   }
}
