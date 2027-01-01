package sg.mx;

import com.mojang.blaze3d.opengl.GlCommandEncoder;
import com.mojang.blaze3d.opengl.GlProgram;
import com.mojang.blaze3d.opengl.VertexArrayCache.VertexArray;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(GlCommandEncoder.class)
public interface GlCommandEncoderMixin {
   @Accessor("lastPipeline")
   void setLastPipeline(RenderPipeline var1);

   @Accessor("lastProgram")
   void setLastProgram(GlProgram var1);

   @Accessor("lastVertexArray")
   void setLastVertexArray(VertexArray var1);
}
