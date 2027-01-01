package sg.ec;

public class WorldLoadEvent extends Event {
   private final WorldLoadEvent.WorldLoadType worldLoadType;

   public WorldLoadEvent(WorldLoadEvent.WorldLoadType var1) {
      this.worldLoadType = var1;
   }

   public WorldLoadEvent.WorldLoadType getType() {
      return this.worldLoadType;
   }

   public enum WorldLoadType {
      LOAD,
      CHANGED;
   }
}
