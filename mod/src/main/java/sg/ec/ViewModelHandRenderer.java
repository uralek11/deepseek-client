package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.world.InteractionHand;

public final class ViewModelHandRenderer implements HandRenderer, MinecraftAccess {
   private final HandTransformSettings handTransformSettings;
   private final BooleanSetting itemsOnlySetting;
   private final ButtonSetting resetButton;
   private static final String RESET_POSITION = "Сбросить позицию";
   private final HandTransformSettings mainHandSettings;
   private static final String VIEWMODEL_NEW_MAIN = "ViewModel new main";
   private static final String VIEWMODEL_NEW_OFF = "ViewModel new off";
   private final ViewModel viewModel;
   private static final String ITEMS_ONLY = "Менять только предметы";
   private final WorldToScreen worldToScreen;
   private final HandInteractionHandler interactionHandler;

   @Override
   public ScreenRect getOffHandBounds() {
      return this.viewModel.isEnabled() && this.isChatScreenOpen() ? this.interactionHandler.getAllHandsBounds() : null;
   }

   @Override
   public void onMouseScroll(MouseScrollEvent var1) {
      if (this.isChatScreenOpen()) {
         this.interactionHandler.onMouseScroll(var1);
      }
   }

   @Override
   public ScreenRect getHoveredHandBounds() {
      return this.viewModel.isEnabled() && this.isChatScreenOpen() ? this.interactionHandler.getHoveredHandBounds() : null;
   }

   @Override
   public void getHoveredHandBounds(MouseClickEvent var1) {
      this.interactionHandler.onMouseScroll(var1);
   }

   @Override
   public void renderHand(PoseStack var1, InteractionHand var2) {
      if (mc.player != null && var1 != null) {
         if (!this.isChatScreenOpen()) {
            this.interactionHandler.resetDrag();
         }

         if (!this.interactionHandler.isHandUsable(var2)) {
            this.interactionHandler.onMouseScroll(var2);
         } else {
            if (this.interactionHandler.isDraggingHand(var2)) {
               this.interactionHandler.updateDragPosition();
            }

            this.interactionHandler.getTransformSettings(var2).createSetting(var1, this.interactionHandler.isRightHand(var2));
         }
      }
   }

   @Override
   public void resetInteraction() {
      this.interactionHandler.resetDrag();
   }

   private boolean isChatScreenOpen() {
      return mc.gui.screen() instanceof ChatScreen && mc.player != null;
   }

   @Override
   public boolean isDraggingHand() {
      return this.isChatScreenOpen() && this.interactionHandler.isDragging();
   }

   @Override
   public boolean isActive() {
      return this.viewModel.isEnabled() && this.isChatScreenOpen();
   }

   @Override
   public void getHoveredHandBounds(MousePressEvent var1) {
      if (this.isChatScreenOpen()) {
         this.interactionHandler.onMouseScroll(var1);
      }
   }

   @Override
   public List<Setting<?>> getSettings() {
      List<Setting<?>> var1 = new ArrayList<>();
      var1.add(this.itemsOnlySetting);
      var1.add(this.resetButton);
      var1.add(this.mainHandSettings.createSetting());
      var1.add(this.mainHandSettings.getYSetting());
      var1.add(this.mainHandSettings.getScaleSetting());
      var1.add(this.handTransformSettings.createSetting());
      var1.add(this.handTransformSettings.getYSetting());
      var1.add(this.handTransformSettings.getScaleSetting());
      return var1;
   }

   private void resetPositions() {
      this.mainHandSettings.reset();
      this.handTransformSettings.reset();
      this.interactionHandler.resetDrag();
   }

   public ViewModelHandRenderer(ViewModel var1, BooleanSupplier var2) {
      this.mainHandSettings = new HandTransformSettings(VIEWMODEL_NEW_MAIN);
      this.handTransformSettings = new HandTransformSettings(VIEWMODEL_NEW_OFF);
      this.worldToScreen = new WorldToScreen();
      this.viewModel = var1;
      this.itemsOnlySetting = new BooleanSetting(ITEMS_ONLY, true, var2::getAsBoolean);
      this.resetButton = new ButtonSetting(RESET_POSITION, this::resetPositions, var2::getAsBoolean);
      this.interactionHandler = new HandInteractionHandler(this.itemsOnlySetting, this.mainHandSettings, this.handTransformSettings, this.worldToScreen);
   }
}
