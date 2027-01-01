package sg.mx;

import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerboundMovePlayerPacket.class)
public interface ServerboundMovePlayerPacketMixin {
   @Mutable
   @Accessor("yRot")
   void setYRot(float var1);

   @Mutable
   @Accessor("xRot")
   void setXRot(float var1);
}
