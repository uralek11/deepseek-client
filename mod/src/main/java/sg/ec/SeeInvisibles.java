package sg.ec;

import net.minecraft.util.ARGB;

public class SeeInvisibles extends Module {
   private static final String OPACITY = "Прозрачность";
   private static final String INVISIBLE_PLAYER_ESP = "Подсвечивает невидимых игроков и упрощает их отображение";
   private final BooleanSetting armorStands;
   private static final String SEEINVISIBLES = "SeeInvisibles";
   private final NumberSetting opacitySetting;
   private static final String ARMOR_STANDS = "Стойки для брони";

   public void onRenderHand(RenderHandEvent var1) {
      int var2 = (int)(this.opacitySetting.get() * 255.0F);
      int var3 = var1.getColor();
      var1.setColor(ARGB.color(var2, ARGB.red(var3), ARGB.green(var3), ARGB.blue(var3)));
   }

   public SeeInvisibles() {
      super(SEEINVISIBLES, INVISIBLE_PLAYER_ESP, Category.Visuals);
      this.armorStands = new BooleanSetting(ARMOR_STANDS, true);
      this.opacitySetting = new NumberSetting(OPACITY, 0.15F, 0.01F, 1.0F, 0.01F);
      EventBus.subscribe(this, HandVisibilityEvent.class, this::onRenderHand);
      EventBus.subscribe(this, RenderHandEvent.class, this::onRenderHand);
      EventBus.subscribe(this, EntityInvisibilityEvent.class, this::onRenderHand);
      EventBus.subscribe(this, EntityTintEvent.class, this::onRenderHand);
      this.addSettings(this.armorStands, this.opacitySetting);
   }

   public void onRenderHand(EntityTintEvent var1) {
      int var2 = (int)(this.opacitySetting.get() * 255.0F);
      var1.setColor(ARGB.color(var2, 255, 255, 255));
   }

   public void onRenderHand(HandVisibilityEvent var1) {
      var1.setInvisible(false);
   }

   public void onRenderHand(EntityInvisibilityEvent var1) {
      if (!var1.isArmorStand() || this.armorStands.get()) {
         var1.setCancelled(true);
      }
   }
}
