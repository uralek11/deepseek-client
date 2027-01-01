package sg.ec;

import java.io.IOException;

public class PowerShellUtil {
   private static final String POWERSHELL = "powershell";
   private static final String NOPROFILE = "-NoProfile";
   private static final String COMMAND = "-Command";

   public static void runCommand(String var0, String var1) {
      try {
         String var2 = sanitize(var0);
         String var3 = sanitize(var1);
         String var4 = "[void][Windows.UI.Notifications.ToastNotificationManager,Windows.UI.Notifications,ContentType=WindowsRuntime];$t=[Windows.UI.Notifications.ToastNotificationManager]::GetTemplateContent(1);$t.GetElementsByTagName('text')[0].AppendChild($t.CreateTextNode('"
            + var2
            + "'));$t.GetElementsByTagName('text')[1].AppendChild($t.CreateTextNode('"
            + var3
            + "'));[Windows.UI.Notifications.ToastNotificationManager]::CreateToastNotifier('DeepSeek Client').Show([Windows.UI.Notifications.ToastNotification]::new($t))";
         new ProcessBuilder(POWERSHELL, NOPROFILE, COMMAND, var4).start();
      } catch (IOException var5) {
      }
   }

   private static String sanitize(String var0) {
      return var0.replace("'", "''").replace("\n", " ").replace("\r", "");
   }
}
