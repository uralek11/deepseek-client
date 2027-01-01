package sg.ec;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class RayTraceEvent extends CancellableEvent {
   private Fluid fluid;
   private Vec3 startVec;
   private Vec3 endVec;
   private Entity entity;
   private HitResult hitResult;
   private Block blockMode;

   public Block getBlockMode() {
      return this.blockMode;
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof RayTraceEvent;
   }

   public void setEnd(Vec3 var1) {
      this.endVec = var1;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof RayTraceEvent var2)) {
         return false;
      } else {
         if (!var2.canEqual(this)) {
            return false;
         }

         Object var3 = this.getEntity();
         Object var4 = var2.getEntity();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getStart();
            Object var6 = var2.getStart();
            if (var5 == null ? var6 == null : var5.equals(var6)) {
               Object var7 = this.setEnd();
               Object var8 = var2.setEnd();
               if (var7 == null ? var8 == null : var7.equals(var8)) {
                  Object var9 = this.getBlockMode();
                  Object var10 = var2.getBlockMode();
                  if (var9 == null ? var10 == null : var9.equals(var10)) {
                     Object var11 = this.getFluidMode();
                     Object var12 = var2.getFluidMode();
                     if (var11 == null ? var12 == null : var11.equals(var12)) {
                        Object var13 = this.getHitResult();
                        Object var14 = var2.getHitResult();
                        return var13 == null ? var14 == null : var13.equals(var14);
                     } else {
                        return false;
                     }
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   public RayTraceEvent(Entity var1, Vec3 var2, Vec3 var3, Block var4, Fluid var5, HitResult var6) {
      this.entity = var1;
      this.startVec = var2;
      this.endVec = var3;
      this.blockMode = var4;
      this.fluid = var5;
      this.hitResult = var6;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getEntity();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getStart();
      var2 = var2 * 59 + (var4 == null ? 43 : var4.hashCode());
      Object var5 = this.setEnd();
      var2 = var2 * 59 + (var5 == null ? 43 : var5.hashCode());
      Object var6 = this.getBlockMode();
      var2 = var2 * 59 + (var6 == null ? 43 : var6.hashCode());
      Object var7 = this.getFluidMode();
      var2 = var2 * 59 + (var7 == null ? 43 : var7.hashCode());
      Object var8 = this.getHitResult();
      return var2 * 59 + (var8 == null ? 43 : var8.hashCode());
   }

   public Vec3 setEnd() {
      return this.endVec;
   }

   public Entity getEntity() {
      return this.entity;
   }

   public Vec3 getStart() {
      return this.startVec;
   }

   public void setFluidMode(Fluid var1) {
      this.fluid = var1;
   }

   @Override
   public String toString() {
      return "EventBlockRaytrace(entity="
         + this.getEntity()
         + ", start="
         + this.getStart()
         + ", end="
         + this.setEnd()
         + ", blockMode="
         + this.getBlockMode()
         + ", fluidMode="
         + this.getFluidMode()
         + ", result="
         + this.getHitResult()
         + ")";
   }

   public void getStart(Vec3 var1) {
      this.startVec = var1;
   }

   public void setFluidMode(HitResult var1) {
      this.hitResult = var1;
   }

   public Fluid getFluidMode() {
      return this.fluid;
   }

   public void setEntity(Entity var1) {
      this.entity = var1;
   }

   public HitResult getHitResult() {
      return this.hitResult;
   }

   public void setFluidMode(Block var1) {
      this.blockMode = var1;
   }
}
