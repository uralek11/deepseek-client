package sg.ec;

import java.util.Map;

public final class BedrockSpoofer extends Module {
   private static final String BEDROCK_SPOOFER = "Bedrock Spoofer";
   private static final String UIPROFILE = "UIProfile";
   private static final int MAX_VIEW_DISTANCE = 12;
   private static final String MEMORYTIER = "MemoryTier";
   private static BedrockSpoofer instance;
   private static final String MAXVIEWDISTANCE = "MaxViewDistance";
   private static final String ANDROID = "Android";
   private static final int DEVICE_OS_IOS = 2;
   private static final String PLATFORM = "Платформа";
   private static final String KEY_DEFAULT_INPUT_MODE = "DefaultInputMode";
   private static final String DEVICEMODEL = "DeviceModel";
   private static final String IPHONE17_2 = "iPhone17,2";
   private final ModeSetting platform;
   private static final int DEVICE_OS_ANDROID = 1;
   private static final int MEMORY_TIER_HIGH = 3;
   private static final String KEY_CURRENT_INPUT_MODE = "CurrentInputMode";
   private static final String DEVICEOS = "DeviceOS";
   private static final String GOOGLE_PIXEL_9_PRO = "Google Pixel 9 Pro";
   private static final String FAKE_MOBILE_CLIENT = "Выдаёт Bedrock-подключение за мобильный клиент";
   private static final int UI_PROFILE_CLASSIC = 1;
   private static final int INPUT_MODE_TOUCH = 2;

   public static void applySpoof(Map<String, Object> var0) {
      if (isSpoofing() && var0 != null) {
         boolean var1 = instance.platform.isMode("iOS");
         var0.put(DEVICEOS, var1 ? 2 : 1);
         var0.put(DEVICEMODEL, var1 ? IPHONE17_2 : GOOGLE_PIXEL_9_PRO);
         var0.put(KEY_CURRENT_INPUT_MODE, 2);
         var0.put(KEY_DEFAULT_INPUT_MODE, 2);
         var0.put(UIPROFILE, 1);
         var0.put(MEMORYTIER, 3);
         var0.put(MAXVIEWDISTANCE, 12);
      }
   }

   public static int spoofInputMode(int var0) {
      return isSpoofing() ? 2 : var0;
   }

   public static boolean isSpoofing() {
      return instance != null && instance.isEnabled();
   }

   public BedrockSpoofer() {
      super(BEDROCK_SPOOFER, FAKE_MOBILE_CLIENT, Category.Miscellaneous);
      this.platform = new ModeSetting(PLATFORM, ANDROID, ANDROID, "iOS");
      instance = this;
      this.addSettings(this.platform);
      this.setSilently(true);
   }
}
