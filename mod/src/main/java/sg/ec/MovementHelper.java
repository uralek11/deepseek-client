package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CarpetBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class MovementHelper extends Module {
   private final BooleanSetting edgeJump;
   private final BooleanSetting stairJump = new BooleanSetting("Незаметные прыжки на ступеньках", true);
   private boolean passableBlockBelow;
   private final BooleanSetting edgeSneak;

   private boolean isPassableBlock(BlockState var1, BlockPos var2) {
      if (var1.isAir()) {
         return true;
      }

      if (!var1.getFluidState().isEmpty()) {
         return true;
      }

      Block var3 = var1.getBlock();
      return var3 != Blocks.SNOW && !(var3 instanceof CarpetBlock) && !(var3 instanceof SlabBlock) ? var1.getCollisionShape(mc.level, var2).isEmpty() : true;
   }

   public void onMovementInput(MovementInputEvent var1) {
      if (this.edgeSneak.get() && !mc.options.keyShift.isDown()) {
         var1.setSneakPressed(this.passableBlockBelow);
      }
   }

   public MovementHelper() {
      super("Movement Helper", "Мини-прыжки по ступеням, прыжок с края блока и присед над пустотой", Category.Movement);
      this.edgeJump = new BooleanSetting("Прыгать на краю блока", false);
      this.edgeSneak = new BooleanSetting("Приседать на краю блока", false);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, MovementPacketEvent.class, this::onMovementPacket);
      EventBus.subscribe(this, MovementInputEvent.class, this::onMovementInput);
      this.addSettings(this.stairJump, this.edgeJump, this.edgeSneak);
   }

   public void onMovementPacket(MovementPacketEvent var1) {
      if (mc.player == null || mc.level == null) {
         this.passableBlockBelow = false;
      } else if (!mc.player.onGround()) {
         this.passableBlockBelow = false;
      } else {
         BlockPos var2 = BlockPos.containing(mc.player.position()).below();
         this.passableBlockBelow = this.isPassableBlock(mc.level.getBlockState(var2), var2);
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (this.stairJump.get()
            && MovementUtil.hasMovementInput()
            && !mc.player.isCrouching()
            && mc.player.onGround()
            && !mc.options.keyJump.isDown()
            && this.hasStepAhead()) {
            mc.player.jumpFromGround();
         }

         if (this.edgeJump.get() && mc.player.onGround() && MovementUtil.hasSpaceBelow(0.001F)) {
            mc.player.jumpFromGround();
         }
      }
   }

   private boolean hasStepAhead() {
      Vec3 var1 = mc.player.position();
      double var2 = Math.toRadians(mc.player.getYRot());
      double var4 = -Math.sin(var2);
      double var6 = Math.cos(var2);
      BlockPos var8 = BlockPos.containing(var1);
      BlockPos var9 = BlockPos.containing(var1.x + var4, var1.y, var1.z + var6);
      BlockPos var10 = var9.above();
      BlockPos var11 = var8.below();
      Block var12 = mc.level.getBlockState(var11).getBlock();
      boolean var13 = var12 instanceof StairBlock || var12 instanceof SlabBlock;
      Block var14 = mc.level.getBlockState(var9).getBlock();
      Block var15 = mc.level.getBlockState(var10).getBlock();
      boolean var16 = var14 instanceof StairBlock || var14 instanceof SlabBlock || var15 instanceof StairBlock || var15 instanceof SlabBlock;
      return var13 && var16;
   }
}
