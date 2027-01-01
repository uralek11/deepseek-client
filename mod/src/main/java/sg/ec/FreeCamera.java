package sg.ec;

import net.minecraft.client.CameraType;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;

public class FreeCamera extends Module {
   private static final String SPEED_XZ = "Скорость XZ";
   private Vec2 cameraRotation;
   private static final String REPLACE_BLOCK_CLICKS = "Подменять клики по блокам";
   private static final String X_D_Y_D_Z_D = "x: %d  y: %d  z: %d";
   private final NumberSetting speedY;
   private final BooleanSetting replaceBlockClicks;
   private Vec3 cameraPosition;
   private double previousGamma;
   private final BooleanSetting showPositionDifference;
   private final NumberSetting speedXz;
   private static final Vec3 UP = new Vec3(0.0, 1.0, 0.0);
   private CameraType cameraType;
   private static final String FREECAM_DESCRIPTION = "Свободная камера с полётом и подменой кликов по блокам";
   private static final String FREE_CAMERA = "Free Camera";
   private static final String SHOW_POSITION_DIFFERENCE = "Отображать разницу позиции";
   private Vec3 previousCameraPosition;
   private static final String SPEED_Y = "Скорость Y";

   public void onRaycast(RaycastEvent var1) {
      if (this.replaceBlockClicks.get()) {
         if (this.cameraPosition != null) {
            var1.setOrigin(this.cameraPosition);
         }

         if (this.cameraRotation != null) {
            var1.setYaw(this.cameraRotation.x);
            var1.setPitch(this.cameraRotation.y);
         }
      }
   }

   public void onRaycast(CameraFlagsEvent var1) {
      var1.setSmartCullDisabled(true);
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      if (this.isEnabled()) {
         this.toggle();
      }
   }

   public FreeCamera() {
      super(FREE_CAMERA, FREECAM_DESCRIPTION, Category.Movement);
      this.speedXz = new NumberSetting(SPEED_XZ, 1.0F, 0.1F, 3.0F, 0.1F);
      this.speedY = new NumberSetting(SPEED_Y, 1.0F, 0.1F, 3.0F, 0.1F);
      this.replaceBlockClicks = new BooleanSetting(REPLACE_BLOCK_CLICKS, true);
      this.showPositionDifference = new BooleanSetting(SHOW_POSITION_DIFFERENCE, false);
      this.cameraType = CameraType.FIRST_PERSON;
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, CameraZoomEvent.class, this::onRaycast);
      EventBus.subscribe(this, ThirdPersonEvent.class, this::onRaycast);
      EventBus.subscribe(this, ThirdPersonHandsEvent.class, this::onRaycast);
      EventBus.subscribe(this, CameraFlagsEvent.class, this::onRaycast);
      EventBus.subscribe(this, CrosshairRenderEvent.class, this::onRaycast);
      EventBus.subscribe(this, CameraSetupEvent.class, this::onRaycast);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, MovementInputEvent.class, this::onMovementInput);
      EventBus.subscribe(this, RaycastEvent.class, this::onRaycast);
      EventBus.subscribe(this, HudRenderEvent.class, this::onRaycast);
      this.addSettings(this.speedXz, this.speedY, this.replaceBlockClicks, this.showPositionDifference);
   }

   public void onRaycast(CrosshairRenderEvent var1) {
      var1.setForceCrosshair(true);
   }

   public void onMovementInput(MovementInputEvent var1) {
      if (this.cameraPosition != null) {
         long var2 = mc.getWindow().handle();
         float var4 = onRaycast(var2, 265, 264);
         float var5 = onRaycast(var2, 263, 262);
         var1.setForwardImpulse(var4);
         var1.setStrafeImpulse(var5);
         var1.setJumpPressed(false);
         var1.setSneakPressed(false);
      }
   }

   public void onRaycast(HudRenderEvent var1) {
      if (this.cameraPosition != null && mc.player != null) {
         int var2 = mc.getWindow().getGuiScaledWidth();
         int var3 = mc.getWindow().getGuiScaledHeight();
         float var4 = var2 / 2.0F;
         float var5 = var3 / 2.0F + 16.0F;
         if (this.showPositionDifference.get()) {
            int var6 = (int)this.cameraPosition.x;
            int var7 = (int)this.cameraPosition.y;
            int var8 = (int)this.cameraPosition.z;
            int var9 = var6 - (int)mc.player.getX();
            int var10 = var7 - (int)mc.player.getY();
            int var11 = var8 - (int)mc.player.getZ();
            String var12 = String.format(X_D_Y_D_Z_D, var6, var7, var8);
            String var13 = String.format("%d  %d  %d", var9, var10, var11);
            float var14 = FontManager.animatedFont[14].getStringWidth(var12);
            float var15 = FontManager.animatedFont[14].getStringWidth(var13);
            FontManager.animatedFont[14].drawComponent(var1.getGraphics(), var12, var4 - var14 / 2.0F, var5, -1);
            FontManager.animatedFont[14].drawComponent(var1.getGraphics(), var13, var4 - var15 / 2.0F, var5 + 8.0F, -1);
         }
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.cameraPosition = null;
      this.previousCameraPosition = null;
      this.cameraRotation = null;
      mc.options.setCameraType(this.cameraType);
      mc.options.gamma().set(this.previousGamma);
      this.getRotationHandler().endRotation();
   }

   public void onRaycast(CameraZoomEvent var1) {
      var1.setZoom(0.0);
   }

   public void onRaycast(CameraSetupEvent var1) {
      this.cameraRotation = var1.getRotation();
      if (this.cameraPosition != null) {
         Vec3 var2;
         if (this.previousCameraPosition == null) {
            var2 = this.cameraPosition;
         } else {
            float var3 = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
            var2 = new Vec3(
               Mth.lerp(var3, this.previousCameraPosition.x, this.cameraPosition.x),
               Mth.lerp(var3, this.previousCameraPosition.y, this.cameraPosition.y),
               Mth.lerp(var3, this.previousCameraPosition.z, this.cameraPosition.z)
            );
         }

         var1.setPosition(var2);
      }
   }

   public void onRaycast(ThirdPersonEvent var1) {
      var1.setCancelled(true);
   }

   private static float onRaycast(long var0, int var2, int var3) {
      float var4 = 0.0F;
      if (GLFW.glfwGetKey(var0, var2) == 1) {
         var4++;
      }

      if (GLFW.glfwGetKey(var0, var3) == 1) {
         var4--;
      }

      return var4;
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         this.getRotationManager().rotateTo(new Angle(mc.player.getYRot(), mc.player.getXRot()), 360.0F);
         this.previousCameraPosition = this.cameraPosition;
         mc.options.setCameraType(CameraType.THIRD_PERSON_BACK);
         mc.options.gamma().set(1.0);
         if (this.cameraRotation != null && this.cameraPosition != null) {
            double var2 = this.speedXz.get().floatValue();
            double var4 = this.speedY.get().floatValue();
            Vec3 var6 = mc.player.calculateViewVector(0.0F, this.cameraRotation.x);
            var6 = new Vec3(var6.x, 0.0, var6.z);
            var6 = var6.lengthSqr() < 1.0E-8 ? new Vec3(0.0, 0.0, 1.0) : var6.normalize();
            Vec3 var7 = var6.cross(UP).normalize();
            if (mc.options.keyUp.isDown()) {
               this.cameraPosition = this.cameraPosition.add(var6.scale(var2));
            }

            if (mc.options.keyDown.isDown()) {
               this.cameraPosition = this.cameraPosition.add(var6.scale(-var2));
            }

            if (mc.options.keyLeft.isDown()) {
               this.cameraPosition = this.cameraPosition.add(var7.scale(-var2));
            }

            if (mc.options.keyRight.isDown()) {
               this.cameraPosition = this.cameraPosition.add(var7.scale(var2));
            }

            if (mc.options.keyJump.isDown()) {
               this.cameraPosition = this.cameraPosition.add(UP.scale(var4));
            }

            if (mc.options.keyShift.isDown()) {
               this.cameraPosition = this.cameraPosition.add(UP.scale(-var4));
            }
         }
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (mc.player != null && mc.level != null) {
         float var1 = mc.getDeltaTracker().getGameTimeDeltaPartialTick(true);
         this.cameraPosition = mc.player.getEyePosition(var1);
         this.previousCameraPosition = this.cameraPosition;
         this.cameraType = mc.options.getCameraType();
         this.previousGamma = (Double)mc.options.gamma().get();
         this.cameraRotation = new Vec2(mc.player.getYRot(), mc.player.getXRot());
         this.getRotationHandler().startRotation();
      } else {
         this.setEnabled(false);
      }
   }

   public void onRaycast(ThirdPersonHandsEvent var1) {
      var1.setVanillaFirstPerson(true);
   }
}
