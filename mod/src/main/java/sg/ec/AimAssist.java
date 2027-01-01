package sg.ec;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class AimAssist extends Module {
   private int targetEntityId;
   private double yawRemainder;
   private static final String SMOOTH_AIM_TO_TARGET = "Плавно доводит мышь к последней атакованной цели";
   private final NumberSetting textFov = new NumberSetting("FOV", 180.0F, 1.0F, 180.0F, 1.0F);
   private final NumberSetting speed;
   private final NumberSetting distance;
   private double pitchRemainder;
   private long lastUpdateNanos;
   private static final String SPEED = "Скорость";
   private static final String DISTANCE = "Дистанция";
   private static final String AIM_ASSIST = "Aim Assist";

   private boolean isValidTarget(Entity var1) {
      if (!(var1 instanceof LivingEntity var2 && var1 != mc.player && !(var1 instanceof ArmorStand) && var2.isAlive())) {
         return false;
      } else if (!(var1 instanceof Player var3)) {
         return true;
      } else {
         if (DeepSeekClient.getInstance().getFriendManager().isFriend(var3.getName().getString())) {
            return false;
         }

         AntiBot var4 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AntiBot.class);
         return var4 == null || !var4.isEnabled() || !var4.isBot(var3);
      }
   }

   public AimAssist() {
      super(AIM_ASSIST, SMOOTH_AIM_TO_TARGET, Category.Combat);
      this.distance = new NumberSetting(DISTANCE, 4.0F, 0.1F, 10.0F, 0.1F);
      this.speed = new NumberSetting(SPEED, 4.0F, 0.1F, 10.0F, 0.1F);
      this.targetEntityId = -1;
      EventBus.subscribe(this, AttackEvent.class, this::onAttack, 4);
      EventBus.subscribe(this, TurnEvent.class, this::onTurn, 0);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.textFov, this.distance, this.speed);
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.resetTarget();
   }

   private void resetTarget() {
      this.targetEntityId = -1;
      this.resetRotation();
   }

   public void onTurn(TurnEvent var1) {
      if (mc.player != null && mc.level != null && mc.gui.screen() == null && !this.getRotationManager().isRotating()) {
         Entity var2 = this.targetEntityId == -1 ? null : mc.level.getEntity(this.targetEntityId);
         if (!this.isValidTarget(var2)) {
            this.resetTarget();
         } else {
            LivingEntity var3 = (LivingEntity)var2;
            Angle var4 = Angle.lerpVector();
            Vec3 var5 = mc.player.getEyePosition(1.0F);
            Vec3 var6 = onTurn(var3, var5);
            if (!(var5.distanceTo(var6) > this.distance.get().floatValue()) && VisibilityUtil.hasLineOfSight(var3)) {
               Angle var7 = Angle.fromVector(var6.subtract(var5));
               float var8 = Mth.wrapDegrees(var7.getYaw() - var4.getYaw());
               float var9 = var7.getPitch() - var4.getPitch();
               double var10 = Math.hypot(var8, var9);
               if (!(var10 > this.textFov.get().floatValue()) && !(var10 < 1.0)) {
                  double var12 = var1.rotation.x;
                  double var14 = var1.rotation.y;
                  if (var12 == 0.0 && var14 == 0.0 && var10 > 5.0) {
                     this.resetRotation();
                  } else {
                     long var16 = System.nanoTime();
                     double var18 = this.lastUpdateNanos == 0L ? 0.008333333333333333 : Mth.clamp((var16 - this.lastUpdateNanos) / 1.0E9, 0.0, 0.05);
                     this.lastUpdateNanos = var16;
                     double var20 = var18 / 0.008333333333333333;
                     double var22 = Math.max(0.5, Math.min(var10, 10.0) * 0.1);
                     double var24 = this.speed.get().floatValue() * var22 * var20 * 0.15F;
                     this.yawRemainder = this.yawRemainder + Math.copySign(Math.min(var24, Math.abs(var8)), var8) / 0.15F;
                     this.pitchRemainder = this.pitchRemainder + Math.copySign(Math.min(var24, Math.abs(var9)), var9) / 0.15F;
                     long var26 = Math.round(this.yawRemainder);
                     long var28 = Math.round(this.pitchRemainder);
                     this.yawRemainder -= var26;
                     this.pitchRemainder -= var28;
                     var1.rotation = new Vec2((float)(var12 + var26), (float)(var14 + var28));
                  }
               } else {
                  this.resetRotation();
               }
            } else {
               this.resetRotation();
            }
         }
      } else {
         this.resetRotation();
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.targetEntityId != -1 && mc.level != null) {
         if (!this.isValidTarget(mc.level.getEntity(this.targetEntityId))) {
            this.resetTarget();
         }
      }
   }

   private static Vec3 onTurn(LivingEntity var0, Vec3 var1) {
      AABB var2 = var0.getBoundingBox();
      double var3 = Math.min(0.1, var2.getXsize() * 0.2);
      double var5 = Math.min(0.1, var2.getZsize() * 0.2);
      return new Vec3(
         Mth.clamp(var1.x, var2.minX + var3, var2.maxX - var3), Mth.lerp(0.55, var2.minY, var2.maxY), Mth.clamp(var1.z, var2.minZ + var5, var2.maxZ - var5)
      );
   }

   @Override
   public void onDisable() {
      this.resetTarget();
      super.onDisable();
   }

   public void onAttack(AttackEvent var1) {
      if (!var1.isCancelled() && this.isValidTarget(var1.getTarget())) {
         this.targetEntityId = var1.getTarget().getId();
         this.resetRotation();
      }
   }

   private void resetRotation() {
      this.lastUpdateNanos = 0L;
      this.yawRemainder = 0.0;
      this.pitchRemainder = 0.0;
   }
}
