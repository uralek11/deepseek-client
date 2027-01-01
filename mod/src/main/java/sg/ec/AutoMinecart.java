package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import sg.mx.MultiPlayerGameModeMixin;

public class AutoMinecart extends Module {
   private int activeSlot;
   private boolean slotRestorePending;
   private final NumberSetting distanceSetting;
   private BlockPos targetPos;
   private boolean skipNextTick;
   private static final String DISTANCE = "Дистанция";
   private int failedAttempts;
   private static final String AUTO_MINECART = "Auto Minecart";
   private boolean railStagePending;
   private int previousSlot;
   private int minecartSlot;
   private static final String ARROW_TNT_MINECART = "Ставит рельсу и TNT-вагонетку туда, куда прилетит стрела";
   private int lastArrowId;
   private AbstractArrow abstractArrow;

   private void tryAcquireTarget() {
      if (this.targetPos == null && this.isArrowActive(this.abstractArrow)) {
         BlockPos var1 = this.findImpactPos(this.abstractArrow);
         if (var1 != null && this.isInRange(var1)) {
            int var2 = this.findHotbarSlot(Items.RAIL);
            int var3 = this.findHotbarSlot(Items.TNT_MINECART);
            if (var2 != -1 && var3 != -1) {
               this.targetPos = var1;
               this.activeSlot = var2;
               this.minecartSlot = var3;
               this.railStagePending = true;
               this.previousSlot = mc.player.getInventory().getSelectedSlot();
               this.skipNextTick = false;
               this.failedAttempts = 0;
            }
         }
      } else {
         if (this.abstractArrow != null && !this.isArrowActive(this.abstractArrow)) {
            this.abstractArrow = null;
         }
      }
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player == null || mc.level == null || mc.gameMode == null) {
         this.resetState();
         this.abstractArrow = null;
      } else if (this.slotRestorePending) {
         this.slotRestorePending = false;
         mc.player.getInventory().setSelectedSlot(this.previousSlot);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      } else {
         if (this.targetPos == null) {
            this.tryAcquireTarget();
            if (this.targetPos == null) {
               return;
            }
         }

         if (this.skipNextTick) {
            this.skipNextTick = false;
         } else if (!this.isInRange(this.targetPos)) {
            if (this.isArrowActive(this.abstractArrow)) {
               this.targetPos = null;
               this.railStagePending = false;
               this.failedAttempts = 0;
            } else {
               this.targetPos = null;
               this.railStagePending = false;
               this.failedAttempts = 0;
               this.slotRestorePending = true;
               this.abstractArrow = null;
            }
         } else {
            if (this.railStagePending) {
               if (!mc.level.getBlockState(this.targetPos).canBeReplaced()) {
                  this.targetPos = null;
                  this.railStagePending = false;
                  this.failedAttempts = 0;
                  this.slotRestorePending = true;
                  return;
               }

               BlockPos var2_2 = this.targetPos.below();
               if (!Block.canSupportRigidBlock(mc.level, var2_2)) {
                  this.targetPos = null;
                  this.railStagePending = false;
                  this.failedAttempts = 0;
                  this.slotRestorePending = true;
                  return;
               }

               this.aimAt(Vec3.atCenterOf(this.targetPos));
               mc.player.getInventory().setSelectedSlot(this.activeSlot);
               ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
               Vec3 var3 = new Vec3(var2_2.getX() + 0.5, var2_2.getY() + 1.0, var2_2.getZ() + 0.5);
               mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(var3, Direction.UP, var2_2, false));
               mc.player.swing(InteractionHand.MAIN_HAND);
               this.activeSlot = this.minecartSlot;
               this.railStagePending = false;
               this.failedAttempts = 0;
            } else {
               if (!this.isRail(this.targetPos)) {
                  if (this.failedAttempts++ < 4) {
                     return;
                  }

                  this.targetPos = null;
                  this.failedAttempts = 0;
                  this.slotRestorePending = true;
                  return;
               }

               this.aimAt(Vec3.atCenterOf(this.targetPos));
               mc.player.getInventory().setSelectedSlot(this.activeSlot);
               ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
               Vec3 var2 = Vec3.atCenterOf(this.targetPos).add(0.0, 0.5, 0.0);
               mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, new BlockHitResult(var2, Direction.UP, this.targetPos, false));
               mc.player.swing(InteractionHand.MAIN_HAND);
               this.slotRestorePending = true;
               this.targetPos = null;
               this.failedAttempts = 0;
               this.abstractArrow = null;
            }
         }
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      if (mc.player != null
         && mc.gameMode != null
         && (this.targetPos != null || this.slotRestorePending || this.skipNextTick || this.railStagePending || this.failedAttempts > 0)) {
         mc.player.getInventory().setSelectedSlot(this.previousSlot);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      }

      this.resetState();
      this.abstractArrow = null;
   }

   private void resetState() {
      this.targetPos = null;
      this.slotRestorePending = false;
      this.skipNextTick = false;
      this.railStagePending = false;
      this.failedAttempts = 0;
   }

   private int findHotbarSlot(Item var1) {
      if (mc.player == null) {
         return -1;
      }

      for (int var2 = 0; var2 < 9; var2++) {
         if (mc.player.getInventory().getItem(var2).is(var1)) {
            return var2;
         }
      }

      return -1;
   }

   private boolean isArrowActive(AbstractArrow var1) {
      if (var1 == null || mc.level == null) {
         return false;
      } else if (var1.isRemoved()) {
         return false;
      } else {
         return mc.level.getEntity(var1.getId()) != var1 ? false : var1.getDeltaMovement().lengthSqr() >= 0.01;
      }
   }

   private BlockHitResult traceArrowPath(AbstractArrow var1) {
      if (mc.player != null && mc.level != null) {
         Vec3 var2 = var1.position();
         Vec3 var3 = var1.getDeltaMovement();

         for (int var4 = 0; var4 <= 150; var4++) {
            Vec3 var5 = var2;
            var2 = var2.add(var3);
            Vec3 var6 = var3;
            if (!var1.isInWater() && !mc.level.getBlockState(BlockPos.containing(var5)).is(Blocks.WATER)) {
               var6 = var6.scale(0.99F);
            } else {
               var6 = var6.scale(0.6F);
            }

            if (!var1.isNoGravity()) {
               var6 = new Vec3(var6.x, var6.y - 0.05, var6.z);
            }

            var3 = var6;
            ClipContext var7 = new ClipContext(var5, var2, net.minecraft.world.level.ClipContext.Block.COLLIDER, Fluid.NONE, mc.player);
            BlockHitResult var8 = mc.level.clip(var7);
            if (var8.getType() == Type.BLOCK) {
               return var8;
            }

            if (var2.y <= mc.level.getMinY()) {
               break;
            }
         }

         return null;
      } else {
         return null;
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.resetState();
      this.abstractArrow = null;
   }

   private void aimAt(Vec3 var1) {
      Vec3 var2 = mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
      Vec3 var3 = var1.subtract(var2);
      float var4 = (float)Mth.wrapDegrees(Math.toDegrees(Math.atan2(var3.z, var3.x)) - 90.0);
      float var5 = (float)(-Math.toDegrees(Math.atan2(var3.y, Math.hypot(var3.x, var3.z))));
      this.getRotationManager().rotateTo(new Angle(var4, var5), 180.0F, 1.0F, 12);
   }

   private boolean isInRange(BlockPos var1) {
      double var2 = this.distanceSetting.get().floatValue();
      return mc.player.getEyePosition(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true)).distanceToSqr(Vec3.atCenterOf(var1)) <= var2 * var2;
   }

   private boolean isRail(BlockPos var1) {
      return mc.level.getBlockState(var1).is(Blocks.RAIL);
   }

   public void onProjectileSpawn(ProjectileSpawnEvent var1) {
      if (mc.player != null && mc.level != null) {
         Entity var2 = var1.getShooter();
         if (var2 != null && var2.getUUID().equals(mc.player.getUUID())) {
            AbstractArrow var3 = var1.getProjectile();
            if (var3.getId() != this.lastArrowId) {
               if (!(var3.getDeltaMovement().lengthSqr() < 0.01)) {
                  this.abstractArrow = var3;
                  this.lastArrowId = var3.getId();
                  this.tryAcquireTarget();
               }
            }
         }
      }
   }

   private BlockPos findImpactPos(AbstractArrow var1) {
      BlockHitResult var2 = this.traceArrowPath(var1);
      if (var2 != null && var2.getType() == Type.BLOCK) {
         Vec3 var3 = var2.getLocation();
         Direction var4 = var2.getDirection();
         Vec3 var5 = new Vec3(var4.getStepX(), var4.getStepY(), var4.getStepZ()).scale(0.02);
         return this.onProjectileSpawn(BlockPos.containing(var3.add(var5)));
      } else {
         return null;
      }
   }

   private BlockPos onProjectileSpawn(BlockPos var1) {
      if (mc.level == null) {
         return null;
      }

      int[][] var2 = new int[][]{{0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1}};

      for (int var3 = 0; var3 <= 6; var3++) {
         int var4 = var1.getY() - var3;

         for (int[] var8 : var2) {
            BlockPos var9 = new BlockPos(var1.getX() + var8[0], var4, var1.getZ() + var8[1]);
            if (mc.level.getBlockState(var9).canBeReplaced()) {
               BlockPos var10 = var9.below();
               if (Block.canSupportRigidBlock(mc.level, var10)) {
                  return var9;
               }
            }
         }
      }

      return null;
   }

   public AutoMinecart() {
      super(AUTO_MINECART, ARROW_TNT_MINECART, Category.Combat);
      this.distanceSetting = new NumberSetting(DISTANCE, 4.5F, 1.0F, 6.0F, 0.1F);
      this.lastArrowId = -1;
      EventBus.subscribe(this, ProjectileSpawnEvent.class, this::onProjectileSpawn);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.distanceSetting);
   }
}
