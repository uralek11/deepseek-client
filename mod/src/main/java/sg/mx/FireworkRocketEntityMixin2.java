package sg.mx;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import sg.ec.EventBus;
import sg.ec.FireworkBoostEvent;
import sg.ec.LookEvent;

@Mixin(FireworkRocketEntity.class)
public class FireworkRocketEntityMixin2 {
   @Shadow
   @Nullable
   private LivingEntity attachedToEntity;
   @Unique
   private Vec3 rotation;

   @ModifyExpressionValue(
      method = "tick",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;")
   )
   private Vec3 captureRotation(Vec3 var1) {
      Minecraft var2 = Minecraft.getInstance();
      if (this.attachedToEntity != null && this.attachedToEntity == var2.player) {
         LookEvent var3 = new LookEvent(this.attachedToEntity.getYRot(), this.attachedToEntity.getXRot());
         EventBus.post(var3);
         this.rotation = Vec3.directionFromRotation(var3.getPitch(), var3.getYaw());
      } else {
         this.rotation = var1;
      }

      return this.rotation;
   }

   @Redirect(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;add(DDD)Lnet/minecraft/world/phys/Vec3;", ordinal = 0))
   private Vec3 redirectBoost(Vec3 var1, double var2, double var4, double var6) {
      if (this.rotation == null) {
         return var1.add(var2, var4, var6);
      } else {
         Minecraft var8 = Minecraft.getInstance();
         if (var8.player != null && var8.player.isFallFlying() && this.attachedToEntity == var8.player) {
            FireworkBoostEvent var9 = new FireworkBoostEvent(this.rotation, var1, new Vec3(1.5, 1.5, 1.5));
            EventBus.post(var9);
            Vec3 var10 = var9.setVelocity();
            return addBoost(var9.getVelocity(), var9.getRotation(), var10.x, var10.y, var10.z);
         } else {
            return addBoost(var1, this.rotation, 1.5, 1.5, 1.5);
         }
      }
   }

   @Unique
   private static Vec3 addBoost(Vec3 var0, Vec3 var1, double var2, double var4, double var6) {
      return var0.add(
         var1.x * 0.1 + (var1.x * var2 - var0.x) * 0.5, var1.y * 0.1 + (var1.y * var4 - var0.y) * 0.5, var1.z * 0.1 + (var1.z * var6 - var0.z) * 0.5
      );
   }
}
