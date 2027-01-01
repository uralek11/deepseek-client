package sg.mx;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.Ambience;

@Mixin(BiomeColors.class)
public class BiomeColorsMixin {
   @Inject(method = "getAverageGrassColor", at = @At("RETURN"), cancellable = true)
   private static void tintGrass(BlockAndTintGetter var0, BlockPos var1, CallbackInfoReturnable<Integer> var2) {
      var2.setReturnValue(Ambience.tintColor((Integer)var2.getReturnValue(), Ambience.TintTarget.GRASS));
   }

   @Inject(method = "getAverageDryFoliageColor", at = @At("RETURN"), cancellable = true)
   private static void tintDryFoliage(BlockAndTintGetter var0, BlockPos var1, CallbackInfoReturnable<Integer> var2) {
      var2.setReturnValue(Ambience.tintColor((Integer)var2.getReturnValue(), Ambience.TintTarget.FOLIAGE));
   }

   @Inject(method = "getAverageWaterColor", at = @At("RETURN"), cancellable = true)
   private static void tintWater(BlockAndTintGetter var0, BlockPos var1, CallbackInfoReturnable<Integer> var2) {
      var2.setReturnValue(Ambience.tintColor((Integer)var2.getReturnValue(), Ambience.TintTarget.WATER));
   }
}
