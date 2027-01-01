package sg.ec;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import sg.mx.ServerboundMovePlayerPacketMixin;

public class NoServerDesync extends Module {
   private float lastYaw;
   private float lastPitch;
   private static final String NO_SERVER_DESYNC = "No Server Desync";
   private static final String NOROTATE_ANGLES = "Подставляет сохранённые углы в пакеты движения при NoRotate";
   private boolean hasPendingRotation;

   public NoServerDesync() {
      super(NO_SERVER_DESYNC, NOROTATE_ANGLES, Category.Combat);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::applyStoredRotation);
      EventBus.subscribe(this, RotationEvent.class, this::captureRotation);
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.hasPendingRotation = false;
   }

   public void applyStoredRotation(PacketDirectionEvent var1) {
      if (this.hasPendingRotation && var1.isSend()) {
         if (var1.getPacket() instanceof ServerboundMovePlayerPacket var2 && var2.hasRotation()) {
            ServerboundMovePlayerPacketMixin var3 = (ServerboundMovePlayerPacketMixin)var2;
            var3.setYRot(this.lastYaw);
            var3.setXRot(this.lastPitch);
            this.hasPendingRotation = false;
         }
      }
   }

   public void captureRotation(RotationEvent var1) {
      this.lastYaw = var1.getYaw();
      this.lastPitch = var1.getPitch();
      this.hasPendingRotation = true;
      var1.setCancelled(true);
   }
}
