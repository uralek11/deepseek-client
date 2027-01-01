package sg.mx;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.debug.EntityHitboxDebugRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import sg.ec.EntityHitboxEvent;
import sg.ec.EventBus;

@Mixin(EntityHitboxDebugRenderer.class)
public class EntityHitboxDebugRendererMixin {
   @Redirect(
      method = "showHitboxes(Lnet/minecraft/world/entity/Entity;FZ)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;move(Lnet/minecraft/world/phys/Vec3;)Lnet/minecraft/world/phys/AABB;", ordinal = 0)
   )
   private AABB expandMainDebugHitbox(AABB var1, Vec3 var2, @Local Entity var3) {
      AABB var4 = var1.move(var2);
      EntityHitboxEvent var5 = new EntityHitboxEvent(var3, var4, 0.0F);
      EventBus.post(var5);
      return var4.inflate(var5.getExpansion());
   }
}
