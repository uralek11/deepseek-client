package sg.mx;

import com.mojang.blaze3d.vertex.QuadInstance;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.BlockQuadOutput;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.Ambience;

@Mixin(ModelBlockRenderer.class)
public class ModelBlockRendererMixin {
   @Shadow
   private QuadInstance quadInstance;

   @Inject(method = "putQuadWithTint", at = @At("HEAD"), cancellable = true)
   private void tintUntintedLeafQuad(
      BlockQuadOutput var1, float var2, float var3, float var4, BlockAndTintGetter var5, BlockState var6, BlockPos var7, BakedQuad var8, CallbackInfo var9
   ) {
      if (var6.getBlock() instanceof LeavesBlock && Ambience.isBiomeColorsActive() && var8.materialInfo().tintIndex() == -1) {
         this.quadInstance.multiplyColor(Ambience.tintColor(-1, Ambience.TintTarget.FOLIAGE));
         var1.put(var2, var3, var4, var8, this.quadInstance);
         var9.cancel();
      }
   }
}
