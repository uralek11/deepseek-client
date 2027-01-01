package sg.ec;

public class NameProtect extends Module {
   private static final String NAMEPROTECT = "NameProtect";
   private static final String CONST_PROTECTED = "Protected";
   private static final String NICKNAME_REPLACEMENT = "Заменяет ваш ник и ники участников пати в клиентских текстах";
   private final TextSetting replaceWith;
   private static final String REPLACE_WITH = "Заменять на";

   public String getReplacementName() {
      return this.replaceWith.get().trim();
   }

   public NameProtect() {
      super(NAMEPROTECT, NICKNAME_REPLACEMENT, Category.Miscellaneous);
      this.replaceWith = new TextSetting(REPLACE_WITH);
      this.replaceWith.setValue(CONST_PROTECTED);
      this.addSettings(this.replaceWith);
   }
}
