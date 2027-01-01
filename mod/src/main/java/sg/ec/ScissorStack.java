package sg.ec;

import com.mojang.blaze3d.opengl.GlStateManager;
import com.mojang.blaze3d.platform.Window;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

public class ScissorStack implements MinecraftAccess {
   private static final String SCISSOR_END = "scissor end";
   private static final List<Rectangle> clipStack = new ArrayList<>();
   private static Rectangle currentClip = null;
   private static final String SCISSOR = "scissor";

   public static void push(double var0, double var2, double var4, double var6) {
      Window var8 = mc.getWindow();
      if (var8 != null) {
         if (RoundedRectShader.hasTransform()) {
            float[] var9_2 = RoundedRectShader.drawGlowRectCorners((float)var0, (float)var2, (float)var4, (float)var6);
            var0 = var9_2[0];
            var2 = var9_2[1];
            var4 = var9_2[2];
            var6 = var9_2[3];
         }

         double var9 = GuiScaleHelper.getScale();
         double var11 = var8.getHeight() - var2 * var9 - var6 * var9;
         Rectangle var13 = new Rectangle((int)(var0 * var9), (int)var11, (int)Math.max(0.0, var4 * var9), (int)Math.max(0.0, var6 * var9));
         Rectangle var14 = new Rectangle(0, 0, var8.getWidth(), var8.getHeight());
         Rectangle var15 = currentClip != null ? currentClip : var14;
         Rectangle var16 = var13.intersection(var15).intersection(var14);
         var16.width = Math.max(0, var16.width);
         var16.height = Math.max(0, var16.height);
         applyScissor(var16.x, var16.y, var16.width, var16.height);
         clipStack.add(var16);
         currentClip = var16;
      }
   }

   public static void pop() {
      if (clipStack.isEmpty()) {
         currentClip = null;
      } else {
         clipStack.removeLast();
         if (clipStack.isEmpty()) {
            disableScissor();
            currentClip = null;
         } else {
            Rectangle var0 = clipStack.getLast();
            applyScissor(var0.x, var0.y, var0.width, var0.height);
            currentClip = var0;
         }
      }
   }

   private static void disableScissor() {
      Runnable var0 = () -> {
         if (TextureManager.isVulkan()) {
            TextureManager.clearScissorRect();
         } else {
            GlStateManager._disableScissorTest();
         }
      };
      IntArrayBuilder var1 = PanelRecorder.captureToFramebuffer();
      if (var1 != null) {
         var1.addString(SCISSOR_END);
         PanelRecorder.composeFramebuffers(var0);
      } else {
         if (RenderTaskQueue.isPassActive()) {
            RenderTaskQueue.runTaskLists(var0);
         } else {
            var0.run();
         }
      }
   }

   private static void applyScissor(int var0, int var1, int var2, int var3) {
      Runnable var4 = () -> PanelRecorder.captureToFramebuffer(var0, var1, var2, var3);
      IntArrayBuilder var5 = PanelRecorder.captureToFramebuffer();
      if (var5 != null) {
         var5.addString(SCISSOR);
         var5.addInt(var0);
         var5.addInt(var1);
         var5.addInt(var2);
         var5.addInt(var3);
         PanelRecorder.composeFramebuffers(var4);
      } else {
         if (RenderTaskQueue.isPassActive()) {
            RenderTaskQueue.runTaskLists(var4);
         } else {
            var4.run();
         }
      }
   }
}
