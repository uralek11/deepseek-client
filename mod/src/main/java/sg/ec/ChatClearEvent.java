package sg.ec;


public class ChatClearEvent extends CancellableEvent {
   private final boolean flag;

   public boolean isClearHistory() {
      return this.flag;
   }

   public ChatClearEvent(boolean var1) {
      this.flag = var1;
   }
}
