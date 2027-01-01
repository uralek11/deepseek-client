package sg.mx;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EventBus;
import sg.ec.NoRenderEvent;

@Mixin(Entity.class)
public class EntityMixin {
   @Inject(method = "isCurrentlyGlowing", at = @At("RETURN"), cancellable = true)
   private void cancelGlowing(CallbackInfoReturnable<Boolean> var1) {
      if ((Boolean)var1.getReturnValue()) {
         if (((Object) this) instanceof Player) {
            NoRenderEvent var2 = new NoRenderEvent(NoRenderEvent.NoRenderType.GLOWING);
            EventBus.post(var2);
            if (var2.isCancelled()) {
               var1.setReturnValue(false);
            }
         }
      }
   }
}
