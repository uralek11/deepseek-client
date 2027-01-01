package sg.ec;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Set;

public class InputLockManager implements MinecraftAccess {
   private static final Set<String> movementLocks = new ObjectOpenHashSet();
   private static final Set<String> scrollLocks = new ObjectOpenHashSet();

   public static boolean isScrollLocked() {
      return !scrollLocks.isEmpty();
   }

   public static void clearAllLocks() {
      movementLocks.clear();
      scrollLocks.clear();
   }

   public InputLockManager() {
      EventBus.subscribe(this, MovementInputEvent.class, this::onMovementInput);
      EventBus.subscribe(this, HotbarScrollEvent.class, this::onHotbarScroll);
   }

   public static boolean isLocked(String var0) {
      return movementLocks.contains(var0) || scrollLocks.contains(var0);
   }

   public void onMovementInput(MovementInputEvent var1) {
      if (!movementLocks.isEmpty()) {
         var1.setForwardImpulse(0.0F);
         var1.setStrafeImpulse(0.0F);
         var1.setJumpPressed(false);
         var1.setSneakPressed(false);
      }
   }

   public static void releaseLock(String var0) {
      movementLocks.remove(var0);
      scrollLocks.remove(var0);
   }

   public static boolean isMovementLocked() {
      return !movementLocks.isEmpty();
   }

   public void onHotbarScroll(HotbarScrollEvent var1) {
      if (!scrollLocks.isEmpty()) {
         var1.setCancelled(true);
      }
   }

   public static void onHotbarScroll(String var0, boolean var1, boolean var2) {
      if (var1) {
         movementLocks.add(var0);
      }

      if (var2) {
         scrollLocks.add(var0);
      }
   }

   public static boolean isAnyInputLocked() {
      return !movementLocks.isEmpty() || !scrollLocks.isEmpty();
   }
}
