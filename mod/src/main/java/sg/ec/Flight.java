package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public class Flight extends Module {
   private static final float MAX_SPEED = 10.0F;
   private static final String MODE_JUMPS_CASE = "Прыжки";
   private static final String MODE_DAMAGER_SETTING = "Damager";
   private static final String MODE_JUMPS_CHECK_SPEED = "Прыжки";
   private static final String MODE_NORMAL_SETTING = "Обычный";
   private static final String MODULE_NAME = "Flight";
   private static final String SPEED_Y_NAME = "Скорость по Y";
   private static final double DRAGON_HORIZONTAL_SPEED_SHIFT = 0.7;
   private static final float MAX_SPEED_Y = 10.0F;
   private static final float MIN_SPEED = 0.1F;
   private static final long WATER_BUCKET_DELAY = 67L;
   private static final String MODE_DAMAGER_CASE = "Damager";
   private static final String MODULE_DESCRIPTION = "Режим полёта / ускорения в воздухе";
   private final ModeSetting type;
   private static final double GLIDE_FALL_SPEED = -0.005;
   private static final double DRAGON_HORIZONTAL_SPEED = 1.09;
   private static final String MODE_MOTION_SETTING = "Движение";
   private static final String MODE_DRAGON_NAME = "ReallyWorld Dragon";
   private static final float STEP_SPEED_Y = 0.1F;
   private static final float STEP_SPEED = 0.1F;
   private static final String MODE_GLIDE_DEFAULT = "Скольжение";
   private long lastWaterBucketTime;
   private static final String MODE_DAMAGER_CHECK_SPEED_Y = "Damager";
   private static final String MODE_DRAGON_CASE = "ReallyWorld Dragon";
   private static final String MODE_GLIDE_CASE = "Скольжение";
   private static final String MODE_NORMAL_CASE = "Обычный";
   private static final double DRAGON_IDLE_DOWN_SPEED = -1.0;
   private static final String MODE_MOTION_CASE = "Движение";
   private static final float MIN_SPEED_Y = 0.1F;
   private static final String SETTING_TYPE = "Тип";
   private static final float WATER_LOOK_PITCH = 90.0F;
   private static final float WATER_PLAYER_X_ROT = 90.0F;
   private static final String MODE_GLIDE_SETTING = "Скольжение";
   private static final String MODE_DRAGON_CHECK_SPEED_Y = "ReallyWorld Dragon";
   private static final double DRAGON_VERTICAL_UP_SPEED = 0.74;
   private static final String MODE_DRAGON_SETTING = "ReallyWorld Dragon";
   private static final float DEFAULT_SPEED = 1.5F;
   private static final double WATER_FALL_SPEED = 0.35F;
   private static final String MODE_DAMAGER_CHECK_SPEED = "Damager";
   private static final String SETTING_SPEED = "Скорость";
   private static final String MODE_JUMPS_CHECK_SPEED_Y = "Прыжки";
   private static final String MODE_DRAGON_CHECK_SPEED = "ReallyWorld Dragon";
   private static final String MODE_JUMPS_SETTING = "Прыжки";
   private static final float DEFAULT_SPEED_Y = 1.5F;
   private final NumberSetting speedY;
   private static final double DRAGON_VERTICAL_DOWN_SPEED = -0.74;
   private final NumberSetting speed;

   private void applyDragonFlight(Player var1, boolean var2, boolean var3) {
      if (var1.getAbilities().flying) {
         var1.setDeltaMovement(0.0, 0.0, 0.0);
         boolean var4 = MovementUtil.hasMovementInput();
         boolean var5 = var2 || var3;
         if (var4) {
            MovementUtil.setSpeed(var5 ? DRAGON_HORIZONTAL_SPEED_SHIFT : DRAGON_HORIZONTAL_SPEED);
         }

         if (!var4 && var5) {
            Vec3 var6 = var1.getDeltaMovement();
            var1.setDeltaMovement(var6.x, var2 ? DRAGON_IDLE_DOWN_SPEED : 1.0, var6.z);
         }

         if (var5) {
            Vec3 var6 = var1.getDeltaMovement();
            var1.setDeltaMovement(var6.x, var2 ? DRAGON_VERTICAL_DOWN_SPEED : DRAGON_VERTICAL_UP_SPEED, var6.z);
         }
      }
   }

   private void applyDragonFlight(Player var1, boolean var2, MovementPacketEvent var3) {
      if (mc.level != null && mc.gameMode != null) {
         BlockPos var4 = var1.blockPosition().below();
         boolean var5 = mc.level.getBlockState(var4).getBlock() instanceof LiquidBlock;
         if (var5 && var2) {
            var1.fallDistance = 0.0;
            MovementUtil.setSpeed(WATER_FALL_SPEED);
            var3.setPitch(WATER_LOOK_PITCH);
            var1.setXRot(WATER_PLAYER_X_ROT);
            if (System.currentTimeMillis() - this.lastWaterBucketTime >= WATER_BUCKET_DELAY) {
               this.lastWaterBucketTime = System.currentTimeMillis();
               InteractionHelper.findBestFood(Items.WATER_BUCKET);
               BlockHitResult var6 = new BlockHitResult(Vec3.atCenterOf(var4), Direction.UP, var4, false);
               mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var6);
            }
         } else {
            var1.setDeltaMovement(var1.getDeltaMovement().x, 0.0, var1.getDeltaMovement().z);
         }
      }
   }

   public boolean isDragonMode() {
      return this.type.isMode(MODE_DRAGON_NAME);
   }

   public void onMovementPacket(MovementPacketEvent var1) {
      Player var2 = mc.player;
      if (var2 != null) {
         boolean var3 = mc.options.keyShift.isDown();
         boolean var4 = mc.options.keyJump.isDown();
         float var5 = this.speedY.get();
         switch ((String)this.type.get()) {
            case MODE_GLIDE_CASE:
               var2.setDeltaMovement(0.0, GLIDE_FALL_SPEED, 0.0);
               this.applyVerticalSpeed(var3, var4, var5);
               if (var2.onGround()) {
                  var2.jumpFromGround();
               }

               MovementUtil.setSpeed(this.speed.get().floatValue());
               break;
            case MODE_NORMAL_CASE:
               var2.setDeltaMovement(0.0, 0.0, 0.0);
               this.applyVerticalSpeed(var3, var4, var5);
               if (var2.onGround()) {
                  var2.jumpFromGround();
               }

               MovementUtil.setSpeed(this.speed.get().floatValue());
               break;
            case MODE_MOTION_CASE:
               this.applyVerticalSpeed(var3, var4, var5);
               MovementUtil.setSpeed(this.speed.get().floatValue());
               break;
            case MODE_JUMPS_CASE:
               if (var4) {
                  var2.jumpFromGround();
               }
               break;
            case MODE_DRAGON_CASE:
               this.applyDragonFlight(var2, var3, var4);
               break;
            case MODE_DAMAGER_CASE:
               this.applyDragonFlight(var2, var4, var1);
         }
      }
   }

   private void applyVerticalSpeed(boolean var1, boolean var2, float var3) {
      if (var1 || var2) {
         Vec3 var4 = mc.player.getDeltaMovement();
         mc.player.setDeltaMovement(var4.x, var1 ? -var3 : var3, var4.z);
      }
   }

   public Flight() {
      super(MODULE_NAME, MODULE_DESCRIPTION, Category.Movement);
      this.type = new ModeSetting(
         SETTING_TYPE,
         MODE_GLIDE_DEFAULT,
         MODE_GLIDE_SETTING,
         MODE_JUMPS_SETTING,
         MODE_MOTION_SETTING,
         MODE_NORMAL_SETTING,
         MODE_DRAGON_SETTING,
         MODE_DAMAGER_SETTING
      );
      this.speed = new NumberSetting(
         SETTING_SPEED,
         DEFAULT_SPEED,
         MIN_SPEED,
         MAX_SPEED,
         STEP_SPEED,
         () -> !this.type.isMode(MODE_JUMPS_CHECK_SPEED) && !this.type.isMode(MODE_DRAGON_CHECK_SPEED) && !this.type.isMode(MODE_DAMAGER_CHECK_SPEED)
      );
      this.speedY = new NumberSetting(
         SPEED_Y_NAME,
         DEFAULT_SPEED_Y,
         MIN_SPEED_Y,
         MAX_SPEED_Y,
         STEP_SPEED_Y,
         () -> !this.type.isMode(MODE_JUMPS_CHECK_SPEED_Y) && !this.type.isMode(MODE_DRAGON_CHECK_SPEED_Y) && !this.type.isMode(MODE_DAMAGER_CHECK_SPEED_Y)
      );
      EventBus.subscribe(this, MovementPacketEvent.class, this::onMovementPacket);
      this.addSettings(this.type, this.speed, this.speedY);
   }
}
