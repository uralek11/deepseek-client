package sg.ec;

import java.util.HashMap;
import java.util.Map;
import java.util.function.LongSupplier;

public final class AnimatedFloatCache implements MacroPanel.FloatAnimator {
   private static final String KEY_DETAIL = "detail";
   private static final String KEY_OPEN = "open";
   private final Map<String, AnimatedFloatCache.FloatAnimation> animations = new HashMap<>();
   private static final String KEY_PAGE = "page";
   private final LongSupplier longSupplier;
   private static final long NANOS_PER_MILLI = 1000000L;

   @Override
   public float animate(String var1, float var2, float var3) {
      long var4 = this.longSupplier.getAsLong();
      AnimatedFloatCache.FloatAnimation var6 = this.animations.computeIfAbsent(var1, var3x -> new AnimatedFloatCache.FloatAnimation(var3, var4));
      long var7 = (var1.equals(KEY_OPEN) ? 240 : (!var1.equals(KEY_PAGE) && !var1.equals(KEY_DETAIL) ? 160 : 200)) * NANOS_PER_MILLI;
      float var9 = var6.animate(var4, var7);
      if (var6.target != var2) {
         var6.current = var9;
         var6.target = var2;
         var6.startTime = var4;
      }

      return var6.animate(var4, var7);
   }

   public void setImmediate(String var1, float var2) {
      this.animations.put(var1, new AnimatedFloatCache.FloatAnimation(var2, this.longSupplier.getAsLong()));
   }

   public AnimatedFloatCache(LongSupplier var1) {
      this.longSupplier = var1;
   }

   public AnimatedFloatCache() {
      this(System::nanoTime);
   }

   private static final class FloatAnimation {
      float target;
      float current;
      long startTime;

      FloatAnimation(float var1, long var2) {
         this.current = this.target = var1;
         this.startTime = var2;
      }

      float animate(long var1, long var3) {
         float var5 = Math.clamp((float)(var1 - this.startTime) / (float)var3, 0.0F, 1.0F);
         float var6 = 1.0F - (1.0F - var5) * (1.0F - var5) * (1.0F - var5);
         return this.current + (this.target - this.current) * var6;
      }
   }
}
