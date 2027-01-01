package sg.ec;

public class NoPush extends Module {
   private static final String NO_PUSH = "No Push";
   private static final String CANCEL_KNOCKBACK = "Отменяет отталкивание игроками, блоками, водой и удочками";
   private static final String FISHING_RODS = "Удочки";
   private static final String WATER = "Вода";
   private static final String BLOCKS = "Блоки";
   public final BooleanGroupSetting typeSettings;
   private static final String PLAYERS = "Игроки";
   private static final String TYPE = "Тип";

   public NoPush() {
      super(NO_PUSH, CANCEL_KNOCKBACK, Category.Movement);
      this.typeSettings = new BooleanGroupSetting(
         TYPE, new BooleanSetting(PLAYERS, true), new BooleanSetting(BLOCKS, true), new BooleanSetting(WATER, true), new BooleanSetting(FISHING_RODS, true)
      );
      EventBus.subscribe(this, NoPushEvent.class, this::onNoPush);
      this.addSettings(this.typeSettings);
   }

   public void onNoPush(NoPushEvent var1) {
      boolean var2 = switch (var1.getType()) {
         case Block -> this.typeSettings.enabledFor(BLOCKS);
         case Water -> this.typeSettings.enabledFor(WATER);
         case Player -> this.typeSettings.enabledFor(PLAYERS);
         case FishingRod -> this.typeSettings.enabledFor(FISHING_RODS);
      };
      if (var2) {
         var1.setCancelled(true);
      }
   }
}
