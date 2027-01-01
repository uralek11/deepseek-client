package sg.ec;

import com.mojang.blaze3d.pipeline.RenderTarget;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;

public final class AntiScreenshotHelper {
   private static boolean screenshotBlocked;
   private static boolean allowNextScreenshot;
   private static final List<Module> suspendedModules = new ArrayList<>();
   private static final List<Object> suspendedHandlers = new ArrayList<>();
   private static boolean eventsSuspended;

   private static boolean isAntiScreenshotEnabled() {
      DeepSeekClient var0 = DeepSeekClient.getInstance();
      if (var0 != null && var0.getModuleManager() != null) {
         AntiScreenshot var1 = var0.getModuleManager().getModuleByName(AntiScreenshot.class);
         return var1 != null && var1.isEnabled();
      } else {
         return false;
      }
   }

   private static void suspendHandlers() {
      suspendedModules.clear();
      suspendedHandlers.clear();

      for (Module var1_2 : DeepSeekClient.getInstance().getModuleManager().getModules()) {
         if (var1_2.isEnabled()) {
            EventBus.unregister(var1_2);
            suspendedModules.add(var1_2);
         }
      }

      for (Object var1 : DeepSeekClient.getInstance().getHandlerManager().getRegisteredHandlers()) {
         EventBus.unregister(var1);
         suspendedHandlers.add(var1);
      }
   }

   public static void prepareCleanFrame() {
      if (screenshotBlocked && !eventsSuspended) {
         suspendHandlers();
         eventsSuspended = true;
      }
   }

   public static boolean shouldCancelScreenshot() {
      if (!isAntiScreenshotEnabled()) {
         return false;
      } else if (allowNextScreenshot) {
         allowNextScreenshot = false;
         return false;
      } else {
         screenshotBlocked = true;
         return true;
      }
   }

   public static void captureCleanScreenshot(RenderTarget var0) {
      Minecraft var1 = Minecraft.getInstance();
      if (eventsSuspended && var1 != null && var0 == var1.gameRenderer.mainRenderTarget()) {
         allowNextScreenshot = true;
         Screenshot.grab(var1.gameDirectory, var0, var1x -> var1.execute(() -> {
            var1.gui.hud.getChat().addClientSystemMessage(var1x);
            var1.getNarrator().saySystemQueued(var1x);
         }));
         screenshotBlocked = false;
         eventsSuspended = false;
         resumeHandlers();
      }
   }

   private AntiScreenshotHelper() {
   }

   private static void resumeHandlers() {
      for (Module var1_2 : suspendedModules) {
         EventBus.register(var1_2);
      }

      for (Object var1 : suspendedHandlers) {
         EventBus.register(var1);
      }

      suspendedModules.clear();
      suspendedHandlers.clear();
   }
}
