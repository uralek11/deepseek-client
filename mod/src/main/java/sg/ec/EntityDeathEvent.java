package sg.ec;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.jspecify.annotations.Nullable;

public class EntityDeathEvent extends Event {
   private final @Nullable Entity killer;
   private final @Nullable LivingEntity killCredit;
   private final LivingEntity entity;

   public @Nullable Entity getKiller() {
      return this.killer;
   }

   public EntityDeathEvent(LivingEntity var1, @Nullable Entity var2, @Nullable LivingEntity var3) {
      this.entity = var1;
      this.killer = var2;
      this.killCredit = var3;
   }

   public LivingEntity getEntity() {
      return this.entity;
   }

   public @Nullable LivingEntity getKillCredit() {
      return this.killCredit;
   }
}
