package sg.ec;

/** Discord Rich Presence is disabled in this build (discord-rpc library is not bundled). */
public class DiscordRPCManager {
   private static DiscordRPCManager instance;
   private boolean enabled;

   private DiscordRPCManager() {
   }

   public static synchronized DiscordRPCManager getInstance() {
      if (instance == null) {
         instance = new DiscordRPCManager();
      }

      return instance;
   }

   public synchronized void shutdown() {
      this.enabled = false;
   }

   public void setEnabled(boolean var1) {
      this.enabled = var1;
   }

   public void refreshPresence() {
   }

   public boolean isEnabled() {
      return this.enabled;
   }
}
