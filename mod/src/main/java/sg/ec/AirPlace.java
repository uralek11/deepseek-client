package sg.ec;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class AirPlace extends Module {
   private static final String AIR_PLACE = "Air Place";
   private static final String DISTANCE = "Дистанция";
   private final NumberSetting distance;
   private static final String PLACE_BLOCK_AT_RAY = "Ставит блок по лучу в воздухе, когда под курсором нет поверхности";

   public AirPlace() {
      super(AIR_PLACE, PLACE_BLOCK_AT_RAY, Category.Player);
      this.distance = new NumberSetting(DISTANCE, 4.0F, 1.0F, 4.0F, 0.1F);
      EventBus.subscribe(this, RayTraceEvent.class, this::onRayTrace);
      this.addSettings(this.distance);
   }

   public void onRayTrace(RayTraceEvent var1) {
      if (mc.player != null && mc.level != null && mc.options != null) {
         if (mc.options.keyUse.isDown()) {
            if (mc.player.getMainHandItem().getItem() instanceof BlockItem) {
               HitResult var2 = mc.level.clip(new ClipContext(var1.getStart(), var1.setEnd(), var1.getBlockMode(), var1.getFluidMode(), var1.getEntity()));
               if (var2.getType() == Type.MISS) {
                  Vec3 var3 = var1.getStart();
                  Vec3 var4 = var1.setEnd();
                  Vec3 var5 = var4.subtract(var3);
                  double var6 = var5.length();
                  if (!(var6 <= 1.0E-6)) {
                     Vec3 var8 = var5.scale(1.0 / var6);
                     Vec3 var9 = var3.add(var8.scale(this.distance.get().floatValue()));
                     Direction var10 = Direction.getApproximateNearest((float)(-var8.x), (float)(-var8.y), (float)(-var8.z));
                     var1.setFluidMode(new BlockHitResult(var9, var10, BlockPos.containing(var9), false));
                  }
               }
            }
         }
      }
   }
}
