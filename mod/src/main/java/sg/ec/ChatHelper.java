package sg.ec;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public class ChatHelper extends Module {
   private static final String ANTI_SPAM = "Анти спам";
   private static final String CHAT_HISTORY_DEDUPLICATION = "Сохраняет историю чата и сворачивает повторяющиеся сообщения";
   private static final String CHAT_HISTORY = "История чата";
   private static final String CHAT_HELPER = "Chat Helper";
   private int spamCounter;
   public final BooleanSetting chatHistory;
   public final BooleanSetting adaptChatWidth;
   private static final String ADAPT_CHAT_WIDTH = "Адаптировать ширину чата";
   private String lastMessage;
   public final BooleanSetting antiSpam;

   public ChatHelper() {
      super(CHAT_HELPER, CHAT_HISTORY_DEDUPLICATION, Category.Miscellaneous);
      this.chatHistory = new BooleanSetting(CHAT_HISTORY, true);
      this.antiSpam = new BooleanSetting(ANTI_SPAM, true);
      this.adaptChatWidth = new BooleanSetting(ADAPT_CHAT_WIDTH, false);
      this.lastMessage = "";
      this.spamCounter = 1;
      EventBus.subscribe(this, ChatReceiveEvent.class, this::onChatReceive);
      EventBus.subscribe(this, ChatClearEvent.class, this::onChatClear);
      this.addSettings(this.chatHistory, this.antiSpam, this.adaptChatWidth);
   }

   @Override
   public void onDisable() {
      this.resetSpamCounter();
      super.onDisable();
   }

   private void resetSpamCounter() {
      this.lastMessage = "";
      this.spamCounter = 1;
   }

   private void onChatClear(ChatClearEvent var1) {
      if (this.chatHistory.get()) {
         var1.setCancelled(true);
      }
   }

   private void onChatReceive(ChatReceiveEvent var1) {
      if (!this.antiSpam.get()) {
         this.resetSpamCounter();
      } else {
         Component var2 = var1.getMessage();
         String var3 = var2.getString();
         if (var3.equals(this.lastMessage)) {
            this.spamCounter++;
            var1.removeOldestMessage();
            var1.refreshMessages();
            var1.setMessage(Component.empty().append(var2).append(Component.literal(" (" + this.spamCounter + ")").withStyle(ChatFormatting.GRAY)));
         } else {
            this.lastMessage = var3;
            this.spamCounter = 1;
         }
      }
   }
}
