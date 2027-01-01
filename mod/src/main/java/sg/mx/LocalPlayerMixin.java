package sg.mx;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.PlayerUpdateEvent;
import baritone.api.event.events.type.EventState;
import baritone.behavior.LookBehavior;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Abilities;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerMixin {
   @Inject(method = "tick", at = @At(value = "INVOKE", target = "net/minecraft/client/player/AbstractClientPlayer.tick()V", shift = Shift.AFTER))
   private void onPreUpdate(CallbackInfo var1) {
      IBaritone var2 = BaritoneAPI.getProvider().getBaritoneForPlayer((LocalPlayer)(Object) this);
      if (var2 != null) {
         var2.getGameEventHandler().onPlayerUpdate(new PlayerUpdateEvent(EventState.PRE));
      }
   }

   @Redirect(method = "aiStep", at = @At(value = "FIELD", target = "net/minecraft/world/entity/player/Abilities.mayfly:Z"))
   private boolean isAllowFlying(Abilities var1) {
      IBaritone var2 = BaritoneAPI.getProvider().getBaritoneForPlayer((LocalPlayer)(Object) this);
      return var2 == null ? var1.mayfly : !var2.getPathingBehavior().isPathing() && var1.mayfly;
   }

   @Inject(method = "rideTick", at = @At("HEAD"))
   private void updateRidden(CallbackInfo var1) {
      IBaritone var2 = BaritoneAPI.getProvider().getBaritoneForPlayer((LocalPlayer)(Object) this);
      if (var2 != null) {
         ((LookBehavior)var2.getLookBehavior()).pig();
      }
   }

   @Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;tryToStartFallFlying()Z"))
   private boolean tryToStartFallFlying(LocalPlayer var1) {
      IBaritone var2 = BaritoneAPI.getProvider().getBaritoneForPlayer(var1);
      return var2 != null && var2.getPathingBehavior().isPathing() ? false : var1.tryToStartFallFlying();
   }
}
