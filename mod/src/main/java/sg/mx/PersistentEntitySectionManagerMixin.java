package sg.mx;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.entity.EntityAccess;
import net.minecraft.world.level.entity.PersistentEntitySectionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EntityAddEvent;
import sg.ec.EventBus;

@Mixin(PersistentEntitySectionManager.class)
public class PersistentEntitySectionManagerMixin {
   @Inject(method = "addEntity", at = @At("TAIL"))
   private void onAddEntity(EntityAccess var1, boolean var2, CallbackInfoReturnable<Boolean> var3) {
      if (var1 instanceof Entity var4) {
         EventBus.post(new EntityAddEvent(var4));
      }
   }
}
