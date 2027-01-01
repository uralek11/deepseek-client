package sg.ec;

import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import sg.mx.PlayerMixin;
import sg.mx.PlayerMixin3;

public class CollisionHelper implements MinecraftAccess {
   public static Vec3 getVectorToEntity(Entity var0) {
      Vec3 var1 = mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
      return getVectorToEntity(var1, var0).subtract(var1);
   }

   public static boolean isCriticalFalling() {
      return mc.player.fallDistance > 0.0 && !mc.player.onGround() && canCriticalHit();
   }

   public static boolean isBlockedAbove() {
      return !mc.player.isUnderWater() && !mc.player.onClimbable() && !((PlayerMixin3)mc.player).getPlayerAbilities().flying
         ? mc.player.onGround() && hasCollisionAbove() && !hasFreeSpaceAbove()
         : false;
   }

   public static boolean hasCollisionAbove() {
      double var0 = mc.player.onGround() ? 2.5 : 1.5;
      return mc.level.getBlockCollisions(mc.player, getVectorToEntity(var0)).iterator().hasNext();
   }

   public static Vec3 getVectorToEntity(Vec3 var0, Entity var1) {
      return clampToBox(var0, var1.getBoundingBox());
   }

   public static boolean hasFreeSpaceAbove() {
      boolean var0 = mc.player.getPose() == Pose.CROUCHING && mc.options.keyJump.isDown();
      double var1 = mc.player.getBbHeight() + (var0 ? 0.05 : 0.2);
      return !mc.level.getBlockCollisions(mc.player, getVectorToEntity(var1)).iterator().hasNext();
   }

   private static AABB getVectorToEntity(double var0) {
      double var2 = mc.player.getX();
      double var4 = mc.player.getY();
      double var6 = mc.player.getZ();
      return new AABB(var2 - 0.3, var4 + mc.player.getBbHeight(), var6 - 0.3, var2 + 0.3, var4 + var0, var6 + 0.3);
   }

   public static boolean isCriticalFallingWithoutSprint() {
      return isCriticalFalling() && !mc.player.isSprinting();
   }

   public static Vec3 clampToBox(Vec3 var0, AABB var1) {
      return new Vec3(Mth.clamp(var0.x, var1.minX, var1.maxX), Mth.clamp(var0.y, var1.minY, var1.maxY), Mth.clamp(var0.z, var1.minZ, var1.maxZ));
   }

   public static boolean canCriticalHit() {
      return !mc.player.hasEffect(MobEffects.LEVITATION)
         && !mc.player.hasEffect(MobEffects.BLINDNESS)
         && !mc.player.isInWater()
         && !mc.player.isInLava()
         && !((PlayerMixin3)mc.player).getPlayerAbilities().flying
         && !mc.player.onClimbable()
         && !mc.player.isPassenger()
         && !((PlayerMixin)mc.player).isInWeb();
   }
}
