package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.BlockHitResult;
import sg.mx.MultiPlayerGameModeMixin;

public final class MiningController implements MinecraftAccess {
   private MiningController.MiningState state;
   private int previousSlot;
   private int startTick;
   private int lastProgressTick;
   private BlockPos targetPos;
   private int toolSlot;
   private final Object owner;
   private int lastActiveTick;
   private boolean throughWalls = true;
   private float progress;

   public void reset() {
      this.getBlockBreakUtil().clearActionOwner(this.owner);
      if (this.targetPos != null
         && mc.gameMode != null
         && mc.level != null
         && mc.gameMode.isDestroying()
         && this.targetPos.equals(((MultiPlayerGameModeMixin)mc.gameMode).getDestroyBlockPos())) {
         mc.gameMode.stopDestroyBlock();
      }

      this.targetPos = null;
      this.progress = 0.0F;
      this.state = MiningController.MiningState.IDLE;
      if (this.previousSlot >= 0 && mc.player != null && mc.player.getInventory().getSelectedSlot() == this.toolSlot) {
         this.getBlockBreakUtil().selectSlot(this.previousSlot);
      }

      this.previousSlot = this.toolSlot = -1;
   }

   public MiningController.MiningState getState() {
      return this.state;
   }

   public BlockPos getTargetPos() {
      return this.targetPos;
   }

   public void setThroughWalls(boolean var1) {
      this.throughWalls = var1;
   }

   public float getProgress() {
      return this.progress;
   }

   private BlockBreakUtil getBlockBreakUtil() {
      return DeepSeekClient.getInstance().getHandlerManager().getBlockBreakUtil();
   }

   public int getElapsedTicks() {
      return mc.player == null ? 0 : mc.player.tickCount - this.startTick;
   }

   public void getState(BlockPos var1, float var2) {
      if (mc.player != null && mc.level != null && !mc.options.keyAttack.isDown()) {
         if (!var1.equals(this.targetPos)) {
            this.reset();
            this.targetPos = var1.immutable();
            this.startTick = this.lastProgressTick = mc.player.tickCount;
            this.state = MiningController.MiningState.AIMING;
         }

         this.lastActiveTick = mc.player.tickCount;
         if (this.getBlockBreakUtil().placeBlock(this.owner, BlockUtil.getRandomizedCenter(var1), var2, 8)) {
            this.getBlockBreakUtil().setActionOwner(this.owner);
         }
      } else {
         this.reset();
      }
   }

   public void update(float var1) {
      if (this.targetPos != null) {
         if (mc.player == null || mc.level == null || mc.gameMode == null || mc.options.keyAttack.isDown() || mc.player.tickCount - this.lastActiveTick > 1) {
            this.reset();
         } else if (mc.level.getBlockState(this.targetPos).isAir()) {
            this.state = MiningController.MiningState.BROKEN;
         } else if (!BlockUtil.isBreakableBlock(this.targetPos)) {
            this.state = MiningController.MiningState.STUCK;
         } else {
            BlockHitResult var2 = this.getBlockBreakUtil().placeBlock(this.targetPos, (Direction) null, var1);
            if (var2 == null && this.throughWalls) {
               if (this.getBlockBreakUtil().placeBlock(this.owner, this.targetPos, var1)) {
                  this.state = MiningController.MiningState.MINING;
                  this.lastProgressTick = mc.player.tickCount;
               } else {
                  this.state = mc.player.tickCount - this.lastProgressTick > 20 ? MiningController.MiningState.STUCK : MiningController.MiningState.AIMING;
               }
            } else if (!this.getBlockBreakUtil().canInteract(this.owner)) {
               this.state = mc.player.tickCount - this.lastProgressTick > 20 ? MiningController.MiningState.STUCK : MiningController.MiningState.AIMING;
            } else {
               int var3 = mc.player.getInventory().getSelectedSlot();
               if (this.previousSlot < 0 || var3 != this.toolSlot) {
                  this.previousSlot = var3;
               }

               this.toolSlot = BlockUtil.canPlaceBlock(mc.level.getBlockState(this.targetPos));
               this.getBlockBreakUtil().selectSlot(this.toolSlot);
               this.getBlockBreakUtil().markSwing();
               if (mc.gameMode.continueDestroyBlock(this.targetPos, var2.getDirection())) {
                  mc.player.swing(InteractionHand.MAIN_HAND);
               }

               MultiPlayerGameModeMixin var4 = (MultiPlayerGameModeMixin)mc.gameMode;
               float var5 = this.targetPos.equals(var4.getDestroyBlockPos()) ? var4.getDestroyProgress() : 0.0F;
               if (var5 > this.progress + 1.0E-6F) {
                  this.lastProgressTick = mc.player.tickCount;
                  this.progress = Math.clamp(var5, 0.0F, 1.0F);
               }

               this.state = mc.level.getBlockState(this.targetPos).isAir()
                  ? MiningController.MiningState.BROKEN
                  : (mc.player.tickCount - this.lastProgressTick > 20 ? MiningController.MiningState.STUCK : MiningController.MiningState.MINING);
            }
         }
      }
   }

   public MiningController(Object var1) {
      this.state = MiningController.MiningState.IDLE;
      this.previousSlot = -1;
      this.toolSlot = -1;
      this.owner = var1;
   }

   public enum MiningState {
      IDLE,
      AIMING,
      MINING,
      BROKEN,
      STUCK;
   }
}
