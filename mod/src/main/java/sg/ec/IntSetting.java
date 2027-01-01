package sg.ec;

import java.util.function.Supplier;

public class IntSetting extends Setting<Integer> {
   public int defaultValue;
   public boolean flag;

   public IntSetting(String var1, boolean var2, Integer var3, Supplier<Boolean> var4) {
      super(var1, var3);
      this.defaultValue = var3;
      this.flag = var2;
      this.withVisibility(var4);
   }

   public IntSetting(String var1, boolean var2, Integer var3) {
      super(var1, var3);
      this.defaultValue = var3;
      this.flag = var2;
   }

   public float getAlpha() {
      return this.get() >> 24 & 0xFF;
   }
}
