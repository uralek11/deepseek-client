package sg.ec;

import net.minecraft.world.entity.LivingEntity;

public interface AimRotationStrategy {
   default void onAttack(AttackAura var1) {
   }

   default void onAimReleased(AttackAura var1) {
   }

   default void onDisable(AttackAura var1) {
   }

   default void onEnable(AttackAura var1) {
   }

   default boolean isLegitAim() {
      return false;
   }

   void aimAtTarget(AttackAura var1, LivingEntity var2);

   default boolean skipsRotationReturn() {
      return false;
   }
}
