package sg.ec;

import java.util.function.Supplier;

public class BooleanSetting extends Setting<Boolean> {
   private boolean enabled;
   public boolean defaultValue;
   private int sortOrder = -100;

   public boolean getDefaultValue() {
      return this.defaultValue;
   }

   public BooleanSetting(String var1, Boolean var2) {
      super(var1, var2);
      this.enabled = true;
      this.defaultValue = var2;
   }

   public int getSortOrder() {
      return this.sortOrder;
   }

   public BooleanSetting(String var1, Boolean var2, Supplier<Boolean> var3) {
      super(var1, var2);
      this.enabled = true;
      this.defaultValue = var2;
      this.withVisibility(var3);
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public void setSortOrder(int var1) {
      this.sortOrder = var1;
   }

   public boolean isEnabled() {
      return this.enabled;
   }

   public void setDefaultValue(boolean var1) {
      this.defaultValue = var1;
   }
}
