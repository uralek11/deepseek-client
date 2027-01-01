package sg.ec;

public class Removals extends Module {
   private static final String HOLOGRAMS_LABEL = "Голограммы";
   private static final String ARROWS_IN_PLAYER = "Стрелы в игроке";
   private static final String TITLES = "Тайтлы";
   private static final String RAIN_LABEL = "Дождь";
   private static final String FIRE_LABEL = "Огонь";
   private static final String CAMERA_CLIP = "Камера клип";
   private static final String PLAYER_GLOW = "Свечение игроков";
   private static final String DISABLE_MISC_RENDERING = "Отключает отрисовку дождя, огня, тотемов, голограмм и элементов HUD";
   private static final String CONTAINER_BACKGROUND_LABEL = "Фон контейнера";
   private static final String CAMERA_SHAKE = "Тряска камеры";
   private static final String ARMOR_STANDS_LABEL = "Стойки для брони";
   private static final String PLAYERS_LABEL = "Игроки";
   private static final String BAD_EFFECTS_LABEL = "Плохие эффекты";
   private static final String BOSS_BAR = "Босс-бар";
   private static final String APPLY_TO = "Применять на";
   private boolean lastGrassState = false;
   public static BooleanGroupSetting options = new BooleanGroupSetting(
      APPLY_TO,
      new BooleanSetting(CAMERA_SHAKE, true),
      new BooleanSetting(Removals.SCOREBOARD_LABEL, false),
      new BooleanSetting(BOSS_BAR, false),
      new BooleanSetting(Removals.RAIN_LABEL, true),
      new BooleanSetting(CAMERA_CLIP, true),
      new BooleanSetting(Removals.TOTEM_POP, true),
      new BooleanSetting(ARROWS_IN_PLAYER, true),
      new BooleanSetting(HOLOGRAMS_LABEL, false),
      new BooleanSetting(BAD_EFFECTS_LABEL, true),
      new BooleanSetting(PLAYER_GLOW, true),
      new BooleanSetting(PLAYERS_LABEL, false),
      new BooleanSetting(FIRE_LABEL, true),
      new BooleanSetting(TITLES, true),
      new BooleanSetting(Removals.CONTAINER_BACKGROUND_LABEL, false),
      new BooleanSetting(ARMOR_STANDS_LABEL, false)
   );
   private static final String TOTEM_POP = "Снесение тотема";
   private static final String GRASS = "Трава";
   private static final String SCOREBOARD_LABEL = "Скорборд";
   private static final String REMOVALS = "Removals";

   public Removals() {
      super(REMOVALS, DISABLE_MISC_RENDERING, Category.Visuals);
      EventBus.subscribe(this, NoRenderEvent.class, this::onNoRender);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(options);
   }

   private void onUpdate(UpdateEvent var1) {
      if (options.enabledFor(GRASS) != this.lastGrassState) {
         this.lastGrassState = options.enabledFor(GRASS);
         this.reloadChunks();
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.reloadChunks();
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.reloadChunks();
   }

   private void reloadChunks() {
      if (mc.level != null && mc.levelRenderer != null) {
         mc.levelRenderer.invalidateCompiledGeometry(mc.level, mc.options, mc.gameRenderer.mainCamera(), mc.getBlockColors());
      }
   }

   private void onNoRender(NoRenderEvent var1) {
      boolean var2 = switch (var1.getType()) {
         case FIRE -> options.enabledFor(FIRE_LABEL);
         case BOSSBAR -> options.enabledFor(BOSS_BAR);
         case SCOREBOARD -> options.enabledFor(SCOREBOARD_LABEL);
         case TITLE -> options.enabledFor(TITLES);
         case TOTEM -> options.enabledFor(TOTEM_POP);
         case HURTTIME -> options.enabledFor(CAMERA_SHAKE);
         case CAMERACLIP -> options.enabledFor(CAMERA_CLIP);
         case RAIN -> options.enabledFor(RAIN_LABEL);
         case GLOWING -> options.enabledFor(PLAYER_GLOW);
         case ARROWS -> options.enabledFor(ARROWS_IN_PLAYER);
         case HOLOGRAMS -> options.enabledFor(HOLOGRAMS_LABEL);
         case PLAYERS -> options.enabledFor(PLAYERS_LABEL);
         case ARMOR_STANDS -> options.enabledFor(ARMOR_STANDS_LABEL);
         case BAD_EFFECTS -> options.enabledFor(BAD_EFFECTS_LABEL);
         case CONTAINER_BACKGROUND -> options.enabledFor(CONTAINER_BACKGROUND_LABEL);
      };
      if (var2) {
         var1.setCancelled(true);
      }
   }
}
