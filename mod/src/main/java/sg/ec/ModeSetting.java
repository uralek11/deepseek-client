package sg.ec;

import java.util.function.Supplier;

public class ModeSetting extends Setting<String> {
   public String defaultMode;
   public String[] modes;

   public int getModeIndex() {
      int var1 = 0;

      for (String var5 : this.modes) {
         if (var5.equalsIgnoreCase(this.get())) {
            return var1;
         }

         var1++;
      }

      return 0;
   }

   public boolean isMode(String var1) {
      return this.get().equalsIgnoreCase(var1);
   }

   public ModeSetting(String var1, String var2, Supplier<Boolean> var3, String... var4) {
      super(var1, var2);
      this.defaultMode = var2;
      this.modes = var4;
      this.withVisibility(var3);
   }

   public ModeSetting(String var1, String var2, String... var3) {
      super(var1, var2);
      this.defaultMode = var2;
      this.modes = var3;
   }

   public void setModes(String... var1) {
      this.modes = var1 != null && var1.length != 0 ? var1 : new String[]{this.defaultMode};

      for (String var5 : this.modes) {
         if (var5.equalsIgnoreCase(this.get())) {
            return;
         }
      }

      this.setValue(this.modes[0]);
   }
}
