package sg.ec;

public final class EventBus {
   private static final EventBusImpl IMPL = new EventBusImpl();

   public static void unregister(Object var0) {
      IMPL.unregisterOwner(var0);
   }

   public static <T extends Event> void subscribe(Object var0, Class<T> var1, EventListener<T> var2) {
      IMPL.subscribe(var0, var1, var2);
   }

   private EventBus() {
   }

   public static <T extends Event> T post(T var0) {
      return IMPL.subscribe(var0);
   }

   public static void register(Object var0) {
      IMPL.registerOwner(var0);
   }

   public static <T extends Event> void subscribe(Object var0, Class<T> var1, EventListener<T> var2, int var3) {
      IMPL.subscribe(var0, var1, var2, var3);
   }
}
