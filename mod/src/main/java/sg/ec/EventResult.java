package sg.ec;

public final class EventResult {
   private static EventResult.EventResultState eventResultState = EventResult.EventResultState.PASSED;

   private EventResult() {
   }

   public static void storeResult(boolean var0, boolean var1) {
      eventResultState = new EventResult.EventResultState(var0, var1);
   }

   public static EventResult.EventResultState consumeResult() {
      EventResult.EventResultState var0 = eventResultState;
      eventResultState = EventResult.EventResultState.PASSED;
      return var0;
   }

   public record EventResultState(boolean cancelled, boolean localOnly) {
      private static final EventResult.EventResultState PASSED = new EventResult.EventResultState(false, false);
   }
}
