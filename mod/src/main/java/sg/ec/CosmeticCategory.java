package sg.ec;


public enum CosmeticCategory {
   WINGS("Крылья"),
   BODYWEAR("На спину"),
   CAPE("Плащи"),
   PET("Питомцы"),
   HAT("Головные уборы"),
   SWORD("Мечи");

   private final String displayName;

   public static CosmeticCategory fromName(String var0) {
      if (var0 == null) {
         return BODYWEAR;
      }

      return switch (var0.toLowerCase()) {
         case "wings" -> WINGS;
         case "cape" -> CAPE;
         case "pet" -> PET;
         case "hat" -> HAT;
         case "sword" -> SWORD;
         default -> BODYWEAR;
      };
   }

   public String getDisplayName() {
      return this.displayName;
   }

   CosmeticCategory(String var3) {
      this.displayName = var3;
   }
}
