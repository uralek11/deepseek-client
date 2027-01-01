package baritone.api;

import baritone.api.utils.SettingsUtil;

public final class BaritoneAPI {
   private static final Settings settings = new Settings();
   private static final IBaritoneProvider provider;

   public static IBaritoneProvider getProvider() {
      return provider;
   }

   static {
      SettingsUtil.readAndApply(settings, "settings.txt");

      try {
         provider = (IBaritoneProvider)Class.forName("baritone.BaritoneProvider").newInstance();
      } catch (ReflectiveOperationException var0) {
         throw new RuntimeException(var0);
      }
   }

   public static Settings getSettings() {
      return settings;
   }
}
