package sg.ec;

import java.util.ArrayList;
import java.util.List;

public class ViewModel extends Module {
   private final ViewModelHandRenderer viewModelRenderer;
   public static final String MODE_NEW_LABEL = "Новый";
   private static final String NORMAL = "Обычный";
   private static final String MODE = "Режим";
   private static final String VIEWMODEL = "ViewModel";
   private static final String HAND_POSITION_DESCRIPTION = "Позволяет изменить положение рук";
   private final HandOffsetsRenderer offsetsRenderer;
   public final ModeSetting mode;
   public static final String MODE_NORMAL = "Обычный";

   public void onMousePress(MousePressEvent var1) {
      this.getActiveRenderer().getHoveredHandBounds(var1);
   }

   public ScreenRect getActiveHandBounds() {
      return this.getActiveRenderer().getHoveredHandBounds();
   }

   public void onMousePress(MouseClickEvent var1) {
      this.getActiveRenderer().getHoveredHandBounds(var1);
   }

   public void onMousePress(MouseScrollEvent var1) {
      this.getActiveRenderer().onMouseScroll(var1);
   }

   public boolean isDraggingHand() {
      return this.getActiveRenderer().isDraggingHand();
   }

   public ScreenRect getInteractionBounds() {
      return this.getActiveRenderer().getOffHandBounds();
   }

   public boolean isHandInteractionActive() {
      return this.getActiveRenderer().isActive();
   }

   private HandRenderer getActiveRenderer() {
      return this.mode.isMode("Новый") ? this.viewModelRenderer : this.offsetsRenderer;
   }

   public ViewModel() {
      super(VIEWMODEL, HAND_POSITION_DESCRIPTION, Category.Visuals);
      this.mode = new ModeSetting(MODE, NORMAL, NORMAL, "Новый");
      this.offsetsRenderer = new HandOffsetsRenderer(() -> this.mode.isMode(NORMAL));
      this.viewModelRenderer = new ViewModelHandRenderer(this, () -> this.mode.isMode("Новый"));
      EventBus.subscribe(this, HandRenderEvent.class, this::onMousePress);
      EventBus.subscribe(this, MousePressEvent.class, this::onMousePress);
      EventBus.subscribe(this, MouseClickEvent.class, this::onMousePress);
      EventBus.subscribe(this, MouseScrollEvent.class, this::onMousePress);
      List<Setting<?>> var1 = new ArrayList<>();
      var1.add(this.mode);
      var1.addAll(this.offsetsRenderer.getSettings());
      var1.addAll(this.viewModelRenderer.getSettings());
      this.addSettings(var1.toArray(Setting[]::new));
   }

   public void onMousePress(HandRenderEvent var1) {
      this.getActiveRenderer().renderHand(var1.getPoseStack(), var1.getHand());
   }

   @Override
   public void onDisable() {
      this.offsetsRenderer.resetInteraction();
      this.viewModelRenderer.resetInteraction();
      super.onDisable();
   }
}
