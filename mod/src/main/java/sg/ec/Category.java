package sg.ec;


public enum Category {
   Combat("Combat", 'b'),
   Movement("Movement", 'a'),
   Visuals("Visuals", 'c'),
   Player("Player", 'd'),
   Miscellaneous("Miscellaneous", 'e');

   private final String name;
   private final char charValue;

   Category(String var3, char var4) {
      this.name = var3;
      this.charValue = var4;
   }

   public String getName() {
      return this.name;
   }

   public char getIcon() {
      return this.charValue;
   }
}
