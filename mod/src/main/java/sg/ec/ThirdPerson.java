package sg.ec;

import net.minecraft.client.CameraType;
import org.joml.Vector2f;
import org.lwjgl.glfw.GLFW;

public class ThirdPerson extends Module {
   private static final String DISTANCE = "Дистанция";
   private static final String VIEW_MODE = "Режим обзора";
   private static final String BIND = "Бинд";
   private final NumberSetting distanceSetting;
   private static final String TEMP_THIRD_PERSON = "Временный вид от третьего лица с своей дистанцией по бинду";
   public final KeybindSetting bind;
   private static final String BEHIND = "Сзади";
   private final Vector2f savedRotation;
   private boolean active;
   private CameraType previousCameraType;
   private static final String THIRD_PERSON = "Third Person";
   private static final String FRONT = "Спереди";
   private final ModeSetting viewMode;

   private void onUpdate(UpdateEvent var1) {
      boolean var2 = this.isBindPressed();
      if (!this.active) {
         this.previousCameraType = mc.options.getCameraType();
         RotationHandler var3 = this.getRotationHandler();
         if (var3.isActive()) {
            this.savedRotation.x = var3.resetRotation().x;
            this.savedRotation.y = var3.resetRotation().y;
         } else if (mc.player != null) {
            this.savedRotation.x = mc.player.getYRot();
            this.savedRotation.y = mc.player.getXRot();
         }
      }

      if (var2 && mc.gui.screen() == null) {
         this.getRotationManager().rotateTo(new Angle(mc.player.getYRot(), mc.player.getXRot()), 360.0F);
         if (this.viewMode.isMode(BEHIND)) {
            mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
         } else {
            mc.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
         }

         this.active = true;
      } else if (this.active) {
         RotationHandler var3 = this.getRotationHandler();
         var3.setRotation(this.savedRotation.x, this.savedRotation.y);
         mc.player.setYRot(this.savedRotation.x);
         mc.player.setXRot(this.savedRotation.y);
         var3.endRotation();
         mc.options.setCameraType(this.previousCameraType);
         this.active = false;
      }
   }

   public void onCameraZoom(CameraZoomEvent var1) {
      if (this.active) {
         var1.setZoom(this.distanceSetting.get().floatValue());
      }
   }

   public void onCameraZoom(ThirdPersonEvent var1) {
      if (this.isBindPressed()) {
         var1.setCancelled(true);
      }
   }

   private boolean isBindPressed() {
      if (mc.player != null && mc.getWindow() != null) {
         int var1 = this.bind.get();
         return var1 < 0 ? false : GLFW.glfwGetKey(mc.getWindow().handle(), var1) == 1;
      } else {
         return false;
      }
   }

   public ThirdPerson() {
      super(THIRD_PERSON, TEMP_THIRD_PERSON, Category.Visuals);
      this.viewMode = new ModeSetting(VIEW_MODE, BEHIND, FRONT, BEHIND);
      this.distanceSetting = new NumberSetting(DISTANCE, 4.0F, 1.0F, 10.0F, 0.1F);
      this.bind = new KeybindSetting(BIND);
      this.previousCameraType = CameraType.FIRST_PERSON;
      this.savedRotation = new Vector2f(0.0F, 0.0F);
      EventBus.subscribe(this, CameraZoomEvent.class, this::onCameraZoom);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, ThirdPersonEvent.class, this::onCameraZoom);
      this.addSettings(this.viewMode, this.bind, this.distanceSetting);
   }

   @Override
   public void onDisable() {
      if (this.active && mc.player != null) {
         RotationHandler var1 = this.getRotationHandler();
         var1.setRotation(this.savedRotation.x, this.savedRotation.y);
         mc.player.setYRot(this.savedRotation.x);
         mc.player.setXRot(this.savedRotation.y);
         var1.endRotation();
         mc.options.setCameraType(this.previousCameraType);
         this.active = false;
      }

      super.onDisable();
   }
}
