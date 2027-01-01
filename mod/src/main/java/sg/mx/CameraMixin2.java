package sg.mx;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.AspectRatioEvent;
import sg.ec.CameraFlagsEvent;
import sg.ec.CameraSetupEvent;
import sg.ec.CameraZoomEvent;
import sg.ec.EventBus;
import sg.ec.FluidRenderEvent;
import sg.ec.FovEvent;
import sg.ec.DeepSeekClient;
import sg.ec.NoRenderEvent;
import sg.ec.RotationHandler;

@Mixin(Camera.class)
public abstract class CameraMixin2 {
   @Shadow
   private Level level;
   @Unique
   private boolean skipCameraClip;
   @Unique
   private Vec2 freeLook;
   @Unique
   private Vec3 freeCameraPosition;

   @Shadow
   protected abstract void setPosition(Vec3 var1);

   @Inject(method = "alignWithEntity", at = @At("HEAD"))
   private void onAlignWithEntityHead(float var1, CallbackInfo var2) {
      CameraSetupEvent var3 = new CameraSetupEvent();
      EventBus.post(var3);
      this.freeLook = var3.getRotation();
      this.freeCameraPosition = var3.getPosition();
   }

   @Inject(method = "alignWithEntity", at = @At("RETURN"))
   private void onAlignWithEntityReturn(float var1, CallbackInfo var2) {
      if (this.freeCameraPosition != null) {
         this.setPosition(this.freeCameraPosition);
      }
   }

   @Redirect(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewYRot(F)F"))
   private float freeLookYaw(Entity var1, float var2) {
      RotationHandler var3 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      if (var3.isRotating() && var3.isActive()) {
         return var3.isSmoothRotation() ? Mth.lerp(var2, var3.updatePlayerRotation().x, var3.setRotation().x) : var3.resetRotation().x;
      } else {
         return this.freeLook != null ? this.freeLook.x : var1.getViewYRot(var2);
      }
   }

   @Redirect(method = "alignWithEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewXRot(F)F"))
   private float freeLookPitch(Entity var1, float var2) {
      RotationHandler var3 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      if (var3.isRotating() && var3.isActive()) {
         return var3.isSmoothRotation() ? Mth.lerp(var2, var3.updatePlayerRotation().y, var3.setRotation().y) : var3.resetRotation().y;
      } else {
         return this.freeLook != null ? this.freeLook.y : var1.getViewXRot(var2);
      }
   }

   @Inject(method = "getMaxZoom", at = @At("HEAD"))
   private void getMaxZoomHead(float var1, CallbackInfoReturnable<Float> var2) {
      NoRenderEvent var3 = new NoRenderEvent(NoRenderEvent.NoRenderType.CAMERACLIP);
      EventBus.post(var3);
      this.skipCameraClip = var3.isCancelled();
   }

   @Redirect(
      method = "getMaxZoom",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;clip(Lnet/minecraft/world/level/ClipContext;)Lnet/minecraft/world/phys/BlockHitResult;"
      )
   )
   private BlockHitResult clipOrSkip(Level var1, ClipContext var2) {
      if (!this.skipCameraClip) {
         return var1.clip(var2);
      }

      Vec3 var3 = var2.getFrom();
      return BlockHitResult.miss(var3, Direction.NORTH, BlockPos.containing(var3.x, var3.y, var3.z));
   }

   @Inject(method = "getMaxZoom(F)F", at = @At("RETURN"), cancellable = true)
   private void getMaxZoomReturn(float var1, CallbackInfoReturnable<Float> var2) {
      CameraZoomEvent var3 = new CameraZoomEvent(((Float)var2.getReturnValue()).floatValue());
      EventBus.post(var3);
      var2.setReturnValue((float)var3.getZoom());
      this.skipCameraClip = false;
   }

   @Inject(method = "calculateFov", at = @At("RETURN"), cancellable = true)
   private void applyFov(float var1, CallbackInfoReturnable<Float> var2) {
      FovEvent var3 = new FovEvent(var2.getReturnValueF());
      EventBus.post(var3);
      if (!var3.isCancelled()) {
         var2.setReturnValue(var3.getFov());
      }
   }

   @Redirect(method = "tickFov", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/AbstractClientPlayer;getFieldOfViewModifier(ZF)F"))
   private float cancelSlownessFovZoom(AbstractClientPlayer var1, boolean var2, float var3) {
      NoRenderEvent var4 = new NoRenderEvent(NoRenderEvent.NoRenderType.BAD_EFFECTS);
      EventBus.post(var4);
      return var4.isCancelled() && var1.hasEffect(MobEffects.SLOWNESS) && !var1.isUsingItem() && !var1.isScoping()
         ? 1.0F
         : var1.getFieldOfViewModifier(var2, var3);
   }

   @Redirect(method = "update", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;setupPerspective(FFFFF)V"))
   private void applyAspectRatio(Camera var1, float var2, float var3, float var4, float var5, float var6) {
      AspectRatioEvent var7 = new AspectRatioEvent(var5 / var6);
      EventBus.post(var7);
      float var8 = var7.isCancelled() ? var5 / var6 : var7.getAspectRatio();
      this.setupPerspective(var2, var3, var4, var6 * var8, var6);
   }

   @Shadow
   private void setupPerspective(float var1, float var2, float var3, float var4, float var5) {
   }

   @Inject(method = "extractRenderState", at = @At("RETURN"))
   private void applyFreeCameraCulling(CameraRenderState var1, float var2, CallbackInfo var3) {
      Minecraft var4 = Minecraft.getInstance();
      boolean var5 = var4.player != null && var4.player.isSpectator();
      CameraFlagsEvent var6 = new CameraFlagsEvent(var5);
      EventBus.post(var6);
      if (var6.isSmartCullDisabled()) {
         var1.smartCull = false;
      }
   }

   @Inject(method = "getFluidInCamera", at = @At("RETURN"), cancellable = true)
   private void noFluidCameraFog(CallbackInfoReturnable<FogType> var1) {
      FogType var2 = (FogType)var1.getReturnValue();
      if (var2 == FogType.WATER || var2 == FogType.LAVA) {
         Camera var3 = (Camera)(Object) this;
         BlockPos var4 = var3.blockPosition().immutable();
         FluidState var5 = this.level.getFluidState(var4);
         BlockState var6 = this.level.getBlockState(var4);
         if (var2 == FogType.LAVA && !var5.is(FluidTags.LAVA)) {
            var5 = Fluids.LAVA.defaultFluidState();
         }

         FluidRenderEvent var7 = new FluidRenderEvent(var6, var5, var4);
         EventBus.post(var7);
         if (var7.isCancelled()) {
            var1.setReturnValue(FogType.NONE);
         }
      }
   }
}
