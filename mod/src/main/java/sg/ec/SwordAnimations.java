package sg.ec;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;

public class SwordAnimations extends Module {
   private static final float MOD_1_SQRT_YAW_PI = (float) Math.PI;
   private static final String ONLY_WITH_ATTACK_AURA = "Только с активной AttackAura";
   public final NumberSetting swingSmoothness;
   private static final String MOD_6 = "Мод 6";
   private static final String MOD_7 = "Мод 7";
   private static final String MOD_2 = "Мод 2";
   private static final float MOD_6_SQRT_PI = (float) Math.PI;
   public final NumberSetting eatingShake;
   public final NumberSetting swingPower;
   private static final float MOD_6_PROGRESS_PI = (float) Math.PI;
   private static final String MOD_4 = "Мод 4";
   public final NumberSetting angle;
   private static final float MOD_3_PROGRESS_PI = (float) Math.PI;
   private static final String MOD_3 = "Мод 3";
   private static final float MOD_1_PROGRESS_PI = (float) Math.PI;
   private static final String MOD_1 = "Мод 1";
   private static final double HALF_PI = Math.PI / 2;
   private static final String EATING_SHAKE = "Тряска поедания";
   public final BooleanSetting onlyWithAttackAura;
   private static final String SWING_SMOOTHNESS = "Плавность взмаха";
   private static final String CUSTOM_SWORD_ANIMATIONS = "Кастомные анимации меча в первой руке";
   private static final String SWING_DOWN_POWER = "Сила взмаха вниз";
   private static final String SWING_POWER = "Сила взмаха";
   public final NumberSetting swingDownPower;
   private static final String MOD_5 = "Мод 5";
   public final ModeSetting textMod;
   private static final String SWORD_ANIMATIONS = "Sword Animations";
   private static final String ANGLE = "Угол";

   public void onSwingDuration(SwingDurationEvent var1) {
      AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      if (this.onSwingDuration(var2)) {
         if (var1.getHand() == InteractionHand.MAIN_HAND) {
            var1.setDuration(this.swingSmoothness.get().intValue());
            var1.setCancelled(true);
         }
      }
   }

   public void onSwingDuration(EatTransformEvent var1) {
      var1.setShakeAmount(0.1F * this.eatingShake.get() / 100.0F);
   }

   public void onSwingDuration(HandSwingEvent var1) {
      AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      if (this.onSwingDuration(var2)) {
         PoseStack var3 = var1.getPoseStack();
         float var4 = (float)Math.sin(var1.getSwingProgress() * HALF_PI * 2.0);
         String var5 = this.textMod.get();
         if (var1.getHand() == InteractionHand.MAIN_HAND) {
            boolean var6 = var1.getPlayer().getMainArm() == HumanoidArm.LEFT;
            switch (var5) {
               case MOD_1: {
                  float var9 = Mth.sqrt(var1.getSwingProgress());
                  float var10 = var6 ? -1.0F : 1.0F;
                  var3.mulPose(
                     Axis.YP.rotationDegrees(var10 * (45.0F + Mth.sin(var1.getSwingProgress() * var1.getSwingProgress() * MOD_1_PROGRESS_PI) / 4.0F * -20.0F))
                  );
                  var3.mulPose(Axis.ZP.rotationDegrees(var10 * Mth.sin(var9 * MOD_1_SQRT_YAW_PI) * -20.0F));
                  var3.mulPose(Axis.XP.rotationDegrees(Mth.sin(var9 * MOD_1_SQRT_YAW_PI) * -this.swingPower.get() * 10.0F));
                  var3.mulPose(Axis.YP.rotationDegrees(-var10 * 45.0F));
                  break;
               }
               case MOD_2:
                  var3.translate(0.0F, 0.15F, -0.3F);
                  var3.mulPose(Axis.YP.rotationDegrees(var6 ? -90.0F : 90.0F));
                  var3.mulPose(Axis.ZP.rotationDegrees(var6 ? 60.0F : -60.0F));
                  var3.mulPose(Axis.XP.rotationDegrees(-this.angle.get() - this.swingPower.get() * 10.0F * var4));
                  break;
               case MOD_3:
                  var3.mulPose(Axis.XP.rotationDegrees(var1.getSwingProgress() * MOD_3_PROGRESS_PI - this.swingPower.get() * 10.0F * var4));
                  break;
               case MOD_4:
                  var3.translate(0.0F, 0.15F, -0.3F);
                  var3.mulPose(Axis.YP.rotationDegrees(var6 ? -70.0F : 70.0F));
                  var3.mulPose(Axis.ZP.rotationDegrees(var6 ? 30.0F : -30.0F));
                  var3.mulPose(Axis.XP.rotationDegrees(-this.angle.get() - this.swingPower.get() * 10.0F * var4));
                  break;
               case MOD_5: {
                  float var9 = var6 ? -1.0F : 1.0F;
                  var3.mulPose(Axis.YP.rotationDegrees(var9 * 45.0F));
                  var3.mulPose(Axis.XP.rotationDegrees(var4 * -20.0F));
                  var3.mulPose(Axis.ZP.rotationDegrees(var9 * var4 * -20.0F));
                  var3.mulPose(Axis.XP.rotationDegrees(var4 * -80.0F));
                  var3.translate(var9 * 0.4F, 0.2F, 0.2F);
                  var3.translate(var9 * -0.5F, 0.08F, 0.0F);
                  var3.mulPose(Axis.YP.rotationDegrees(var9 * 20.0F));
                  var3.mulPose(Axis.XP.rotationDegrees(-80.0F));
                  var3.mulPose(Axis.YP.rotationDegrees(var9 * 20.0F));
                  break;
               }
               case MOD_6: {
                  float var9 = var6 ? -1.0F : 1.0F;
                  float var10 = Mth.sin(var1.getSwingProgress() * var1.getSwingProgress() * MOD_6_PROGRESS_PI);
                  var3.mulPose(Axis.YP.rotationDegrees(var9 * (45.0F + var10 * -20.0F)));
                  float var11 = Mth.sin(Mth.sqrt(var1.getSwingProgress()) * MOD_6_SQRT_PI);
                  var3.mulPose(Axis.ZP.rotationDegrees(var9 * var11 * -20.0F));
                  var3.mulPose(Axis.XP.rotationDegrees(var11 * -this.swingPower.get() * 10.0F));
                  var3.mulPose(Axis.YP.rotationDegrees(var9 * -45.0F));
                  break;
               }
               case MOD_7: {
                  float var9 = var6 ? -1.0F : 1.0F;
                  float var10 = this.swingPower.get() * 12.5F;
                  var3.translate(var9 * 0.1F, 0.1F, -0.3F);
                  var3.translate(var9 * 0.5F, -0.08F, -0.3F);
                  var3.mulPose(Axis.YP.rotationDegrees(var9 * 65.0F));
                  var3.mulPose(Axis.ZP.rotationDegrees(var9 * -46.0F));
                  var3.mulPose(Axis.XP.rotationDegrees(var9 * (-95.0F - var10 * var4)));
               }
            }
         }

         var1.setCancelled(true);
      }
   }

   public void onSwingDuration(ItemArmTransformEvent var1) {
      AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
      if (this.onSwingDuration(var2)) {
         if (var1.getArm() == mc.player.getMainArm()) {
            var1.setOffsetScale(this.swingDownPower.get());
         }
      }
   }

   public SwordAnimations() {
      super(SWORD_ANIMATIONS, CUSTOM_SWORD_ANIMATIONS, Category.Visuals);
      this.textMod = new ModeSetting("Мод", MOD_1, MOD_1, MOD_2, MOD_3, MOD_4, MOD_5, MOD_6, MOD_7);
      this.swingPower = new NumberSetting(
         SWING_POWER,
         10.0F,
         1.0F,
         15.0F,
         0.1F,
         () -> this.textMod.isMode(MOD_1)
            || this.textMod.isMode(MOD_2)
            || this.textMod.isMode(MOD_3)
            || this.textMod.isMode(MOD_4)
            || this.textMod.isMode(MOD_6)
            || this.textMod.isMode(MOD_7)
      );
      this.angle = new NumberSetting(ANGLE, 90.0F, 0.0F, 180.0F, 1.0F, () -> this.textMod.isMode(MOD_2) || this.textMod.isMode(MOD_4));
      this.swingDownPower = new NumberSetting(SWING_DOWN_POWER, 0.0F, 0.0F, 1.0F, 0.05F);
      this.swingSmoothness = new NumberSetting(SWING_SMOOTHNESS, 11.0F, 1.0F, 20.0F, 1.0F);
      this.onlyWithAttackAura = new BooleanSetting(ONLY_WITH_ATTACK_AURA, false);
      this.eatingShake = new NumberSetting(EATING_SHAKE, 100.0F, 0.0F, 200.0F, 1.0F);
      EventBus.subscribe(this, HandSwingEvent.class, this::onSwingDuration);
      EventBus.subscribe(this, SwingDurationEvent.class, this::onSwingDuration);
      EventBus.subscribe(this, ItemArmTransformEvent.class, this::onSwingDuration);
      EventBus.subscribe(this, EatTransformEvent.class, this::onSwingDuration);
      this.addSettings(this.textMod, this.swingPower, this.angle, this.swingSmoothness, this.swingDownPower, this.eatingShake, this.onlyWithAttackAura);
   }

   private boolean onSwingDuration(AttackAura var1) {
      return !this.onlyWithAttackAura.get() || var1.isEnabled() && var1.findTarget() != null;
   }
}
