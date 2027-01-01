package sg.ec;

public final class DisabledLogger {
   public static String getName() {
      return "disabled";
   }

   public static void info(String var0) {
   }

   public static void error(String var0, Throwable var1) {
   }

   private DisabledLogger() {
   }
}
