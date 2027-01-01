package sg.ec;

import java.util.Arrays;
import java.util.List;
import java.util.function.Supplier;

public class BooleanGroupSetting extends Setting<List<BooleanSetting>> {
   private void captureInitialValues() {
      for (BooleanSetting var2 : this.get()) {
         var2.defaultValue = var2.get();
      }
   }

   public BooleanSetting settingAt(int var1) {
      List<BooleanSetting> var2 = this.get();
      if (var1 >= 0 && var1 < var2.size()) {
         return var2.get(var1);
      } else {
         throw new IndexOutOfBoundsException("Index " + var1 + " is out of bounds for size " + var2.size());
      }
   }

   public Boolean enabledFor(String var1) {
      for (BooleanSetting var3 : this.get()) {
         if (var3.getName().equalsIgnoreCase(var1)) {
            return var3.get();
         }
      }

      return false;
   }

   public BooleanGroupSetting(String var1, BooleanSetting... var2) {
      super(var1, Arrays.asList(var2));
      this.captureInitialValues();
   }

   public BooleanGroupSetting(String var1, Supplier<Boolean> var2, BooleanSetting... var3) {
      super(var1, Arrays.asList(var3));
      this.captureInitialValues();
      this.withVisibility(var2);
   }
}
