package sg.ec;

import java.util.ArrayDeque;
import java.util.UUID;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public final class AimBot extends Module {
   private AimBot.PendingAttack pendingShot;
   private final ArrayDeque<Vec3> positionHistory;
   private static final String CROSSBOW = "Арбалет";
   private static final String WEAPONS = "Оружие";
   private final NumberSetting captureRange;
   private static final double maxDistanceConstant = Double.MAX_VALUE;
   private MovementPacketEvent lastMovementPacket;
   private static final String TRIDENT = "Трезубец";
   private static final String LEAD_CORRECTION = "Поправка упреждения";
   private Player trackedPlayer;
   private final NumberSetting captureAngle;
   private static final String CAPTURE_ANGLE = "Угол захвата";
   private static final String AIMBOT = "AimBot";
   private boolean simulatingClick;
   private final BooleanSetting autoShoot;
   private final NumberSetting leadCorrection;
   private final BooleanGroupSetting weapons;
   private static final String CAPTURE_RANGE = "Дальность захвата";
   private int lastPositionTick;
   private static final String AUTO_SHOOT = "Автовыстрел";
   private Angle angle;
   private static final String AIM_BOW_AT_PLAYER = "Наводит лук, арбалет и трезубец на игрока";

   private void updatePositionHistory(Player var1) {
      if (var1 != this.trackedPlayer) {
         this.trackedPlayer = var1;
         this.positionHistory.clear();
         this.lastPositionTick = -1;
      }

      if (var1 != null && this.lastPositionTick != mc.player.tickCount) {
         if (this.lastPositionTick != mc.player.tickCount - 1
            || !this.positionHistory.isEmpty() && this.positionHistory.getLast().distanceToSqr(var1.position()) > 16.0) {
            this.positionHistory.clear();
         }

         this.lastPositionTick = mc.player.tickCount;
         this.positionHistory.addLast(var1.position());

         while (this.positionHistory.size() > 8) {
            this.positionHistory.removeFirst();
         }
      }
   }

   private boolean isValidTarget(Player var1) {
      if (var1 == null
         || var1 == mc.player
         || !var1.isAlive()
         || var1.isSpectator()
         || var1.isCreative()
         || mc.level.getEntity(var1.getId()) != var1
         || mc.player.distanceTo(var1) > this.captureRange.get()
         || !mc.player.hasLineOfSight(var1)) {
         return false;
      }

      if (DeepSeekClient.getInstance().getFriendManager().isFriend(var1.getName().getString())) {
         return false;
      }

      AntiBot var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AntiBot.class);
      return var2 == null || !var2.isEnabled() || !var2.isBot(var1);
   }

   @Override
   public void onEnable() {
      this.resetState();
      super.onEnable();
   }

   private void onMovementPacket(MovementPacketEvent var1) {
      if (!var1.isCancelled() && this.pendingShot != null && this.isReady()) {
         if (!this.isValidShot(this.pendingShot)) {
            this.pendingShot = null;
         } else if (!this.isValidTarget(this.pendingShot.target)) {
            this.executeFlaggedShot();
         } else {
            double var2 = this.pendingShot.itemUsePhase == ItemInteractionEvent.ItemUsePhase.RELEASE
               ? this.updatePositionHistory(this.pendingShot.stack)
               : this.getCrossbowCharge(this.pendingShot.stack);
            ProjectileSolver.AimSolution var4 = var2 > 0.0 ? this.updatePositionHistory(this.pendingShot.target, var2, this.pendingShot.itemUsePhase) : null;
            if (var4 == null) {
               this.executeFlaggedShot();
            } else if (!(Math.abs(Mth.wrapDegrees(var1.getYaw() - mc.player.getYRot())) > 0.01) && !(Math.abs(var1.getPitch() - mc.player.getXRot()) > 0.01)) {
               Angle var5 = new Angle(var4.yaw(), var4.pitch());
               this.getRotationManager().rotateTo(var5, 360.0F, 90.0F, 90.0F, 90.0F, 1, 10);
               var1.setYaw(mc.player.getYRot());
               var1.setPitch(mc.player.getXRot());
               this.angle = var5;
               this.lastMovementPacket = var1;
            }
         }
      }
   }

   private void executeShot(AimBot.PendingAttack var1) {
      this.simulatingClick = true;

      try {
         if (var1.itemUsePhase == ItemInteractionEvent.ItemUsePhase.RELEASE) {
            mc.gameMode.releaseUsingItem(mc.player);
         } else {
            InteractionResult var2 = mc.gameMode.useItem(mc.player, var1.hand);
            if (var2.consumesAction()) {
               mc.player.swing(var1.hand);
            }
         }
      } finally {
         this.simulatingClick = false;
      }
   }

   private void onUpdate(UpdateEvent var1) {
      this.lastMovementPacket = null;
      this.angle = null;
      if (!this.isReady()) {
         this.resetState();
      } else {
         if (this.pendingShot != null && (!this.isValidShot(this.pendingShot) || mc.player.tickCount > this.pendingShot.expiresAtTick)) {
            AimBot.PendingAttack var2_2 = this.pendingShot;
            this.pendingShot = null;
            if (var2_2.confirmed && this.isValidShot(var2_2)) {
               this.executeShot(var2_2);
            }
         }

         Player var2 = this.pendingShot == null ? this.onPlayerTick() : this.pendingShot.target;
         this.updatePositionHistory(var2);
         if (this.pendingShot == null && this.autoShoot.get() && var2 != null) {
            for (InteractionHand var6 : InteractionHand.values()) {
               ItemStack var7 = mc.player.getItemInHand(var6);
               if (this.getCrossbowCharge(var7) > 0.0 && !mc.player.isUsingItem()) {
                  this.updatePositionHistory(var2, var6, ItemInteractionEvent.ItemUsePhase.USE, false);
                  return;
               }
            }

            if (mc.player.isUsingItem()) {
               ItemStack var3 = mc.player.getUseItem();
               int var4 = var3.getItem() instanceof BowItem ? 20 : 10;
               if (mc.player.getTicksUsingItem() >= var4 && this.updatePositionHistory(var3) > 0.0) {
                  this.updatePositionHistory(var2, mc.player.getUsedItemHand(), ItemInteractionEvent.ItemUsePhase.RELEASE, false);
               }
            }
         }
      }
   }

   private void resetState() {
      this.positionHistory.clear();
      this.trackedPlayer = null;
      this.lastPositionTick = -1;
      this.pendingShot = null;
      this.lastMovementPacket = null;
      this.angle = null;
      this.simulatingClick = false;
   }

   private void updatePositionHistory(ItemInteractionEvent var1) {
      if (!this.simulatingClick && !var1.isCancelled() && this.isReady() && var1.player == mc.player) {
         if (this.pendingShot != null
            && this.isValidShot(this.pendingShot)
            && this.pendingShot.hand == var1.hand
            && this.pendingShot.itemUsePhase == var1.itemUsePhase) {
            this.pendingShot.confirmed = true;
            var1.setCancelled(true);
         } else {
            ItemStack var2 = mc.player.getItemInHand(var1.hand);
            double var3 = var1.itemUsePhase == ItemInteractionEvent.ItemUsePhase.RELEASE ? this.updatePositionHistory(var2) : this.getCrossbowCharge(var2);
            if (!(var3 <= 0.0)) {
               Player var5 = this.onPlayerTick();
               if (var5 != null) {
                  this.updatePositionHistory(var5);
                  if (this.updatePositionHistory(var5, var3, var1.itemUsePhase) != null) {
                     this.updatePositionHistory(var5, var1.hand, var1.itemUsePhase, true);
                     var1.setCancelled(true);
                  }
               }
            }
         }
      }
   }

   private static ProjectileSolver.Point3d updatePositionHistory(Vec3 var0) {
      return new ProjectileSolver.Point3d(var0.x, var0.y, var0.z);
   }

   private void onPlayerTick(PlayerTickEvent var1) {
      MovementPacketEvent var2 = this.lastMovementPacket;
      Angle var3 = this.angle;
      this.lastMovementPacket = null;
      this.angle = null;
      if (var2 != null && var3 != null && !var2.isCancelled() && this.pendingShot != null && this.isReady()) {
         if (!this.isValidShot(this.pendingShot)) {
            this.pendingShot = null;
         } else if (!this.isValidTarget(this.pendingShot.target)) {
            this.executeFlaggedShot();
         } else if (!(new Angle(var2.getYaw(), var2.getPitch()).lerpVector(var3) > 0.5)
            && !(Angle.fromVector().lerpVector(var3) > 0.5)
            && !(new Angle(mc.player).lerpVector(var3) > 0.5)) {
            AimBot.PendingAttack var4 = this.pendingShot;
            this.pendingShot = null;
            this.executeShot(var4);
         }
      }
   }

   private void executeFlaggedShot() {
      AimBot.PendingAttack var1 = this.pendingShot;
      this.pendingShot = null;
      if (var1.confirmed && this.isValidShot(var1)) {
         this.executeShot(var1);
      }
   }

   private double getCrossbowCharge(ItemStack var1) {
      if (var1.getItem() instanceof CrossbowItem && this.weapons.enabledFor(CROSSBOW) && !mc.player.getCooldowns().isOnCooldown(var1)) {
         ChargedProjectiles var2 = (ChargedProjectiles)var1.get(DataComponents.CHARGED_PROJECTILES);
         return var2 != null && !var2.isEmpty() && !var2.contains(Items.FIREWORK_ROCKET) ? 3.15 : -1.0;
      } else {
         return -1.0;
      }
   }

   private boolean isReady() {
      return mc.player != null
         && mc.level != null
         && mc.gameMode != null
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && !mc.player.isPassenger()
         && mc.gui.screen() == null;
   }

   private double updatePositionHistory(ItemStack var1) {
      if (mc.player.isUsingItem() && mc.player.getUseItem() == var1) {
         int var2 = mc.player.getTicksUsingItem();
         if (var1.getItem() instanceof BowItem && this.weapons.enabledFor("Лук")) {
            float var3 = BowItem.getPowerForTime(var2);
            return var3 >= 0.1F ? var3 * 3.0F : -1.0;
         } else {
            return var1.getItem() instanceof TridentItem
                  && this.weapons.enabledFor(TRIDENT)
                  && var2 >= 10
                  && !var1.nextDamageWillBreak()
                  && EnchantmentHelper.getTridentSpinAttackStrength(var1, mc.player) == 0.0F
               ? 2.5
               : -1.0;
         }
      } else {
         return -1.0;
      }
   }

   public AimBot() {
      super(AIMBOT, AIM_BOW_AT_PLAYER, Category.Combat);
      this.weapons = new BooleanGroupSetting(
         WEAPONS, new BooleanSetting("Лук", true), new BooleanSetting(CROSSBOW, true), new BooleanSetting(TRIDENT, true)
      );
      this.captureRange = new NumberSetting(CAPTURE_RANGE, 20.0F, 3.0F, 60.0F, 1.0F);
      this.captureAngle = new NumberSetting(CAPTURE_ANGLE, 60.0F, 10.0F, 180.0F, 1.0F);
      this.leadCorrection = new NumberSetting(LEAD_CORRECTION, 0.0F, 0.0F, 10.0F, 1.0F);
      this.autoShoot = new BooleanSetting(AUTO_SHOOT, false);
      this.positionHistory = new ArrayDeque<>();
      this.lastPositionTick = -1;
      this.addSettings(this.weapons, this.captureRange, this.captureAngle, this.leadCorrection, this.autoShoot);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, ItemInteractionEvent.class, this::updatePositionHistory, 4);
      EventBus.subscribe(this, MovementPacketEvent.class, this::onMovementPacket, 4);
      EventBus.subscribe(this, PlayerTickEvent.class, this::onPlayerTick);
      EventBus.subscribe(this, WorldLoadEvent.class, var1 -> this.resetState());
   }

   private void updatePositionHistory(Player var1, InteractionHand var2, ItemInteractionEvent.ItemUsePhase var3, boolean var4) {
      this.pendingShot = new AimBot.PendingAttack(var1, var2, var3, mc.player.getItemInHand(var2), var4, mc.player.tickCount + 6);
   }

   @Override
   public void onDisable() {
      this.resetState();
      super.onDisable();
   }

   private boolean updatePositionHistory(Vec3 var1, double var2, Vec3 var4, ProjectileSolver.AimSolution var5) {
      Vec3 var6 = Vec3.directionFromRotation(var5.pitch(), var5.yaw()).scale(var2).add(var4);
      Vec3 var7 = var1;

      for (double var8 = 0.0; var8 < var5.flightTicks(); var8++) {
         Vec3 var10 = var7.add(var6.scale(Math.min(1.0, var5.flightTicks() - var8)));
         if (mc.level.clip(new ClipContext(var7, var10, Block.COLLIDER, Fluid.ANY, mc.player)).getType() != Type.MISS) {
            return false;
         }

         var7 = var10;
         var6 = var6.scale(0.99).add(0.0, -0.05, 0.0);
      }

      return true;
   }

   private ProjectileSolver.AimSolution updatePositionHistory(Player var1, double var2, ItemInteractionEvent.ItemUsePhase var4) {
      Vec3 var5 = var1.position().subtract(new Vec3(var1.xo, var1.yo, var1.zo));
      double var6 = 0.0;
      double var8 = 0.0;
      if (this.trackedPlayer == var1 && this.positionHistory.size() >= 4) {
         ProjectileSolver.MotionEstimate var10_2 = ProjectileSolver.determinant3x3(this.positionHistory.stream().mapToDouble(var0 -> var0.x).toArray());
         ProjectileSolver.MotionEstimate var11 = ProjectileSolver.determinant3x3(this.positionHistory.stream().mapToDouble(var0 -> var0.z).toArray());
         var5 = new Vec3(var10_2.velocity(), var5.y, var11.velocity());
         var6 = var10_2.acceleration();
         var8 = var11.acceleration();
      }

      if (var1.onGround()) {
         var5 = new Vec3(var5.x, 0.0, var5.z);
      }

      Vec3 var10 = mc.player.getEyePosition().add(0.0, -0.1, 0.0);
      Vec3 var11_2 = this.updatePositionHistory(var4);
      ProjectileSolver.TargetMotion var12 = new ProjectileSolver.TargetMotion(
         updatePositionHistory(var1.getBoundingBox().getCenter()), var1.getBoundingBox().minY, var1.onGround(), updatePositionHistory(var5), var6, var8
      );
      double var13 = this.updatePositionHistory(mc.player.getUUID()) / 50.0
         + this.updatePositionHistory(var1.getUUID()) / 100.0
         + this.leadCorrection.get().floatValue()
         + 1.0;
      ProjectileSolver.AimSolution var15 = ProjectileSolver.determinant3x3(updatePositionHistory(var10), var2, updatePositionHistory(var11_2), var12, var13);
      return var15 != null && this.updatePositionHistory(var10, var2, var11_2, var15) ? var15 : null;
   }

   private boolean isValidShot(AimBot.PendingAttack var1) {
      if (mc.player.getItemInHand(var1.hand) == var1.stack && !var1.stack.isEmpty()) {
         return var1.itemUsePhase == ItemInteractionEvent.ItemUsePhase.USE
            ? this.getCrossbowCharge(var1.stack) > 0.0
            : mc.player.isUsingItem() && mc.player.getUsedItemHand() == var1.hand;
      } else {
         return false;
      }
   }

   private Player onPlayerTick() {
      Player var1 = null;
      double var2 = maxDistanceConstant;
      Angle var4 = Angle.lerpVector();

      for (Player var6 : mc.level.players()) {
         if (this.isValidTarget(var6)) {
            Angle var7 = Angle.fromVector(var6.getBoundingBox().getCenter().subtract(mc.player.getEyePosition()));
            if (!(var4.lerpVector(var7) > this.captureAngle.get().floatValue())) {
               double var8 = mc.player.distanceToSqr(var6);
               if (var8 < var2) {
                  var1 = var6;
                  var2 = var8;
               }
            }
         }
      }

      return var1;
   }

   private int updatePositionHistory(UUID var1) {
      PlayerInfo var2 = mc.player.connection.getPlayerInfo(var1);
      return var2 == null ? 0 : Mth.clamp(var2.getLatency(), 0, 1000);
   }

   private Vec3 updatePositionHistory(ItemInteractionEvent.ItemUsePhase var1) {
      if (var1 == ItemInteractionEvent.ItemUsePhase.USE) {
         return Vec3.ZERO;
      }

      Vec3 var2 = mc.player.getKnownMovement();
      return new Vec3(var2.x, mc.player.onGround() ? 0.0 : var2.y, var2.z);
   }

   private static final class PendingAttack {
      final ItemInteractionEvent.ItemUsePhase itemUsePhase;
      final ItemStack stack;
      boolean confirmed;
      final InteractionHand hand;
      final int expiresAtTick;
      final Player target;

      PendingAttack(Player var1, InteractionHand var2, ItemInteractionEvent.ItemUsePhase var3, ItemStack var4, boolean var5, int var6) {
         this.target = var1;
         this.hand = var2;
         this.itemUsePhase = var3;
         this.stack = var4;
         this.confirmed = var5;
         this.expiresAtTick = var6;
      }
   }
}
