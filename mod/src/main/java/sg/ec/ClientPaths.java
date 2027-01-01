package sg.ec;

public class ClientPaths {
   public static final String WAYPOINTS_FILE = "temp\\waypoints.file";
   public static final String FRIENDS_FILE = "temp\\friends.file";
   public static final String NUKER_FILE = "temp\\nuker.file";
   public static final String SYSTEM_DRIVE = ClientPaths.resolveRoot();
   public static final String ACCOUNTS_FILE = "temp\\accounts.file";
   public static final String COLLECTOR_FILE = "temp\\collector.file";
   private static final String ENV_SYSTEM_DRIVE = "SystemDrive";
   public static final String BLOCK_ESP_FILE = "temp\\blockesp.file";
   public static final String WHEEL_SWAP_FILE = "temp\\wheel_swap.file";
   public static final String CLIENT_CONFIG_FILE = "temp\\client_config.file";
   public static final String MACROS_FILE = "temp\\macros.file";
   public static final String CUSTOM_DIR = "custom\\";
   public static final String COSMETICS_FILE = "temp\\cosmetics.file";
   public static final String STAFF_FILE = "temp\\staff.file";
   public static final String THEMES_DIR = "themes\\";
   public static final String AUTO_AUTH_FILE = "temp\\autoauth.file";
   public static final String DRAGS_FILE = "temp\\drags.file";

   /** Client data root: -Ddeepseek.home / DEEPSEEK_HOME (set by the DeepSeek launcher), else %SystemDrive%\\DeepSeek\\. */
   private static String resolveRoot() {
      String home = System.getProperty("deepseek.home");
      if (home == null || home.isBlank()) {
         home = System.getenv("DEEPSEEK_HOME");
      }

      if (home == null || home.isBlank()) {
         return System.getenv(ENV_SYSTEM_DRIVE) + "\\DeepSeek\\";
      }

      return home.endsWith("\\") || home.endsWith("/") ? home : home + "\\";
   }
}
