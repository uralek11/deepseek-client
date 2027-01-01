package sg.ec;

public class AspectRatio extends Module {
   public final ModeSetting ratio;
   private static final String CUSTOM_ITEM = "Кастомное";
   public final NumberSetting textValue;
   private static final String RATIO = "Соотношение";
   private static final String ASPECT_RATIO = "Задаёт соотношение сторон экрана или кастомное значение";
   private static final String ASPECT_RATIO_NAME = "Aspect Ratio";

   public void applyAspectRatio(AspectRatioEvent var1) {
      float var2 = switch ((String)this.ratio.get()) {
         case "4:3" -> 1.3333334F;
         case "16:9" -> 1.7777778F;
         case "1:1" -> 1.0F;
         case "16:10" -> 1.6F;
         default -> this.textValue.get();
      };
      var1.setAspectRatio(var2);
   }

   public AspectRatio() {
      super(ASPECT_RATIO_NAME, ASPECT_RATIO, Category.Visuals);
      this.ratio = new ModeSetting(RATIO, CUSTOM_ITEM, "4:3", "16:9", "1:1", "16:10", CUSTOM_ITEM);
      this.textValue = new NumberSetting("Значение", 1.0F, 0.1F, 5.0F, 0.1F, () -> this.ratio.isMode(CUSTOM_ITEM));
      EventBus.subscribe(this, AspectRatioEvent.class, this::applyAspectRatio);
      this.addSettings(this.ratio, this.textValue);
   }
}
