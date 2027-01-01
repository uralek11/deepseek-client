package sg.ec;

import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundExplodePacket;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;

public class DamageTracker implements MinecraftAccess {
   private boolean damageBoostActive;
   private boolean externalDamage;
   private final Stopwatch damageStopwatch = new Stopwatch();

   public boolean isExternalDamage() {
      return this.externalDamage;
   }

   public void reset() {
      this.damageBoostActive = false;
      this.externalDamage = false;
      this.damageStopwatch.reset();
   }

   private boolean hasDebuff() {
      return mc.player.hasEffect(MobEffects.POISON) || mc.player.hasEffect(MobEffects.WITHER) || mc.player.hasEffect(MobEffects.INSTANT_DAMAGE);
   }

   public Stopwatch getDamageStopwatch() {
      return this.damageStopwatch;
   }

   public boolean tickDamageBoost(long var1) {
      if (this.damageBoostActive) {
         if (this.damageStopwatch.hasElapsed(var1)) {
            this.damageBoostActive = false;
            this.damageStopwatch.reset();
            return true;
         }
      } else {
         this.damageStopwatch.reset();
      }

      return false;
   }

   public void onPacket(PacketDirectionEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (var1.getPacket() instanceof ClientboundExplodePacket) {
            this.damageBoostActive = false;
            this.externalDamage = true;
            this.damageStopwatch.reset();
         } else if (var1.getPacket() instanceof ClientboundDamageEventPacket var2_2 && var2_2.entityId() == mc.player.getId()) {
            DamageSource var3 = var2_2.getSource(mc.level);
            boolean var4 = var3.is(DamageTypeTags.IS_FALL)
               || var3.is(DamageTypeTags.IS_PROJECTILE)
               || var3.is(DamageTypeTags.IS_EXPLOSION)
               || var3.is(DamageTypes.ENDER_PEARL)
               || var3.is(DamageTypes.IN_WALL);
            this.damageBoostActive = !var4 && !this.hasDebuff();
            this.externalDamage = var4;
            this.damageStopwatch.reset();
         } else {
            if (var1.getPacket() instanceof ClientboundEntityEventPacket var2 && var2.getEventId() == 2 && var2.getEntity(mc.level) == mc.player) {
               if (this.externalDamage) {
                  this.externalDamage = false;
                  return;
               }

               if (this.hasDebuff()) {
                  return;
               }

               this.damageBoostActive = true;
               this.damageStopwatch.reset();
            }
         }
      }
   }

   public boolean isDamageBoostActive() {
      return this.damageBoostActive;
   }
}
