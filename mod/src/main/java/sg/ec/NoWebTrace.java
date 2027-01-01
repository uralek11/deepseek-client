package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class NoWebTrace extends Module {
   private final BooleanSetting raytraceOnShift;
   private static final String RAYTRACE_ON_SHIFT = "Рейтрейсить блок на если шифте";
   private static final String BLOCKS_THROUGH_COBWEB = "Позволяет ломать и использовать блоки сквозь паутину";
   private static final String NO_WEB_TRACE = "No Web Trace";

   public void onRayTrace(RayTraceEvent var1) {
      if (mc.level != null && mc.player != null) {
         if (!this.raytraceOnShift.get() || !mc.options.keyShift.isDown()) {
            HitResult var2 = mc.level.clip(new ClipContext(var1.getStart(), var1.setEnd(), var1.getBlockMode(), var1.getFluidMode(), var1.getEntity()));
            if (var2.getType() == Type.BLOCK) {
               BlockHitResult var3 = (BlockHitResult)var2;
               if (mc.level.getBlockState(var3.getBlockPos()).is(Blocks.COBWEB)) {
                  Vec3 var4 = var1.setEnd().subtract(var1.getStart());
                  double var5 = var4.length();
                  if (!(var5 <= 1.0E-6)) {
                     Vec3 var7 = var4.scale(0.03125 / var5);
                     Vec3 var8 = var3.getLocation().add(var7);
                     Direction var9 = Direction.getApproximateNearest((float)var4.x, (float)var4.y, (float)var4.z);

                     for (int var10 = 0; var10 < 256 && var8.distanceToSqr(var1.setEnd()) > 9.765625E-4; var10++) {
                        BlockPos var11 = BlockPos.containing(var8);
                        if (!mc.level.getBlockState(var11).is(Blocks.COBWEB)) {
                           BlockHitResult var12 = mc.level
                              .clip(new ClipContext(var8, var1.setEnd(), var1.getBlockMode(), var1.getFluidMode(), var1.getEntity()));
                           if (var12.getType() == Type.MISS) {
                              var1.setFluidMode(BlockHitResult.miss(var1.setEnd(), var9, BlockPos.containing(var1.setEnd())));
                           } else {
                              var1.setFluidMode(var12);
                           }

                           return;
                        }

                        BlockHitResult var12 = mc.level.clip(new ClipContext(var8, var1.setEnd(), var1.getBlockMode(), var1.getFluidMode(), var1.getEntity()));
                        if (var12.getType() == Type.MISS) {
                           var1.setFluidMode(BlockHitResult.miss(var1.setEnd(), var9, BlockPos.containing(var1.setEnd())));
                           return;
                        }

                        BlockState var13 = mc.level.getBlockState(var12.getBlockPos());
                        if (!var13.is(Blocks.COBWEB)) {
                           var1.setFluidMode(var12);
                           return;
                        }

                        var8 = var8.add(var7);
                     }

                     var1.setFluidMode(BlockHitResult.miss(var1.setEnd(), var9, BlockPos.containing(var1.setEnd())));
                  }
               }
            }
         }
      }
   }

   public NoWebTrace() {
      super(NO_WEB_TRACE, BLOCKS_THROUGH_COBWEB, Category.Player);
      this.raytraceOnShift = new BooleanSetting(RAYTRACE_ON_SHIFT, true);
      EventBus.subscribe(this, RayTraceEvent.class, this::onRayTrace);
      this.addSettings(this.raytraceOnShift);
   }
}
