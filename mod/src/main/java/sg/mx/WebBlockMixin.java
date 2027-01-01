package sg.mx;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.InsideBlockEffectApplier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.WebBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.WebPlaceEvent;

@Mixin(WebBlock.class)
public class WebBlockMixin {
   @Inject(method = "entityInside", at = @At("HEAD"), cancellable = true)
   private void onEntityInside(BlockState var1, Level var2, BlockPos var3, Entity var4, InsideBlockEffectApplier var5, boolean var6, CallbackInfo var7) {
      if (var4 == Minecraft.getInstance().player) {
         WebPlaceEvent var8 = EventBus.post(new WebPlaceEvent(var3.immutable()));
         if (var8.isCancelled()) {
            var7.cancel();
         }
      }
   }
}
