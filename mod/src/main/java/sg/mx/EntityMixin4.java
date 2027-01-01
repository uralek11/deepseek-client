package sg.mx;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EntityInvisibilityEvent;
import sg.ec.EventBus;
import sg.ec.PickRadiusEvent;

@Mixin(Entity.class)
public class EntityMixin4 {
   @Redirect(method = "move", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;isLocalInstanceAuthoritative()Z", ordinal = 0))
   private boolean redirectIsLocalInstanceAuthoritativeForFallDamage(Entity var1) {
      return var1.isLocalInstanceAuthoritative();
   }

   @Inject(method = "getPickRadius", at = @At("RETURN"), cancellable = true)
   private void onGetTargetingMargin(CallbackInfoReturnable<Float> var1) {
      PickRadiusEvent var2 = new PickRadiusEvent((Entity)(Object) this, (Float)var1.getReturnValue());
      EventBus.post(var2);
      var1.setReturnValue(var2.getRadius());
   }

   @Inject(method = "isInvisibleTo", at = @At("HEAD"), cancellable = true)
   private void isInvisibleTo(Player var1, CallbackInfoReturnable<Boolean> var2) {
      Entity var3 = (Entity)(Object) this;
      EntityInvisibilityEvent var4 = new EntityInvisibilityEvent(var3, var3 instanceof ArmorStand);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var2.setReturnValue(false);
      }
   }
}
