package sg.ec;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class FunPayLogger {
   private static final String ERROR = "ОШИБКА";
   private static final String WARNING = "ВНИМАНИЕ";
   private static final Logger logger = LoggerFactory.getLogger(FunPayLogger.FUNPAYSELLER);
   private static final ArrayDeque<String> LOG_LINES = new ArrayDeque<>();
   private static final String HH_MM_SS = "HH:mm:ss";
   private static final String INFO = "ИНФО";
   private static final String FUNPAYSELLER = "FunPaySeller";
   private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern(HH_MM_SS);

   private FunPayLogger() {
   }

   private static void appendEntry(String var0, String var1) {
      LOG_LINES.addLast("[" + LocalTime.now().format(TIME_FORMAT) + "] " + var0 + "  " + var1);

      while (LOG_LINES.size() > 120) {
         LOG_LINES.removeFirst();
      }
   }

   public static synchronized void error(String var0, Throwable var1) {
      logger.error(var0, var1);
      String var2 = var1.getMessage();
      appendEntry(ERROR, var0 + ": " + (var2 != null && !var2.isBlank() ? var2 : var1.getClass().getSimpleName()));
   }

   public static synchronized void info(String var0) {
      logger.info(var0);
      appendEntry(INFO, var0);
   }

   public static synchronized void clear() {
      LOG_LINES.clear();
   }

   public static synchronized void warn(String var0) {
      logger.warn(var0);
      appendEntry(WARNING, var0);
   }

   public static synchronized List<String> getHistory() {
      return new ArrayList<>(LOG_LINES);
   }
}
