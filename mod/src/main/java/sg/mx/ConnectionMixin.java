package sg.mx;

import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBossEventPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.EventBus;
import sg.ec.PacketDirectionEvent;
import sg.ec.PvpTimerTracker;

@Mixin(Connection.class)
public class ConnectionMixin {
   @Inject(
      method = "send(Lnet/minecraft/network/protocol/Packet;Lio/netty/channel/ChannelFutureListener;Z)V",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/network/Connection;isConnected()Z", shift = Shift.AFTER),
      cancellable = true
   )
   private void send(Packet<?> var1, ChannelFutureListener var2, boolean var3, CallbackInfo var4) {
      PacketDirectionEvent var5 = new PacketDirectionEvent(var1, PacketDirectionEvent.PacketFlow.SEND);
      EventBus.post(var5);
      if (var5.isCancelled()) {
         var4.cancel();
      }
   }

   @Inject(
      method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V",
      remap = false,
      at = @At(value = "INVOKE", target = "Lio/netty/channel/Channel;isOpen()Z", shift = Shift.AFTER),
      cancellable = true
   )
   private void onReceive(ChannelHandlerContext var1, Packet<?> var2, CallbackInfo var3) {
      if (var2 instanceof ClientboundBossEventPacket var4) {
         PvpTimerTracker.handleBossEvent(var4);
      }

      PacketDirectionEvent var4_2 = new PacketDirectionEvent(var2, PacketDirectionEvent.PacketFlow.RECEIVE);
      EventBus.post(var4_2);
      if (var4_2.isCancelled()) {
         var3.cancel();
      }
   }
}
