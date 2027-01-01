package sg.ec;

public class NoRenderEvent extends CancellableEvent {
   private final NoRenderEvent.NoRenderType noRenderType;

   public NoRenderEvent(NoRenderEvent.NoRenderType var1) {
      this.noRenderType = var1;
   }

   public NoRenderEvent.NoRenderType getType() {
      return this.noRenderType;
   }

   public enum NoRenderType {
      FIRE,
      BOSSBAR,
      SCOREBOARD,
      TITLE,
      TOTEM,
      HURTTIME,
      CAMERACLIP,
      RAIN,
      GLOWING,
      ARROWS,
      HOLOGRAMS,
      PLAYERS,
      ARMOR_STANDS,
      BAD_EFFECTS,
      CONTAINER_BACKGROUND;
   }
}
