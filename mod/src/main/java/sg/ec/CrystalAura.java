package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.protocol.game.ClientboundBlockUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundSectionBlocksUpdatePacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.boss.enderdragon.EndCrystal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import sg.mx.MultiPlayerGameModeMixin;

public final class CrystalAura extends Module {
   private static final String ATTACK = "Атака";
   private long lastActionTime;
   private final BooleanSetting saveSelf;
   private static final String MELEE = "Ближний бой";
   private final NumberSetting rotationSpeed;
   private static final String PLACE_COBWEB = "Ставить паутину";
   private final NumberSetting maxSelfDamage;
   private final ModeSetting mode;
   private boolean placedCrystal;
   private long lastAnchorTime;
   private static final String REALLYWORLD = "ReallyWorld";
   private final BooleanSetting positionVisualization;
   private final NumberSetting leadTargetBy;
   private int tickCounter;
   private static final String NO_TOTEMS = "Нет тотемов";
   private static final String PLACE_RANGE = "Дальность установки";
   private final NumberSetting delayInTicks;
   private final List<CrystalAura.CrystalTrailMark> renderTrails;
   private static final String AUTO_TOTEM = "auto-totem";
   private static final String INCOMPLETE_ARMOR = "Неполная броня";
   private BlockPos pendingBase;
   private BlockPos lastCrystalBase;
   private static final double MAX_DISTANCE = Double.MAX_VALUE;
   private final BooleanSetting antiSuicide;
   private static final String CRYSTAL_AURA = "Crystal Aura";
   private final Map<Integer, Integer> slotCooldowns;
   private static final float MAX_DAMAGE = Float.MAX_VALUE;
   private BlockPos blockPos;
   private Player target;
   private static final String CRYSTAL_AURA_DESCRIPTION = "Ставит и взрывает кристаллы, выбирает урон и расчищает место";
   private final NumberSetting attackThreshold;
   private static final String ALLOWED_SELF_DAMAGE = "Допустимый урон себе";
   private final BooleanSetting legit;
   private final BooleanSetting returnHand;
   private static final String EXPLOSION_RANGE = "Дальность взрыва";
   private Item anchorItem;
   private static final String INVENTORY_STOCK = "Запас из инвентаря";
   private static final String DELAY_IN_TICKS = "Задержка в тиках";
   private final NumberSetting explosionRange;
   private int lastCrystalTick;
   private final NumberSetting targetRadius;
   private static final String DONT_PLACE_IF = "Не ставить при";
   private final BooleanSetting placeCobweb;
   private boolean anchorAimPending;
   private static final String TOTEM_SWAP = "Смена тотема";
   private float aimYawOffset;
   private static final String POSITION_VISUALIZATION = "Визуализация позиции";
   private final NumberSetting aimSpread;
   private static final String ANTI_SUICIDE = "Анти-суицид";
   private final Map<BlockPos, Integer> blockCooldowns;
   private int placeExpiryTick;
   private int crystalSlot;
   private static final String BLAST_PROTECTION = "Защита от взрыва";
   private final NumberSetting enemySearch;
   private static final String VISUALIZATION = "Визуализация";
   private static final String AUTO_DIG = "Авто подкоп";
   private static final String ENEMY_SEARCH = "Поиск противника";
   private static final String TICK_PREDICT = "Предикт тиков";
   private Direction anchorSide;
   private final BooleanSetting useAnchors;
   private static final String AUTO_AIM = "Автонаведение";
   private static final String AIM_SPREAD = "Разброс прицела";
   private static final String MIN_ENEMY_DAMAGE = "Мин. урон врагу";
   private int nextJitterTick;
   private static final String ANCHOR_CHARGES = "Заряды якоря";
   private final BooleanSetting visualization;
   private CrystalAura.CrystalAction currentPlacement;
   private CrystalAura.CrystalActionRecord pendingAction;
   private static final String FOOD_USAGE = "Использование еды";
   private static final String SETTING = "Настройка";
   private static final String LEGIT = "Легитный";
   private final NumberSetting minEnemyDamage;
   private static final EquipmentSlot[] EQUIPMENTSLOT_TABLE = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
   };
   private static final String HEALTH_REMAINING = "Остаток здоровья";
   private final BooleanSetting placeObsidian;
   private final NumberSetting placeRange;
   private boolean aimPending;
   private BlockHitResult anchorHit;
   private static final String CYCLE_DELAY = "Задержка цикла";
   private final BooleanSetting actThroughWalls;
   private static final String ROTATION_SPEED = "Темп поворота";
   private boolean attackPerformed;
   private int foundationTick;
   private int returnSlot;
   private final NumberSetting allowedSelfDamage;
   private static final String SAVE_SELF = "Сейвить себя";
   private int failCount;
   private BlockHitResult anchorSupportHit;
   private static final String USE_ANCHORS = "Использовать якоря";
   private final BooleanSetting autoDig;
   private static final String ATTACK_THRESHOLD = "Порог атаки";
   private final BooleanSetting inventoryStock;
   private final NumberSetting healthRemaining;
   private static final String MODE = "Режим";
   private ServerProfile.DamageProfile anchorDamage;
   private final NumberSetting tickPredict;
   private static final String ACTION_DISTANCE = "Дистанция действий";
   private BlockPos lastFoundationPos;
   private final ModeSetting setting;
   private static final String PLACE_OBSIDIAN = "Ставить обсидиан";
   private int baseExpiryTick;
   private final BooleanSetting prepareBase;
   private final MiningController miningController;
   private final NumberSetting cycleDelay;
   private final Map<BlockPos, Integer> placementCooldowns;
   private float aimPitchOffset;
   private BlockHitResult activeAnchorHit;
   private BlockPos anchorPos;
   private static final String TARGET_RADIUS = "Радиус цели";
   private boolean anchorExplode;
   private final NumberSetting anchorCharges;
   private static final String RETURN_HAND = "Возвращать руку";
   private final BooleanSetting aimBehindObstacles;
   private long visualizationTime;
   private static final String PREPARE_BASE = "Готовить основание";
   private final BooleanGroupSetting dontPlaceIf;
   private static final String LEAD_TARGET_BY = "Опережать цель на";
   private int nextActionTick;
   private BlockPos anchorSupport;
   private static final String AIM_BEHIND_OBSTACLES = "Наводиться за препятствиями";
   private final BooleanSetting autoAim;
   private BlockPos visualizedPos;
   private static final String DONUT_SMP = "Donut SMP";
   private static final String MAX_SELF_DAMAGE = "Макс. урон себе";
   private static final String ACT_THROUGH_WALLS = "Действовать через стены";
   private final NumberSetting actionDistance;

   private boolean attackCrystal(EndCrystal var1) {
      if (var1.isAlive() && !(BlockUtil.canPlaceBlock(var1.position(), mc.player) >= this.getMaxSelfDamage())) {
         Vec3 var2 = mc.player.getEyePosition();
         Angle var3 = Angle.fromVector();
         Vec3 var4 = var2.add(Vec3.directionFromRotation(var3.getPitch(), var3.getYaw()).scale(this.explosionRange.get().floatValue()));
         Optional<Vec3> var5 = var1.getBoundingBox().clip(var2, var4);
         if (!var1.getBoundingBox().contains(var2) && var5.isEmpty()) {
            return false;
         }

         if (this.legit.get()) {
            this.switchToCrystalSlot();
         }

         this.getBreakUtil().markSwing();
         mc.gameMode.attack(mc.player, var1);
         mc.player.swing(InteractionHand.MAIN_HAND);
         return true;
      } else {
         return false;
      }
   }

   private void updateCrystalAura() {
      if (!this.canAct()) {
         this.restoreSlot();
         this.miningController.reset();
      } else {
         this.miningController.setThroughWalls(this.actThroughWalls.get());
         if (!this.legit.get()) {
            this.restoreSlot();
         }

         int var1 = mc.player.tickCount;
         this.placementCooldowns.entrySet().removeIf(var1x -> (Integer)var1x.getValue() < var1);
         this.blockCooldowns.entrySet().removeIf(var1x -> (Integer)var1x.getValue() < var1);
         if (this.placeExpiryTick < var1) {
            this.blockPos = null;
         }

         if (this.miningController.getTargetPos() != null) {
            if (this.miningController.getState() == MiningController.MiningState.BROKEN || mc.level.getBlockState(this.miningController.getTargetPos()).isAir()
               )
             {
               this.blockCooldowns.put(this.miningController.getTargetPos(), var1 + 60);
               this.miningController.reset();
            } else if (this.miningController.getState() == MiningController.MiningState.STUCK) {
               this.placementCooldowns.put(this.miningController.getTargetPos(), var1 + 40);
               this.miningController.reset();
            }
         }

         List<Player> var2 = BlockUtil.canPlaceBlock(this.targetRadius.get().floatValue(), false);
         if (var2.isEmpty()) {
            this.restoreSlot();
            this.miningController.reset();
            this.blockPos = null;
            this.failCount = 0;
         } else {
            List<Player> var3 = BlockUtil.canPlaceBlock(this.targetRadius.get() + 8.0F, true);
            long var4 = (long)(this.delayInTicks.get() * 50.0F);
            boolean var6 = System.currentTimeMillis() - this.lastActionTime >= var4;
            if (var6) {
               EndCrystal var7 = CrystalDamageCalc.isValidBasePos(
                  var2, var3, this.explosionRange.get(), this.minEnemyDamage.get(), this.maxSelfDamage.get(), this.getMaxSelfDamage()
               );
               if (var7 == null) {
                  var7 = this.findRecentCrystal();
               }

               if (var7 != null) {
                  this.miningController.reset();
                  if (this.getBreakUtil().placeBlock(this, BlockUtil.canPlaceBlock(var7, this.explosionRange.get().floatValue()), 180.0F, 8)) {
                     this.attackPerformed = true;
                     this.getBreakUtil().placeBlock(var7.blockPosition());
                     this.pendingAction = new CrystalAura.CrystalActionRecord(null, var7, false, false, var1);
                  }

                  return;
               }

               if (this.saveSelf.get() && this.trySaveSelfBlock(var2.getFirst())) {
                  this.miningController.reset();
                  return;
               }
            }

            if (var6 && this.placeCobweb.get() && BlockUtil.findHotbarSlot(Items.COBWEB) >= 0 && this.renderPositionVisualization(var2.getFirst())) {
               this.miningController.reset();
            } else if (BlockUtil.findHotbarSlot(Items.END_CRYSTAL) < 0) {
               this.restoreSlot();
               this.miningController.reset();
            } else {
               List<CrystalDamageCalc.PlayerTarget> var7_2 = new ArrayList<>();

               for (Player var9 : var2.subList(0, Math.min(6, var2.size()))) {
                  var7_2.add(new CrystalDamageCalc.PlayerTarget(var9, MovementSimulator.backOffFromEdge(var9, this.tickPredict.get().intValue())));
               }

               CrystalDamageCalc.AutoDigContext var8 = this.buildAutoDigContext();
               CrystalDamageCalc.CrystalPlacement var9_2 = CrystalDamageCalc.isValidBasePos(
                  var7_2,
                  var3,
                  this.placeRange.get(),
                  this.explosionRange.get(),
                  this.minEnemyDamage.get(),
                  this.maxSelfDamage.get(),
                  this.getMaxSelfDamage(),
                  this.placeObsidian.get() && BlockUtil.findHotbarSlot(Items.OBSIDIAN) >= 0,
                  var8
               );
               if (var9_2 == null) {
                  if (++this.failCount > 6 || !this.attackCrystal(var8)) {
                     this.restoreSlot();
                     this.miningController.reset();
                     this.blockPos = null;
                  }
               } else {
                  this.failCount = 0;
                  this.blockPos = var9_2.base();
                  this.placeExpiryTick = var1 + 20;
                  if (var9_2.dig().isEmpty()) {
                     this.miningController.reset();
                     if (var6) {
                        this.tryPlaceFoundation(var9_2.base(), var9_2.foundation());
                     }
                  } else {
                     this.restoreSlot();
                     BlockPos var10 = var9_2.dig().getFirst();
                     if (this.miningController.getTargetPos() == null
                        || this.miningController.getTargetPos().equals(var10)
                        || !(this.miningController.getProgress() >= 0.2F) && this.miningController.getElapsedTicks() >= 6
                        || !this.attackCrystal(var8)) {
                        this.miningController.getState(var10, 180.0F);
                        this.attackPerformed = this.getRotationManager().isOwnerRotating(this);
                        this.getBreakUtil().placeBlock(var9_2.base());
                        this.getBreakUtil().placeBlock(var9_2.base().above());
                     }
                  }
               }
            }
         }
      }
   }

   private Player findTargetPlayer() {
      AttackAura var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      if (var1 != null && var1.isEnabled() && var1.findTarget() instanceof Player var2 && this.isValidTarget(var2)) {
         return var2;
      }

      Player var2 = null;
      double var3 = MAX_DISTANCE;
      Vec3 var5 = mc.player.getEyePosition();
      Vec3 var6 = mc.player.getViewVector(1.0F);

      for (Player var8 : mc.level.players()) {
         if (this.isValidTarget(var8)) {
            double var9 = mc.player.distanceTo(var8);
            double var11 = var6.dot(var8.position().subtract(var5).normalize());
            if (!(var11 < 0.0) || !(var9 > 3.5)) {
               double var13 = var9 + (1.0 - var11) * 4.0;
               if (var13 < var3) {
                  var3 = var13;
                  var2 = var8;
               }
            }
         }
      }

      return var2;
   }

   private boolean placeCrystalAt(BlockPos var1) {
      if (BlockUtil.isObsidianOrBedrock(var1) && mc.level.getBlockState(var1.above()).isAir() && !BlockUtil.isBlockOccupied(var1.above())) {
         BlockHitResult var2 = this.getBreakUtil().placeBlock(var1, (Direction) null, this.placeRange.get().floatValue());
         if (var2 != null && BlockUtil.findHotbarSlot(Items.END_CRYSTAL) >= 0) {
            boolean var3;
            if (this.legit.get()) {
               this.switchToCrystalSlot();
               this.getBreakUtil().markSwing();
               var3 = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var2).consumesAction();
               if (var3) {
                  mc.player.swing(InteractionHand.MAIN_HAND);
               }
            } else {
               var3 = this.getBreakUtil().placeBlock(Items.END_CRYSTAL, var2);
            }

            if (var3) {
               this.lastCrystalBase = var1.above();
               this.lastCrystalTick = mc.player.tickCount;
            }

            return var3;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean attackCrystal(ServerProfile.DamageProfile var1, ServerProfile.DamageProfile var2) {
      boolean var3 = var1.target() >= this.attackThreshold.get();
      boolean var4 = var2.target() >= this.attackThreshold.get();
      if (var3 != var4) {
         return var3;
      }

      float var5 = var1.target() - var1.self();
      float var6 = var2.target() - var2.self();
      return var5 > var6 || var5 == var6 && var1.isBetterThan(var2);
   }

   private BlockBreakUtil getBreakUtil() {
      return DeepSeekClient.getInstance().getHandlerManager().getBlockBreakUtil();
   }

   private void applyAimRotation(MovementPacketEvent var1) {
      if (!var1.isCancelled() && !this.isLocalPlayerInvalid() && !this.shouldPause()) {
         if (!this.useAnchors.get() || this.activeAnchorHit == null && !this.anchorExplode) {
            if (this.currentPlacement != null) {
               if (this.autoAim.get()) {
                  if (this.tickCounter >= this.nextJitterTick) {
                     this.aimYawOffset = (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * this.aimSpread.get();
                     this.aimPitchOffset = (ThreadLocalRandom.current().nextFloat() * 2.0F - 1.0F) * this.aimSpread.get();
                     this.nextJitterTick = this.tickCounter + 3;
                  }

                  Angle var2_2 = Angle.fromVector(this.currentPlacement.aim().subtract(mc.player.getEyePosition()));
                  Angle var3 = Angle.fromVector();
                  float var4_2 = this.getServerProfile().rotationSpeed * this.rotationSpeed.get() / 100.0F;
                  var1.setYaw(Angle.quantizeToMouseStep(var3.getYaw(), Angle.stepToward(var3.getYaw(), var2_2.getYaw() + this.aimYawOffset, var4_2)));
                  var1.setPitch(
                     Angle.clampPitch(
                        Angle.quantizeToMouseStep(var3.getPitch(), Angle.stepToward(var3.getPitch(), var2_2.getPitch() + this.aimPitchOffset, var4_2))
                     )
                  );
               }

               this.aimPending = true;
            }
         } else {
            if (this.autoAim.get()) {
               Vec3 var2 = this.anchorExplode ? Vec3.atCenterOf(this.anchorPos).add(0.0, 0.5, 0.0) : this.activeAnchorHit.getLocation();
               Angle var3 = Angle.fromVector(var2.subtract(mc.player.getEyePosition()));
               Angle var4 = Angle.fromVector();
               float var5 = this.getServerProfile().rotationSpeed * this.rotationSpeed.get() / 100.0F;
               var1.setYaw(Angle.quantizeToMouseStep(var4.getYaw(), Angle.stepToward(var4.getYaw(), var3.getYaw(), var5)));
               var1.setPitch(Angle.clampPitch(Angle.quantizeToMouseStep(var4.getPitch(), Angle.stepToward(var4.getPitch(), var3.getPitch(), var5))));
            }

            this.anchorAimPending = true;
         }
      }
   }

   private boolean hasTotem() {
      if (mc.player.getOffhandItem().is(Items.TOTEM_OF_UNDYING)) {
         return true;
      }

      for (int var1 = 0; var1 < 36; var1++) {
         if (mc.player.getInventory().getItem(var1).is(Items.TOTEM_OF_UNDYING)) {
            return true;
         }
      }

      return false;
   }

   private void invalidateBase(BlockPos var1) {
      if (this.pendingBase != null && this.pendingBase.equals(var1) && !this.placedCrystal) {
         this.pendingBase = null;
      }
   }

   private void resetState() {
      this.clearAll();
      this.resetSession();
   }

   private boolean isLocalPlayerInvalid() {
      return mc.player == null || mc.level == null || mc.gameMode == null || !mc.player.isAlive() || mc.player.isSpectator();
   }

   private boolean attackCrystal(InteractionHand var1, BlockHitResult var2) {
      InteractionResult var3 = mc.gameMode.useItemOn(mc.player, var1, var2);
      if (!var3.consumesAction()) {
         return false;
      }

      mc.player.swing(var1);
      return true;
   }

   private BlockHitResult attackCrystal(BlockHitResult var1, Angle var2) {
      Vec3 var3 = mc.player.getEyePosition();
      Vec3 var4 = var3.add(Vec3.directionFromRotation(var2.getPitch(), var2.getYaw()).scale(this.actionDistance.get().floatValue()));
      BlockHitResult var5 = this.aimBehindObstacles.get()
         ? AABB.clip(List.of(new AABB(0.0, 0.0, 0.0, 1.0, 1.0, 1.0)), var3, var4, var1.getBlockPos())
         : mc.level.clip(new ClipContext(var3, var4, Block.OUTLINE, Fluid.NONE, mc.player));
      return var5 != null && var5.getType() == Type.BLOCK && var5.getBlockPos().equals(var1.getBlockPos()) && var5.getDirection() == var1.getDirection()
         ? var5
         : null;
   }

   private void renderPositionVisualization(WorldRenderEvent var1) {
      if (this.positionVisualization.get() && this.visualizedPos != null && mc.level != null) {
         long var2 = System.currentTimeMillis() - this.visualizationTime;
         if (var2 <= 400L) {
            int var4 = (int)(220.0F * (1.0F - (float)var2 / 400.0F));
            WorldEspShader.flushShapes(new AABB(this.visualizedPos).inflate(0.002), var4 << 24 | 6543080, true, true);
            WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix());
         }
      }
   }

   private void performPlacementAction() {
      boolean var1 = this.anchorAimPending;
      if (this.useAnchors.get()) {
         this.performAnchorAction();
         if (var1) {
            return;
         }
      }

      if (this.aimPending && this.currentPlacement != null) {
         this.aimPending = false;
         CrystalAura.CrystalAction var2 = this.currentPlacement;
         this.currentPlacement = null;
         if (!this.isLocalPlayerInvalid() && !this.shouldPause() && this.isValidTarget(this.target)) {
            Angle var3 = Angle.fromVector();
            boolean var4;
            if (var2.crystal() != null) {
               EndCrystal var5 = var2.crystal();
               if (!var5.isAlive()
                  || mc.level.getEntity(var5.getId()) != var5
                  || mc.player.getEyePosition().distanceTo(var5.position()) > this.actionDistance.get().floatValue()) {
                  return;
               }

               ServerProfile.DamageProfile var6_2 = new ServerProfile.DamageProfile(
                  CombatUtil.getExplosionDamage(var5.position(), this.target), CombatUtil.getExplosionDamage(var5.position(), mc.player)
               );
               if (!this.attackCrystal(var6_2)
                  || !VisibilityUtil.canSee(
                     mc.player.getEyePosition(), var3.getYaw(), var3.getPitch(), this.actionDistance.get().floatValue(), var5, !this.aimBehindObstacles.get()
                  )) {
                  return;
               }

               mc.gameMode.attack(mc.player, var5);
               mc.player.swing(InteractionHand.MAIN_HAND);
               this.slotCooldowns.put(var5.getId(), this.tickCounter + this.getServerProfile().cooldownTicks);
               this.pendingBase = null;
               var4 = true;
            } else {
               CrystalAura.CrystalAction var5_2 = this.attackCrystal(
                  var2.base(),
                  CombatUtil.calculateExplosionDamage(this.target, this.leadTargetBy.get().intValue()),
                  this.prepareBase.get() && this.attackCrystal(Items.OBSIDIAN)
               );
               if (var5_2 == null || var5_2.support() != var2.support()) {
                  return;
               }

               BlockHitResult var6 = this.attackCrystal(var2.hit(), var3);
               if (var6 == null) {
                  return;
               }

               var4 = this.findCrystalPlacement(var2.support() ? Items.OBSIDIAN : Items.END_CRYSTAL, var6);
               if (var4) {
                  this.pendingBase = var2.base();
                  this.placedCrystal = !var2.support();
                  this.baseExpiryTick = this.tickCounter + this.getServerProfile().cooldownTicks;
               }
            }

            if (var4) {
               this.nextActionTick = this.tickCounter + 1 + this.getServerProfile().delayTicks + this.cycleDelay.get().intValue();
            }
         }
      }
   }

   private CrystalAura.CrystalAction findCrystalPlacement() {
      if (!this.attackCrystal(Items.END_CRYSTAL)) {
         return null;
      }

      CrystalAura.CrystalAction var1 = null;
      AABB var2 = CombatUtil.calculateExplosionDamage(this.target, this.leadTargetBy.get().intValue());
      BlockPos var3 = BlockPos.containing(var2.getCenter().x, var2.minY, var2.getCenter().z);
      boolean var4 = this.prepareBase.get() && this.attackCrystal(Items.OBSIDIAN);

      for (BlockPos var6 : BlockPos.betweenClosed(var3.offset(-3, -2, -3), var3.offset(3, 1, 3))) {
         CrystalAura.CrystalAction var7 = this.attackCrystal(var6.immutable(), var2, var4);
         if (var7 != null
            && (var1 == null || var7.damage().isBetterThan(var1.damage()) || var7.damage().equals(var1.damage()) && !var7.support() && var1.support())) {
            var1 = var7;
         }
      }

      return var1;
   }

   private int getBreakUtil(Item var1) {
      int var2 = mc.player.getInventory().getSelectedSlot();
      if (mc.player.getInventory().getItem(var2).is(var1)) {
         return var2;
      }

      int var3 = this.inventoryStock.get() ? 36 : 9;

      for (int var4 = 0; var4 < var3; var4++) {
         if (mc.player.getInventory().getItem(var4).is(var1)) {
            return var4;
         }
      }

      return -1;
   }

   private boolean attackCrystal(Item var1) {
      return mc.player.getOffhandItem().is(var1) || this.getBreakUtil(var1) != -1;
   }

   private void renderPositionVisualization(PacketDirectionEvent var1) {
      if (var1.isReceive() && !var1.isCancelled()) {
         ClientLevel var2 = mc.level;
         if (var1.getPacket() instanceof ClientboundBlockUpdatePacket var3) {
            mc.execute(() -> {
               if (this.isEnabled() && this.isDonutMode() && mc.level == var2) {
                  this.invalidateBase(var3.getPos());
               }
            });
         } else if (var1.getPacket() instanceof ClientboundSectionBlocksUpdatePacket var4) {
            mc.execute(() -> {
               if (this.isEnabled() && this.isDonutMode() && mc.level == var2) {
                  var4.runUpdates((var1xx, var2xx) -> this.invalidateBase(var1xx));
               }
            });
         }
      }
   }

   private void clearAll() {
      this.pendingAction = null;
      this.restoreSlot();
      this.miningController.reset();
      this.getBreakUtil().setRotationTarget(this);
      this.placementCooldowns.clear();
      this.blockCooldowns.clear();
      this.renderTrails.clear();
      this.blockPos = this.lastFoundationPos = this.lastCrystalBase = null;
      this.failCount = 0;
      this.lastActionTime = 0L;
   }

   private void onUpdate(UpdateEvent var1) {
      if (this.isDonutMode()) {
         this.tickDonutMode();
      } else {
         this.pendingAction = null;
         this.attackPerformed = false;

         try {
            this.updateCrystalAura();
         } finally {
            if (!this.attackPerformed) {
               this.getBreakUtil().setRotationTarget(this);
            }
         }
      }
   }

   private boolean isDonutMode() {
      return this.mode.isMode(DONUT_SMP);
   }

   private static Vec3 attackCrystal(Vec3 var0, AABB var1) {
      return new Vec3(Math.clamp(var0.x, var1.minX, var1.maxX), Math.clamp(var0.y, var1.minY, var1.maxY), Math.clamp(var0.z, var1.minZ, var1.maxZ));
   }

   private void tickDonutMode() {
      this.currentPlacement = null;
      this.aimPending = false;
      this.anchorAimPending = false;
      this.anchorItem = null;
      this.activeAnchorHit = null;
      this.anchorExplode = false;
      if (this.isLocalPlayerInvalid()) {
         this.resetSession();
      } else {
         this.tickCounter++;
         this.slotCooldowns.entrySet().removeIf(var1x -> (Integer)var1x.getValue() <= this.tickCounter);
         if (this.shouldPause()) {
            this.pendingBase = null;
            this.target = null;
         } else {
            Player var1 = this.findTargetPlayer();
            if (var1 != this.target) {
               this.pendingBase = null;
               this.clearAnchorState();
            }

            this.target = var1;
            if (this.useAnchors.get()) {
               this.updateAnchor();
            } else {
               this.clearAnchorState();
            }

            if (this.target != null && this.tickCounter >= this.nextActionTick) {
               if (this.pendingBase != null) {
                  boolean var2 = this.placedCrystal && !mc.level.getEntitiesOfClass(EndCrystal.class, new AABB(this.pendingBase.above())).isEmpty();
                  if (var2 || this.tickCounter >= this.baseExpiryTick) {
                     this.pendingBase = null;
                  }
               }

               this.currentPlacement = this.findAttackableCrystal();
               if (this.currentPlacement == null && this.pendingBase == null) {
                  this.currentPlacement = this.findCrystalPlacement();
               }

               if (this.currentPlacement != null) {
                  this.visualizedPos = this.currentPlacement.base();
                  this.visualizationTime = System.currentTimeMillis();
               }
            }
         }
      }
   }

   private void renderVisualization(WorldRenderEvent var1) {
      if (this.isDonutMode()) {
         this.renderPositionVisualization(var1);
      } else if (this.visualization.get() && mc.level != null) {
         long var2 = System.currentTimeMillis();
         this.renderTrails.removeIf(var2x -> var2 - var2x.time >= 320L);

         for (CrystalAura.CrystalTrailMark var5 : this.renderTrails) {
            int var6 = (int)(200.0F * (1.0F - (float)(var2 - var5.time) / 320.0F));
            WorldEspShader.flushShapes(new AABB(var5.pos).inflate(0.002), var6 << 24 | 11814655, true, true);
         }

         if (this.miningController.getTargetPos() != null) {
            WorldEspShader.flushShapes(
               new AABB(this.miningController.getTargetPos()).deflate((1.0F - this.miningController.getProgress()) * 0.45), -1325422010, true, true
            );
         }

         WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix());
      } else {
         this.renderTrails.clear();
      }
   }

   private boolean attackCrystal(ServerProfile.DamageProfile var1) {
      return var1.isSafe(
         mc.player.getHealth() + mc.player.getAbsorptionAmount(),
         this.target.getHealth() + this.target.getAbsorptionAmount(),
         this.attackThreshold.get(),
         this.allowedSelfDamage.get(),
         this.healthRemaining.get()
      );
   }

   public CrystalAura() {
      super(CRYSTAL_AURA, CRYSTAL_AURA_DESCRIPTION, Category.Combat);
      this.mode = new ModeSetting(MODE, REALLYWORLD, REALLYWORLD, DONUT_SMP);
      this.targetRadius = new NumberSetting(TARGET_RADIUS, 8.0F, 4.0F, 12.0F, 0.5F);
      this.placeRange = new NumberSetting(PLACE_RANGE, 4.5F, 3.0F, 6.0F, 0.1F);
      this.explosionRange = new NumberSetting(EXPLOSION_RANGE, 3.0F, 1.0F, 6.0F, 0.1F);
      this.minEnemyDamage = new NumberSetting(MIN_ENEMY_DAMAGE, 3.0F, 1.0F, 20.0F, 0.5F);
      this.maxSelfDamage = new NumberSetting(MAX_SELF_DAMAGE, 8.0F, 0.0F, 20.0F, 0.5F);
      this.delayInTicks = new NumberSetting(DELAY_IN_TICKS, 0.0F, 0.0F, 5.0F, 1.0F);
      this.tickPredict = new NumberSetting(TICK_PREDICT, 2.0F, 0.0F, 4.0F, 1.0F);
      this.placeObsidian = new BooleanSetting(PLACE_OBSIDIAN, true);
      this.legit = new BooleanSetting(LEGIT, false);
      this.antiSuicide = new BooleanSetting(ANTI_SUICIDE, true);
      this.autoDig = new BooleanSetting(AUTO_DIG, true);
      this.placeCobweb = new BooleanSetting(PLACE_COBWEB, true);
      this.actThroughWalls = new BooleanSetting(ACT_THROUGH_WALLS, true);
      this.visualization = new BooleanSetting(VISUALIZATION, true);
      this.saveSelf = new BooleanSetting(SAVE_SELF, false);
      this.setting = new ModeSetting(SETTING, ATTACK, ATTACK, "Наводка", BLAST_PROTECTION);
      this.useAnchors = new BooleanSetting(USE_ANCHORS, false, () -> this.setting.isMode(ATTACK));
      this.enemySearch = new NumberSetting(ENEMY_SEARCH, 10.0F, 4.0F, 12.0F, 0.5F, () -> this.setting.isMode(ATTACK));
      this.actionDistance = new NumberSetting(ACTION_DISTANCE, 4.0F, 2.0F, 6.0F, 0.1F, () -> this.setting.isMode(ATTACK));
      this.attackThreshold = new NumberSetting(ATTACK_THRESHOLD, 2.0F, 0.5F, 20.0F, 0.5F, () -> this.setting.isMode(ATTACK));
      this.cycleDelay = new NumberSetting(CYCLE_DELAY, 0.0F, 0.0F, 5.0F, 1.0F, () -> this.setting.isMode(ATTACK));
      this.leadTargetBy = new NumberSetting(LEAD_TARGET_BY, 2.0F, 0.0F, 6.0F, 1.0F, () -> this.setting.isMode(ATTACK));
      this.anchorCharges = new NumberSetting(ANCHOR_CHARGES, 1.0F, 1.0F, 4.0F, 1.0F, () -> this.setting.isMode(ATTACK) && this.useAnchors.get());
      this.prepareBase = new BooleanSetting(PREPARE_BASE, true, () -> this.setting.isMode(ATTACK));
      this.returnHand = new BooleanSetting(RETURN_HAND, true, () -> this.setting.isMode(ATTACK));
      this.inventoryStock = new BooleanSetting(INVENTORY_STOCK, true, () -> this.setting.isMode(ATTACK));
      this.autoAim = new BooleanSetting(AUTO_AIM, true, () -> this.setting.isMode("Наводка"));
      this.rotationSpeed = new NumberSetting(ROTATION_SPEED, 100.0F, 10.0F, 100.0F, 5.0F, () -> this.setting.isMode("Наводка") && this.autoAim.get());
      this.aimSpread = new NumberSetting(AIM_SPREAD, 0.5F, 0.0F, 2.0F, 0.1F, () -> this.setting.isMode("Наводка") && this.autoAim.get());
      this.aimBehindObstacles = new BooleanSetting(AIM_BEHIND_OBSTACLES, false, () -> this.setting.isMode("Наводка"));
      this.allowedSelfDamage = new NumberSetting(ALLOWED_SELF_DAMAGE, 8.0F, 0.0F, 20.0F, 0.5F, () -> this.setting.isMode(BLAST_PROTECTION));
      this.healthRemaining = new NumberSetting(HEALTH_REMAINING, 0.5F, 0.5F, 10.0F, 0.5F, () -> this.setting.isMode(BLAST_PROTECTION));
      this.dontPlaceIf = new BooleanGroupSetting(
         DONT_PLACE_IF,
         () -> this.setting.isMode(BLAST_PROTECTION),
         new BooleanSetting(FOOD_USAGE, true),
         new BooleanSetting(MELEE, false),
         new BooleanSetting(TOTEM_SWAP, true),
         new BooleanSetting(NO_TOTEMS, false),
         new BooleanSetting(INCOMPLETE_ARMOR, false)
      );
      this.positionVisualization = new BooleanSetting(POSITION_VISUALIZATION, true);
      this.miningController = new MiningController(this);
      this.placementCooldowns = new HashMap<>();
      this.blockCooldowns = new HashMap<>();
      this.renderTrails = new ArrayList<>();
      this.returnSlot = -1;
      this.crystalSlot = -1;
      this.slotCooldowns = new HashMap<>();
      this.addSettings(
         this.mode,
         this.targetRadius,
         this.placeRange,
         this.explosionRange,
         this.minEnemyDamage,
         this.maxSelfDamage,
         this.delayInTicks,
         this.tickPredict,
         this.placeObsidian,
         this.legit,
         this.antiSuicide,
         this.autoDig,
         this.placeCobweb,
         this.actThroughWalls,
         this.visualization,
         this.saveSelf
      );
      this.addSettings(
         this.setting,
         this.useAnchors,
         this.enemySearch,
         this.actionDistance,
         this.attackThreshold,
         this.cycleDelay,
         this.leadTargetBy,
         this.anchorCharges,
         this.prepareBase,
         this.returnHand,
         this.inventoryStock,
         this.autoAim,
         this.rotationSpeed,
         this.aimSpread,
         this.aimBehindObstacles,
         this.allowedSelfDamage,
         this.healthRemaining,
         this.dontPlaceIf,
         this.positionVisualization
      );

      for (Setting<?> var2 : List.of(
         this.setting,
         this.useAnchors,
         this.enemySearch,
         this.actionDistance,
         this.attackThreshold,
         this.cycleDelay,
         this.leadTargetBy,
         this.prepareBase,
         this.returnHand,
         this.inventoryStock,
         this.autoAim,
         this.rotationSpeed,
         this.aimSpread,
         this.aimBehindObstacles,
         this.allowedSelfDamage,
         this.healthRemaining,
         this.dontPlaceIf,
         this.positionVisualization,
         this.anchorCharges
      )) {
         var2.visibleWhen(() -> this.isDonutMode());
      }

      for (Setting<?> var2 : List.of(
         this.targetRadius,
         this.placeRange,
         this.explosionRange,
         this.minEnemyDamage,
         this.maxSelfDamage,
         this.delayInTicks,
         this.tickPredict,
         this.placeObsidian,
         this.legit,
         this.antiSuicide,
         this.autoDig,
         this.placeCobweb,
         this.actThroughWalls,
         this.visualization,
         this.saveSelf
      )) {
         var2.visibleWhen(() -> !this.isDonutMode());
      }

      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate, 1);
      EventBus.subscribe(this, MovementPacketEvent.class, this::onMovementPacket, 4);
      EventBus.subscribe(this, PlayerTickEvent.class, this::getBreakUtil, 1);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::renderVisualization, 4);
      EventBus.subscribe(this, WorldRenderEvent.class, this::renderVisualization);
      EventBus.subscribe(this, WorldLoadEvent.class, var1 -> {
         this.clearAll();
         this.resetSession();
      });
      this.mode.setOnChange(this::resetState);
   }

   private float getMaxSelfDamage() {
      return this.antiSuicide.get() ? Math.max(0.0F, mc.player.getHealth() + mc.player.getAbsorptionAmount() - 1.0F) : MAX_DAMAGE;
   }

   private boolean trySaveSelfBlock(Player var1) {
      if (BlockUtil.findHotbarSlot(Items.OBSIDIAN) >= 0 && !(Math.abs(var1.getY() - mc.player.getY()) > 1.0)) {
         double var2 = var1.getX() - mc.player.getX();
         double var4 = var1.getZ() - mc.player.getZ();
         if (Math.hypot(var2, var4) > this.placeRange.get().floatValue() + 1.5) {
            return false;
         }

         Direction var6 = Math.abs(var2) > Math.abs(var4) ? (var2 > 0.0 ? Direction.EAST : Direction.WEST) : (var4 > 0.0 ? Direction.SOUTH : Direction.NORTH);
         BlockPos var7 = mc.player.blockPosition().relative(var6);
         return BlockUtil.randomJitter(var7) && this.tryPlaceFoundation(var7, true);
      } else {
         return false;
      }
   }

   private void clearAnchorState() {
      this.anchorPos = null;
      this.anchorSupport = null;
      this.anchorSide = null;
      this.anchorHit = null;
      this.anchorSupportHit = null;
      this.anchorDamage = null;
   }

   private void updateAnchor() {
      long var1 = System.currentTimeMillis();
      long var3 = (long)(this.cycleDelay.get() * 50.0F);
      if (var1 - this.lastAnchorTime >= var3) {
         if (this.anchorPos == null) {
            CrystalAura.AnchorPlacement var5_2 = this.findAnchorPlacement();
            if (var5_2 == null) {
               return;
            }

            this.anchorPos = var5_2.pos();
            this.anchorSupport = var5_2.support();
            this.anchorSide = var5_2.side();
            this.anchorHit = var5_2.hit();
            this.anchorSupportHit = var5_2.supportHit();
            this.anchorDamage = var5_2.damage();
         } else if (!mc.level.getBlockState(this.anchorPos).is(Blocks.RESPAWN_ANCHOR)) {
            CrystalAura.AnchorPlacement var5_2 = this.findAnchorPlacement();
            if (var5_2 == null) {
               this.anchorPos = null;
               this.anchorSupport = null;
               this.anchorSide = null;
               this.anchorHit = null;
               this.anchorSupportHit = null;
               this.anchorDamage = null;
               return;
            }

            this.anchorPos = var5_2.pos();
            this.anchorSupport = var5_2.support();
            this.anchorSide = var5_2.side();
            this.anchorHit = var5_2.hit();
            this.anchorSupportHit = var5_2.supportHit();
            this.anchorDamage = var5_2.damage();
         }

         BlockPos var5 = this.anchorPos;
         this.visualizedPos = var5;
         this.visualizationTime = var1;
         BlockState var6 = mc.level.getBlockState(var5);
         if (!var6.is(Blocks.RESPAWN_ANCHOR)) {
            if (this.anchorSupportHit != null && !mc.level.getBlockState(this.anchorSupport).isFaceSturdy(mc.level, this.anchorSupport, Direction.UP)) {
               if (this.prepareBase.get() && this.attackCrystal(Items.OBSIDIAN)) {
                  this.anchorItem = Items.OBSIDIAN;
                  this.activeAnchorHit = this.anchorSupportHit;
               }
            } else if (this.attackCrystal(Items.RESPAWN_ANCHOR) && this.anchorHit != null) {
               this.anchorItem = Items.RESPAWN_ANCHOR;
               this.activeAnchorHit = this.anchorHit;
            }
         } else {
            int var7 = (Integer)var6.getValue(RespawnAnchorBlock.CHARGE);
            if (var7 < this.anchorCharges.get().intValue()) {
               if (this.attackCrystal(Items.GLOWSTONE)) {
                  this.anchorItem = Items.GLOWSTONE;
                  this.activeAnchorHit = this.createAnchorHit(var5, true);
               }
            } else if (this.target != null) {
               ServerProfile.DamageProfile var8 = new ServerProfile.DamageProfile(
                  CombatUtil.getExplosionDamage(Vec3.atCenterOf(var5), this.target), CombatUtil.getExplosionDamage(Vec3.atCenterOf(var5), mc.player)
               );
               if (this.attackCrystal(var8)) {
                  this.anchorExplode = true;
               }
            }
         }
      }
   }

   private CrystalDamageCalc.AutoDigContext buildAutoDigContext() {
      HashSet<BlockPos> var1 = new HashSet<>(this.placementCooldowns.keySet());
      var1.addAll(this.blockCooldowns.keySet());
      return new CrystalDamageCalc.AutoDigContext(
         this.autoDig.get(), this.miningController.getTargetPos(), this.miningController.getProgress(), this.blockPos, var1
      );
   }

   private void selectHotbarSlot(int var1) {
      mc.player.getInventory().setSelectedSlot(var1);
      ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
   }

   private void switchToCrystalSlot() {
      int var1 = BlockUtil.findHotbarSlot(Items.END_CRYSTAL);
      if (var1 >= 0) {
         int var2 = mc.player.getInventory().getSelectedSlot();
         if (this.returnSlot < 0 || var2 != this.crystalSlot) {
            this.returnSlot = var2;
         }

         this.crystalSlot = var1;
         this.getBreakUtil().selectSlot(var1);
      }
   }

   private boolean applyAimRotation(BlockPos var1) {
      InteractionHand var2 = InteractionHand.MAIN_HAND;
      ItemStack var3 = mc.player.getMainHandItem();
      ItemStack var4 = mc.player.getOffhandItem();
      if (var3.is(Items.GLOWSTONE) || var3.is(Items.RESPAWN_ANCHOR)) {
         if (!var4.is(Items.GLOWSTONE) && !var4.is(Items.RESPAWN_ANCHOR)) {
            var2 = InteractionHand.OFF_HAND;
         } else {
            int var5 = mc.player.getInventory().getSelectedSlot();

            for (int var6 = 0; var6 < 9; var6++) {
               if (mc.player.getInventory().getItem(var6).isEmpty()) {
                  this.selectHotbarSlot(var6);
                  boolean var7 = this.attackCrystal(InteractionHand.MAIN_HAND, this.createAnchorHit(var1, true));
                  this.selectHotbarSlot(var5);
                  return var7;
               }
            }
         }
      }

      return this.attackCrystal(var2, this.createAnchorHit(var1, true));
   }

   private void getBreakUtil(PlayerTickEvent var1) {
      if (this.isDonutMode()) {
         this.performPlacementAction();
      } else {
         CrystalAura.CrystalActionRecord var2 = this.pendingAction;
         this.pendingAction = null;
         if (!this.canAct()) {
            this.restoreSlot();
            this.miningController.reset();
         } else {
            if (var2 != null && var2.tick == mc.player.tickCount && this.getBreakUtil().canInteract(this)) {
               boolean var3 = var2.crystal != null
                  ? this.attackCrystal(var2.crystal)
                  : (
                     var2.web
                        ? this.getBreakUtil().placeBlock(this, var2.base, Items.COBWEB, this.placeRange.get().floatValue(), this.actThroughWalls.get())
                        : (
                           var2.foundation
                              ? this.getBreakUtil().placeBlock(this, var2.base, Items.OBSIDIAN, this.placeRange.get().floatValue())
                              : this.placeCrystalAt(var2.base)
                        )
                  );
               if (var3) {
                  this.lastActionTime = System.currentTimeMillis();
                  BlockPos var4 = var2.crystal == null ? var2.base : var2.crystal.blockPosition();
                  this.getBreakUtil().placeBlock(var4);
                  this.renderTrails.add(new CrystalAura.CrystalTrailMark(var4, this.lastActionTime));
                  if (var2.foundation) {
                     this.lastFoundationPos = var2.base;
                     this.foundationTick = mc.player.tickCount;
                  }
               }
            }

            this.miningController.update(this.placeRange.get());
         }
      }
   }

   private boolean renderPositionVisualization(Player var1) {
      BlockPos var2 = var1.blockPosition();
      if (!BlockUtil.canPlaceBlock(var2, Items.COBWEB)) {
         return false;
      } else {
         BlockUtil.PlacementTarget var3 = BlockUtil.canPlaceBlock(var2, mc.player.getEyePosition(), this.placeRange.get().floatValue());
         if (var3 != null && this.getBreakUtil().placeBlock(this, var3.aim(), 180.0F, 8)) {
            this.attackPerformed = true;
            this.getBreakUtil().placeBlock(var2);
            this.pendingAction = new CrystalAura.CrystalActionRecord(var2, null, false, true, mc.player.tickCount);
            return true;
         } else {
            return false;
         }
      }
   }

   private EndCrystal findRecentCrystal() {
      if (this.lastCrystalBase != null && mc.player.tickCount - this.lastCrystalTick <= 20) {
         for (EndCrystal var2 : mc.level.getEntitiesOfClass(EndCrystal.class, new AABB(this.lastCrystalBase).inflate(0.5))) {
            if (var2.isAlive()
               && var2.position().distanceToSqr(Vec3.atBottomCenterOf(this.lastCrystalBase)) < 1.0
               && BlockUtil.distanceToBoxSq(mc.player.getEyePosition(), var2.getBoundingBox()) <= this.explosionRange.get() * this.explosionRange.get()
               && BlockUtil.canPlaceBlock(var2.position(), mc.player) < this.getMaxSelfDamage()) {
               return var2;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   private boolean shouldPause() {
      if (mc.gui.screen() != null || mc.player.containerMenu != mc.player.inventoryMenu) {
         return true;
      }

      if (this.dontPlaceIf.enabledFor(FOOD_USAGE) && mc.player.isUsingItem()) {
         return true;
      }

      AttackAura var1 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      if (this.dontPlaceIf.enabledFor(MELEE) && var1 != null && var1.isEnabled() && var1.findTarget() != null) {
         return true;
      }

      if (this.dontPlaceIf.enabledFor(TOTEM_SWAP) && DeepSeekClient.getInstance().getHandlerManager().getBundleManager().isBusy(AUTO_TOTEM)) {
         return true;
      }

      if (this.dontPlaceIf.enabledFor(NO_TOTEMS) && !this.hasTotem()) {
         return true;
      }

      if (this.dontPlaceIf.enabledFor(INCOMPLETE_ARMOR)) {
         for (EquipmentSlot var5 : EQUIPMENTSLOT_TABLE) {
            if (mc.player.getItemBySlot(var5).isEmpty()) {
               return true;
            }
         }
      }

      return false;
   }

   private ServerProfile.CrystalTuning getServerProfile() {
      return ServerProfile.CrystalTuning.DONUT;
   }

   private boolean isValidTarget(Player var1) {
      if (var1 == null
         || var1 == mc.player
         || !var1.isAlive()
         || var1.isSpectator()
         || var1.isCreative()
         || mc.player.distanceTo(var1) > this.enemySearch.get()) {
         return false;
      }

      if (DeepSeekClient.getInstance().getFriendManager().isFriend(var1.getName().getString())) {
         return false;
      }

      AntiBot var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AntiBot.class);
      return var2 == null || !var2.isEnabled() || !var2.isBot(var1);
   }

   private void performAnchorAction() {
      if (this.anchorAimPending && this.anchorPos != null) {
         this.anchorAimPending = false;
         boolean var1;
         if (this.anchorExplode) {
            var1 = this.applyAimRotation(this.anchorPos);
            if (var1) {
               this.clearAnchorState();
            }
         } else {
            if (this.anchorItem == null || this.activeAnchorHit == null) {
               return;
            }

            var1 = this.findCrystalPlacement(this.anchorItem, this.activeAnchorHit);
         }

         this.anchorItem = null;
         this.activeAnchorHit = null;
         this.anchorExplode = false;
         if (var1) {
            this.lastAnchorTime = System.currentTimeMillis();
         }
      }
   }

   @Override
   public void onDisable() {
      this.clearAll();
      this.resetSession();
      super.onDisable();
   }

   private boolean findCrystalPlacement(Item var1, BlockHitResult var2) {
      if (mc.player.getOffhandItem().is(var1)) {
         return this.attackCrystal(InteractionHand.OFF_HAND, var2);
      }

      int var3 = this.getBreakUtil(var1);
      if (var3 < 0) {
         return false;
      }

      int var4 = mc.player.getInventory().getSelectedSlot();
      boolean var5 = var3 >= 9;
      if (var5) {
         InteractionHelper.moveStackToSlot(var3, var4);
      }

      try {
         this.selectHotbarSlot(var5 ? var4 : var3);
         return this.attackCrystal(InteractionHand.MAIN_HAND, var2);
      } finally {
         if (var5) {
            InteractionHelper.moveStackToSlot(var3, var4);
         }

         if (var5 || this.returnHand.get()) {
            this.selectHotbarSlot(var4);
         }
      }
   }

   private CrystalAura.AnchorPlacement findAnchorPlacement() {
      if (this.target == null) {
         return null;
      }

      Vec3 var1 = mc.player.getEyePosition();
      AABB var2 = CombatUtil.calculateExplosionDamage(this.target, this.leadTargetBy.get().intValue());
      BlockPos var3 = BlockPos.containing(var2.getCenter().x, var2.minY, var2.getCenter().z);
      CrystalAura.AnchorPlacement var4 = null;

      for (BlockPos var6 : BlockPos.betweenClosed(var3.offset(-4, -2, -4), var3.offset(4, 2, 4))) {
         var6 = var6.immutable();
         if (mc.level.getWorldBorder().isWithinBounds(var6)
            && !mc.level.isOutsideBuildHeight(var6)
            && !(var1.distanceTo(Vec3.atCenterOf(var6)) > this.actionDistance.get().floatValue())) {
            boolean var7 = mc.level.getBlockState(var6).is(Blocks.RESPAWN_ANCHOR);
            BlockHitResult var9 = null;
            BlockPos var10 = null;
            Direction var11 = null;
            BlockHitResult var8;
            if (var7) {
               var8 = this.createAnchorHit(var6, true);
            } else {
               if (!this.attackCrystal(Items.RESPAWN_ANCHOR)
                  || !mc.level.getBlockState(var6).canBeReplaced()
                  || !mc.level.getFluidState(var6).isEmpty()
                  || !mc.level.getEntities((Entity)null, new AABB(var6), Entity::isAlive).isEmpty()) {
                  continue;
               }

               CombatUtil.PlacementCandidate var12 = CombatUtil.calculateExplosionDamage(
                  var6, var1, this.actionDistance.get().floatValue(), this.aimBehindObstacles.get()
               );
               if (var12 != null) {
                  var10 = var12.support();
                  var11 = var12.side();
                  var8 = new BlockHitResult(var12.aim(), var12.side(), var12.support(), false);
               } else {
                  if (!this.prepareBase.get() || !this.attackCrystal(Items.OBSIDIAN)) {
                     continue;
                  }

                  BlockPos var13_2 = var6.below();
                  if (!mc.level.getBlockState(var13_2).canBeReplaced()
                     || !mc.level.getFluidState(var13_2).isEmpty()
                     || !mc.level.getEntities((Entity)null, new AABB(var13_2), Entity::isAlive).isEmpty()) {
                     continue;
                  }

                  CombatUtil.PlacementCandidate var14 = CombatUtil.calculateExplosionDamage(
                     var13_2, var1, this.actionDistance.get().floatValue(), this.aimBehindObstacles.get()
                  );
                  if (var14 == null) {
                     continue;
                  }

                  var10 = var13_2;
                  var11 = Direction.UP;
                  var8 = new BlockHitResult(Vec3.atCenterOf(var13_2).add(0.0, 0.5, 0.0), Direction.UP, var13_2, false);
                  var9 = new BlockHitResult(var14.aim(), var14.side(), var14.support(), false);
               }
            }

            if (var8 != null && CombatUtil.getExplosionDamage(Vec3.atCenterOf(var6), var2.getCenter())) {
               Vec3 var12_2 = Vec3.atCenterOf(var6);
               ServerProfile.DamageProfile var13 = new ServerProfile.DamageProfile(
                  CombatUtil.getExplosionDamage(var12_2, this.target), CombatUtil.getExplosionDamage(var12_2, mc.player)
               );
               if (this.attackCrystal(var13) && (var4 == null || this.attackCrystal(var13, var4.damage()))) {
                  var4 = new CrystalAura.AnchorPlacement(var6, var10, var11, var8, var9, var13);
               }
            }
         }
      }

      return var4;
   }

   private boolean attackCrystal(CrystalDamageCalc.AutoDigContext var1) {
      BlockPos var2 = this.miningController.getTargetPos();
      if (var2 != null && CrystalDamageCalc.isValidBasePos(var2, mc.player.getEyePosition(), this.placeRange.get(), var1)) {
         this.restoreSlot();
         this.miningController.getState(var2, 180.0F);
         this.attackPerformed = this.getRotationManager().isOwnerRotating(this);
         this.getBreakUtil().placeBlock(var2);
         return true;
      } else {
         return false;
      }
   }

   private void renderVisualization(PacketDirectionEvent var1) {
      if (this.isDonutMode()) {
         this.renderPositionVisualization(var1);
      }
   }

   private boolean tryPlaceFoundation(BlockPos var1, boolean var2) {
      Vec3 var3;
      if (var2) {
         this.restoreSlot();
         BlockUtil.PlacementTarget var4 = BlockUtil.canPlaceBlock(var1, mc.player.getEyePosition(), this.placeRange.get().floatValue());
         if (var4 == null || BlockUtil.findHotbarSlot(Items.OBSIDIAN) < 0) {
            return false;
         }

         var3 = var4.aim();
      } else {
         if (var1.equals(this.lastFoundationPos) && mc.player.tickCount - this.foundationTick < 2) {
            return false;
         }

         var3 = BlockUtil.getRandomizedCenter(var1);
      }

      if (!this.getBreakUtil().placeBlock(this, var3, 180.0F, 8)) {
         return false;
      }

      this.attackPerformed = true;
      this.getBreakUtil().placeBlock(var1);
      this.getBreakUtil().placeBlock(var1.above());
      this.pendingAction = new CrystalAura.CrystalActionRecord(var1, null, var2, false, mc.player.tickCount);
      return true;
   }

   private CrystalAura.CrystalAction findAttackableCrystal() {
      CrystalAura.CrystalAction var1 = null;
      Vec3 var2 = mc.player.getEyePosition();
      AABB var3 = CombatUtil.calculateExplosionDamage(this.target, this.leadTargetBy.get().intValue());

      for (Entity var5 : mc.level.entitiesForRendering()) {
         if (var5 instanceof EndCrystal var6
            && var6.isAlive()
            && !this.slotCooldowns.containsKey(var6.getId())
            && !(var2.distanceTo(var6.position()) > this.actionDistance.get().floatValue())
            && CombatUtil.getExplosionDamage(var6.position().add(0.0, 0.01, 0.0), var3.getCenter())) {
            Vec3 var7 = attackCrystal(var2, var6.getBoundingBox().deflate(0.05));
            if (this.aimBehindObstacles.get() || CombatUtil.getExplosionDamage(var2, var7)) {
               ServerProfile.DamageProfile var8 = new ServerProfile.DamageProfile(
                  CombatUtil.getExplosionDamage(var6.position(), this.target), CombatUtil.getExplosionDamage(var6.position(), mc.player)
               );
               if (this.attackCrystal(var8) && var8.isBetterThan(var1 == null ? null : var1.damage())) {
                  var1 = new CrystalAura.CrystalAction(var6, var6.blockPosition().below(), null, false, var7, var8);
               }
            }
         }
      }

      return var1;
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.resetState();
   }

   private void resetSession() {
      this.target = null;
      this.currentPlacement = null;
      this.pendingBase = null;
      this.placedCrystal = false;
      this.aimPending = false;
      this.anchorAimPending = false;
      this.slotCooldowns.clear();
      this.tickCounter = this.nextActionTick = this.baseExpiryTick = this.nextJitterTick = 0;
      this.aimYawOffset = this.aimPitchOffset = 0.0F;
      this.visualizedPos = null;
      this.visualizationTime = 0L;
      this.clearAnchorState();
      this.anchorItem = null;
      this.activeAnchorHit = null;
      this.anchorExplode = false;
      this.lastAnchorTime = 0L;
   }

   private BlockHitResult createAnchorHit(BlockPos var1, boolean var2) {
      if (var2) {
         return new BlockHitResult(Vec3.atCenterOf(var1).add(0.0, 0.5, 0.0), Direction.UP, var1, false);
      }

      BlockPos var3 = this.anchorSupport != null ? this.anchorSupport : var1.below();
      Direction var4 = this.anchorSide != null ? this.anchorSide : Direction.UP;
      return new BlockHitResult(Vec3.atCenterOf(var3).add(var4.getStepX() * 0.5, var4.getStepY() * 0.5, var4.getStepZ() * 0.5), var4, var3, false);
   }

   private boolean canAct() {
      return mc.player != null
         && mc.level != null
         && mc.gameMode != null
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && !mc.player.isPassenger()
         && !mc.player.isUsingItem()
         && mc.gui.screen() == null;
   }

   private void restoreSlot() {
      if (this.returnSlot >= 0 && mc.player != null && mc.player.getInventory().getSelectedSlot() == this.crystalSlot) {
         this.getBreakUtil().selectSlot(this.returnSlot);
      }

      this.returnSlot = this.crystalSlot = -1;
   }

   private CrystalAura.CrystalAction attackCrystal(BlockPos var1, AABB var2, boolean var3) {
      if (mc.level.getWorldBorder().isWithinBounds(var1)
         && !mc.level.isOutsideBuildHeight(var1)
         && !mc.level.isOutsideBuildHeight(var1.above(2))
         && !(var2.minY < var1.getY() + 1)) {
         boolean var4 = !CombatUtil.isObsidianOrBedrock(var1);
         if (!var4
            || var3
               && mc.level.getBlockState(var1).canBeReplaced()
               && mc.level.getFluidState(var1).isEmpty()
               && mc.level.getEntities((Entity)null, new AABB(var1), Entity::isAlive).isEmpty()) {
            BlockState var5 = mc.level.getBlockState(var1.above());
            if (var5.isAir() && !CombatUtil.hasEntityAbove(var1.above())) {
               Vec3 var6 = Vec3.atBottomCenterOf(var1.above());
               Vec3 var7 = mc.player.getEyePosition();
               if (!(var7.distanceTo(var6) > this.actionDistance.get().floatValue())
                  && CombatUtil.getExplosionDamage(var6.add(0.0, 0.01, 0.0), var2.getCenter())) {
                  BlockHitResult var8;
                  if (var4) {
                     CombatUtil.PlacementCandidate var9_2 = CombatUtil.calculateExplosionDamage(
                        var1, var7, this.actionDistance.get().floatValue(), this.aimBehindObstacles.get()
                     );
                     if (var9_2 == null) {
                        return null;
                     }

                     var8 = new BlockHitResult(var9_2.aim(), var9_2.side(), var9_2.support(), false);
                  } else {
                     var8 = CombatUtil.calculateExplosionDamage(var1, null, var7, this.actionDistance.get().floatValue(), this.aimBehindObstacles.get());
                  }

                  if (var8 == null) {
                     return null;
                  }

                  ServerProfile.DamageProfile var9 = new ServerProfile.DamageProfile(
                     CombatUtil.calculateExplosionDamage(var1, this.target, var2),
                     CombatUtil.calculateExplosionDamage(var1, mc.player, mc.player.getBoundingBox())
                  );
                  return this.attackCrystal(var9) ? new CrystalAura.CrystalAction(null, var1, var8, var4, var8.getLocation(), var9) : null;
               } else {
                  return null;
               }
            } else {
               return null;
            }
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   private void onMovementPacket(MovementPacketEvent var1) {
      if (this.isDonutMode()) {
         this.applyAimRotation(var1);
      }
   }

   private record AnchorPlacement(
      BlockPos pos, BlockPos support, Direction side, BlockHitResult hit, BlockHitResult supportHit, ServerProfile.DamageProfile damage
   ) {
   }

   private record CrystalAction(EndCrystal crystal, BlockPos base, BlockHitResult hit, boolean support, Vec3 aim, ServerProfile.DamageProfile damage) {
   }

   private record CrystalActionRecord(BlockPos base, EndCrystal crystal, boolean foundation, boolean web, int tick) {
   }

   private record CrystalTrailMark(BlockPos pos, long time) {
   }
}
