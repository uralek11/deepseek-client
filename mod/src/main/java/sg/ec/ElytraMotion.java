package sg.ec;

import net.minecraft.client.KeyMapping;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

public class ElytraMotion extends Module {
   private boolean braking;
   private static final String MODE = "Режим";
   private static final String ELYTRA_MOTION = "Elytra Motion";
   private Vec3 savedPosition;
   private static final String WORK_DISTANCE = "Дистанция работы";
   private final Stopwatch fireworkTimer;
   private static final String AUTO_FIREWORK = "Авто-фейерверк";
   private Vec3 savedMotion;
   public final NumberSetting workDistance;
   private static final String REALLYWORLD = "Reallyworld";
   private boolean keysReleased;
   private final BooleanSetting autoFirework;
   private static final String BRAKE_NEAR_ELYTRA_TARGET = "Тормозит рядом с медленной целью ауры на элитрах";
   public final ModeSetting mode;

   private void updateBraking(LivingEntity var1) {
      this.braking = var1 != null && var1.distanceTo(mc.player) < this.workDistance.get();
      mc.options.keyUp.setDown(!this.braking);
   }

   public void onTravel(TravelEvent var1) {
      if (this.braking) {
         var1.getMotion(Vec3.ZERO);
      }
   }

   public ElytraMotion() {
      super(ELYTRA_MOTION, BRAKE_NEAR_ELYTRA_TARGET, Category.Movement);
      this.mode = new ModeSetting(MODE, REALLYWORLD, REALLYWORLD, "Старый");
      this.workDistance = new NumberSetting(WORK_DISTANCE, 3.0F, 0.1F, 5.0F, 0.1F);
      this.autoFirework = new BooleanSetting(AUTO_FIREWORK, false);
      this.fireworkTimer = new Stopwatch();
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, TravelEvent.class, this::onTravel);
      this.addSettings(this.mode, this.workDistance, this.autoFirework);
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.player.isFallFlying()) {
         AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
         LivingEntity var3 = var2 != null && var2.isEnabled() ? var2.findTarget() : null;
         if (this.mode.isMode(REALLYWORLD)) {
            this.freezeNearTarget(var2, var3);
         } else {
            this.updateBraking(var3);
         }

         if (this.braking && this.mode.isMode(REALLYWORLD) && this.savedPosition != null) {
            mc.player.setDeltaMovement(Vec3.ZERO);
            mc.player.setPos(this.savedPosition.x, this.savedPosition.y, this.savedPosition.z);
         }

         if (this.autoFirework.get() && var3 != null && this.getSpeed() <= 30.0 && this.fireworkTimer.hasElapsedMs(500L, true)) {
            InteractionHelper.useItemFromInventory(Items.FIREWORK_ROCKET);
         }
      } else {
         this.resetBraking();
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null) {
         mc.player.setNoGravity(false);
         KeyMapping.setAll();
      }

      this.resetBraking();
      super.onDisable();
   }

   private void releaseMovementKeys() {
      if (!this.keysReleased) {
         mc.options.keyUp.setDown(false);
         mc.options.keyDown.setDown(false);
         mc.options.keyLeft.setDown(false);
         mc.options.keyRight.setDown(false);
         this.keysReleased = true;
      }
   }

   private void resetBraking() {
      boolean var1 = this.braking || this.keysReleased;
      this.braking = false;
      this.savedPosition = null;
      this.savedMotion = null;
      this.resetKeysReleased();
      if (var1) {
         KeyMapping.setAll();
      }
   }

   private double getSpeed() {
      double var1 = mc.player.getX() - mc.player.xOld;
      double var3 = mc.player.getY() - mc.player.yOld;
      double var5 = mc.player.getZ() - mc.player.zOld;
      return Math.sqrt(var1 * var1 + var3 * var3 + var5 * var5) * 20.0;
   }

   public boolean isNearTarget(AttackAura var1) {
      LivingEntity var2 = var1 == null ? null : var1.findTarget();
      return var2 != null && var2.distanceTo(mc.player) < this.workDistance.get();
   }

   private void resetKeysReleased() {
      this.keysReleased = false;
   }

   private void freezeNearTarget(AttackAura var1, LivingEntity var2) {
      boolean var3 = var1 != null && (var1.getCurrentSpeed() >= 20.0 || var1.getCurrentSpeed() != var1.getPreviousSpeed() && var1.getCurrentSpeed() == 0.0);
      if (var2 != null && mc.player.distanceTo(var2) <= this.workDistance.get() && !var3) {
         if (!this.braking) {
            this.savedPosition = mc.player.position();
            this.savedMotion = mc.player.getDeltaMovement();
         }

         this.braking = true;
         this.releaseMovementKeys();
      } else {
         if (this.savedMotion != null) {
            mc.player.setDeltaMovement(this.savedMotion.x, 0.0, this.savedMotion.z);
         }

         this.resetBraking();
      }
   }
}
