package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.minecraft.world.InteractionHand;

public interface HandRenderer {
   void getHoveredHandBounds(MouseClickEvent var1);

   List<Setting<?>> getSettings();

   void renderHand(PoseStack var1, InteractionHand var2);

   boolean isDraggingHand();

   void resetInteraction();

   void getHoveredHandBounds(MousePressEvent var1);

   ScreenRect getHoveredHandBounds();

   default ScreenRect getOffHandBounds() {
      return null;
   }

   void onMouseScroll(MouseScrollEvent var1);

   boolean isActive();
}
