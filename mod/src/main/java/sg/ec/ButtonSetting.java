package sg.ec;

import java.util.function.Supplier;

public class ButtonSetting extends Setting<Void> {
   private final Runnable action;
   private String label;

   public String getLabel() {
      return this.label;
   }

   public ButtonSetting(String var1, Runnable var2, Supplier<Boolean> var3) {
      super(var1, null);
      this.action = var2;
      this.label = var1;
      this.withVisibility(var3);
   }

   public ButtonSetting(String var1, Runnable var2) {
      super(var1, null);
      this.action = var2;
      this.label = var1;
   }

   public void press() {
      if (this.action != null) {
         this.action.run();
      }
   }

   public void setLabel(String var1) {
      this.label = var1;
   }
}
