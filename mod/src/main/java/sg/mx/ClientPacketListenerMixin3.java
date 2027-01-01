package sg.mx;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.AbstractThrownPotion;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EffectAppliedEvent;
import sg.ec.EventBus;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin3 {
   private static final int LEVEL_EVENT_SPLASH_POTION = 2002;
   private static final int LEVEL_EVENT_INSTANT_SPLASH_POTION = 2007;
   @Shadow
   private ClientLevel level;
   private static final double MAX_DISTANCE_SQR = Double.MAX_VALUE;

   @Inject(method = "handleLevelEvent", at = @At("HEAD"))
   private void onSplashPotion(ClientboundLevelEventPacket var1, CallbackInfo var2) {
      int var3 = var1.getType();
      if (var3 == 2002 || var3 == 2007) {
         if (this.level != null) {
            if (Minecraft.getInstance().isSameThread()) {
               BlockPos var4 = var1.getPos();
               AABB var5 = AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(var4)).inflate(3.0);
               AbstractThrownPotion var6 = null;
               double var7 = MAX_DISTANCE_SQR;
               double var9 = var4.getX() + 0.5;
               double var11 = var4.getY() + 0.5;
               double var13 = var4.getZ() + 0.5;

               for (AbstractThrownPotion var16 : this.level.getEntitiesOfClass(AbstractThrownPotion.class, var5)) {
                  double var17 = var16.distanceToSqr(var9, var11, var13);
                  if (var17 < var7) {
                     var7 = var17;
                     var6 = var16;
                  }
               }

               if (var6 != null) {
                  ItemStack var15 = var6.getItem();
                  PotionContents var16_2 = (PotionContents)var15.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
                  if (!var16_2.is(Potions.WATER) && var16_2.hasEffects()) {
                     List<MobEffectInstance> var17_2 = new ArrayList<>();
                     var16_2.getAllEffects().forEach(var17_2::add);
                     if (!var17_2.isEmpty()) {
                        AABB var18 = var6.getBoundingBox().inflate(4.0, 2.0, 4.0);

                        for (LivingEntity var20 : this.level.getEntitiesOfClass(LivingEntity.class, var18)) {
                           if (var20.isAffectedByPotions()) {
                              double var21 = var6.distanceToSqr(var20);
                              if (!(var21 >= 16.0)) {
                                 double var23 = 1.0 - Math.sqrt(var21) / 4.0;
                                 EventBus.post(new EffectAppliedEvent(var20, var15, var23, var17_2));
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
