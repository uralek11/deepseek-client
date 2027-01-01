package baritone.api.event.events;

import baritone.api.event.events.type.Cancellable;

public final class ChatEvent extends Cancellable {
   private final String message;

   public final String getMessage() {
      return this.message;
   }

   public ChatEvent(String var1) {
      this.message = var1;
   }
}
