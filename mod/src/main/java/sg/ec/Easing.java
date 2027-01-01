package sg.ec;

public final class Easing {
   private static final double PI_IN_OUT_SINE = Math.PI;
   public static final EasingFunction linear = var0 -> var0;
   public static final EasingFunction easeInQuad = easeInPower(2.0);
   public static final EasingFunction easeOutQuad = easeOutPower(2.0);
   private static final double PI_IN_SINE = Math.PI;
   public static final EasingFunction easeInOutQuad = easeInOutPower(2.0);
   public static final EasingFunction easeInCubic = easeInPower(3.0);
   public static final EasingFunction easeOutCubic = easeOutPower(3.0);
   public static final EasingFunction easeInOutCubic = easeInOutPower(3.0);
   public static final EasingFunction easeInQuart = easeInPower(4.0);
   public static final EasingFunction easeOutQuart = easeOutPower(4.0);
   public static final EasingFunction easeInOutQuart = easeInOutPower(4.0);
   public static final EasingFunction easeInQuint = easeInPower(5.0);
   public static final EasingFunction easeOutQuint = easeOutPower(5.0);
   public static final EasingFunction easeInOutQuint = easeInOutPower(5.0);
   public static final EasingFunction easeInSine = var0 -> 1.0 - Math.cos(var0 * PI_IN_SINE / 2.0);
   public static final EasingFunction easeOutSine = var0 -> Math.sin(var0 * Easing.PI_OUT_SINE / 2.0);
   public static final EasingFunction easeInOutSine = var0 -> -(Math.cos(PI_IN_OUT_SINE * var0) - 1.0) / 2.0;
   public static final EasingFunction easeInCirc = var0 -> 1.0 - Math.sqrt(1.0 - var0 * var0);
   public static final EasingFunction easeOutCirc = var0 -> Math.sqrt(1.0 - Math.pow(var0 - 1.0, 2.0));
   public static final EasingFunction easeInOutCirc = var0 -> var0 < 0.5
      ? (1.0 - Math.sqrt(1.0 - Math.pow(2.0 * var0, 2.0))) / 2.0
      : (Math.sqrt(1.0 - Math.pow(-2.0 * var0 + 2.0, 2.0)) + 1.0) / 2.0;
   private static final double PI_OUT_SINE = Math.PI;
   public static final EasingFunction easeInExpo = var0 -> var0 == 0.0 ? 0.0 : Math.pow(2.0, 10.0 * var0 - 10.0);
   public static final EasingFunction easeOutExpo = var0 -> var0 == 1.0 ? 1.0 : 1.0 - Math.pow(2.0, -10.0 * var0);
   public static final EasingFunction easeInOutExpo = var0 -> var0 == 0.0
      ? 0.0
      : (var0 == 1.0 ? 1.0 : (var0 < 0.5 ? Math.pow(2.0, 20.0 * var0 - 10.0) / 2.0 : (2.0 - Math.pow(2.0, -20.0 * var0 + 10.0)) / 2.0));
   public static final EasingFunction easeInBack = var0 -> 2.70158 * var0 * var0 * var0 - 1.70158 * var0 * var0;
   public static final EasingFunction easeOutBack = var0 -> 1.0 + 2.70158 * Math.pow(var0 - 1.0, 3.0) + 1.70158 * Math.pow(var0 - 1.0, 2.0);
   public static final EasingFunction easeInOutBack = var0 -> var0 < 0.5
      ? Math.pow(2.0 * var0, 2.0) * (7.189819 * var0 - 2.5949095) / 2.0
      : (Math.pow(2.0 * var0 - 2.0, 2.0) * (3.5949095 * (var0 * 2.0 - 2.0) + 2.5949095) + 2.0) / 2.0;
   public static final EasingFunction easeOutBounce = var0 -> {
      double var2 = 7.5625;
      double var4 = 2.75;
      if (var0 < 1.0 / var4) {
         return var2 * var0 * var0;
      } else if (var0 < 2.0 / var4) {
         return var2 * Math.pow(var0 - 1.5 / var4, 2.0) + 0.75;
      } else {
         return var0 < 2.5 / var4 ? var2 * Math.pow(var0 - 2.25 / var4, 2.0) + 0.9375 : var2 * Math.pow(var0 - 2.625 / var4, 2.0) + 0.984375;
      }
   };
   public static final EasingFunction easeInBounce = var0 -> 1.0 - easeOutBounce.apply(1.0 - var0);
   public static final EasingFunction easeInOutBounce = var0 -> var0 < 0.5
      ? (1.0 - easeOutBounce.apply(1.0 - 2.0 * var0)) / 2.0
      : (1.0 + easeOutBounce.apply(2.0 * var0 - 1.0)) / 2.0;

   private static EasingFunction easeOutPower(double var0) {
      return var2 -> 1.0 - Math.pow(1.0 - var2, var0);
   }

   private static EasingFunction easeInPower(double var0) {
      return var2 -> Math.pow(var2, var0);
   }

   private static EasingFunction easeInOutPower(double var0) {
      return var2 -> var2 < 0.5 ? Math.pow(2.0 * var2, var0) / 2.0 : 1.0 - Math.pow(-2.0 * var2 + 2.0, var0) / 2.0;
   }
}
