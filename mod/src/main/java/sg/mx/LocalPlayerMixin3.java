package sg.mx;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.event.events.SprintStateEvent;
import java.util.function.Predicate;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.CloseContainerEvent;
import sg.ec.EntityTraceEvent;
import sg.ec.EventBus;
import sg.ec.LegacySprintState;
import sg.ec.DeepSeekClient;
import sg.ec.MinecraftAccess;
import sg.ec.MovementPacketEvent;
import sg.ec.NoPushEvent;
import sg.ec.NoSlowEvent;
import sg.ec.PlayerTickEvent;
import sg.ec.RayTraceEvent;
import sg.ec.RaycastEvent;
import sg.ec.RotationHandler;
import sg.ec.RotationManager;
import sg.ec.SprintEvent;
import sg.ec.UpdateEvent;
import sg.ec.ViaFabricPlusCompat;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin3 {
   @Unique
   private final LegacySprintState legacySprintState = new LegacySprintState();
   @Unique
   private static RaycastEvent mouseOverEvent;
   @Unique
   private MovementPacketEvent eventMotion;

   @Inject(method = "aiStep", at = @At("HEAD"))
   private void beginLegacySprint(CallbackInfo var1) {
      this.legacySprintState.beginTick(!MinecraftAccess.mc.hasSingleplayerServer() && ViaFabricPlusCompat.isTargetVersionAtMost1_21_4());
   }

   @Inject(method = "aiStep", at = @At("RETURN"))
   private void endLegacySprint(CallbackInfo var1) {
      this.legacySprintState.endTick();
   }

   public boolean deepseek$legacySprintKey(boolean var1) {
      return this.legacySprintState.resolveSprinting(var1, () -> this.resolveSprintState(var1));
   }

   @Inject(method = "raycastHitResult", at = @At("HEAD"))
   private void raycastHitResultHead(float var1, Entity var2, CallbackInfoReturnable<HitResult> var3) {
      RaycastEvent var4 = new RaycastEvent(var2.getEyePosition(var1), var2.getYRot(), var2.getXRot());
      EventBus.post(var4);
      mouseOverEvent = var4;
   }

   @Inject(method = "raycastHitResult", at = @At("TAIL"))
   private void raycastHitResultTail(float var1, Entity var2, CallbackInfoReturnable<HitResult> var3) {
      mouseOverEvent = null;
   }

   @Redirect(
      method = {"raycastHitResult", "pick"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getEyePosition(F)Lnet/minecraft/world/phys/Vec3;")
   )
   private static Vec3 redirectEye(Entity var0, float var1) {
      return mouseOverEvent.setOrigin();
   }

   @Redirect(
      method = {"raycastHitResult", "pick"},
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;getViewVector(F)Lnet/minecraft/world/phys/Vec3;")
   )
   private static Vec3 redirectViewVector(Entity var0, float var1) {
      return var0.calculateViewVector(mouseOverEvent.getPitch(), mouseOverEvent.getYaw());
   }

   @Redirect(method = "pick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;pick(DFZ)Lnet/minecraft/world/phys/HitResult;"))
   private static HitResult redirectEntityPick(Entity var0, double var1, float var3, boolean var4) {
      Vec3 var5 = mouseOverEvent.setOrigin();
      Vec3 var6 = var0.calculateViewVector(mouseOverEvent.getPitch(), mouseOverEvent.getYaw());
      Vec3 var7 = var5.add(var6.scale(var1));
      RayTraceEvent var8 = new RayTraceEvent(var0, var5, var7, Block.OUTLINE, var4 ? Fluid.ANY : Fluid.NONE, null);
      EventBus.post(var8);
      if (var8.getHitResult() != null) {
         return var8.getHitResult();
      } else if (var8.isCancelled()) {
         Vec3 var9 = var8.setEnd();
         return BlockHitResult.miss(var9, Direction.getApproximateNearest((float)var6.x, (float)var6.y, (float)var6.z), BlockPos.containing(var9));
      } else {
         return var0.level().clip(new ClipContext(var8.getStart(), var8.setEnd(), var8.getBlockMode(), var8.getFluidMode(), var0));
      }
   }

   @Redirect(
      method = "pick",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"
      )
   )
   private static EntityHitResult crosshairEntityRayTrace(Entity var0, Vec3 var1, Vec3 var2, AABB var3, Predicate<Entity> var4, double var5) {
      return ProjectileUtil.getEntityHitResult(var0, var1, var2, var3, var1x -> {
         EntityTraceEvent var2x = new EntityTraceEvent(var1x);
         EventBus.post(var2x);
         return !var2x.isCancelled() && var4.test(var1x);
      }, var5);
   }

   @Redirect(method = "applyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getXRot()F"))
   private float applyInputPitch(LocalPlayer var1) {
      RotationHandler var2 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      return var2.isActive() ? var2.resetRotation().y : var1.getXRot();
   }

   @Redirect(method = "applyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getYRot()F"))
   private float applyInputYaw(LocalPlayer var1) {
      RotationHandler var2 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
      return var2.isActive() ? var2.resetRotation().x : var1.getYRot();
   }

   @Inject(method = "tick", at = @At("HEAD"))
   private void tickHook(CallbackInfo var1) {
      EventBus.post(new UpdateEvent());
   }

   @Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
   private void onSendPosition(CallbackInfo var1) {
      LocalPlayer var2 = (LocalPlayer)(Object) this;
      this.eventMotion = new MovementPacketEvent(
         var2.getX(), var2.getY(), var2.getZ(), var2.getYRot(), var2.getXRot(), var2.onGround(), var2.isCrouching(), var2.isSprinting()
      );
      EventBus.post(this.eventMotion);
      if (this.eventMotion.isCancelled()) {
         var1.cancel();
      }
   }

   @Redirect(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getX()D"))
   private double redirectGetX(LocalPlayer var1) {
      return this.eventMotion.getX();
   }

   @Redirect(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getY()D"))
   private double redirectGetY(LocalPlayer var1) {
      return this.eventMotion.getY();
   }

   @Redirect(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getZ()D"))
   private double redirectGetZ(LocalPlayer var1) {
      return this.eventMotion.getZ();
   }

   @Redirect(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getYRot()F"))
   private float redirectGetYaw(LocalPlayer var1) {
      return this.eventMotion.getYaw();
   }

   @Redirect(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;getXRot()F"))
   private float redirectGetPitch(LocalPlayer var1) {
      return this.eventMotion.getPitch();
   }

   @Redirect(method = "sendPosition", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;onGround()Z"))
   private boolean redirectOnGround(LocalPlayer var1) {
      return this.eventMotion.isOnGround();
   }

   @Redirect(method = "canStartSprinting", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isSlowDueToUsingItem()Z"))
   private boolean redirectCanStartSprintIsSlowDueToUsingItem(LocalPlayer var1) {
      NoSlowEvent var2 = new NoSlowEvent();
      EventBus.post(var2);
      return var2.isCancelled() ? false : ((LocalPlayerMixin4)var1).invokeIsSlowDueToUsingItem();
   }

   @Redirect(method = "modifyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;itemUseSpeedMultiplier()F"))
   private float redirectModifyInputItemUseSpeedMultiplier(LocalPlayer var1) {
      NoSlowEvent var2 = new NoSlowEvent();
      EventBus.post(var2);
      return var2.isCancelled() ? 1.0F : ((LocalPlayerMixin4)var1).invokeItemUseSpeedMultiplier();
   }

   @Inject(method = "closeContainer", at = @At("HEAD"), cancellable = true)
   private void onCloseContainer(CallbackInfo var1) {
      LocalPlayer var2 = (LocalPlayer)(Object) this;
      int var3 = var2.containerMenu.containerId;
      CloseContainerEvent var4 = new CloseContainerEvent(var3);
      EventBus.post(var4);
      if (var4.isCancelled()) {
         var1.cancel();
      }
   }

   @Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
   private void onMoveTowardsClosestSpace(double var1, double var3, CallbackInfo var5) {
      NoPushEvent var6 = new NoPushEvent(NoPushEvent.NoPushCause.Block);
      EventBus.post(var6);
      if (var6.isCancelled()) {
         var5.cancel();
      }
   }

   @Redirect(method = "aiStep", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Input;sprint()Z"))
   private boolean redirectSprintKeyState(Input var1) {
      return this.resolveSprintState(var1.sprint());
   }

   @Unique
   private boolean resolveSprintState(boolean var1) {
      LocalPlayer var2 = (LocalPlayer)(Object) this;
      IBaritone var3 = BaritoneAPI.getProvider().getBaritoneForPlayer(var2);
      if (var3 != null) {
         SprintStateEvent var4 = new SprintStateEvent();
         var3.getGameEventHandler().onPlayerSprintState(var4);
         if (var4.getState() != null) {
            var1 = var4.getState();
         } else if (var3 != BaritoneAPI.getProvider().getPrimaryBaritone()) {
            var1 = false;
         }
      }

      SprintEvent var4_2 = new SprintEvent(var1);
      EventBus.post(var4_2);
      return var4_2.isSprinting();
   }

   @Inject(method = "tick", at = @At("TAIL"))
   private void smoothRotationInterpolation(CallbackInfo var1) {
      EventBus.post(new PlayerTickEvent());
      RotationManager var2 = DeepSeekClient.getInstance().getHandlerManager().getRotationManager();
      if (var2.isRotating()) {
         LocalPlayer var3 = (LocalPlayer)(Object) this;
         var3.yRotO = var2.getLastYaw();
         var3.xRotO = var2.getLastPitch();
      }
   }
}
