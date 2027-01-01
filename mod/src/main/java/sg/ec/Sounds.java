package sg.ec;

public class Sounds extends Module {
   private static final String DISABLED3 = "disabled3";
   private static final String SOUND_TYPE_2 = "Тип 2";
   private static final String VOLUME = "Громкость";
   private static final String SOUNDS = "Sounds";
   private static final String MODULE_TOGGLE_SOUND = "Тип и громкость звука при включении и выключении модулей";
   public static ModeSetting soundType = new ModeSetting(Sounds.SOUND_TYPE, Sounds.SOUND_TYPE_1, Sounds.SOUND_TYPE_1, Sounds.SOUND_TYPE_2, Sounds.SOUND_TYPE_3, Sounds.SOUND_TYPE_4);
   private static final String SOUND_TYPE_3 = "Тип 3";
   private static final String SOUND_TYPE_1 = "Тип 1";
   private static final String ENABLED1 = "enabled1";
   private static final String SOUND_TYPE_4 = "Тип 4";
   public static NumberSetting volume = new NumberSetting(VOLUME, 40.0F, 0.0F, 100.0F, 1.0F);
   private static final String SOUND_TYPE = "Тип звука";
   private static final String DISABLED2 = "disabled2";
   private static final String ENABLED2 = "enabled2";
   private static final String DISABLED1 = "disabled1";
   private static final String ENABLED0 = "enabled0";
   private static final String DISABLED0 = "disabled0";
   private static final String ENABLED3 = "enabled3";

   public Sounds() {
      super(SOUNDS, MODULE_TOGGLE_SOUND, Category.Miscellaneous);
      this.addSettings(soundType, volume);
   }

   public static String getToggleSoundName(boolean var0) {
      String var1 = soundType.get();

      return switch (var1) {
         case SOUND_TYPE_1 -> var0 ? ENABLED0 : DISABLED0;
         case SOUND_TYPE_2 -> var0 ? ENABLED1 : DISABLED1;
         case SOUND_TYPE_3 -> var0 ? ENABLED2 : DISABLED2;
         case SOUND_TYPE_4 -> var0 ? ENABLED3 : DISABLED3;
         default -> null;
      };
   }
}
