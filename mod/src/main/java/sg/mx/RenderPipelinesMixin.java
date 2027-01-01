package sg.mx;

import baritone.utils.accessor.IRenderPipelines;
import com.mojang.blaze3d.pipeline.RenderPipeline.Snippet;
import net.minecraft.client.renderer.RenderPipelines;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(RenderPipelines.class)
public class RenderPipelinesMixin implements IRenderPipelines {
   @Final
   @Shadow
   private static Snippet LINES_SNIPPET;
   @Final
   @Shadow
   private static Snippet MATRICES_FOG_SNIPPET;

   @Override
   public Snippet getLinesSnippet() {
      return LINES_SNIPPET;
   }

   @Override
   public Snippet getMatricesFogSnippet() {
      return MATRICES_FOG_SNIPPET;
   }
}
