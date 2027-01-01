package sg.ec;

import com.mojang.blaze3d.opengl.GlStateManager;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.Mth;

public final class RenderTaskQueue {
   private static final int MAX_PASS_DEPTH = 8;
   private static final List<Runnable>[] TASK_LISTS = new ArrayList[RenderTaskQueue.RenderStage.VALUES.length];
   private static final List<Runnable>[] scheduledTasks = new ArrayList[RenderTaskQueue.RenderStage.VALUES.length];
   private static final RenderTaskQueue.RenderStage[] PASS_STACK = new RenderTaskQueue.RenderStage[8];
   private static boolean passActive = false;
   private static RenderTaskQueue.RenderStage currentPass = RenderTaskQueue.RenderStage.HUD;
   private static int passDepth = 0;

   private static void runTaskLists(List<Runnable>[] var0) {
      for (int var1 = RenderTaskQueue.RenderStage.VALUES.length - 1; var1 >= 0; var1--) {
         List<Runnable> var2 = var0[var1];

         for (Runnable var4 : var2) {
            var4.run();
         }

         var2.clear();
      }
   }

   public static void runTaskLists(RenderTaskQueue.RenderStage var0) {
      if (passDepth < 8) {
         PASS_STACK[passDepth] = currentPass;
      }

      passDepth++;
      passActive = true;
      currentPass = var0;
   }

   private static void restoreGlState() {
      if (TextureManager.isVulkan()) {
         TextureManager.resetState();
      } else {
         GlStateManager._disableScissorTest();
         GlStateManager._depthMask(true);
         GlStateManager._enableDepthTest();
         GlStateManager._depthFunc(518);
         GlStateManager._enableCull();
         GlStateManager._enableBlend(0);
         GlStateManager._glUseProgram(0);
         GlStateHelper.resetCachedGlState();
      }
   }

   public static void pushHudPass() {
      runTaskLists(RenderTaskQueue.RenderStage.HUD);
   }

   public static void commitTasks() {
      for (int var0 = 0; var0 < RenderTaskQueue.RenderStage.VALUES.length; var0++) {
         scheduledTasks[var0].addAll(TASK_LISTS[var0]);
         TASK_LISTS[var0].clear();
      }

      resetState();
   }

   public static void runScheduledTasks() {
      runTaskLists(scheduledTasks);
      resetState();
      restoreGlState();
   }

   public static void runPass(RenderTaskQueue.RenderStage var0) {
      List<Runnable> var1 = TASK_LISTS[var0.ordinal()];

      for (Runnable var3 : var1) {
         var3.run();
      }

      var1.clear();
   }

   public static void runTaskLists(Runnable var0) {
      runTaskLists(var0, currentPass);
   }

   public static void runActiveTasks() {
      runTaskLists(TASK_LISTS);
      resetState();
      restoreGlState();
   }

   public static void runPass(Runnable var0, RenderTaskQueue.RenderStage var1) {
      scheduledTasks[var1.ordinal()].add(var0);
   }

   static {
      for (int var0 = 0; var0 < RenderTaskQueue.RenderStage.VALUES.length; var0++) {
         TASK_LISTS[var0] = new ArrayList<>();
         scheduledTasks[var0] = new ArrayList<>();
      }
   }

   public static boolean isPassActive() {
      return passActive;
   }

   private static void resetState() {
      passDepth = 0;
      passActive = false;
      currentPass = RenderTaskQueue.RenderStage.HUD;
   }

   private RenderTaskQueue() {
   }

   public static void runTaskLists(Runnable var0, RenderTaskQueue.RenderStage var1) {
      if (!PanelRecorder.captureToFramebuffer(var0)) {
         TASK_LISTS[var1.ordinal()].add(var0);
      }
   }

   public static void popPass() {
      if (passDepth > 0) {
         passDepth--;
         if (passDepth > 0) {
            currentPass = PASS_STACK[passDepth - 1];
         } else {
            passActive = false;
            currentPass = RenderTaskQueue.RenderStage.HUD;
         }
      }
   }

   public enum RenderStage {
      OVERLAY,
      SCREEN,
      HUD,
      WORLD;

      private static final RenderTaskQueue.RenderStage[] VALUES = values();

      public static RenderTaskQueue.RenderStage byIndex(int var0) {
         return VALUES[Mth.clamp(var0, 0, VALUES.length - 1)];
      }
   }
}
