package sg.ec;

public final class Cosmetics extends Module {
   private static final String COSMETICS = "Cosmetics";
   private static final String OPEN_WARDROBE = "Открыть гардероб";
   private final ButtonSetting openWardrobe;
   private static final String LOCAL_COSMETIC_WARDROBE = "Локальный гардероб с косметикой";

   public Cosmetics() {
      super(COSMETICS, LOCAL_COSMETIC_WARDROBE, Category.Visuals);
      this.openWardrobe = new ButtonSetting(OPEN_WARDROBE, () -> mc.gui.setScreen(new CosmeticsScreen(mc.gui.screen())));
      this.addSettings(this.openWardrobe);
   }

   @Override
   public void onEnable() {
      mc.gui.setScreen(new CosmeticsScreen(mc.gui.screen()));
      this.setSilently(false);
   }
}
