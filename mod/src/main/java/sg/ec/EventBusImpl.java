package sg.ec;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public final class EventBusImpl {
   private final Map<Class<? extends Event>, CopyOnWriteArrayList<EventBusImpl.RegisteredListener<?>>> listenersByEventType;
   private static final Comparator<EventBusImpl.RegisteredListener<?>> BY_PRIORITY = Comparator.comparingInt(var0 -> var0.priority);
   private final Map<Object, List<EventBusImpl.RegisteredListener<?>>> listenersByInstance = Collections.synchronizedMap(new IdentityHashMap<>());
   private final Set<Object> registeredOwners;

   public synchronized <T extends Event> void subscribe(Object var1, Class<T> var2, EventListener<T> var3) {
      this.subscribe(var1, var2, var3, 2);
   }

   private void subscribe(EventBusImpl.RegisteredListener<?> var1) {
      CopyOnWriteArrayList<EventBusImpl.RegisteredListener<?>> var2 = this.listenersByEventType.get(var1.eventType);
      if (var2 != null) {
         var2.remove(var1);
         if (var2.isEmpty()) {
            this.listenersByEventType.remove(var1.eventType);
         }
      }
   }

   public EventBusImpl() {
      this.listenersByEventType = new ConcurrentHashMap<>();
      this.registeredOwners = Collections.newSetFromMap(new IdentityHashMap<>());
   }

   public synchronized <T extends Event> void subscribe(Object var1, Class<T> var2, EventListener<T> var3, int var4) {
      EventBusImpl.RegisteredListener<T> var5 = new EventBusImpl.RegisteredListener<>(var2, var3, var4);
      this.listenersByInstance.computeIfAbsent(var1, var0 -> new ArrayList<>()).add(var5);
      if (this.registeredOwners.contains(var1)) {
         this.registerHandler(var5);
      }
   }

   public synchronized void registerOwner(Object var1) {
      if (this.registeredOwners.add(var1)) {
         List<EventBusImpl.RegisteredListener<?>> var2 = this.listenersByInstance.get(var1);
         if (var2 != null) {
            for (EventBusImpl.RegisteredListener<?> var4 : var2) {
               this.registerHandler(var4);
            }
         }
      }
   }

   public <T extends Event> T subscribe(T var1) {
      List<EventBusImpl.RegisteredListener<?>> var2 = this.listenersByEventType.get(var1.getClass());
      if (var2 == null) {
         return var1;
      }

      for (EventBusImpl.RegisteredListener<?> var4 : var2) {
         var4.dispatch(var1);
      }

      return var1;
   }

   public synchronized void unregisterOwner(Object var1) {
      if (this.registeredOwners.remove(var1)) {
         List<EventBusImpl.RegisteredListener<?>> var2 = this.listenersByInstance.get(var1);
         if (var2 != null) {
            for (EventBusImpl.RegisteredListener<?> var4 : var2) {
               this.subscribe(var4);
            }
         }
      }
   }

   private void registerHandler(EventBusImpl.RegisteredListener<?> var1) {
      CopyOnWriteArrayList<EventBusImpl.RegisteredListener<?>> var2 = this.listenersByEventType
         .computeIfAbsent((Class<? extends Event>)var1.eventType, var0 -> new CopyOnWriteArrayList<>());
      if (var2.addIfAbsent(var1)) {
         var2.sort(BY_PRIORITY);
      }
   }

   private static final class RegisteredListener<T extends Event> {
      private final EventListener<T> listener;
      private final Class<T> eventType;
      private final int priority;

      private void dispatch(Event var1) {
         try {
            this.listener.onEvent(this.eventType.cast(var1));
         } catch (Throwable var2) {
            var2.printStackTrace();
         }
      }

      private RegisteredListener(Class<T> var1, EventListener<T> var2, int var3) {
         this.eventType = var1;
         this.listener = var2;
         this.priority = var3;
      }
   }
}
