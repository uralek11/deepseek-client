package sg.ec;

public class Sprint extends Module {
   private static final String KEEP_SPRINT = "Держит спринт включённым без дополнительных нажатий";
   private static final String SPRINT = "Sprint";

   public Sprint() {
      super(SPRINT, KEEP_SPRINT, Category.Movement);
      EventBus.subscribe(this, SprintEvent.class, this::forceSprint);
   }

   public void forceSprint(SprintEvent var1) {
      var1.setSprinting(true);
   }
}
