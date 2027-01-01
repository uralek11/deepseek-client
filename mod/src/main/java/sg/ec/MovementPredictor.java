package sg.ec;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.effect.MobEffects;

public class MovementPredictor implements MinecraftAccess {
   private int airTicks;
   private int tickCounter;
   private boolean airborne;
   private double friction;
   private double predictedSpeed;
   private boolean notSprinting;

   private float getBaseSpeed(LocalPlayer var1) {
      boolean var2 = var1.isSprinting();
      var1.setSprinting(false);
      float var3 = var1.getSpeed() * 1.3F;
      var1.setSprinting(var2);
      return var3;
   }

   public double getFriction() {
      return this.friction;
   }

   public void scaleByFriction(double var1) {
      this.predictedSpeed = var1 * this.friction;
   }

   public void setAirborne(boolean var1) {
      this.airborne = var1;
   }

   public int getAirTicks() {
      return this.airTicks;
   }

   public void setPredictedSpeed(double var1) {
      this.predictedSpeed = var1;
   }

   public double getPredictedSpeed() {
      return this.predictedSpeed;
   }

   public void setAirTicks(int var1) {
      this.airTicks = var1;
   }

   public boolean isNotSprinting() {
      return this.notSprinting;
   }

   public int getTickCounter() {
      return this.tickCounter;
   }

   public void getPredictedSpeed(boolean var1) {
      this.notSprinting = var1;
   }

   private float getBaseSpeed(LocalPlayer var1, MoveEvent var2) {
      BlockPos var3 = BlockPos.containing(var2.getPosition().x, var2.getBoundingBox().minY - 1.0, var2.getPosition().z);
      return var1.level().getBlockState(var3).getBlock().getFriction() * 0.91F;
   }

   public void setFriction(double var1) {
      this.friction = var1;
   }

   public double getBaseSpeed(MoveEvent var1, float var2) {
      LocalPlayer var3 = mc.player;
      if (var3 == null) {
         return 0.0;
      }

      boolean var4 = var3.onGround();
      boolean var5 = var1.isOnGround();
      boolean var6 = var1.getMotion().y > 0.0;
      float var7 = this.getBaseSpeed(var3);
      float var8 = this.getBaseSpeed(var3, var1);
      float var9 = var3.hasEffect(MobEffects.JUMP_BOOST) && var3.isUsingItem() ? 0.88F : 0.91F;
      float var10 = var4 ? var8 : var9;
      float var11 = 0.16277136F / (var10 * var10 * var10);
      float var12;
      if (var4) {
         var12 = var7 * var11;
         if (var6) {
            var12 += 0.2F;
         }
      } else {
         var12 = var2;
      }

      double var13 = this.predictedSpeed + var12;
      double var15 = var3.hasEffect(MobEffects.JUMP_BOOST) && var3.isUsingItem() ? 0.3 : 0.019;
      double var17 = this.tickCounter++ % 2 == 0 ? 0.001 : 0.002;
      if (this.airTicks > 3) {
         var13 = -var15;
      } else {
         var13 = Math.max(0.25, var13) - var17;
      }

      this.friction = var10;
      if (!var5 && !var4) {
         this.airborne = true;
      }

      if (!var4 && !var5) {
         this.notSprinting = !var3.isSprinting();
      }

      if (var5 && var4) {
         this.notSprinting = false;
      }

      return var13;
   }

   public boolean isAirborne() {
      return this.airborne;
   }

   public void getFriction(int var1) {
      this.tickCounter = var1;
   }
}
