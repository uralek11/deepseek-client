package sg.ec;

public class AntiScreenshot extends Module {
   private static final String ANTISCREENSHOT = "AntiScreenshot";
   private static final String SCREENSHOT_HIDE_MODULES = "Временно снимает модули с эвентов во время скриншота";

   public AntiScreenshot() {
      super(ANTISCREENSHOT, SCREENSHOT_HIDE_MODULES, Category.Miscellaneous);
   }
}
