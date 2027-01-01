package sg.ec;

import org.lwjgl.opengl.GL30;

final class FramebufferCopy {
   private static final String INCOMPLETE_PREVIEW_COPY_FRAMEBUFFER = "Incomplete preview copy framebuffer";

   private FramebufferCopy() {
   }

   static void copyTextureRegion(int var0, int var1, int var2, int var3, int var4, int var5, boolean var6) {
      int var7 = GL30.glGetInteger(36010);
      int var8 = GL30.glGetInteger(36006);
      boolean var9 = GL30.glIsEnabled(3089);
      int var10 = GL30.glGenFramebuffers();
      int var11 = GL30.glGenFramebuffers();

      try {
         GL30.glDisable(3089);
         int var12 = var6 ? 36096 : 36064;
         GL30.glBindFramebuffer(36008, var10);
         GL30.glFramebufferTexture2D(36008, var12, 3553, var0, 0);
         GL30.glReadBuffer(var6 ? 0 : 36064);
         GL30.glBindFramebuffer(36009, var11);
         GL30.glFramebufferTexture2D(36009, var12, 3553, var1, 0);
         GL30.glDrawBuffer(var6 ? 0 : 36064);
         if (GL30.glCheckFramebufferStatus(36008) != 36053 || GL30.glCheckFramebufferStatus(36009) != 36053) {
            throw new IllegalStateException(INCOMPLETE_PREVIEW_COPY_FRAMEBUFFER);
         }

         GL30.glBlitFramebuffer(var2, var3, var2 + var4, var3 + var5, 0, 0, var4, var5, var6 ? 256 : 16384, 9728);
         int var13 = GL30.glGetError();
         if (var13 != 0) {
            throw new IllegalStateException("Preview copy GL error: " + var13);
         }
      } finally {
         GL30.glBindFramebuffer(36008, var7);
         GL30.glBindFramebuffer(36009, var8);
         if (var9) {
            GL30.glEnable(3089);
         }

         GL30.glDeleteFramebuffers(var10);
         GL30.glDeleteFramebuffers(var11);
      }
   }
}
