package sg.ec;

public class DiscordRPC extends Module {
   private static final String DISCORD_ACTIVITY = "Shows DeepSeek Client activity in Discord status";
   private static final String DISCORD_RPC = "Discord RPC";

   @Override
   public void onEnable() {
      super.onEnable();
      DeepSeekClient.getInstance().getDiscordRPCManager().setEnabled(true);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      DeepSeekClient.getInstance().getDiscordRPCManager().setEnabled(false);
   }

   public DiscordRPC() {
      super(DISCORD_RPC, DISCORD_ACTIVITY, Category.Miscellaneous);
      this.setSilently(true);
   }
}
