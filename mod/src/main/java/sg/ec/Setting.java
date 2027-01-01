package sg.ec;

import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

public class Setting<Value> {
   Value value;
   String name;
   private Supplier<Boolean> visibility;
   public boolean visible = true;
   private Runnable onChange;

   public void setValueSilently(Value var1) {
      this.value = var1;
   }

   public void setOnChange(Runnable var1) {
      this.onChange = var1;
   }

   public Supplier<Boolean> getVisibility() {
      return this.visibility;
   }

   public String name() {
      return this.name;
   }

   public boolean isVisible() {
      return this.visibility != null ? this.visibility.get() : this.visible;
   }

   public Runnable getOnChange() {
      return this.onChange;
   }

   public Setting<?> withVisibility(Supplier<Boolean> var1) {
      this.visibility = var1;
      return this;
   }

   public void setName(String var1) {
      this.name = var1;
   }

   public void setVisibility(Supplier<Boolean> var1) {
      this.visibility = var1;
   }

   public Value getValue() {
      return this.value;
   }

   public String getName() {
      return this.name;
   }

   public Value get() {
      return this.value;
   }

   public void setValue(Value var1) {
      this.value = var1;
      if (this.onChange != null) {
         this.onChange.run();
      }
   }

   public Setting(String var1, Value var2) {
      this.name = var1;
      this.value = var2;
   }

   public Setting<?> visibleWhen(BooleanSupplier var1) {
      this.visibility = var1::getAsBoolean;
      return this;
   }

   public void setVisible(boolean var1) {
      this.visible = var1;
   }
}
