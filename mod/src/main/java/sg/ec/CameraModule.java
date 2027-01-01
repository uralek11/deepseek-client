package sg.ec;

import org.lwjgl.glfw.GLFW;

public class CameraModule extends Module {
   private static final String ZOOM_BIND = "Бинд зума";
   private static final String STANDARD = "Стандартный";
   private static final String CAMERA = "Camera";
   private static final String MODE = "Режим";
   private static final String BY_SCROLL = "По скроллу";
   private final Animation zoomAnimation;
   private final Animation fovAnimation;
   public final ModeSetting mode;
   private static final String SMOOTH_ZOOM = "Плавный зум камеры по удерживаемому бинду";
   private static final String ZOOM_POWER = "Сила зума";
   private final NumberSetting zoomPower;
   public final KeybindSetting zoomBind;
   private static final String SMOOTHNESS = "Плавность";
   private final NumberSetting smoothness;

   private void onFov(FovEvent var1) {
      float var2 = 1.0F;
      if (!this.isZoomKeyHeld() || mc.gui.screen() != null) {
         this.zoomAnimation.snapTo(0.5F);
      } else if (this.mode.isMode(STANDARD)) {
         var2 = 1.0F / Math.max(1.0E-4F, this.zoomPower.get());
      } else if (this.mode.isMode(BY_SCROLL)) {
         this.zoomAnimation.update(this.zoomAnimation.getTarget());
         var2 = this.zoomAnimation.getValue();
      }

      float var3 = this.mode.isMode(BY_SCROLL) ? 0.0F : Math.max(0.0F, this.smoothness.get());
      if (var3 <= 0.0F) {
         this.fovAnimation.snapTo(var2);
      } else {
         this.fovAnimation.update(var2);
      }

      float var4 = this.fovAnimation.getValue();
      var1.setFov(var1.getFov() * var4);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.fovAnimation.snapTo(1.0F);
      this.zoomAnimation.snapTo(0.5F);
   }

   private boolean isZoomKeyHeld() {
      if (mc.getWindow() == null) {
         return false;
      }

      int var1 = this.zoomBind.get();
      return var1 < 0 ? false : GLFW.glfwGetKey(mc.getWindow().handle(), var1) == 1;
   }

   private void onMouseScroll(MouseScrollEvent var1) {
      if (this.isZoomKeyHeld() && this.mode.isMode(BY_SCROLL)) {
         double var2 = var1.getScrollDelta();
         float var4 = this.zoomAnimation.getTarget();
         if (var2 > 0.0) {
            var4 *= 0.85F;
         } else if (var2 < 0.0) {
            var4 *= 1.15F;
         }

         if (var4 < 0.05F) {
            var4 = 0.05F;
         }

         if (var4 > 1.0F) {
            var4 = 1.0F;
         }

         this.zoomAnimation.update(var4);
         var1.setCancelled(true);
      }
   }

   private void onHotbarScroll(HotbarScrollEvent var1) {
      if (this.isZoomKeyHeld() && this.mode.isMode(BY_SCROLL)) {
         var1.setCancelled(true);
      }
   }

   @Override
   public void onDisable() {
      this.fovAnimation.snapTo(1.0F);
      this.zoomAnimation.snapTo(0.5F);
      super.onDisable();
   }

   public CameraModule() {
      super(CAMERA, SMOOTH_ZOOM, Category.Visuals);
      this.zoomBind = new KeybindSetting(ZOOM_BIND);
      this.mode = new ModeSetting(MODE, STANDARD, () -> this.zoomBind.get() != -1, STANDARD, BY_SCROLL);
      this.zoomPower = new NumberSetting(ZOOM_POWER, 3.0F, 1.5F, 10.0F, 0.1F, () -> this.zoomBind.get() != -1 && this.mode.isMode(STANDARD));
      this.smoothness = new NumberSetting(SMOOTHNESS, 150.0F, 0.0F, 500.0F, 10.0F, () -> this.zoomBind.get() != -1 && this.mode.isMode(STANDARD));
      this.fovAnimation = new Animation(1.0F, 8.0F);
      this.zoomAnimation = new Animation(0.5F, 8.0F);
      EventBus.subscribe(this, MouseScrollEvent.class, this::onMouseScroll);
      EventBus.subscribe(this, HotbarScrollEvent.class, this::onHotbarScroll);
      EventBus.subscribe(this, FovEvent.class, this::onFov);
      this.addSettings(this.zoomBind, this.mode, this.zoomPower, this.smoothness);
   }
}
