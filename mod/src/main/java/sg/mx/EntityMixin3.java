package sg.mx;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.MoveEvent;
import sg.ec.MoveSpeedEvent;

@Mixin(Entity.class)
public abstract class EntityMixin3 {
   @Unique
   private MoveEvent.MotionVector lastMotion;

   @ModifyVariable(method = "move", at = @At("HEAD"), argsOnly = true)
   private Vec3 onMoveStart(Vec3 var1, MoverType var2) {
      Entity var3 = (Entity)(Object) this;
      if (!(var3 instanceof LocalPlayer)) {
         return var1;
      } else if (var2 != MoverType.SELF) {
         return var1;
      } else {
         Vec3 var4 = new Vec3(0.0, var1.y, 0.0);
         Vec3 var5 = ((EntityMixin2)var3).invokeCollide(var4);
         boolean var6 = var1.y < 0.0 && var5.y != var1.y;
         MoveEvent.MotionVector var7 = new MoveEvent.MotionVector(var1.x, var1.y, var1.z);
         MoveEvent var8 = new MoveEvent(var7, var3.position(), var3.getBoundingBox(), var6);
         EventBus.post(var8);
         if (var8.isCancelled()) {
            this.lastMotion = null;
            return Vec3.ZERO;
         } else {
            this.lastMotion = var7;
            return new Vec3(var7.x, var7.y, var7.z);
         }
      }
   }

   @Inject(method = "move", at = @At("RETURN"))
   private void onMoveEnd(MoverType var1, Vec3 var2, CallbackInfo var3) {
      Entity var4 = (Entity)(Object) this;
      if (var4 instanceof LocalPlayer) {
         MoveEvent.MotionVector var5 = this.lastMotion;
         this.lastMotion = null;
         if (var5 != null) {
            EventBus.post(new MoveSpeedEvent(Math.sqrt(var5.x * var5.x + var5.z * var5.z)));
         }
      }
   }
}
