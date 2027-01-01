package sg.ec;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import org.jspecify.annotations.Nullable;

public class ProjectileSpawnEvent extends Event {
   private @Nullable Entity shooter;
   private AbstractArrow abstractArrow;

   public void setProjectile(AbstractArrow var1) {
      this.abstractArrow = var1;
   }

   @Override
   public int hashCode() {
      int var1 = 59;
      int var2 = 1;
      Object var3 = this.getProjectile();
      var2 = var2 * 59 + (var3 == null ? 43 : var3.hashCode());
      Object var4 = this.getShooter();
      return var2 * 59 + (var4 == null ? 43 : var4.hashCode());
   }

   @Override
   public String toString() {
      return "EventArrowAdd(arrow=" + this.getProjectile() + ", owner=" + this.getShooter() + ")";
   }

   public ProjectileSpawnEvent(AbstractArrow var1, @Nullable Entity var2) {
      this.abstractArrow = var1;
      this.shooter = var2;
   }

   @Override
   public boolean equals(Object var1) {
      if (var1 == this) {
         return true;
      } else if (!(var1 instanceof ProjectileSpawnEvent var2)) {
         return false;
      } else if (!var2.canEqual(this)) {
         return false;
      } else {
         Object var3 = this.getProjectile();
         Object var4 = var2.getProjectile();
         if (var3 == null ? var4 == null : var3.equals(var4)) {
            Object var5 = this.getShooter();
            Object var6 = var2.getShooter();
            return var5 == null ? var6 == null : var5.equals(var6);
         } else {
            return false;
         }
      }
   }

   protected boolean canEqual(Object var1) {
      return var1 instanceof ProjectileSpawnEvent;
   }

   public @Nullable Entity getShooter() {
      return this.shooter;
   }

   public void setShooter(@Nullable Entity var1) {
      this.shooter = var1;
   }

   public AbstractArrow getProjectile() {
      return this.abstractArrow;
   }
}
