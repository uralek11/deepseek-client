package sg.ec;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.opengl.GlCommandEncoder;
import com.mojang.blaze3d.opengl.GlDevice;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat;
import sg.mx.CommandEncoderMixin;
import sg.mx.GlCommandEncoderMixin;
import sg.mx.GpuDeviceMixin;

public final class GlStateHelper {
   public static void resetCachedGlState() {
      CommandEncoder var0 = RenderSystem.getDevice().createCommandEncoder();
      if (((CommandEncoderMixin)var0).deepseek$getBackend() instanceof GlCommandEncoder var2) {
         GlCommandEncoderMixin var3 = (GlCommandEncoderMixin)var2;
         var3.setLastPipeline(null);
         var3.setLastProgram(null);
         var3.setLastVertexArray(null);
      }
   }

   public static boolean bindVertexArray(VertexFormat var0, GpuBuffer var1) {
      if (((GpuDeviceMixin)RenderSystem.getDevice()).deepseek$getBackend() instanceof GlDevice var3) {
         var3.vertexArrayCache().bindVertexArray(new VertexFormat[]{var0}, new GpuBufferSlice[]{var1.slice()}, null);
         return true;
      } else {
         return false;
      }
   }

   private GlStateHelper() {
   }
}
