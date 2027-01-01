package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.world.InteractionHand;

public final class HandOffsetsRenderer implements HandRenderer {
   private static final String LEFT_HAND_X = "Левая рука X";
   private static final String RIGHT_HAND_X = "Правая рука X";
   private final ButtonSetting resetButton;
   private final NumberSetting rightHandY;
   private static final String RIGHT_HAND_Z = "Правая рука Z";
   private static final String RIGHT_HAND_Y = "Правая рука Y";
   private static final String RESET = "Сбросить";
   private static final String LEFT_HAND_Z = "Левая рука Z";
   private final NumberSetting rightHandZ;
   private final NumberSetting leftHandY;
   private final NumberSetting leftHandX;
   private static final String LEFT_HAND_Y = "Левая рука Y";
   private final NumberSetting leftHandZ;
   private final NumberSetting rightHandX;

   @Override
   public void onMouseScroll(MouseScrollEvent var1) {
   }

   @Override
   public boolean isActive() {
      return false;
   }

   @Override
   public void getHoveredHandBounds(MouseClickEvent var1) {
   }

   @Override
   public void getHoveredHandBounds(MousePressEvent var1) {
   }

   private void resetOffsets() {
      this.rightHandX.setClamped(0.0F);
      this.rightHandY.setClamped(0.0F);
      this.rightHandZ.setClamped(0.0F);
      this.leftHandX.setClamped(0.0F);
      this.leftHandY.setClamped(0.0F);
      this.leftHandZ.setClamped(0.0F);
   }

   @Override
   public void resetInteraction() {
   }

   @Override
   public boolean isDraggingHand() {
      return false;
   }

   @Override
   public ScreenRect getHoveredHandBounds() {
      return null;
   }

   public HandOffsetsRenderer(BooleanSupplier var1) {
      this.rightHandX = new NumberSetting(RIGHT_HAND_X, 0.0F, -2.0F, 2.0F, 0.1F, var1);
      this.rightHandY = new NumberSetting(RIGHT_HAND_Y, 0.0F, -2.0F, 2.0F, 0.1F, var1);
      this.rightHandZ = new NumberSetting(RIGHT_HAND_Z, 0.0F, -2.0F, 2.0F, 0.1F, var1);
      this.leftHandX = new NumberSetting(LEFT_HAND_X, 0.0F, -2.0F, 2.0F, 0.1F, var1);
      this.leftHandY = new NumberSetting(LEFT_HAND_Y, 0.0F, -2.0F, 2.0F, 0.1F, var1);
      this.leftHandZ = new NumberSetting(LEFT_HAND_Z, 0.0F, -2.0F, 2.0F, 0.1F, var1);
      this.resetButton = new ButtonSetting(RESET, this::resetOffsets, var1::getAsBoolean);
   }

   @Override
   public List<Setting<?>> getSettings() {
      return List.of(this.rightHandX, this.rightHandY, this.rightHandZ, this.leftHandX, this.leftHandY, this.leftHandZ, this.resetButton);
   }

   @Override
   public void renderHand(PoseStack var1, InteractionHand var2) {
      if (var2 == InteractionHand.MAIN_HAND) {
         var1.translate(this.rightHandX.get(), this.rightHandY.get(), this.rightHandZ.get());
      } else {
         var1.translate(this.leftHandX.get(), this.leftHandY.get(), this.leftHandZ.get());
      }
   }
}
