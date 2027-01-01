package sg.mx;

import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(LivingEntity.class)
public interface LivingEntityMixin3 {
   @Accessor("attackStrengthTicker")
   int getAttackStrengthTicker();

   @Accessor("noJumpDelay")
   void setNoJumpDelay(int var1);

   @Invoker("getEffectiveGravity")
   double invokeGetEffectiveGravity();
}
