package sg.ec;

import net.minecraft.world.effect.MobEffects;

public class AutoJump extends Module {
   private static final String AUTO_JUMP_CONDITIONS = "Автоматически прыгает при выбранных условиях";
   private static final String SLOWNESS_ACTIVE = "Активно зелье замедления";
   private static final String ATTACK_AURA_ACTIVE = "Активна Attack Aura";
   private static final String AUTO_JUMP = "Auto Jump";
   private static final String JUMP_IF = "Прыгать если";
   private final BooleanGroupSetting jumpIf;

   public AutoJump() {
      super(AUTO_JUMP, AUTO_JUMP_CONDITIONS, Category.Movement);
      this.jumpIf = new BooleanGroupSetting(JUMP_IF, new BooleanSetting(ATTACK_AURA_ACTIVE, false), new BooleanSetting(SLOWNESS_ACTIVE, true));
      EventBus.subscribe(this, MovementInputEvent.class, this::applyAutoJump);
      this.addSettings(this.jumpIf);
   }

   public void applyAutoJump(MovementInputEvent var1) {
      if (mc.player != null && mc.level != null) {
         boolean var2 = false;
         if (this.jumpIf.enabledFor(ATTACK_AURA_ACTIVE)) {
            AttackAura var3 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
            if (var3.isEnabled() && var3.findTarget() != null) {
               var2 = true;
            }
         }

         if (this.jumpIf.enabledFor(SLOWNESS_ACTIVE) && mc.player.hasEffect(MobEffects.SLOWNESS)) {
            var2 = true;
         }

         if (var2) {
            var1.setJumpPressed(true);
         }
      }
   }
}
