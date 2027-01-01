package sg.ec;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public class FireworkBooster extends Module {
   private static final String SVINWORLD = "SvinWorld";
   private static final String CUSTOM = "Custom";
   private final ModeSetting mode;
   private static final String BRAVOHVH = "BravoHVH";
   private static final String REALLYWORLD = "ReallyWorld";
   private static final String MODE_CUSTOM = "Custom";
   private static final String MODE = "Режим";
   private static final String FIREWORK_BOOSTER = "Firework Booster";
   private static final String FIREWORK_ACCELERATION_BY_ANGLE = "Управляет ускорением фейерверка в зависимости от угла полёта";
   private final NumberSetting[] numberSetting;
   private final NumberSetting[] yawAccelerationSettings;

   private static float getSettingValue(float var0, NumberSetting[] var1) {
      return var1[getSettingValue(var0, var1.length)].get();
   }

   private static int getSettingValue(float var0, int var1) {
      return Mth.clamp((int)(var0 / 5.0F), 0, var1 - 1);
   }

   public boolean isSupported() {
      return false;
   }

   private static float foldAngle(float var0) {
      float var1 = Math.abs(var0);
      if (var1 > 90.0F) {
         var1 = 180.0F - var1;
      }

      if (var1 > 45.0F) {
         var1 = 90.0F - var1;
      }

      return var1;
   }

   public FireworkBooster() {
      super(FIREWORK_BOOSTER, FIREWORK_ACCELERATION_BY_ANGLE, Category.Movement);
      this.mode = new ModeSetting(MODE, CUSTOM, CUSTOM, REALLYWORLD, BRAVOHVH, SVINWORLD);
      this.yawAccelerationSettings = new NumberSetting[9];
      this.numberSetting = new NumberSetting[9];
      EventBus.subscribe(this, FireworkBoostEvent.class, this::getSettingValue);
      this.addSettings(this.mode);

      for (int var1 = 0; var1 < 9; var1++) {
         int var2 = var1 * 5;
         int var3 = var2 + 5;
         this.yawAccelerationSettings[var1] = new NumberSetting("Yaw " + var2 + "-" + var3, 1.52F + var1 * 0.01F, 1.5F, 3.0F, 0.01F, this::isCustomMode);
         this.numberSetting[var1] = new NumberSetting("Pitch " + var2 + "-" + var3, 1.51F + var1 * 0.01F, 1.5F, 3.0F, 0.01F, this::isCustomMode);
         this.addSettings(this.yawAccelerationSettings[var1]);
      }

      for (NumberSetting var4 : this.numberSetting) {
         this.addSettings(var4);
      }
   }

   private static float getPresetValue(float var0, float... var1) {
      return var1[getSettingValue(var0, var1.length)];
   }

   public void getSettingValue(FireworkBoostEvent var1) {
      if (mc.player != null) {
         float var2 = foldAngle(Mth.wrapDegrees(mc.player.getYRot()));
         float var3 = foldAngle(Math.abs(mc.player.getXRot()));
         float var4;
         float var5;
         switch ((String)this.mode.get()) {
            case REALLYWORLD:
               var4 = getPresetValue(var2, 1.6F, 1.63F, 1.66F, 1.71F, 1.73F, 1.81F, 1.81F, 1.81F, 1.81F);
               var5 = getPresetValue(var3, 1.6F, 1.62F, 1.6F, 1.62F, 1.64F, 1.68F, 1.75F, 1.9F, 2.16F);
               break;
            case BRAVOHVH:
               var4 = getPresetValue(var2, 1.63F, 1.66F, 1.7F, 1.75F, 1.84F, 1.92F, 1.96F, 2.04F, 2.05F);
               var5 = getPresetValue(var3, 1.63F, 1.66F, 1.7F, 1.77F, 1.83F, 1.92F, 1.96F, 2.04F, 2.04F);
               break;
            case SVINWORLD:
               var4 = getPresetValue(var2, 1.91F, 1.91F, 1.91F, 1.91F, 1.91F, 1.91F, 1.91F, 1.91F, 1.91F);
               var5 = getPresetValue(var3, 1.91F, 1.91F, 1.91F, 1.91F, 1.91F, 1.91F, 2.35F, 2.35F, 2.59F);
               break;
            default:
               var4 = getSettingValue(var2, this.yawAccelerationSettings);
               var5 = getSettingValue(var3, this.numberSetting);
         }

         var4 = Math.max(var4, var5);
         var1.setBoost(new Vec3(var4, var5, var4));
      }
   }

   private boolean isCustomMode() {
      return this.mode.isMode(CUSTOM);
   }
}
