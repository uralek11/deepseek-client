package sg.ec;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

public class FullBright extends Module {
   private static final String WORLD_BRIGHTNESS_BOOST = "Поднимает яркость мира независимо от освещения";
   private static final String FULLBRIGHT = "FullBright";
   private static final String GAMMA = "Гамма";
   private static final String MODE = "Режим";
   private final ModeSetting mode;
   private final NumberSetting gamma4;
   private static final String NIGHT_VISION_LABEL = "Ночное зрение";
   private boolean nightVisionActive;

   public void onGamma(GammaEvent var1) {
      if (this.mode.isMode(GAMMA)) {
         var1.setGamma(this.gamma4.get().floatValue());
      }
   }

   public FullBright() {
      super(FULLBRIGHT, WORLD_BRIGHTNESS_BOOST, Category.Visuals);
      this.mode = new ModeSetting(MODE, GAMMA, GAMMA, NIGHT_VISION_LABEL);
      this.gamma4 = new NumberSetting(GAMMA, 2.0F, 1.0F, 10.0F, 0.5F);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, GammaEvent.class, this::onGamma);
      this.gamma4.visibleWhen(() -> this.mode.isMode(GAMMA));
      this.addSettings(this.mode, this.gamma4);
   }

   public boolean isNightVisionActive() {
      return this.nightVisionActive;
   }

   @Override
   public void onDisable() {
      if (this.nightVisionActive && mc.player != null) {
         mc.player.removeEffect(MobEffects.NIGHT_VISION);
         this.nightVisionActive = false;
      }

      super.onDisable();
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null) {
         if (this.mode.isMode(NIGHT_VISION_LABEL)) {
            if (!mc.player.hasEffect(MobEffects.NIGHT_VISION)) {
               mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, -1, 0, false, false, false));
               this.nightVisionActive = true;
            }
         } else {
            if (this.nightVisionActive) {
               mc.player.removeEffect(MobEffects.NIGHT_VISION);
               this.nightVisionActive = false;
            }
         }
      }
   }
}
