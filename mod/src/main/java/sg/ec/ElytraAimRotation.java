package sg.ec;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ElytraAimRotation implements MinecraftAccess, AimRotationStrategy {
   private static final float MAX_ROTATION_SPEED = 360.0F;
   private static final double HEIGHT_FACTOR = 0.4;

   @Override
   public void aimAtTarget(AttackAura var1, LivingEntity var2) {
      Vec3 var3 = CollisionHelper.getVectorToEntity(var2);
      if (mc.player.isFallFlying()) {
         ElytraResolver var4 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(ElytraResolver.class);
         if (var4 != null && var4.isEnabled()) {
            Vec3 var5 = var4.getEntityPosition(var2);
            var4.updateFlightState(var2, mc.player.getEyePosition().distanceTo(var5));
            Vec3 var6 = var4.isApproaching() ? var5.add(0.0, var2.getBbHeight() * HEIGHT_FACTOR, 0.0) : var4.getTargetPoint();
            if (var6 != null) {
               var3 = var6.subtract(mc.player.getEyePosition());
            }
         }
      }

      this.getRotationManager().rotateTo(Angle.fromVector(var3), MAX_ROTATION_SPEED);
   }
}
