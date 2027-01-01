package sg.ec;

import org.lwjgl.glfw.GLFW;

public final class CursorManager implements MinecraftAccess {
   private static long handCursor = 0L;
   private static long defaultCursor = 0L;
   private static boolean handRequested;
   private static CursorManager.CursorStyle currentType = CursorManager.CursorStyle.DEFAULT;
   private static boolean locked;
   private static boolean resizeRequested;

   public static void resetRequests() {
      handRequested = false;
      resizeRequested = false;
      locked = false;
   }

   public static void lockCursor() {
      locked = true;
      handRequested = false;
      resizeRequested = false;
   }

   public static void requestHand(boolean var0) {
      if (!locked && var0) {
         handRequested = true;
      }
   }

   public static void resetState() {
      handRequested = false;
      resizeRequested = false;
      locked = false;
   }

   public static void updateCursor() {
      CursorManager.CursorStyle var0 = CursorManager.CursorStyle.DEFAULT;
      if (resizeRequested) {
         var0 = CursorManager.CursorStyle.HORIZONTAL_RESIZE;
      } else if (handRequested) {
         var0 = CursorManager.CursorStyle.HAND;
      }

      applyCursorType(var0);
   }

   public static void setHandCursor(boolean var0) {
      requestHand(var0);
   }

   private CursorManager() {
   }

   private static void applyCursorType(CursorManager.CursorStyle var0) {
      if (currentType != var0) {
         long var1 = mc.getWindow().handle();
         if (var1 != 0L) {
            switch (var0) {
               case HAND:
                  ensureHandCursor();
                  GLFW.glfwSetCursor(var1, handCursor);
                  break;
               case HORIZONTAL_RESIZE:
                  ensureDefaultCursor();
                  GLFW.glfwSetCursor(var1, defaultCursor);
                  break;
               default:
                  GLFW.glfwSetCursor(var1, 0L);
            }

            currentType = var0;
         }
      }
   }

   public static void resetCursor() {
      handRequested = false;
      resizeRequested = false;
      applyCursorType(CursorManager.CursorStyle.DEFAULT);
   }

   private static void ensureDefaultCursor() {
      if (defaultCursor == 0L) {
         defaultCursor = GLFW.glfwCreateStandardCursor(221189);
      }
   }

   public static void requestHorizontalResize(boolean var0) {
      if (!locked && var0) {
         resizeRequested = true;
      }
   }

   private static void ensureHandCursor() {
      if (handCursor == 0L) {
         handCursor = GLFW.glfwCreateStandardCursor(221188);
      }
   }

   private enum CursorStyle {
      DEFAULT,
      HAND,
      HORIZONTAL_RESIZE;
   }
}
