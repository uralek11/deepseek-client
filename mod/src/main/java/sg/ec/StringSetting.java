package sg.ec;

import java.util.function.Supplier;

public class StringSetting extends Setting<String> {
   public StringSetting(String var1) {
      super(var1, "");
   }

   public StringSetting(String var1, Supplier<Boolean> var2) {
      super(var1, "");
      this.withVisibility(var2);
   }
}
