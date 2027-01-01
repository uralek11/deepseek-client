package sg.ec;

import java.util.Arrays;

enum ServerType {
   REALLY_WORLD("ReallyWorld", false, false),
   FUNTIME("Funtime", true, true);

   final boolean cancelsInputPacket;
   final boolean supportsClientLoaded;
   final String displayName;

   ServerType(String var3, boolean var4, boolean var5) {
      this.displayName = var3;
      this.supportsClientLoaded = var4;
      this.cancelsInputPacket = var5;
   }

   static String[] getDisplayNames() {
      return Arrays.stream(values()).map(var0 -> var0.displayName).toArray(String[]::new);
   }

   static ServerType getDisplayNames(String var0) {
      for (ServerType var4 : values()) {
         if (var4.displayName.equalsIgnoreCase(var0)) {
            return var4;
         }
      }

      return !"Funtime".equalsIgnoreCase(var0)
            && !"Позиция".equalsIgnoreCase(var0)
            && !"FunTime (тест)".equalsIgnoreCase(var0)
            && (var0 == null || !var0.regionMatches(true, 0, "FT-", 0, 3))
         ? REALLY_WORLD
         : FUNTIME;
   }
}
