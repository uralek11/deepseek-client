package sg.mx;

import net.minecraft.client.Options;
import net.minecraft.client.player.KeyboardInput;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec2;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.MinecraftAccess;
import sg.ec.MovementInputEvent;
import sg.ec.ViaFabricPlusCompat;

@Mixin(KeyboardInput.class)
public abstract class KeyboardInputMixin {
   @Shadow
   @Final
   private Options options;

   @Inject(method = "tick", at = @At("TAIL"))
   private void onTick(CallbackInfo var1) {
      boolean var2 = this.options.keyUp.isDown();
      boolean var3 = this.options.keyDown.isDown();
      boolean var4 = this.options.keyLeft.isDown();
      boolean var5 = this.options.keyRight.isDown();
      boolean var6 = this.options.keyJump.isDown();
      boolean var7 = this.options.keyShift.isDown();
      boolean var8 = this.options.keySprint.isDown();
      float var9 = var2 == var3 ? 0.0F : (var2 ? 1.0F : -1.0F);
      float var10 = var4 == var5 ? 0.0F : (var4 ? 1.0F : -1.0F);
      MovementInputEvent var11 = new MovementInputEvent(var9, var10, var2, var3, var4, var5, var6, var7);
      EventBus.post(var11);
      float var12 = var11.getForwardImpulse();
      float var13 = var11.getStrafeImpulse();
      ClientInputMixin var14 = (ClientInputMixin)(Object) this;
      var14.setKeyPresses(new Input(var12 > 0.0F, var12 < 0.0F, var13 > 0.0F, var13 < 0.0F, var11.isJumpPressed(), var11.isSneakPressed(), var8));
      Vec2 var15 = new Vec2(var13, var12);
      boolean var16 = !MinecraftAccess.mc.hasSingleplayerServer() && ViaFabricPlusCompat.isTargetVersionAtMost1_21_4();
      var14.setMoveVector(ViaFabricPlusCompat.findMethod(var15, var16));
   }
}
