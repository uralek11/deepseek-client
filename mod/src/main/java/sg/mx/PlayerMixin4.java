package sg.mx;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.StuckInBlockEvent;

@Mixin(Player.class)
public class PlayerMixin4 {
   @Unique
   public boolean isInWeb = false;

   @Inject(method = "makeStuckInBlock", at = @At("HEAD"), cancellable = true)
   private void setInWeb(BlockState var1, Vec3 var2, CallbackInfo var3) {
      if (var1.is(Blocks.COBWEB)) {
         this.isInWeb = true;
         StuckInBlockEvent var4 = new StuckInBlockEvent((Player)(Object) this, var1);
         EventBus.post(var4);
         if (var4.isCancelled()) {
            var3.cancel();
         }
      }
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void resetInWeb(CallbackInfo var1) {
      this.isInWeb = false;
   }
}
