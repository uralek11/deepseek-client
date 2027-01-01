package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.BellBlock;
import net.minecraft.world.level.block.BigDripleafBlock;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CakeBlock;
import net.minecraft.world.level.block.ComposterBlock;
import net.minecraft.world.level.block.DaylightDetectorBlock;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.NoteBlock;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class OpenWalls extends Module {
   private static final String OPEN_WALLS = "Open Walls";
   private static final String OPEN_THROUGH_WALLS = "Открывает кнопки, двери и люки через тонкие стены по лучу";
   private static final int INVALID_Y = Integer.MIN_VALUE;
   private static final int INVALID_X = Integer.MIN_VALUE;
   private static final int INVALID_Z = Integer.MIN_VALUE;

   private boolean isInteractable(BlockState var1, BlockPos var2) {
      if (var1.isAir()) {
         return false;
      } else {
         return var1.getMenuProvider(mc.level, var2) != null
            ? true
            : var1.getBlock() instanceof DoorBlock
               || var1.getBlock() instanceof TrapDoorBlock
               || var1.getBlock() instanceof FenceGateBlock
               || var1.getBlock() instanceof ButtonBlock
               || var1.getBlock() instanceof LeverBlock
               || var1.getBlock() instanceof NoteBlock
               || var1.getBlock() instanceof BedBlock
               || var1.getBlock() instanceof BellBlock
               || var1.getBlock() instanceof BigDripleafBlock
               || var1.getBlock() instanceof CakeBlock
               || var1.getBlock() instanceof ComposterBlock
               || var1.getBlock() instanceof DaylightDetectorBlock
               || var1.getBlock() instanceof DiodeBlock
               || var1.getBlock() instanceof RespawnAnchorBlock;
      }
   }

   public OpenWalls() {
      super(OPEN_WALLS, OPEN_THROUGH_WALLS, Category.Player);
      EventBus.subscribe(this, RayTraceEvent.class, this::onRayTrace);
   }

   public void onRayTrace(RayTraceEvent var1) {
      if (mc.player != null && mc.level != null && mc.options != null) {
         if (mc.options.keyUse.isDown()) {
            HitResult var2 = mc.level.clip(new ClipContext(var1.getStart(), var1.setEnd(), var1.getBlockMode(), var1.getFluidMode(), var1.getEntity()));
            if (var2.getType() == Type.BLOCK) {
               Vec3 var3 = var1.getStart();
               Vec3 var4 = var1.setEnd();
               Vec3 var5 = var4.subtract(var3);
               double var6 = var5.length();
               if (!(var6 <= 1.0E-6)) {
                  Vec3 var8 = var5.scale(0.2 / var6);
                  Direction var9 = Direction.getApproximateNearest((float)(-var5.x), (float)(-var5.y), (float)(-var5.z));
                  BlockPos var10 = ((BlockHitResult)var2).getBlockPos();
                  MutableBlockPos var11 = new MutableBlockPos(INVALID_X, INVALID_Y, INVALID_Z);

                  for (double var12 = Math.min(var6, var3.distanceTo(var2.getLocation()) + 0.2); var12 <= var6; var12 += 0.2) {
                     Vec3 var14 = var3.add(var8.scale(var12 / 0.2));
                     BlockPos var15 = BlockPos.containing(var14);
                     if (var11.getX() != var15.getX() || var11.getY() != var15.getY() || var11.getZ() != var15.getZ()) {
                        var11.set(var15);
                        if (!var15.equals(var10)) {
                           BlockState var16 = mc.level.getBlockState(var15);
                           if (this.isInteractable(var16, var15)) {
                              var1.setFluidMode(new BlockHitResult(var14, var9, var15.immutable(), false));
                              return;
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }
}
