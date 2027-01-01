package sg.ec;

import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.Action;

public class CommandClickEvent implements ClickEvent {
   private final String value;
   private final Action action2;

   public Action getAction() {
      return this.action2;
   }

   public CommandClickEvent(String var1) {
      this(Action.RUN_COMMAND, var1);
   }

   public Action action() {
      return this.action2;
   }

   public String getValue() {
      return this.value;
   }

   public CommandClickEvent(Action var1, String var2) {
      this.action2 = var1;
      this.value = var2;
   }
}
