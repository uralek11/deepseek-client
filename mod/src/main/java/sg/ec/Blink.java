package sg.ec;

import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class Blink extends Module {
   private final NumberSetting ticksBetweenSends;
   private boolean sendingPackets;
   private static final String BLINK = "Blink";
   private final BooleanSetting autoSend;
   private static final String AUTO_SEND = "Автоматически отправлять";
   private static final String SHOW_POSITION = "Отображать позицию";
   private final BooleanSetting showPosition;
   private int tickCounter;
   private static final String SEND_PACKETS_ON_HIT = "Отправлять пакеты на удар";
   private final CopyOnWriteArrayList<Packet<?>> copyOnWriteArrayList;
   private static final String TICKS_BETWEEN_SENDS = "Кол-во тиков между отправками";
   private Vec3 lastPosition;
   private static final String DELAY_MOVEMENT_PACKETS = "Задерживает пакеты движения и отправляет их позже";
   private final BooleanSetting sendPacketsOnHit;

   @Override
   public void onEnable() {
      super.onEnable();
      if (mc.player == null) {
         this.toggle();
      } else {
         this.lastPosition = mc.player.position();
         this.copyOnWriteArrayList.clear();
         this.tickCounter = 0;
      }
   }

   public void onPacket(PacketDirectionEvent var1) {
      if (!this.sendingPackets) {
         if (mc.player != null && mc.level != null && !mc.hasSingleplayerServer()) {
            if (!mc.player.isAlive()) {
               this.flushPackets();
               this.toggle();
            } else if (var1.isSend() && var1.getPacket() instanceof ServerboundMovePlayerPacket) {
               this.copyOnWriteArrayList.add(var1.getPacket());
               var1.setCancelled(true);
            } else {
               if (this.sendPacketsOnHit.get() && var1.isSend() && isAttackPacket(var1.getPacket()) && !this.copyOnWriteArrayList.isEmpty()) {
                  this.flushPackets();
               }
            }
         }
      }
   }

   public void onWorldRender(WorldRenderEvent var1) {
      if (this.showPosition.get() && mc.player != null && this.lastPosition != null) {
         AABB var2 = new AABB(
            this.lastPosition.x - 0.3,
            this.lastPosition.y,
            this.lastPosition.z - 0.3,
            this.lastPosition.x + 0.3,
            this.lastPosition.y + 1.8,
            this.lastPosition.z + 0.3
         );
         WorldEspShader.flushShapes(var2, ColorUtil.rgb(100, 150, 255, 100), false, true);
         WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix());
      }
   }

   private static boolean isAttackPacket(Packet<?> var0) {
      return var0 instanceof ServerboundAttackPacket;
   }

   public Blink() {
      super(BLINK, DELAY_MOVEMENT_PACKETS, Category.Movement);
      this.sendPacketsOnHit = new BooleanSetting(SEND_PACKETS_ON_HIT, true);
      this.showPosition = new BooleanSetting(SHOW_POSITION, true);
      this.autoSend = new BooleanSetting(AUTO_SEND, true);
      this.ticksBetweenSends = new NumberSetting(TICKS_BETWEEN_SENDS, 10.0F, 1.0F, 100.0F, 1.0F, () -> Boolean.TRUE.equals(this.autoSend.get()));
      this.copyOnWriteArrayList = new CopyOnWriteArrayList<>();
      this.lastPosition = null;
      this.tickCounter = 0;
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacket);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      this.addSettings(this.sendPacketsOnHit, this.showPosition, this.autoSend, this.ticksBetweenSends);
   }

   @Override
   public void onDisable() {
      if (mc.player != null && mc.player.connection != null) {
         this.sendingPackets = true;

         for (Packet<?> var2 : this.copyOnWriteArrayList) {
            mc.player.connection.send(var2);
         }

         this.sendingPackets = false;
      }

      this.copyOnWriteArrayList.clear();
      this.lastPosition = null;
      this.tickCounter = 0;
      super.onDisable();
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         if (!mc.player.isAlive()) {
            this.flushPackets();
            this.toggle();
         } else {
            if (Boolean.TRUE.equals(this.autoSend.get()) && ++this.tickCounter >= this.ticksBetweenSends.get().intValue()) {
               this.flushPackets();
               this.tickCounter = 0;
            }
         }
      }
   }

   private void flushPackets() {
      if (mc.player != null && mc.player.connection != null) {
         this.sendingPackets = true;

         for (Packet<?> var2 : this.copyOnWriteArrayList) {
            mc.player.connection.send(var2);
         }

         this.sendingPackets = false;
         this.copyOnWriteArrayList.clear();
         this.lastPosition = mc.player.position();
      }
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      if (var1.getType() == WorldLoadEvent.WorldLoadType.CHANGED) {
         this.copyOnWriteArrayList.clear();
         this.tickCounter = 0;
         this.lastPosition = mc.player != null ? mc.player.position() : null;
      }
   }
}
