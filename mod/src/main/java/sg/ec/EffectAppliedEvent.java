package sg.ec;

import java.util.List;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class EffectAppliedEvent extends CancellableEvent {
   private final LivingEntity entity;
   private final double factor;
   private final List<MobEffectInstance> effects;
   private final ItemStack stack;

   public EffectAppliedEvent(LivingEntity var1, ItemStack var2, double var3, List<MobEffectInstance> var5) {
      this.entity = var1;
      this.stack = var2;
      this.factor = var3;
      this.effects = var5;
   }

   public LivingEntity getEntity() {
      return this.entity;
   }

   public ItemStack getStack() {
      return this.stack;
   }

   public double getFactor() {
      return this.factor;
   }

   public List<MobEffectInstance> getEffects() {
      return this.effects;
   }
}
