package sg.mx;

import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.HotbarScrollEvent;
import sg.ec.KeyInputEvent;
import sg.ec.MouseClickEvent;
import sg.ec.MousePressEvent;
import sg.ec.MouseScrollEvent;
import sg.ec.TurnEvent;

@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin {
   @Shadow
   public abstract double xpos();

   @Shadow
   public abstract double ypos();

   @Redirect(method = "onScroll", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Inventory;setSelectedSlot(I)V"))
   private void cancelHotbarScroll(Inventory var1, int var2) {
      HotbarScrollEvent var3 = new HotbarScrollEvent();
      EventBus.post(var3);
      if (!var3.isCancelled()) {
         var1.setSelectedSlot(var2);
      }
   }

   @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
   private void onMouseScroll(long var1, double var3, double var5, CallbackInfo var7) {
      if (var1 == Minecraft.getInstance().getWindow().handle()) {
         MouseScrollEvent var8 = new MouseScrollEvent(var5);
         EventBus.post(var8);
         if (var8.isCancelled()) {
            var7.cancel();
         }
      }
   }

   @Redirect(method = "turnPlayer", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"))
   private void redirectTurn(LocalPlayer var1, double var2, double var4) {
      TurnEvent var6 = new TurnEvent(new Vec2((float)var2, (float)var4));
      EventBus.post(var6);
      if (!var6.isCancelled()) {
         var1.turn(var6.rotation.x, var6.rotation.y);
      }
   }

   @Inject(method = "onButton", at = @At("RETURN"))
   private void onButton(long var1, MouseButtonInfo var3, int var4, CallbackInfo var5) {
      if (var1 == Minecraft.getInstance().getWindow().handle()) {
         int var6 = var3.button();
         int var7 = 1000 + var6;
         if (var4 == 1) {
            EventBus.post(new KeyInputEvent(var7, true, true, false));
            MousePressEvent var8 = new MousePressEvent(var6, (float)this.xpos(), (float)this.ypos());
            EventBus.post(var8);
         } else if (var4 == 0) {
            EventBus.post(new KeyInputEvent(var7, false, false, true));
            MouseClickEvent var8_2 = new MouseClickEvent(var6, this.xpos(), this.ypos());
            EventBus.post(var8_2);
         }
      }
   }
}
