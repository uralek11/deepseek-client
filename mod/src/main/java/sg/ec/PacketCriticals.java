package sg.ec;

import net.minecraft.world.effect.MobEffects;

public class PacketCriticals extends Module {
   private static final String PACKET_CRITICALS = "Packet Criticals";
   private final ModeSetting mode;
   private static final String MODE = "Режим";
   private static final String REALLYWORLD = "ReallyWorld";
   private static final String RW_CRITS_MOVEMENT_UPDATE = "Критические удары ReallyWorld после обновления движения";

   public boolean isActive() {
      return this.isEnabled() && mc.player != null && mc.player.hasEffect(MobEffects.SLOW_FALLING) && !mc.player.isInWater();
   }

   public ModeSetting getMode() {
      return this.mode;
   }

   public PacketCriticals() {
      super(PACKET_CRITICALS, RW_CRITS_MOVEMENT_UPDATE, Category.Combat);
      this.mode = new ModeSetting(MODE, REALLYWORLD, REALLYWORLD);
      this.addSettings(this.mode);
   }
}
