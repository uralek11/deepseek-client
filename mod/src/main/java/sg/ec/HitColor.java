package sg.ec;

import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.ARGB;

public class HitColor extends Module {
   private static final String HITCOLOR = "HitColor";
   private static final String DAMAGE_FLASH_COLOR = "Меняет цвет вспышки при получении урона";
   private final IntSetting color;
   private static final String COLOR = "Цвет";

   public void applyHitColor(HitColorEvent var1) {
      var1.setOverlay(OverlayTexture.NO_OVERLAY);
      var1.setColor(ARGB.multiply(-1, this.color.get()));
   }

   public HitColor() {
      super(HITCOLOR, DAMAGE_FLASH_COLOR, Category.Visuals);
      this.color = new IntSetting(COLOR, true, -1548939);
      EventBus.subscribe(this, HitColorEvent.class, this::applyHitColor);
      this.addSettings(this.color);
   }
}
