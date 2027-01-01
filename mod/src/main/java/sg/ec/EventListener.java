package sg.ec;

@FunctionalInterface
public interface EventListener<T extends Event> {
   void onEvent(T var1);
}
