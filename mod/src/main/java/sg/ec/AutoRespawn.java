package sg.ec;

import net.minecraft.network.protocol.game.ServerboundClientCommandPacket;
import net.minecraft.network.protocol.game.ServerboundClientCommandPacket.Action;

public class AutoRespawn extends Module {
   private static final String DISABLE_ATTACK_AURA = "Отключать AttackAura";
   private static final String AUTO_RESPAWN = "Автоматически нажимает респавн при смерти";
   private static final String AUTO_RESPAWN_NAME = "Auto Respawn";
   private final BooleanSetting disableAttackAura;

   public void onDeathScreen(DeathScreenEvent var1) {
      if (this.disableAttackAura.get()) {
         AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
         if (var2 != null && var2.isEnabled()) {
            var2.toggle();
         }
      }

      if (mc.getConnection() != null) {
         mc.getConnection().send(new ServerboundClientCommandPacket(Action.PERFORM_RESPAWN));
      }
   }

   public AutoRespawn() {
      super(AUTO_RESPAWN_NAME, AUTO_RESPAWN, Category.Player);
      this.disableAttackAura = new BooleanSetting(DISABLE_ATTACK_AURA, true);
      EventBus.subscribe(this, DeathScreenEvent.class, this::onDeathScreen);
      this.addSettings(this.disableAttackAura);
   }
}
