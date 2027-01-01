package sg.mx;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.EntityDeathEvent;
import sg.ec.EntityTravelEvent;
import sg.ec.EntityUseItemEvent;
import sg.ec.EventBus;
import sg.ec.JumpEvent;
import sg.ec.LandingEvent;
import sg.ec.NoPushEvent;
import sg.ec.SwingDurationEvent;
import sg.ec.TravelEvent;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin2 {
   @Shadow
   protected ItemStack useItem;
   @Shadow
   @Final
   private static EntityDataAccessor<Byte> DATA_LIVING_ENTITY_FLAGS;
   @Unique
   private long useStartTick = -1L;
   @Unique
   private ItemStack useStartStack = ItemStack.EMPTY;
   private static final float DEG_TO_RAD = (float) (Math.PI / 180.0);

   @Shadow
   public abstract boolean isUsingItem();

   @Shadow
   public abstract InteractionHand getUsedItemHand();

   @Inject(
      method = "die",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getKillCredit()Lnet/minecraft/world/entity/LivingEntity;")
   )
   private void entityKilled(DamageSource var1, CallbackInfo var2) {
      LivingEntity var3 = (LivingEntity)(Object) this;
      Entity var4 = var1.getEntity();
      LivingEntity var5 = var3.getKillCredit();
      EventBus.post(new EntityDeathEvent(var3, var4, var5));
   }

   @Inject(method = "travel", at = @At("HEAD"), cancellable = true)
   private void travel(Vec3 var1, CallbackInfo var2) {
      LivingEntity var3 = (LivingEntity)(Object) this;
      if (var3 instanceof LocalPlayer) {
         EntityTravelEvent var4 = new EntityTravelEvent(var3);
         EventBus.post(var4);
         if (var4.isCancelled()) {
            var3.calculateEntityAnimation(false);
            var2.cancel();
         }
      }
   }

   @Inject(method = "isPushable", at = @At("HEAD"), cancellable = true)
   private void noPushPlayer(CallbackInfoReturnable<Boolean> var1) {
      LivingEntity var2 = (LivingEntity)(Object) this;
      if (var2 instanceof LocalPlayer) {
         NoPushEvent var3 = new NoPushEvent(NoPushEvent.NoPushCause.Player);
         EventBus.post(var3);
         if (var3.isCancelled()) {
            var1.setReturnValue(false);
         }
      }
   }

   @Inject(method = "jumpFromGround", at = @At("HEAD"))
   private void jumpFromGround(CallbackInfo var1) {
      LivingEntity var2 = (LivingEntity)(Object) this;
      if (var2 instanceof LocalPlayer) {
         JumpEvent var3 = new JumpEvent();
         EventBus.post(var3);
      }
   }

   @Inject(method = "getCurrentSwingDuration", at = @At("HEAD"), cancellable = true)
   private void swingSpeed(CallbackInfoReturnable<Integer> var1) {
      LivingEntity var2 = (LivingEntity)(Object) this;
      ItemStack var3 = var2.getItemInHand(InteractionHand.MAIN_HAND);
      int var4 = var3.getSwingAnimation().duration();
      InteractionHand var5 = var2.swingingArm != null ? var2.swingingArm : InteractionHand.MAIN_HAND;
      SwingDurationEvent var6 = new SwingDurationEvent(var4, var5);
      EventBus.post(var6);
      if (var6.isCancelled() && var2 instanceof LocalPlayer) {
         var1.setReturnValue(var6.getDuration());
      }
   }

   @Inject(method = "travelInAir", at = @At("TAIL"))
   private void onTravelMidAir(Vec3 var1, CallbackInfo var2) {
      LivingEntity var3 = (LivingEntity)(Object) this;
      if (var3 instanceof LocalPlayer) {
         double var4 = var3.getDeltaMovement().y;
         Vec3 var6 = new Vec3(0.0, var4, 0.0);
         Vec3 var7 = ((EntityMixin2)var3).invokeCollide(var6);
         boolean var8 = var4 < 0.0 && var7.y != var4;
         EventBus.post(new LandingEvent(var8));
      }
   }

   @Inject(method = "onSyncedDataUpdated", at = @At("HEAD"))
   private void onSyncedDataUpdated(EntityDataAccessor<?> var1, CallbackInfo var2) {
      if (DATA_LIVING_ENTITY_FLAGS.equals(var1)) {
         LivingEntity var3 = (LivingEntity)(Object) this;
         if (!(var3 instanceof LocalPlayer)) {
            boolean var4 = this.isUsingItem();
            if (var4 && this.useStartTick < 0L) {
               this.useStartTick = var3.level().getGameTime();
               InteractionHand var5 = this.getUsedItemHand();
               this.useStartStack = var3.getItemInHand(var5).copy();
            } else if (!var4 && this.useStartTick >= 0L) {
               long var5_2 = var3.level().getGameTime() - this.useStartTick;
               int var7 = this.useStartStack.getUseDuration(var3);
               if (var7 > 0 && var5_2 >= var7 - 5) {
                  EventBus.post(new EntityUseItemEvent(var3, this.useStartStack.copy()));
               }

               this.useStartTick = -1L;
               this.useStartStack = ItemStack.EMPTY;
            }
         }
      }
   }

   @Redirect(
      method = "travelFallFlying",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(Lnet/minecraft/world/phys/Vec3;)V")
   )
   private void elytraFlying(LivingEntity var1, Vec3 var2) {
      if (!(var1 instanceof LocalPlayer)) {
         var1.setDeltaMovement(var2);
      } else {
         Vec3 var3 = var1.getDeltaMovement();
         Vec3 var4 = var1.getLookAngle();
         float var5 = var1.getXRot();
         float var6 = var1.getYRot();
         double var7 = ((LivingEntityMixin3)var1).invokeGetEffectiveGravity();
         TravelEvent var9 = new TravelEvent(var2, var3, var4, var5, var6, var7);
         EventBus.post(var9);
         if (!var9.isCancelled()) {
            if (var9.setLookAngle() == var4
               && var9.getPitch() == var5
               && var9.getGravity() == var7
               && var9.getGravityFactor() == 0.75
               && var9.getDescentPullFactor() == -0.1
               && var9.getLiftFactor() == 0.04
               && var9.getLiftVerticalFactor() == 3.2
               && var9.getHorizontalDrag() == 0.1
               && var9.getMotionScaleX() == 0.99
               && var9.getMotionScaleY() == 0.98
               && var9.getMotionScaleZ() == 0.99) {
               var1.setDeltaMovement(var9.getMotion());
            } else {
               var1.setDeltaMovement(computeElytraMotion(var9, var3));
            }
         }
      }
   }

   @Unique
   private static Vec3 computeElytraMotion(TravelEvent var0, Vec3 var1) {
      Vec3 var2 = var0.setLookAngle();
      float var3 = var0.getPitch() * DEG_TO_RAD;
      double var4 = Math.sqrt(var2.x * var2.x + var2.z * var2.z);
      double var6 = var1.horizontalDistance();
      double var8 = var0.getGravity();
      double var10 = Mth.square(Math.cos(var3));
      var1 = var1.add(0.0, var8 * (-1.0 + var10 * var0.getGravityFactor()), 0.0);
      if (var1.y < 0.0 && var4 > 0.0) {
         double var12 = var1.y * var0.getDescentPullFactor() * var10;
         var1 = var1.add(var2.x * var12 / var4, var12, var2.z * var12 / var4);
      }

      if (var3 < 0.0F && var4 > 0.0) {
         double var12 = var6 * -Mth.sin(var3) * var0.getLiftFactor();
         var1 = var1.add(-var2.x * var12 / var4, var12 * var0.getLiftVerticalFactor(), -var2.z * var12 / var4);
      }

      if (var4 > 0.0) {
         var1 = var1.add((var2.x / var4 * var6 - var1.x) * var0.getHorizontalDrag(), 0.0, (var2.z / var4 * var6 - var1.z) * var0.getHorizontalDrag());
      }

      return var1.multiply(var0.getMotionScaleX(), var0.getMotionScaleY(), var0.getMotionScaleZ());
   }
}
