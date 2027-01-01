package sg.ec;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.concurrent.CompletionException;
import java.util.concurrent.ExecutionException;

public final class ErrorUtil {
   private static final String UNKNOWN_ERROR_NULL = "unknown error (null)";
   private static final String CONST_NULL = "null";
   private static final String CAUSE = " | cause: ";

   public static void logWithTag(String var0, String var1) {
   }

   private ErrorUtil() {
   }

   public static void logDebug(String var0) {
   }

   public static void logInfo(String var0) {
   }

   public static void logWarn(String var0) {
   }

   public static void logError(String var0) {
   }

   public static void logWithDetail(String var0, String var1) {
   }

   public static String unwrap(Throwable var0, String var1) {
      String var2 = formatError(var0);
      if (var1 != null && !var1.isBlank()) {
         var2 = var2 + " endpoint=" + var1;
      }

      return var2;
   }

   public static void unwrap(String var0, String var1, Throwable var2) {
   }

   public static void logTrace(String var0) {
   }

   public static void logFatal(String var0) {
   }

   public static void formatError(String var0, Throwable var1) {
   }

   public static void logSuccess(String var0) {
   }

   public static String formatError(Throwable var0) {
      if (var0 == null) {
         return UNKNOWN_ERROR_NULL;
      }

      Throwable var1 = unwrap(var0);
      String var2 = var1.getClass().getName();
      String var3 = var1.getMessage();
      StringBuilder var4 = new StringBuilder(var2);
      if (var3 != null && !var3.isBlank()) {
         var4.append(": ").append(var3);
      }

      Throwable var5 = var1.getCause();
      if (var5 != null && var5 != var1) {
         var4.append(CAUSE).append(var5.getClass().getSimpleName()).append(": ").append(var5.getMessage());
      }

      return var4.toString();
   }

   public static void logNotice(String var0) {
   }

   public static String toText(String var0, int var1) {
      if (var0 == null) {
         return CONST_NULL;
      } else {
         return var0.length() <= var1 ? var0 : var0.substring(0, var1) + "... (обрезано, всего " + var0.length() + ")";
      }
   }

   public static void logConsole(String var0) {
   }

   public static void logChat(String var0) {
   }

   public static void logFile(String var0) {
   }

   public static void toText(String var0, Throwable var1) {
   }

   public static Throwable unwrap(Throwable var0) {
      Throwable var1 = var0;

      while (var1 instanceof CompletionException || var1 instanceof ExecutionException) {
         Throwable var2 = var1.getCause();
         if (var2 == null) {
            break;
         }

         var1 = var2;
      }

      return var1 != null ? var1 : var0;
   }

   public static String toText(Throwable var0) {
      if (var0 == null) {
         return "";
      }

      StringWriter var1 = new StringWriter();
      var0.printStackTrace(new PrintWriter(var1));
      return var1.toString();
   }
}
