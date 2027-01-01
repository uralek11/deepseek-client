package sg.ec;

public class IRC extends Module {
   private static final String IRC_CLIENT_CHAT = "Общий чат пользователей клиента: .irc <сообщение>";

   @Override
   public void onDisable() {
      IrcClient.getInstance().disconnect();
      super.onDisable();
   }

   public IRC() {
      super("IRC", IRC_CLIENT_CHAT, Category.Miscellaneous);
      EventBus.subscribe(this, ClientTickEvent.class, this::onClientTick);
   }

   public void onClientTick(ClientTickEvent var1) {
      IrcClient.getInstance().tick();
   }
}
