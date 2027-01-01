package sg.ec;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;
import net.minecraft.util.Mth;

public class NumberSetting extends Setting<Float> {
   private Supplier<Float> minSupplier;
   public float step;
   public float max;
   public float min;
   private final Supplier<Float> maxSupplier;
   public float defaultValue;

   private NumberSetting(String var1, float var2, float var3, float var4, float var5, BooleanSupplier var6, Supplier<Float> var7, Supplier<Float> var8) {
      super(var1, var2);
      this.min = var3;
      this.max = var4;
      this.defaultValue = var2;
      this.step = var5;
      if (var6 != null) {
         this.visibleWhen(var6);
      }

      this.minSupplier = var7;
      this.maxSupplier = var8;
   }

   public NumberSetting(String var1, float var2, float var3, float var4, float var5, BooleanSupplier var6) {
      this(var1, var2, var3, var4, var5, var6, null, null);
   }

   public NumberSetting(String var1, float var2, float var3, float var4, float var5, NumberSetting var6) {
      this(var1, var2, var3, var4, var5, null, null, var6::get);
      var6.bindMinTo(this);
   }

   public NumberSetting(String var1, float var2, float var3, float var4, float var5, Supplier<Float> var6) {
      this(var1, var2, var3, var4, var5, null, null, var6);
   }

   public NumberSetting(String var1, float var2, float var3, float var4, float var5, BooleanSupplier var6, NumberSetting var7) {
      this(var1, var2, var3, var4, var5, var6, null, var7::get);
      var7.bindMinTo(this);
   }

   public NumberSetting(String var1, float var2, float var3, float var4, float var5) {
      this(var1, var2, var3, var4, var5, null, null, null);
   }

   public void setClamped(Float var1) {
      float var2 = this.minSupplier != null ? this.minSupplier.get() : this.min;
      float var3 = this.maxSupplier != null ? this.maxSupplier.get() : this.max;
      float var4 = HoverUtil.roundToStep(var1, this.step);
      float var5 = Mth.clamp(var4, var2, var3);
      if (!(Math.abs(this.get() - var5) < 1.0E-6F)) {
         super.setValue(var5);
      }
   }

   public NumberSetting(String var1, float var2, float var3, float var4, float var5, BooleanSupplier var6, Supplier<Float> var7) {
      this(var1, var2, var3, var4, var5, var6, null, var7);
   }

   public NumberSetting bindMinTo(NumberSetting var1) {
      this.minSupplier = var1::get;
      return this;
   }
}
