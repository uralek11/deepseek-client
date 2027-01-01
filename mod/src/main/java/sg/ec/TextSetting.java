package sg.ec;

public class TextSetting extends Setting<String> {
   public void setText(String var1) {
      this.setValue(var1);
   }

   public String getText() {
      return this.get();
   }

   public TextSetting(String var1) {
      super(var1, "");
   }
}
