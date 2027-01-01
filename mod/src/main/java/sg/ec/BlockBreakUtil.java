package sg.ec;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import sg.mx.MultiPlayerGameModeMixin;

public final class BlockBreakUtil implements MinecraftAccess {
   private static final int NO_TICK = Integer.MIN_VALUE;
   private int lastClickTick;
   private static final int INITIAL_TICK = Integer.MIN_VALUE;
   private static final int RESET_TICK = Integer.MIN_VALUE;
   private Object actionOwner;
   private int lastMovePacketTick;
   private int lastActionTick;
   private final Map<BlockPos, Integer> progressByPosition = new HashMap<>();
   private int lastSwingTick;

   public boolean placeBlock(Object var1, BlockPos var2, double var3) {
      if (this.canInteract(var1) && mc.player.connection != null && mc.level != null) {
         BlockState var5 = mc.level.getBlockState(var2);
         if (!var5.isAir() && !(BlockUtil.distanceToBoxSq(mc.player.getEyePosition(), new AABB(var2)) > var3 * var3)) {
            Vec3 var6 = mc.player.getEyePosition();
            Vec3 var7 = Vec3.atCenterOf(var2);
            Vec3 var8 = var6.subtract(var7);
            double var10 = Math.abs(var8.x);
            double var12 = Math.abs(var8.y);
            double var14 = Math.abs(var8.z);
            Direction var9;
            if (var12 >= var10 && var12 >= var14) {
               var9 = var8.y > 0.0 ? Direction.UP : Direction.DOWN;
            } else if (var10 >= var14) {
               var9 = var8.x > 0.0 ? Direction.EAST : Direction.WEST;
            } else {
               var9 = var8.z > 0.0 ? Direction.SOUTH : Direction.NORTH;
            }

            if (mc.gameMode.continueDestroyBlock(var2, var9)) {
               mc.player.swing(InteractionHand.MAIN_HAND);
            }

            this.markSwing();
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public boolean canAttack() {
      return this.actionOwner != null
         && mc.player != null
         && mc.level != null
         && mc.gui.screen() == null
         && mc.player.isAlive()
         && !mc.player.isUsingItem()
         && !mc.options.keyAttack.isDown()
         && mc.player.tickCount >= this.lastClickTick
         && mc.player.tickCount - this.lastClickTick <= 1;
   }

   public boolean placeBlock(Object var1, BlockPos var2, Item var3, double var4, boolean var6) {
      if (this.canInteract(var1) && BlockUtil.canPlaceBlock(var2, var3)) {
         BlockUtil.PlacementTarget var7 = BlockUtil.canPlaceBlock(var2, mc.player.getEyePosition(), var4);
         if (var7 == null) {
            return false;
         }

         BlockHitResult var8 = this.placeBlock(var7.support(), var7.side(), var4);
         if (var8 == null && var6) {
            var8 = new BlockHitResult(var7.aim(), var7.side(), var7.support(), false);
         }

         return var8 != null && var8.getBlockPos().relative(var8.getDirection()).equals(var2) && this.placeBlock(var3, var8);
      } else {
         return false;
      }
   }

   public void selectSlot(int var1) {
      if (mc.player != null && mc.gameMode != null && var1 >= 0 && var1 <= 8) {
         mc.player.getInventory().setSelectedSlot(var1);
         ((MultiPlayerGameModeMixin)mc.gameMode).invokeEnsureHasSentCarriedItem();
      }
   }

   public boolean canInteract(Object var1) {
      return mc.player != null
         && mc.level != null
         && mc.gameMode != null
         && mc.gui.screen() == null
         && !mc.player.isUsingItem()
         && !mc.player.isPassenger()
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && this.lastMovePacketTick == mc.player.tickCount
         && this.lastSwingTick != mc.player.tickCount
         && this.getRotationManager().isOwnerRotating(var1)
         && new Angle(mc.player).lerpVector(Angle.fromVector()) < 0.01;
   }

   public void setRotationTarget(Object var1) {
      this.getRotationManager().releaseOwner(var1);
   }

   public boolean placeBlock(Object var1, BlockPos var2, Item var3, double var4) {
      return this.placeBlock(var1, var2, var3, var4, false);
   }

   public BlockHitResult placeBlock(BlockPos var1, Direction var2, double var3) {
      Angle var5 = Angle.fromVector();
      Vec3 var6 = mc.player.getEyePosition();
      Vec3 var7 = var6.add(Vec3.directionFromRotation(var5.getPitch(), var5.getYaw()).scale(var3));
      BlockHitResult var8 = mc.level.clip(new ClipContext(var6, var7, Block.OUTLINE, Fluid.NONE, mc.player));
      return var8.getType() != Type.BLOCK || !var8.getBlockPos().equals(var1) || var2 != null && var8.getDirection() != var2 ? null : var8;
   }

   public void clearActionOwner(Object var1) {
      if (this.actionOwner == var1) {
         this.actionOwner = null;
         this.lastClickTick = -1;
      }
   }

   public void setActionOwner(Object var1) {
      this.actionOwner = var1;
      this.lastClickTick = mc.player.tickCount;
   }

   public boolean placeBlock(Object var1, Vec3 var2, float var3, int var4) {
      return mc.player != null && this.getRotationManager().rotateTo(var1, Angle.fromVector(var2.subtract(mc.player.getEyePosition())), var3, var4);
   }

   public BlockBreakUtil() {
      this.lastActionTick = INITIAL_TICK;
      this.lastMovePacketTick = -1;
      this.lastSwingTick = -1;
      this.lastClickTick = -1;
      EventBus.subscribe(
         this,
         MovementPacketEvent.class,
         var1 -> {
            if (mc.player != null) {
               this.lastMovePacketTick = !var1.isCancelled()
                     && Math.abs(Mth.wrapDegrees(var1.getYaw() - mc.player.getYRot())) < 0.01F
                     && Math.abs(var1.getPitch() - mc.player.getXRot()) < 0.01F
                  ? mc.player.tickCount
                  : -1;
            }
         },
         4
      );
      EventBus.subscribe(this, WorldLoadEvent.class, var1 -> {
         this.progressByPosition.clear();
         this.lastActionTick = RESET_TICK;
         this.lastMovePacketTick = this.lastSwingTick = -1;
         this.actionOwner = null;
         this.lastClickTick = -1;
      });
   }

   public void markSwing() {
      this.lastSwingTick = mc.player.tickCount;
   }

   public boolean clearActionOwner(int var1) {
      if (mc.player != null && this.lastActionTick != NO_TICK) {
         int var2 = mc.player.tickCount - this.lastActionTick;
         return var2 >= 0 && var2 <= var1;
      } else {
         return false;
      }
   }

   public boolean placeBlock(Item var1, BlockHitResult var2) {
      int var3 = BlockUtil.findHotbarSlot(var1);
      if (var3 < 0) {
         return false;
      }

      int var4 = mc.player.getInventory().getSelectedSlot();

      try {
         this.selectSlot(var3);
         this.markSwing();
         boolean var5 = mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var2).consumesAction();
         if (var5) {
            mc.player.swing(InteractionHand.MAIN_HAND);
         }

         return var5;
      } finally {
         this.selectSlot(var4);
      }
   }

   public boolean setActionOwner(BlockPos var1) {
      Integer var2 = this.progressByPosition.get(var1);
      return mc.player != null && var2 != null && mc.player.tickCount <= var2;
   }

   public void placeBlock(BlockPos var1) {
      if (mc.player != null) {
         this.lastActionTick = mc.player.tickCount;
         this.progressByPosition.entrySet().removeIf(var1x -> (Integer)var1x.getValue() < this.lastActionTick);
         if (var1 != null) {
            this.progressByPosition.put(var1.immutable(), this.lastActionTick + 4);
         }
      }
   }
}
