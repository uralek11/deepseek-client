package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.GlowShader;

@Mixin(LevelRenderer.class)
public class LevelRendererMixin {
   @Shadow
   @Final
   private EntityRenderDispatcher entityRenderDispatcher;
   @Shadow
   @Final
   private RenderBuffers renderBuffers;

   @Inject(method = "submitEntities", at = @At("TAIL"))
   private void captureGlowEntities(PoseStack var1, LevelRenderState var2, SubmitNodeCollector var3, CallbackInfo var4) {
      GlowShader var5 = GlowShader.INSTANCE;
      var5.prepareUniforms(var2.cameraRenderState, this.entityRenderDispatcher, this.renderBuffers);
      if (var5.isEntityGlowEnabled()) {
         List<EntityRenderState> var6 = new ArrayList<>();

         for (EntityRenderState var8 : var2.entityRenderStates) {
            if (var5.testEntityFilter(var8)) {
               var6.add(var8);
            }
         }

         if (!var6.isEmpty()) {
            var5.prepareUniforms(var6, var2.cameraRenderState, this.entityRenderDispatcher, this.renderBuffers);
         }
      }
   }
}
