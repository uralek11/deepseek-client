package sg.ec;

import java.util.List;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.network.chat.Component;

public class ChatReceiveEvent extends CancellableEvent {
   private final List<GuiMessage> messages;
   private final Runnable refreshCallback;
   private Component component;

   public Runnable getRefreshCallback() {
      return this.refreshCallback;
   }

   public void refreshMessages() {
      this.refreshCallback.run();
   }

   public void setMessage(Component var1) {
      this.component = var1;
   }

   public List<GuiMessage> getMessages() {
      return this.messages;
   }

   public void removeOldestMessage() {
      if (!this.messages.isEmpty()) {
         this.messages.remove(0);
      }
   }

   public ChatReceiveEvent(Component var1, List<GuiMessage> var2, Runnable var3) {
      this.component = var1;
      this.messages = var2;
      this.refreshCallback = var3;
   }

   public Component getMessage() {
      return this.component;
   }
}
