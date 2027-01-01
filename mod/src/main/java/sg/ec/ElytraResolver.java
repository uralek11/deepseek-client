package sg.ec;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class ElytraResolver extends Module {
   public final NumberSetting takeoffDistance;
   private static final String SIDEWAYS = "В сторону";
   private static final String ELYTRA_ROTATION_DISTANCE_DESCRIPTION = "Долет и отлет для элитра-ротки";
   private LivingEntity target;
   public final ModeSetting takeoffMode;
   private static final String ATTACK_DISTANCE = "Дистанция атаки";
   private static final String TAKEOFF_ANGLE = "Угол отлёта";
   private static final String TAKEOFF_MODE = "Режим отлета";
   private static final String ELYTRA_RESOLVER = "Elytra Resolver";
   private ElytraResolver.TakeoffPhase state;
   public final NumberSetting takeoffAngle;
   public final BooleanSetting alternateSides;
   private boolean flag;
   private Vec3 takeoffDirection;
   private Vec3 targetPoint;
   private static final String GRIM = "Grim";
   private long phaseStartTime;
   private static final String DIAGONAL = "Диагональ";
   private static final String TAKEOFF_DISTANCE = "Дистанция отлёта";
   private static final String ALTERNATE_SIDES = "Чередовать стороны";
   public final NumberSetting attackDistance;
   private String previousRotationMode;

   public boolean isRetreating() {
      return this.state == ElytraResolver.TakeoffPhase.RETREATING;
   }

   public NumberSetting getTakeoffDistance() {
      return this.takeoffDistance;
   }

   @Override
   public void onEnable() {
      this.resetState();
      AttackAura var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      if (var1 != null) {
         this.previousRotationMode = var1.getRotation().get();
         var1.getRotation().setValue(GRIM);
      }

      super.onEnable();
   }

   public ElytraResolver() {
      super(ELYTRA_RESOLVER, ELYTRA_ROTATION_DISTANCE_DESCRIPTION, Category.Movement);
      this.attackDistance = new NumberSetting(ATTACK_DISTANCE, 3.0F, 2.0F, 4.5F, 0.1F);
      this.takeoffDistance = new NumberSetting(TAKEOFF_DISTANCE, 8.0F, 5.0F, 12.0F, 0.5F);
      this.takeoffAngle = new NumberSetting(TAKEOFF_ANGLE, 50.0F, 20.0F, 90.0F, 5.0F);
      this.takeoffMode = new ModeSetting(TAKEOFF_MODE, SIDEWAYS, SIDEWAYS, "Вверх", DIAGONAL);
      this.alternateSides = new BooleanSetting(ALTERNATE_SIDES, true);
      this.state = ElytraResolver.TakeoffPhase.APPROACHING;
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.attackDistance, this.takeoffDistance, this.takeoffAngle, this.takeoffMode, this.alternateSides);
   }

   public Vec3 getTakeoffDirection() {
      return this.takeoffDirection;
   }

   public Vec3 getEntityPosition(LivingEntity var1) {
      return var1.position();
   }

   public boolean isAlternateSide() {
      return this.flag;
   }

   public LivingEntity getTarget() {
      return this.target;
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.resetState();
   }

   private boolean isTargetFacingPlayer(LivingEntity var1, double var2) {
      if (!(var2 > 4.0) && mc.player != null) {
         Vec3 var4 = mc.player.position().subtract(this.getEntityPosition(var1));
         return var4.lengthSqr() < 1.0E-6 ? true : var1.getLookAngle().dot(var4.normalize()) > 0.5 && var2 < 3.5;
      } else {
         return false;
      }
   }

   public boolean isApproaching() {
      return this.state == ElytraResolver.TakeoffPhase.APPROACHING;
   }

   public void updateFlightState(LivingEntity var1, double var2) {
      if (mc.player != null && mc.player.isFallFlying() && var1 != null) {
         this.target = var1;
         if (this.isTargetFacingPlayer(var1, var2) && this.state == ElytraResolver.TakeoffPhase.APPROACHING) {
            this.startRetreating();
         }

         if (this.state == ElytraResolver.TakeoffPhase.APPROACHING && var2 <= this.attackDistance.get().floatValue()) {
            this.startRetreating();
         } else if (this.state == ElytraResolver.TakeoffPhase.RETREATING
            && (var2 >= this.takeoffDistance.get().floatValue() || System.currentTimeMillis() - this.phaseStartTime > 2000L)) {
            this.startApproaching();
         }

         this.updateTargetPoint(var1);
      } else {
         this.resetState();
      }
   }

   public NumberSetting getTakeoffAngle() {
      return this.takeoffAngle;
   }

   @Override
   public void onDisable() {
      this.resetState();
      if (this.previousRotationMode != null) {
         AttackAura var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
         if (var1 != null) {
            var1.getRotation().setValue(this.previousRotationMode);
         }

         this.previousRotationMode = null;
      }

      super.onDisable();
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player == null || mc.level == null || !mc.player.isFallFlying()) {
         this.resetState();
      }
   }

   public BooleanSetting getAlternateSides() {
      return this.alternateSides;
   }

   private Vec3 predictPosition(LivingEntity var1) {
      Vec3 var2 = this.getEntityPosition(var1);
      return var2.add(var2.subtract(new Vec3(var1.xOld, var1.yOld, var1.zOld)).scale(3.0));
   }

   public boolean isRetreatingActive() {
      return this.isRetreating();
   }

   private Vec3 computeTakeoffDirection(Vec3 var1, Vec3 var2) {
      Vec3 var3 = var2.subtract(var1);
      var3 = new Vec3(var3.x, 0.0, var3.z);
      if (var3.lengthSqr() < 1.0E-6) {
         Vec3 var4_2 = mc.player.getLookAngle().scale(-1.0);
         var3 = new Vec3(var4_2.x, 0.0, var4_2.z);
      }

      if (var3.lengthSqr() < 1.0E-6) {
         var3 = new Vec3(0.0, 0.0, 1.0);
      }

      var3 = var3.normalize();
      double var4 = this.takeoffAngle.get().floatValue();
      if (this.alternateSides.get()) {
         var4 = this.flag ? var4 : -var4;
         this.flag = !this.flag;
      }

      double var6 = Math.toRadians(var4);
      double var8 = var3.x * Math.cos(var6) - var3.z * Math.sin(var6);
      double var10 = var3.x * Math.sin(var6) + var3.z * Math.cos(var6);

      double var12 = switch ((String)this.takeoffMode.get()) {
         case "Вверх" -> 0.55;
         case DIAGONAL -> 0.25;
         default -> 0.06;
      };
      return new Vec3(var8, var12, var10).normalize();
   }

   public ElytraResolver.TakeoffPhase getState() {
      return this.state;
   }

   public NumberSetting getAttackDistance() {
      return this.attackDistance;
   }

   public String getPreviousRotationMode() {
      return this.previousRotationMode;
   }

   public long getPhaseStartTime() {
      return this.phaseStartTime;
   }

   private void startApproaching() {
      this.state = ElytraResolver.TakeoffPhase.APPROACHING;
      this.takeoffDirection = null;
      this.phaseStartTime = System.currentTimeMillis();
   }

   public void setTarget(LivingEntity var1) {
      if (var1 != null) {
         if (var1 != this.target) {
            this.target = var1;
         }

         if (this.state == ElytraResolver.TakeoffPhase.APPROACHING) {
            this.startRetreating();
         }
      }
   }

   public void resetState() {
      this.state = ElytraResolver.TakeoffPhase.APPROACHING;
      this.target = null;
      this.targetPoint = null;
      this.takeoffDirection = null;
      this.phaseStartTime = 0L;
   }

   public Vec3 getTargetPoint() {
      return this.targetPoint;
   }

   public ModeSetting getTakeoffMode() {
      return this.takeoffMode;
   }

   private void startRetreating() {
      this.state = ElytraResolver.TakeoffPhase.RETREATING;
      this.takeoffDirection = null;
      this.phaseStartTime = System.currentTimeMillis();
   }

   public Vec3 computeTakeoffDirection(LivingEntity var1, Vec3 var2) {
      if (mc.player == null || var1 == null || var2 == null) {
         return var2;
      }

      if (!mc.player.isFallFlying()) {
         this.resetState();
         return var2;
      }

      if (var1 != this.target) {
         this.target = var1;
         this.state = ElytraResolver.TakeoffPhase.APPROACHING;
         this.takeoffDirection = null;
         this.phaseStartTime = System.currentTimeMillis();
      }

      double var3 = mc.player.getEyePosition().distanceTo(var2);
      if (this.state == ElytraResolver.TakeoffPhase.APPROACHING && var3 <= this.attackDistance.get().floatValue()) {
         this.startRetreating();
      } else if (this.state == ElytraResolver.TakeoffPhase.RETREATING) {
         boolean var5 = var3 >= this.takeoffDistance.get().floatValue();
         boolean var6 = System.currentTimeMillis() - this.phaseStartTime > 2000L;
         if (var5 || var6) {
            this.startApproaching();
         }
      }

      if (this.state == ElytraResolver.TakeoffPhase.APPROACHING) {
         return var2;
      }

      if (this.takeoffDirection == null || this.takeoffDirection.lengthSqr() < 1.0E-6) {
         this.takeoffDirection = this.computeTakeoffDirection(var2, mc.player.position());
      }

      return var2.add(this.takeoffDirection.scale(this.takeoffDistance.get().floatValue()));
   }

   private void updateTargetPoint(LivingEntity var1) {
      Vec3 var2 = this.predictPosition(var1);
      if (this.state == ElytraResolver.TakeoffPhase.APPROACHING) {
         this.targetPoint = var2.add(0.0, var1.getBbHeight() * 0.5, 0.0);
      } else {
         if (this.takeoffDirection == null) {
            this.takeoffDirection = this.computeTakeoffDirection(var2, mc.player.position());
         }

         double var3 = this.takeoffMode.isMode("Вверх") ? 6.0 : (this.takeoffMode.isMode(DIAGONAL) ? 3.0 : 1.5);
         this.targetPoint = this.predictPosition(var1).add(this.takeoffDirection.scale(this.takeoffDistance.get().floatValue())).add(0.0, var3, 0.0);
      }
   }

   public enum TakeoffPhase {
      APPROACHING,
      RETREATING;
   }
}
