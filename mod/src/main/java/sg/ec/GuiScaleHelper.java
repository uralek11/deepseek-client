package sg.ec;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.world.phys.Vec2;

public class GuiScaleHelper implements MinecraftAccess {
   private static final float MAX_GUI_SCALE = 4.0F;
   public static final float SCALE_MIN = 1.0F;
   public static final float SCALE_DEFAULT = 2.0F;
   public static final float SCALE_MAX = 4.0F;
   private static float guiScale = 2.0F;

   public static void setScale(float var0) {
      guiScale = Math.clamp(var0, 1.0F, MAX_GUI_SCALE);
   }

   public static int getScaledHeight() {
      Window var0 = mc.getWindow();
      return var0 != null ? (int)Math.ceil(var0.getHeight() / currentScale()) : 0;
   }

   private static float currentScale() {
      return guiScale;
   }

   public static int getScaledWidth() {
      Window var0 = mc.getWindow();
      return var0 != null ? (int)Math.ceil(var0.getWidth() / currentScale()) : 0;
   }

   public static float getScale() {
      return currentScale();
   }

   public static Vec2 scaleMouse(float var0, float var1) {
      Window var2 = mc.getWindow();
      if (var2 == null) {
         return new Vec2(var0, var1);
      }

      double var3 = var2.getGuiScale() / currentScale();
      return new Vec2((float)(var0 * var3), (float)(var1 * var3));
   }

   public static float getScaleRatio() {
      Window var0 = mc.getWindow();
      return var0 == null ? 1.0F : getScale() / var0.getGuiScale();
   }
}
