package sg.ec;

public class NoEntityTrace extends Module {
   private static final String NO_ENTITY_TRACE = "No Entity Trace";
   private static final String DISABLE_ENTITY_INTERACT = "Отключает взаимодействие с сущностями";

   public void cancelEntityTrace(EntityTraceEvent var1) {
      var1.setCancelled(true);
   }

   public NoEntityTrace() {
      super(NO_ENTITY_TRACE, DISABLE_ENTITY_INTERACT, Category.Combat);
      EventBus.subscribe(this, EntityTraceEvent.class, this::cancelEntityTrace);
   }
}
