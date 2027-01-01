package sg.ec;

import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.phys.Vec3;

public class ElytraAutoPilot implements MinecraftAccess {
   private int fireworkCooldown;
   private boolean active;
   private double targetZ;
   private double flightAltitude;
   private static final String AUTO_PILOT_FIREWORK = "auto-pilot-firework";
   private static final int TAKEOFF_TICKS = 8;
   private float targetYaw;
   private static final String FIREWORK_SWAP_TASK = "auto-pilot-firework";
   private double targetX;
   private int takeoffTicks;
   private int cruiseTicks;
   private double targetY;

   private void tickTakeoff() {
      this.takeoffTicks++;
      if (mc.player.onGround()) {
         mc.player.jumpFromGround();
      } else {
         if (mc.player.getDeltaMovement().y < -0.05) {
            mc.player.tryToStartFallFlying();
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, Action.START_FALL_FLYING));
         }

         if (mc.player.isFallFlying() && this.takeoffTicks >= 8) {
            this.launchFirework();
         }
      }
   }

   public ElytraAutoPilot() {
      EventBus.subscribe(this, MovementInputEvent.class, this::getTargetY);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
   }

   public double getFlightAltitude() {
      return this.flightAltitude;
   }

   public void deactivate() {
      this.active = false;
      this.cruiseTicks = 0;
      this.takeoffTicks = 0;
      BundleManager var1 = this.getBundleManager();
      if (var1 != null) {
         var1.cancel(AUTO_PILOT_FIREWORK);
      }
   }

   public double getTargetY() {
      return this.targetY;
   }

   public void setTarget(double var1, double var3, double var5) {
      if (mc.player != null && mc.level != null) {
         this.active = true;
         this.targetX = var1;
         this.targetY = this.clampAltitude(var3);
         this.targetZ = var5;
         this.updateGuidance();
         this.fireworkCooldown = 0;
         this.cruiseTicks = 0;
         this.takeoffTicks = 0;
      }
   }

   private void updateGuidance() {
      double var1 = this.targetX - mc.player.getX();
      double var3 = this.targetZ - mc.player.getZ();
      double var5 = Math.hypot(var1, var3);
      if (var5 > 0.001) {
         this.targetYaw = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var3, var1)) - 90.0);
      }

      double var7 = this.getDesiredAltitude();
      if (var5 > 96.0) {
         this.flightAltitude = Math.max(this.targetY, var7);
      } else {
         double var9 = Mth.clamp(var5 / 96.0, 0.0, 1.0);
         this.flightAltitude = Mth.lerp(var9, this.targetY, Math.max(this.targetY, var7));
      }
   }

   public double getTargetZ() {
      return this.targetZ;
   }

   private void launchFirework() {
      int var1 = InteractionHelper.findItemSlot(Items.FIREWORK_ROCKET);
      BundleManager var2 = this.getBundleManager();
      if (var1 != -1 && var2 != null && !var2.isBusy(AUTO_PILOT_FIREWORK)) {
         var2.startSwap(
            AUTO_PILOT_FIREWORK, var1, mc.player.getInventory().getSelectedSlot(), InteractionHand.MAIN_HAND, BundleManager.BundleBypassMode.HOLY_WORLD
         );
         this.fireworkCooldown = 24;
      }
   }

   private void getTargetY(MovementInputEvent var1) {
      if (this.active && mc.player != null) {
         var1.setForwardImpulse(1.0F);
         var1.setStrafeImpulse(0.0F);
         var1.setForwardPressed(true);
         var1.setBackPressed(false);
         var1.setLeftPressed(false);
         var1.setRightPressed(false);
         var1.setSneakPressed(false);
         if (!mc.player.isFallFlying()) {
            var1.setJumpPressed(true);
         }
      }
   }

   private void updateRotation() {
      double var1 = this.flightAltitude - mc.player.getY();
      Vec3 var3 = mc.player.getDeltaMovement();
      double var4 = Math.hypot(var3.x, var3.z);
      float var6;
      if (mc.player.isFallFlying() && !(var1 > 8.0)) {
         if (var1 < -8.0) {
            var6 = 8.0F;
         } else {
            var6 = -4.0F;
         }
      } else {
         var6 = var4 > 1.7 && var3.y > 0.35 ? -22.0F : -34.0F;
      }

      this.getRotationManager().rotateTo(new Angle(this.targetYaw, Mth.clamp(var6, -89.0F, 89.0F)), 360.0F, 50);
   }

   private boolean shouldLaunchFirework() {
      BundleManager var1 = this.getBundleManager();
      if (var1 != null && var1.isBusy(AUTO_PILOT_FIREWORK)) {
         return false;
      }

      if (this.fireworkCooldown <= 0 && InteractionHelper.findItemSlot(Items.FIREWORK_ROCKET) != -1) {
         Vec3 var2 = mc.player.getDeltaMovement();
         double var3 = Math.hypot(var2.x, var2.z);
         double var5 = this.flightAltitude - mc.player.getY();
         if (this.cruiseTicks < 8) {
            return var3 < 0.55;
         } else if (var5 > 8.0) {
            return var2.y < 0.24 || var3 < 1.35;
         } else {
            return var2.y < -0.65 ? true : var3 < 1.35 && this.fireworkCooldown <= 14;
         }
      } else {
         return false;
      }
   }

   private double getDesiredAltitude() {
      int var1 = Mth.floor(mc.player.getX());
      int var2 = Mth.floor(mc.player.getZ());
      int var3 = mc.level.getHeight(Types.MOTION_BLOCKING, var1, var2);
      double var4 = mc.level.dimensionType().hasCeiling() ? 108.0 : 168.0;
      double var6 = var3 + (mc.level.dimensionType().hasCeiling() ? 18.0 : 58.0);
      return this.clampAltitude(Math.max(var4, var6));
   }

   private double clampAltitude(double var1) {
      int var3 = mc.level.getMinY() + 12;
      int var4 = mc.level.getMaxY() - 16;
      return Mth.clamp(var1, var3, var4);
   }

   public float getTargetYaw() {
      return this.targetYaw;
   }

   public double getTargetX() {
      return this.targetX;
   }

   private void onUpdate(UpdateEvent var1) {
      if (this.active && mc.player != null && mc.level != null && mc.gameMode != null && mc.player.connection != null) {
         if (!this.hasUsableElytra()) {
            this.deactivate();
         } else if (this.hasReachedTarget()) {
            this.deactivate();
         } else {
            this.updateGuidance();
            if (this.fireworkCooldown > 0) {
               this.fireworkCooldown--;
            }

            this.updateRotation();
            if (!mc.player.isFallFlying()) {
               this.tickTakeoff();
            } else {
               this.cruiseTicks++;
               this.takeoffTicks = 0;
               if (this.shouldLaunchFirework()) {
                  this.launchFirework();
               }
            }
         }
      }
   }

   private boolean hasReachedTarget() {
      double var1 = this.targetX - mc.player.getX();
      double var3 = this.targetY - mc.player.getY();
      double var5 = this.targetZ - mc.player.getZ();
      return Math.sqrt(var1 * var1 + var3 * var3 + var5 * var5) <= 8.0;
   }

   public boolean isActive() {
      return this.active;
   }

   private boolean hasUsableElytra() {
      ItemStack var1 = mc.player.getItemBySlot(EquipmentSlot.CHEST);
      return !var1.isEmpty() && var1.is(Items.ELYTRA) && var1.getDamageValue() < var1.getMaxDamage() - 1;
   }

   private BundleManager getBundleManager() {
      return DeepSeekClient.getInstance().getHandlerManager().getBundleManager();
   }
}
