package sg.ec;

import java.io.IOException;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;
import sg.mx.LocalPlayerMixin4;

public class AttackAura extends Module {
   private boolean waterWarningShown;
   private static final String SPOOKYTIME = "SpookyTime";
   private static final String DETECTION_RADIUS = "Радиус обнаружения";
   private static final String BY_HEALTH = "По здоровью";
   private static final int[][] INT_TABLE = new int[][]{{0, 1}, {1, 5}, {5, 4}, {4, 0}, {2, 3}, {3, 7}, {7, 6}, {6, 2}, {0, 2}, {1, 3}, {4, 6}, {5, 7}};
   private final ModeSetting targetSelection;
   private final AimRotationStrategy legitAimRotation;
   private static final String NEURO = "Neuro";
   private static final String SHIELD_DISABLE_ON_HIT = "Отжимать щит при ударе";
   private static final String TEST = "Test";
   private static final String META_HVH = "MetaHVH";
   private static final String RAGE_HVH = "RageHVH";
   private static final String GHOSTS = "Призраки";
   private static final String LEGIT = "Legit";
   private static final String BY_DISTANCE = "По дистанции";
   private final ModeSetting sprintResetMode;
   private static final String HOLYWORLD = "holyworld";
   private static final String CRITS_ONLY = "Бить только критами";
   private static final String TARGET_DISPLAY = "Отображение цели";
   private long lastSpeedSampleTime;
   private static final String AUTO_ATTACK_TARGETS = "Автоматически атакует выбранные цели";
   private final AimRotationStrategy elytraAimRotation;
   private static final String PACKET = "Packet";
   private static final String LIGHTNING = "Молния";
   private static final String OF_VILLAGERS = "Жителей";
   private static final String USING_FOOD = "Используешь еду";
   private final ModeSetting targetDisplay;
   private final ModeSetting movementCorrection;
   private LivingEntity target;
   private static final String CIRCLE = "Кружок";
   private static final String BY_ANGLE = "По углу";
   private static final String MEDIUM = "Medium";
   private static final String ATTACK_RADIUS = "Радиус атаки";
   private final NumberSetting elytraRotation;
   private static final String REALLYWORLD = "ReallyWorld";
   private final ModeSetting reverseMode;
   private static final String TPS_SYNC = "Синхра с TPS";
   private static final String REVERSE_MODE = "Режим реверса";
   private static final String BY_ROTATION = "По ротации";
   private double currentSpeed;
   private final BooleanGroupSetting noAttackIf;
   private static final String NO_HIT_THROUGH_WALLS = "Не бить через стены";
   private static final String TARGET_SELECTION = "Выбор цели";
   private static final String DO_NOT_DISPLAY = "Не отображать";
   private static final String FUNTIME = "FunTime";
   private final AimRotationStrategy noiseAimRotation;
   private final AimRotationStrategy metaHvhAimRotation;
   private final AimRotationStrategy rageHvhAimRotation;
   private final AimRotationStrategy aimRotationStrategy;
   private static final String FRIENDS = "Друзей";
   private static final String ROTATION = "Ротация";
   private static final String GRIM = "Grim";
   private final BooleanSetting breakShield;
   private static final String CONTAINER_OPEN = "Открыт контейнер";
   private final AimRotationStrategy attackPathFinder;
   private static final String MOVEMENT_CORRECTION = "Коррекция движения";
   private static final String SMART_HITS = "Умные удары";
   private final ModeSetting neuroPreset;
   private final BooleanSetting bypassHitThroughWalls;
   private static final String OF_NAKED = "Голых";
   private final BooleanSetting shieldDisableOnHit;
   private final ModeSetting rotation;
   private static final String MOBS = "Мобов";
   private final BooleanSetting critsOnly;
   private final ModelAimRotation modelAimRotation;
   private static final String OF_PLAYERS = "Игроков";
   private static final String FREE_ROTATION = "Свободная";
   private double previousSpeed;
   private static final String DIAMOND_SHAPE = "Ромб";
   private int attackDelay;
   private static final String BREAK_SHIELD = "Ломать щит";
   private boolean outOfSight;
   private final Stopwatch targetSwitchTimer;
   private final BooleanSetting smartHits;
   private final Stopwatch attackTimer;
   private static final String RAGE = "Rage";
   private static final String ROTATION_REVERSE = "Реверс ротации";
   private final NumberSetting detectionRadius;
   private final BooleanSetting rotationReverse;
   private static final String TUTORIAL_PANEL = "Панель обучения";
   private final BooleanSetting noHitThroughWalls;
   private static final String ATTACK_AURA = "Attack Aura";
   private final BooleanSetting tpsSync;
   private static final String ELYTRA_ROTATION = "Элитра ротация";
   private static final String BYPASS_HIT_THROUGH_WALLS = "Обход бить через стены";
   private static final String SMOOTH = "Плавный";
   private final BooleanGroupSetting attackTargets;
   private static final String ATTACK_WHO = "Кого атаковать";
   private static final String SHINE = "Сияние";
   private static final String SMART = "Умный";
   private static final String FOCUSED = "Сфокусированная";
   private static final String SPRINT_RESET_MODE = "Режим сброса спринта";
   private static final String NEURO_WATER_WARNING = "[Neuro] Она не работает в воде на HolyWorld. Наводитесь , чтобы бить.";
   private final NumberSetting attackRadius;
   private static final double maxTargetScore = Double.MAX_VALUE;
   private static final String SAFETY = "Safety";
   private static final String JOIN_WORLD_FIRST = "Сначала зайди в мир";
   private static final String NO_ATTACK_IF = "Не бить если";
   private static final String NEURO_PRESET = "Пресет Neuro";
   private final ButtonSetting tutorialPanel;
   private static final String OF_ANIMALS = "Животных";
   private int sprintTicks;
   private long lastTickTime;

   public void enablePingTiming() {
      this.getAttackCooldownTracker().enableServerSideMode();
   }

   public AttackAura() {
      super(ATTACK_AURA, AUTO_ATTACK_TARGETS, Category.Combat);
      this.rotation = new ModeSetting(ROTATION, GRIM, GRIM, REALLYWORLD, FUNTIME, SPOOKYTIME, TEST, NEURO, META_HVH, RAGE_HVH);
      this.rotationReverse = new BooleanSetting(ROTATION_REVERSE, true);
      this.reverseMode = new ModeSetting(REVERSE_MODE, BY_ROTATION, () -> this.rotationReverse.get(), SMOOTH, BY_ROTATION);
      this.neuroPreset = new ModeSetting(NEURO_PRESET, SAFETY, () -> this.rotation.isMode(NEURO), SAFETY, MEDIUM, RAGE);
      this.tutorialPanel = new ButtonSetting(
         TUTORIAL_PANEL, () -> mc.gui.setScreen(new NeuroTrainerScreen(mc.gui.screen(), this)), () -> this.rotation.isMode(NEURO)
      );
      this.attackRadius = new NumberSetting(ATTACK_RADIUS, 3.0F, 2.0F, 10.0F, 0.1F);
      this.detectionRadius = new NumberSetting(DETECTION_RADIUS, 1.0F, 0.0F, 3.0F, 0.1F, () -> !this.rotation.isMode(GRIM));
      this.elytraRotation = new NumberSetting(ELYTRA_ROTATION, 30.0F, 0.0F, 30.0F, 0.05F);
      this.attackTargets = new BooleanGroupSetting(
         ATTACK_WHO,
         new BooleanSetting(OF_PLAYERS, true),
         new BooleanSetting(FRIENDS, false),
         new BooleanSetting(OF_NAKED, true),
         new BooleanSetting(OF_VILLAGERS, false),
         new BooleanSetting(OF_ANIMALS, false),
         new BooleanSetting(MOBS, false)
      );
      this.targetSelection = new ModeSetting(TARGET_SELECTION, BY_ANGLE, SMART, BY_DISTANCE, BY_HEALTH, BY_ANGLE);
      this.critsOnly = new BooleanSetting(CRITS_ONLY, true);
      this.smartHits = new BooleanSetting(SMART_HITS, false, () -> this.critsOnly.get());
      this.breakShield = new BooleanSetting(BREAK_SHIELD, true);
      this.shieldDisableOnHit = new BooleanSetting(SHIELD_DISABLE_ON_HIT, true);
      this.noHitThroughWalls = new BooleanSetting(NO_HIT_THROUGH_WALLS, false);
      this.bypassHitThroughWalls = new BooleanSetting(BYPASS_HIT_THROUGH_WALLS, true, () -> !this.noHitThroughWalls.get());
      this.noAttackIf = new BooleanGroupSetting(NO_ATTACK_IF, new BooleanSetting(CONTAINER_OPEN, true), new BooleanSetting(USING_FOOD, false));
      this.movementCorrection = new ModeSetting(MOVEMENT_CORRECTION, FREE_ROTATION, FOCUSED, FREE_ROTATION);
      this.targetDisplay = new ModeSetting(TARGET_DISPLAY, DIAMOND_SHAPE, DIAMOND_SHAPE, GHOSTS, CIRCLE, SHINE, LIGHTNING, DO_NOT_DISPLAY);
      this.sprintResetMode = new ModeSetting(SPRINT_RESET_MODE, PACKET, PACKET, LEGIT, RAGE);
      this.tpsSync = new BooleanSetting(TPS_SYNC, true);
      this.attackTimer = new Stopwatch();
      this.targetSwitchTimer = new Stopwatch();
      this.elytraAimRotation = new ElytraAimRotation();
      this.aimRotationStrategy = new RotationJitter();
      this.legitAimRotation = new LegitAimRotation();
      this.attackPathFinder = new AttackPathFinder();
      this.noiseAimRotation = new NoiseAimRotation();
      this.metaHvhAimRotation = new MetaHvhAimRotation();
      this.rageHvhAimRotation = new RageHvhAimRotation();
      this.modelAimRotation = new ModelAimRotation();
      this.lastTickTime = System.nanoTime();
      EventBus.subscribe(this, EntityInteractEvent.class, this::cancelEntityInteract);
      EventBus.subscribe(this, PlayerTickEvent.class, this::handlePlayerTick);
      EventBus.subscribe(this, AttackEvent.class, this::handlePlayerTick, 4);
      EventBus.subscribe(this, SprintEvent.class, this::handleSprint, 4);
      EventBus.subscribe(this, MovementInputEvent.class, this::correctMovement);
      EventBus.subscribe(this, WorldLoadEvent.class, this::handleWorldLoad);
      EventBus.subscribe(this, UpdateEvent.class, this::handleUpdate);
      EventBus.subscribe(this, HudRenderEvent.class, this::handleHudRender, 4);
      EventBus.subscribe(this, HudRenderEvent.class, this::renderElytraPrediction);
      this.rotation.setOnChange(() -> {
         this.modelAimRotation.reset();
         if (!this.rotation.isMode(NEURO)) {
            this.getNeuroTrainer().pauseRecording();
         }

         this.getRotationManager().resetRotation();
      });
      this.addSettings(
         this.rotation,
         this.rotationReverse,
         this.reverseMode,
         this.neuroPreset,
         this.tutorialPanel,
         this.attackTargets,
         this.targetSelection,
         this.noAttackIf,
         this.movementCorrection,
         this.targetDisplay,
         this.sprintResetMode,
         this.attackRadius,
         this.detectionRadius,
         this.elytraRotation,
         this.critsOnly,
         this.smartHits,
         this.breakShield,
         this.shieldDisableOnHit,
         this.tpsSync,
         this.noHitThroughWalls,
         this.bypassHitThroughWalls
      );
   }

   private boolean stopSprinting(boolean var1) {
      if (mc.player == null) {
         return false;
      }

      LocalPlayerMixin4 var2 = (LocalPlayerMixin4)mc.player;
      boolean var3 = (var2.getWasSprinting() || mc.player.isSprinting()) && !mc.player.isUnderWater() && !mc.player.isInLava() && !mc.player.isSwimming();
      if (!var3) {
         return true;
      }

      this.sprintTicks = 2;
      var2.setWasSprinting(false);
      mc.player.setSprinting(false);
      if (!var1 && mc.player.connection != null) {
         mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, Action.STOP_SPRINTING));
      }

      return true;
   }

   public AimRotationStrategy getElytraAimRotation() {
      return this.elytraAimRotation;
   }

   private void releaseAim() {
      AimRotationStrategy var1 = this.getActiveAimRotation();
      var1.onAimReleased(this);
      this.getRotationManager().resetRotation();
   }

   public void handleHudRender(HudRenderEvent var1) {
      if (!this.isNeuroInWater()) {
         boolean var2 = this.isFuntime();
         boolean var3 = this.isSpookyTime();
         if (!var2 && !var3) {
            this.lastTickTime = System.nanoTime();
         } else if (mc.player != null && mc.level != null && this.shouldTick()) {
            if (this.target != null) {
               if (var3) {
                  this.resetCooldownTracker();
               }

               this.requestAim();
            }
         }
      }
   }

   public void correctMovement(MovementInputEvent var1) {
      if (!this.getRotationManager().isSilentRotating()) {
         if (!this.isNeuroInWater()) {
            if (this.getRotationManager().isRotating() && this.target != null) {
               if (this.movementCorrection.isMode(FREE_ROTATION)) {
                  RotationHandler var2_2 = this.getRotationHandler();
                  MovementUtil.computeMovementYaw(var1, var2_2.isActive() ? var2_2.resetRotation().x : mc.player.getYRot());
               } else {
                  Vec3 var2 = CollisionHelper.getVectorToEntity(this.target);
                  MovementUtil.computeMovementYaw(var1, (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var2.z, var2.x)) - 90.0));
               }
            }
         }
      }
   }

   private void requestAim() {
      this.getRotationManager().runWithReturn(this::aimAtTarget);
   }

   private boolean isHolyWorld() {
      return EntityTargetHelper.getServerIp().toLowerCase(Locale.ROOT).contains(HOLYWORLD);
   }

   private void resetCooldownTracker() {
      this.getAttackCooldownTracker().applyPersona(null, 1.0F);
   }

   public long getLastTickTime() {
      return this.lastTickTime;
   }

   public AimRotationStrategy getLegitAimRotation() {
      return this.legitAimRotation;
   }

   public Stopwatch getAttackTimer() {
      return this.attackTimer;
   }

   public void cancelEntityInteract(EntityInteractEvent var1) {
      if (this.target != null) {
         var1.setCancelled(true);
      }
   }

   private double stopSprinting(LivingEntity var1) {
      return switch ((String)this.targetSelection.get()) {
         case BY_DISTANCE -> this.getTargetDistance(var1);
         case BY_HEALTH -> this.getTargetHealth(var1);
         case BY_ANGLE -> this.getTargetAngle(var1);
         default -> this.getTargetDistance(var1) / Math.max(this.attackRadius.get().floatValue(), 1.0)
            + this.getTargetHealth(var1) / 40.0
            + this.getTargetAngle(var1) / 180.0;
      };
   }

   public BooleanSetting getRotationReverse() {
      return this.rotationReverse;
   }

   private boolean isFuntime() {
      return this.rotation.isMode(FUNTIME);
   }

   public long getLastSpeedSampleTime() {
      return this.lastSpeedSampleTime;
   }

   public AimRotationStrategy getRotationJitter() {
      return this.aimRotationStrategy;
   }

   private boolean isNeuroWaterBlocked() {
      boolean var1 = this.isNeuroInWater();
      if (var1 && !this.waterWarningShown) {
         ChatUtil.sendPrefixedMessage(NEURO_WATER_WARNING);
      }

      this.waterWarningShown = var1;
      return var1;
   }

   private void tryAttack() {
      if (this.target != null) {
         if (!this.isNeuroInWater()) {
            if (mc.gameMode != null
               && (
                  !this.rotation.isMode(NEURO)
                     || !this.getNeuroTrainer().isRecording() && this.getNeuroTrainer().getNeuroModel() != null && mc.gui.screen() == null
               )
               && this.attackDelay <= 0
               && !this.outOfSight
               && !this.isAttackBlocked()
               && this.canAttackNow()) {
               if (!(CollisionHelper.getVectorToEntity(this.target).length() > this.attackRadius.get().floatValue())) {
                  this.attackTarget();
               }
            }
         }
      }
   }

   private boolean isNeuroInWater() {
      return mc.player != null && this.rotation.isMode(NEURO) && mc.player.isInWater() && this.isHolyWorld();
   }

   public AimRotationStrategy getActiveAimRotation() {
      return switch ((String)this.rotation.get()) {
         case REALLYWORLD -> this.aimRotationStrategy;
         case FUNTIME -> this.legitAimRotation;
         case SPOOKYTIME -> this.attackPathFinder;
         case TEST -> this.noiseAimRotation;
         case NEURO -> this.modelAimRotation;
         case META_HVH -> this.metaHvhAimRotation;
         case RAGE_HVH -> this.rageHvhAimRotation;
         default -> this.elytraAimRotation;
      };
   }

   public void setAttackDelay(int var1) {
      this.attackDelay = var1;
   }

   public boolean shouldMinePath(LivingEntity var1) {
      return var1 != null && this.isBypassHitThroughWalls() && !VisibilityUtil.hasLineOfSight(var1);
   }

   public BooleanSetting getCritsOnly() {
      return this.critsOnly;
   }

   public void handlePlayerTick(PlayerTickEvent var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null) {
         PacketCriticals var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(PacketCriticals.class);
         if (var2 != null && var2.isActive() && mc.player.fallDistance > 0.0 && mc.player.fallDistance < 1.0) {
            this.tryAttack();
         }
      }
   }

   public ModeSetting getTargetSelection() {
      return this.targetSelection;
   }

   private void aimAtTarget() {
      if (this.target != null) {
         ElytraTarget var1 = this.getElytraTarget();
         if (var1 != null) {
            var1.aimAtTarget(this, this.target);
         } else {
            this.getActiveAimRotation().aimAtTarget(this, this.target);
         }
      }
   }

   public boolean isOutOfSight() {
      return this.outOfSight;
   }

   private void startSprinting(boolean var1, boolean var2) {
      if (var1 && mc.player != null) {
         mc.player.setSprinting(true);
         if (!var2 && mc.player.connection != null) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, Action.START_SPRINTING));
         }
      }
   }

   private boolean shouldResetSprintLegit() {
      if (this.sprintResetMode.isMode(LEGIT)
         && mc.player != null
         && this.target != null
         && this.canCrit()
         && !(this.getTargetDistance(this.target) > this.attackRadius.get().floatValue())
         && !this.isAttackBlocked()) {
         boolean var1;
         if (this.isFuntime()) {
            this.enablePingTiming();
            var1 = this.getAttackCooldownTracker().canAttack(-150L);
         } else if (this.isSpookyTime()) {
            this.resetCooldownTracker();
            var1 = this.getAttackCooldownTracker().canAttack(-150L);
         } else {
            long var2 = Math.max(0L, this.getAttackCooldown() + -150L);
            var1 = this.attackTimer.hasElapsed(var2) && mc.player.getAttackStrengthScale(0.5F) > 0.9F;
         }

         return var1 && !mc.player.onGround() && mc.player.getDeltaMovement().y <= 0.0 && CollisionHelper.canCriticalHit();
      } else {
         return false;
      }
   }

   public LivingEntity findTarget() {
      if ((this.isFuntime() || this.isSpookyTime()) && this.target != null && this.isValidTarget(this.target)) {
         return this.target;
      }

      LivingEntity var1 = null;
      double var2 = maxTargetScore;

      for (LivingEntity var5 : EntityCache.getLivingEntities()) {
         if (this.isValidTarget(var5)) {
            double var6 = this.stopSprinting(var5);
            if (var6 < var2) {
               var2 = var6;
               var1 = var5;
            }
         }
      }

      if (this.target != null && this.target != var1 && this.target.isAlive() && this.isValidTarget(this.target)) {
         if (!this.targetSwitchTimer.hasElapsed(350L)) {
            return this.target;
         }

         double var4 = this.stopSprinting(this.target) * 0.65;
         if (var2 >= var4) {
            return this.target;
         }
      }

      if (var1 != this.target) {
         this.targetSwitchTimer.reset();
      }

      return var1;
   }

   private double getTargetDistance(LivingEntity var1) {
      return CollisionHelper.getVectorToEntity(var1).length();
   }

   private boolean startSprinting(boolean var1) {
      LocalPlayerMixin4 var2 = mc.player == null ? null : (LocalPlayerMixin4)mc.player;
      if (this.sprintResetMode.isMode(PACKET)
         && mc.player != null
         && (var1 || mc.player.connection != null)
         && (mc.player.isSprinting() || var2.getWasSprinting())
         && !mc.player.isUnderWater()
         && !mc.player.isInLava()
         && !mc.player.isSwimming()) {
         mc.player.setSprinting(false);
         if (!var1) {
            mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, Action.STOP_SPRINTING));
         }

         return true;
      } else {
         return false;
      }
   }

   private boolean shouldTick() {
      long var1 = System.nanoTime();
      long var3 = var1 - this.lastTickTime;
      if (var3 < 0L) {
         this.lastTickTime = var1;
         return false;
      }

      long var5 = var3 / 16666666L;
      if (var5 <= 0L) {
         return false;
      }

      this.lastTickTime += var5 * 16666666L;
      return true;
   }

   private boolean isValidTarget(LivingEntity var1) {
      if (var1 != null && var1.isAlive() && var1 != mc.player && !(var1 instanceof ArmorStand)) {
         float var2 = this.attackRadius.get();
         float var3 = this.rotation.isMode(GRIM) ? var2 : var2 + this.detectionRadius.get();
         if (mc.player.isFallFlying()) {
            var3 += this.elytraRotation.get();
         }

         if (CollisionHelper.getVectorToEntity(var1).length() > var3) {
            return false;
         }

         if (var1 instanceof Player var4) {
            AntiBot var5 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AntiBot.class);
            if (var5 != null && var5.isEnabled() && var5.isBot(var4)) {
               return false;
            }
         }

         return EntityTargetHelper.isPlayerTarget(var1, this.attackTargets, true)
            || EntityTargetHelper.isPlayerTarget(var1, this.attackTargets)
            || EntityTargetHelper.isAnimalTarget(var1, this.attackTargets)
            || EntityTargetHelper.isMobTarget(var1, this.attackTargets);
      } else {
         return false;
      }
   }

   private double getTargetHealth(LivingEntity var1) {
      ScoreboardHealth var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(ScoreboardHealth.class);
      return var2 != null && var2.isEnabled() ? EntityTargetHelper.isPlayerTarget(var1) : var1.getHealth() + var1.getAbsorptionAmount();
   }

   public ModeSetting getSprintResetMode() {
      return this.sprintResetMode;
   }

   public NeuroTrainer getNeuroTrainer() {
      return DeepSeekClient.getInstance().getHandlerManager().getNeuroTrainer();
   }

   private void breakTargetShield() {
      if (this.breakShield.get() && mc.gameMode != null) {
         if (this.target instanceof Player var1) {
            if (var1.isBlocking() && var1.getUseItem().is(Items.SHIELD)) {
               int var2 = InteractionHelper.findAxeSlot();
               if (var2 != -1) {
                  int var3 = mc.player.getInventory().getSelectedSlot();
                  if (var2 < 9) {
                     mc.player.getInventory().setSelectedSlot(var2);
                     mc.gameMode.attack(mc.player, this.target);
                     mc.player.swing(InteractionHand.MAIN_HAND);
                     mc.player.getInventory().setSelectedSlot(var3);
                  } else {
                     int var4 = mc.player.containerMenu.containerId;
                     mc.gameMode.handleContainerInput(var4, var2, var3, ContainerInput.SWAP, mc.player);
                     mc.gameMode.attack(mc.player, this.target);
                     mc.player.swing(InteractionHand.MAIN_HAND);
                     mc.gameMode.handleContainerInput(var4, var2, var3, ContainerInput.SWAP, mc.player);
                  }
               }
            }
         }
      }
   }

   public void renderElytraPrediction(HudRenderEvent var1) {
      if (mc.player != null && this.target != null && mc.player.isFallFlying() && !mc.player.isInWater() && !mc.player.isInLava()) {
         ElytraTarget var2 = this.getElytraTarget();
         if (var2 != null && var2.showPredict.get()) {
            Vec3 var3 = var2.predictFlightPosition(this.target, this.target.position(), this.target.getDeltaMovement());
            if (var3 != null) {
               AABB var4 = ProjectionHelper.createEntityBox(this.target, var3);
               Vec3[] var5 = ProjectionHelper.getAabbCorners(var4);
               Vector2f[] var6 = new Vector2f[var5.length];

               for (int var7 = 0; var7 < var5.length; var7++) {
                  var6[var7] = ProjectionHelper.createEntityBox(var5[var7]);
                  if (var6[var7] == null || !Float.isFinite(var6[var7].x) || !Float.isFinite(var6[var7].y)) {
                     return;
                  }
               }

               for (int[] var10 : INT_TABLE) {
                  Vector2f var11 = var6[var10[0]];
                  Vector2f var12 = var6[var10[1]];
                  RoundedRectShader.drawLine(var11.x, var11.y, var12.x, var12.y, 1.5F, -1);
               }
            }
         }
      }
   }

   public AimRotationStrategy getNoiseAimRotation() {
      return this.noiseAimRotation;
   }

   public void handlePlayerTick(AttackEvent var1) {
      if (!var1.isCancelled() && mc.player != null) {
         if (var1.getTarget() instanceof LivingEntity var2 && var2 != mc.player) {
            this.getNeuroTrainer().recordAttack(var2);
            boolean var3 = this.isFuntime();
            boolean var4 = this.rotation.isMode(SPOOKYTIME);
            if (var3 || var4) {
               if (var3) {
                  this.enablePingTiming();
               } else {
                  this.resetCooldownTracker();
               }

               this.getAttackCooldownTracker().tick();
               if (var3) {
                  this.legitAimRotation.onAttack(this);
               }
            }
         }
      }
   }

   public NumberSetting getAttackRadius() {
      return this.attackRadius;
   }

   public int getSprintTicks() {
      return this.sprintTicks;
   }

   public ModeSetting getMovementCorrection() {
      return this.movementCorrection;
   }

   public ButtonSetting getTutorialPanel() {
      return this.tutorialPanel;
   }

   public ModelAimRotation getModelAimRotation() {
      return this.modelAimRotation;
   }

   public void handleWorldLoad(WorldLoadEvent var1) {
      this.target = null;
      this.currentSpeed = 0.0;
      this.previousSpeed = 0.0;
      this.sprintTicks = 0;
      this.waterWarningShown = false;
      this.getRotationManager().resetRotation();
   }

   private void minePathToTarget(LivingEntity var1) {
      if (var1 != null && mc.player != null && mc.level != null && mc.player.connection != null) {
         Vec3 var2 = mc.player.getEyePosition(1.0F);
         Vec3 var3 = var1.getEyePosition(1.0F).subtract(var2);
         double var4 = var3.length();
         if (!(var4 < 0.01)) {
            int var6 = Math.max(1, (int)Math.ceil(var4 * 2.0));
            Set<BlockPos> var7 = new HashSet<>();
            int var8 = mc.player.tickCount;

            for (int var9 = 0; var9 <= var6; var9++) {
               double var10 = (double)var9 / var6;
               BlockPos var12 = BlockPos.containing(var2.x + var3.x * var10, var2.y + var3.y * var10, var2.z + var3.z * var10);
               if (var7.add(var12) && !mc.level.getBlockState(var12).isAir()) {
                  double var13 = var2.x - (var12.getX() + 0.5);
                  double var15 = var2.y - (var12.getY() + 0.5);
                  double var17 = var2.z - (var12.getZ() + 0.5);
                  double var19 = Math.abs(var13);
                  double var21 = Math.abs(var15);
                  double var23 = Math.abs(var17);
                  Direction var25;
                  if (var21 >= var19 && var21 >= var23) {
                     var25 = var15 > 0.0 ? Direction.UP : Direction.DOWN;
                  } else if (var19 >= var23) {
                     var25 = var13 > 0.0 ? Direction.EAST : Direction.WEST;
                  } else {
                     var25 = var17 > 0.0 ? Direction.SOUTH : Direction.NORTH;
                  }

                  if (var8 % 2 == 0) {
                     mc.player
                        .connection
                        .send(
                           new ServerboundPlayerActionPacket(
                              net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.START_DESTROY_BLOCK, var12, var25
                           )
                        );
                  }

                  if (var8 % 4 == 0) {
                     mc.player
                        .connection
                        .send(
                           new ServerboundPlayerActionPacket(
                              net.minecraft.network.protocol.game.ServerboundPlayerActionPacket.Action.STOP_DESTROY_BLOCK, var12, var25
                           )
                        );
                  }
               }
            }
         }
      }
   }

   public boolean isNeuroWaterWarning() {
      return this.waterWarningShown;
   }

   private boolean canAttack(boolean var1) {
      if (this.isNeuroInWater()) {
         return false;
      }

      boolean var2;
      if (this.isFuntime()) {
         this.enablePingTiming();
         var2 = this.getAttackCooldownTracker().canAttack(0L);
      } else if (this.isSpookyTime()) {
         this.resetCooldownTracker();
         var2 = this.getAttackCooldownTracker().canAttack(0L);
      } else {
         var2 = (this.rotation.isMode(RAGE_HVH) || this.attackTimer.hasElapsed(this.getAttackCooldown())) && mc.player.getAttackStrengthScale(0.5F) > 0.9F;
      }

      if ((!this.noAttackIf.enabledFor(USING_FOOD) || !mc.player.isUsingItem())
         && (!this.noAttackIf.enabledFor(CONTAINER_OPEN) || mc.gui.screen() == null || mc.gui.screen() instanceof ClickGuiScreen)) {
         if (CollisionHelper.isBlockedAbove()) {
            return var2;
         }

         boolean var3 = var1 || this.sprintResetMode.isMode(PACKET) || this.sprintResetMode.isMode(RAGE);
         boolean var4 = var3 ? CollisionHelper.isCriticalFalling() : CollisionHelper.isCriticalFallingWithoutSprint();
         if (!var1 && this.sprintResetMode.isMode(LEGIT) && ((LocalPlayerMixin4)mc.player).getWasSprinting()) {
            var4 = false;
         }

         return var2 && (!this.canCrit() || var4);
      } else {
         return false;
      }
   }

   public BooleanSetting getBypassHitThroughWalls() {
      return this.bypassHitThroughWalls;
   }

   private boolean isAttackBlocked() {
      return this.target != null && !VisibilityUtil.hasLineOfSight(this.target) ? this.noHitThroughWalls.get() || !this.isBypassHitThroughWalls() : false;
   }

   private void updateTargetSpeed(LivingEntity var1) {
      if (var1 == null) {
         this.currentSpeed = 0.0;
         this.previousSpeed = 0.0;
      } else {
         long var2 = System.currentTimeMillis();
         if (var2 - this.lastSpeedSampleTime >= 200L) {
            double var4 = var1.getX() - var1.xOld;
            double var6 = var1.getY() - var1.yOld;
            double var8 = var1.getZ() - var1.zOld;
            this.previousSpeed = this.currentSpeed;
            this.currentSpeed = Math.sqrt(var4 * var4 + var6 * var6 + var8 * var8) * 20.0;
            this.lastSpeedSampleTime = var2;
         }
      }
   }

   private boolean isSpookyTime() {
      return this.rotation.isMode(SPOOKYTIME);
   }

   private ElytraTarget getElytraTarget() {
      if (mc.player != null && this.target != null && mc.player.isFallFlying()) {
         ElytraTarget var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(ElytraTarget.class);
         return var1 != null && var1.isEnabled() ? var1 : null;
      } else {
         return null;
      }
   }

   public void startNeuroTraining(String var1) throws IOException {
      if (mc.player != null && mc.level != null) {
         this.getNeuroTrainer().startRecording(var1);
         this.rotation.setValue(NEURO);
         if (!this.isEnabled()) {
            this.setEnabled(true);
         }

         this.getRotationManager().resetRotation();
      } else {
         throw new IllegalStateException(JOIN_WORLD_FIRST);
      }
   }

   public ModeSetting getReverseMode() {
      return this.reverseMode;
   }

   public NumberSetting getDetectionRadius() {
      return this.detectionRadius;
   }

   private long getAttackCooldown() {
      return !this.tpsSync.get() ? 450L : Math.round(450.0F * (20.0F / TpsTracker.getTps()));
   }

   public boolean canAttackTarget(LivingEntity var1) {
      return var1 != null && this.canAttack(true) && !(this.getTargetDistance(var1) > this.attackRadius.get().floatValue()) && !this.isAttackBlocked();
   }

   public void resetOnDisable() {
      AimRotationStrategy var1 = this.getActiveAimRotation();
      this.getNeuroTrainer().pauseRecording();
      var1.onDisable(this);
      this.target = null;
      this.currentSpeed = 0.0;
      this.previousSpeed = 0.0;
      this.sprintTicks = 0;
      this.waterWarningShown = false;
      this.attackTimer.reset();
      this.targetSwitchTimer.reset();
      this.getRotationManager().resetRotation();
      super.onDisable();
   }

   public BooleanGroupSetting getNoAttackIf() {
      return this.noAttackIf;
   }

   public BooleanGroupSetting getAttackTargets() {
      return this.attackTargets;
   }

   public double getCurrentSpeed() {
      return this.currentSpeed;
   }

   public boolean canAttackNow() {
      return this.canAttack(false);
   }

   public int getAttackDelay() {
      return this.attackDelay;
   }

   public BooleanSetting getBreakShield() {
      return this.breakShield;
   }

   private boolean isBypassHitThroughWalls() {
      return this.bypassHitThroughWalls.get() && !this.noHitThroughWalls.get();
   }

   public ModeSetting getRotation() {
      return this.rotation;
   }

   @Override
   public void onEnable() {
      this.lastTickTime = System.nanoTime();
      this.sprintTicks = 0;
      this.waterWarningShown = false;
      super.onEnable();
      this.getActiveAimRotation().onEnable(this);
   }

   private boolean attackTarget() {
      boolean var1 = FakePlayerCommand.isFakePlayer(this.target);
      if (!var1 && this.shieldDisableOnHit.get() && mc.player.isBlocking()) {
         mc.gameMode.releaseUsingItem(mc.player);
      }

      if (this.sprintResetMode.isMode(RAGE) && !this.stopSprinting(var1)) {
         return false;
      }

      if (!var1 && this.shouldMinePath(this.target)) {
         this.minePathToTarget(this.target);
      }

      boolean var2 = this.startSprinting(var1);

      EventResult.EventResultState var3;
      try {
         mc.gameMode.attack(mc.player, this.target);
         var3 = EventResult.consumeResult();
         if (!var3.cancelled() || var3.localOnly()) {
            mc.player.swing(InteractionHand.MAIN_HAND);
         }
      } finally {
         this.startSprinting(var2, var1);
      }

      if (var3.cancelled() && !var3.localOnly()) {
         return false;
      }

      if (mc.player.isFallFlying()) {
         ElytraResolver var4 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(ElytraResolver.class);
         if (var4 != null && var4.isEnabled()) {
            var4.setTarget(this.target);
         }
      }

      if (!this.isFuntime()) {
         this.attackTimer.reset();
         this.getActiveAimRotation().onAttack(this);
      }

      if (!var3.localOnly()) {
         this.breakTargetShield();
      }

      return true;
   }

   private boolean canCrit() {
      if (this.critsOnly.get() && CollisionHelper.canCriticalHit()) {
         boolean var1 = mc.player.input.keyPresses.jump() || !mc.player.onGround();
         return !this.smartHits.get() || var1;
      } else {
         return false;
      }
   }

   public void handleSprint(SprintEvent var1) {
      if (this.shouldResetSprintLegit()) {
         var1.setSprinting(false);
         mc.player.setSprinting(false);
      } else {
         if (this.sprintTicks > 0) {
            var1.setSprinting(false);
            this.sprintTicks--;
         }
      }
   }

   public AimRotationStrategy getAttackPathFinder() {
      return this.attackPathFinder;
   }

   public ModeSetting getTargetDisplay() {
      return this.targetDisplay;
   }

   public BooleanSetting getTpsSync() {
      return this.tpsSync;
   }

   public ModeSetting getNeuroPreset() {
      return this.neuroPreset;
   }

   public BooleanSetting getSmartHits() {
      return this.smartHits;
   }

   public BooleanSetting getShieldDisableOnHit() {
      return this.shieldDisableOnHit;
   }

   private void cancelSprint() {
      if (this.shouldResetSprintLegit()) {
         mc.player.setSprinting(false);
      }
   }

   public Stopwatch getTargetSwitchTimer() {
      return this.targetSwitchTimer;
   }

   public double getPreviousSpeed() {
      return this.previousSpeed;
   }

   public BooleanSetting getNoHitThroughWalls() {
      return this.noHitThroughWalls;
   }

   public void handleUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         this.target = this.findTarget();
         this.updateTargetSpeed(this.target);
         this.getNeuroTrainer().updateRecording(this);
         boolean var2 = this.isNeuroWaterBlocked();
         if (this.target == null) {
            this.releaseAim();
         } else if (var2) {
            this.getActiveAimRotation().onAimReleased(this);
            this.getRotationManager().resetRotation();
         } else if (this.getElytraTarget() != null || !this.isFuntime() && !this.isSpookyTime()) {
            this.requestAim();
         }

         this.cancelSprint();
         boolean var3 = this.shouldMinePath(this.target);
         boolean var4 = this.target != null
            && (
               this.isFuntime()
                  ? VisibilityUtil.canSee(
                     mc.player.getEyePosition(1.0F), mc.player.getYRot(), mc.player.getXRot(), this.attackRadius.get().floatValue(), this.target, true
                  )
                  : VisibilityUtil.canSee(mc.player.getYRot(), mc.player.getXRot(), this.attackRadius.get().floatValue(), this.target, true)
            );
         this.outOfSight = this.target == null || !var4 && !var3;
         PacketCriticals var5 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(PacketCriticals.class);
         if (var5 == null || !var5.isActive()) {
            this.tryAttack();
         }
      }
   }

   private double getTargetAngle(LivingEntity var1) {
      return Angle.lerpVector().lerpVector(Angle.fromVector(CollisionHelper.getVectorToEntity(var1)));
   }

   public NumberSetting getElytraRotation() {
      return this.elytraRotation;
   }
}
