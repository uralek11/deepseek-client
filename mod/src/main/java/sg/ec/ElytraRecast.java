package sg.ec;

import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Items;

public class ElytraRecast extends Module {
   private static final String ELYTRA_REOPEN_JUMP = "Прыгает и повторно раскрывает элитры при движении";
   private static final String ELYTRA_RECAST = "Elytra Recast";
   private int lastRecastTick;

   public ElytraRecast() {
      super(ELYTRA_RECAST, ELYTRA_REOPEN_JUMP, Category.Movement);
      EventBus.subscribe(this, MovementInputEvent.class, this::applyRecast);
   }

   public void applyRecast(MovementInputEvent var1) {
      if (mc.player != null
         && mc.getConnection() != null
         && mc.gui.screen() == null
         && MovementUtil.hasMovementInput()
         && mc.player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA)
         && !mc.player.isInWater()
         && !mc.player.isInLava()
         && !mc.player.isPassenger()) {
         if (mc.player.onGround()) {
            var1.setJumpPressed(true);
         } else if (!mc.player.isFallFlying() && (mc.player.tickCount - this.lastRecastTick >= 5 || mc.player.tickCount < this.lastRecastTick)) {
            this.lastRecastTick = mc.player.tickCount;
            if (mc.player.tryToStartFallFlying()) {
               mc.getConnection().send(new ServerboundPlayerCommandPacket(mc.player, Action.START_FALL_FLYING));
            }
         }
      }
   }
}
