package sg.ec;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public class HitBubbles extends Module {
   private static final String HITBUBBLES = "HitBubbles";
   private static final HitBubblesShader SHADER = HitBubblesShader.drawQuad();
   private static final String IMPACT_WAVE_DISTORTION = "Волновое искажение мира в точке удара";
   private static final String COLOR_PAINT = "Покраска цвета";
   private final NumberSetting colorPaintSetting;
   private static final String DISTORTION_STRENGTH = "Сила искажения";
   private final NumberSetting durationSetting;
   private static final String WAVE_SIZE = "Размер волны";
   private final NumberSetting waveSizeSetting;
   private final NumberSetting distortionStrengthSetting;
   private static final String DURATION_MS = "Длительность, мс";

   private void onAttack(AttackEvent var1) {
      if (mc.level != null && mc.player != null) {
         if (var1.getTarget() instanceof LivingEntity var2 && var2 != mc.player) {
            SHADER.drawQuad(
               this.getHitPosition(var2),
               this.durationSetting.get(),
               this.waveSizeSetting.get(),
               this.distortionStrengthSetting.get(),
               this.colorPaintSetting.get()
            );
         }
      }
   }

   private Vec3 getHitPosition(LivingEntity var1) {
      if (mc.hitResult instanceof EntityHitResult var3_2 && var3_2.getEntity() == var1) {
         return var3_2.getLocation();
      } else {
         Vec3 var3 = mc.player.getEyePosition();
         AABB var4 = var1.getBoundingBox();
         Vec3 var5 = var4.getCenter();
         Vec3 var6 = var5.subtract(var3);
         return var6.lengthSqr() < 1.0E-6 ? var5 : var4.clip(var3, var3.add(var6.normalize().scale(64.0))).orElse(var5);
      }
   }

   public HitBubbles() {
      super(HITBUBBLES, IMPACT_WAVE_DISTORTION, Category.Visuals);
      this.colorPaintSetting = new NumberSetting(COLOR_PAINT, 0.5F, 0.0F, 1.0F, 0.05F);
      this.distortionStrengthSetting = new NumberSetting(DISTORTION_STRENGTH, 1.0F, 0.1F, 3.0F, 0.1F);
      this.waveSizeSetting = new NumberSetting(WAVE_SIZE, 1.2F, 0.3F, 4.0F, 0.1F);
      this.durationSetting = new NumberSetting(DURATION_MS, 700.0F, 200.0F, 2000.0F, 50.0F);
      EventBus.subscribe(this, AttackEvent.class, this::onAttack);
      EventBus.subscribe(this, WorldRenderEndEvent.class, this::onAttack);
      this.addSettings(this.colorPaintSetting, this.distortionStrengthSetting, this.waveSizeSetting, this.durationSetting);
   }

   private void onAttack(WorldRenderEndEvent var1) {
      SHADER.render();
   }

   @Override
   public void onDisable() {
      SHADER.clearBubbles();
      SHADER.dispose();
      super.onDisable();
   }
}
