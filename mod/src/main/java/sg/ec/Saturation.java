package sg.ec;

public class Saturation extends Module {
   private static final String CONTRAST = "Контраст";
   private static final String BRIGHTNESS = "Яркость";
   private static final String SCREEN_COLOR_ADJUST = "Насыщенность, контраст и яркость всего экрана";
   private final NumberSetting saturation2;
   private static final String SATURATION = "Saturation";
   private final NumberSetting brightness;
   private static final String SATURATION_LABEL = "Насыщенность";
   private final NumberSetting contrast;
   private static final SaturationShader shader = SaturationShader.render();

   public float getSaturation() {
      return this.saturation2.get();
   }

   private void onPostProcessing(PostProcessingEvent var1) {
      if (this.isModified()) {
         shader.render(this);
      }
   }

   public boolean isModified() {
      return Math.abs(this.saturation2.get() - 1.0F) > 0.001F
         || Math.abs(this.contrast.get() - 1.0F) > 0.001F
         || Math.abs(this.brightness.get() - 1.0F) > 0.001F;
   }

   public float getBrightness() {
      return this.brightness.get();
   }

   @Override
   public void onDisable() {
      super.onDisable();
      shader.delete();
   }

   public Saturation() {
      super(SATURATION, SCREEN_COLOR_ADJUST, Category.Visuals);
      this.saturation2 = new NumberSetting(SATURATION_LABEL, 1.4F, 0.0F, 3.0F, 0.05F);
      this.contrast = new NumberSetting(CONTRAST, 1.0F, 0.0F, 3.0F, 0.05F);
      this.brightness = new NumberSetting(BRIGHTNESS, 1.0F, 0.0F, 2.0F, 0.05F);
      EventBus.subscribe(this, PostProcessingEvent.class, this::onPostProcessing);
      this.addSettings(this.saturation2, this.contrast, this.brightness);
   }

   public float getContrast() {
      return this.contrast.get();
   }
}
