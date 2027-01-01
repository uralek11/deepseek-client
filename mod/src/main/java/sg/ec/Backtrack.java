package sg.ec;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundEntityPositionSyncPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public class Backtrack extends Module {
   private boolean processingPacket;
   private final NumberSetting delay;
   private final BooleanSetting showPosition;
   private int targetId;
   private int afterHitTicks;
   private static final String AFTER_HIT = "После удара";
   private static final String DISTANCE = "Дистанция";
   private Vec3 trackedPos;
   private float trackedPitch;
   private static final String COLOR = "Цвет";
   private final IntSetting color;
   private static final String DELAY_TARGET_MOVEMENT = "Задерживает серверное перемещение последней атакованной цели";
   private static final String DELAY = "Задержка";
   private final NumberSetting afterHit;
   private static final String SHOW_POSITION = "Показывать позицию";
   private static final String BACKTRACK = "Backtrack";
   private float trackedYaw;
   private final Deque<Backtrack.DelayedPacket> deque;
   private static final int MAX_PACKETS = 256;
   private float trackedHeadYaw;
   private final NumberSetting distance;

   public void onClientPacket(ClientPacketEvent var1) {
      if (!this.processingPacket
         && mc.player != null
         && mc.level != null
         && this.targetId != -1
         && var1.getEntityId() == this.targetId
         && isMovementPacket(var1.getPacket())) {
         Entity var2 = mc.level.getEntity(this.targetId);
         if (this.isValidTarget(var2) && this.isInRange()) {
            this.onClientPacket(var1.getPacket(), var2);
            this.deque.addLast(new Backtrack.DelayedPacket(var1.getPacket(), mc.player.tickCount));
            var1.setCancelled(true);
            if (this.deque.size() > 256) {
               this.addSettings(this.deque.removeFirst().packet());
            }
         } else {
            this.flushPackets();
            this.resetTarget();
         }
      }
   }

   public void onWorldRender(WorldRenderEvent var1) {
      if (this.showPosition.get() && this.trackedPos != null && !this.deque.isEmpty()) {
         if ((mc.level == null ? null : mc.level.getEntity(this.targetId)) instanceof LivingEntity var3) {
            EntityRenderState var4 = this.onClientPacket(var3);
            if (var4 != null) {
               if (var4 instanceof LivingEntityRenderState var5) {
                  var5.bodyRot = this.trackedYaw;
                  var5.yRot = Mth.wrapDegrees(this.trackedHeadYaw - this.trackedYaw);
                  var5.xRot = this.trackedPitch;
               }

               int var5_2 = this.color.get();
               int var6 = ColorUtil.parseHex(var5_2, 0.55F);
               GlowShader var7 = GlowShader.INSTANCE;
               var7.getOrthoMatrix(List.of(new GlowShader.GlowTarget(var4, this.trackedPos.x, this.trackedPos.y, this.trackedPos.z, 1.0F)));
               var7.prepareUniforms(var1.getModelViewMatrix());
               var7.renderSmokeGradient(var5_2, var6, 1.0F, 0.0F, 0.0F, 1.5F);
               var7.invalidateSmoke();
            }
         }
      }
   }

   private void flushPackets() {
      while (!this.deque.isEmpty()) {
         this.addSettings(this.deque.removeFirst().packet());
      }
   }

   private void resetTarget() {
      this.targetId = -1;
      this.afterHitTicks = 0;
      this.trackedPos = null;
      this.trackedYaw = 0.0F;
      this.trackedPitch = 0.0F;
      this.trackedHeadYaw = 0.0F;
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && this.targetId != -1) {
         Entity var2 = mc.level.getEntity(this.targetId);
         if (!this.isValidTarget(var2)) {
            this.flushPackets();
            this.resetTarget();
         } else if (!this.isInRange()) {
            this.flushPackets();
         } else {
            if (this.afterHitTicks > 0) {
               this.afterHitTicks--;
            }

            if (this.afterHitTicks == 0
               && this.trackedPos != null
               && this.trackedPos.distanceToSqr(mc.player.position()) < var2.position().distanceToSqr(mc.player.position())) {
               this.flushPackets();
            } else {
               int var3 = mc.player.tickCount;
               int var4 = this.delay.get().intValue();

               while (!this.deque.isEmpty() && var3 - this.deque.peekFirst().tick() >= var4) {
                  this.addSettings(this.deque.removeFirst().packet());
               }
            }
         }
      }
   }

   private static boolean isMovementPacket(Packet<?> var0) {
      return var0 instanceof ClientboundMoveEntityPacket
         || var0 instanceof ClientboundEntityPositionSyncPacket
         || var0 instanceof ClientboundTeleportEntityPacket
         || var0 instanceof ClientboundRotateHeadPacket;
   }

   @Override
   public void onDisable() {
      this.flushPackets();
      this.resetTarget();
      super.onDisable();
   }

   public void onAttack(AttackEvent var1) {
      if (!var1.isCancelled() && this.isValidTarget(var1.getTarget())) {
         LivingEntity var2 = (LivingEntity)var1.getTarget();
         if (this.targetId != var2.getId()) {
            this.flushPackets();
            this.targetId = var2.getId();
            this.trackedPos = var2.position();
            this.trackedYaw = var2.getYRot();
            this.trackedPitch = var2.getXRot();
            this.trackedHeadYaw = var2.yHeadRot;
         }

         this.afterHitTicks = this.afterHit.get().intValue();
      }
   }

   private void addSettings(Packet<?> var1) {
      if (mc.getConnection() != null) {
         this.processingPacket = true;

         try {
            ((Packet<ClientPacketListener>)var1).handle(mc.getConnection());
         } finally {
            this.processingPacket = false;
         }
      }
   }

   private EntityRenderState onClientPacket(LivingEntity var1) {
      EntityRenderer var2 = mc.getEntityRenderDispatcher().getRenderer(var1);
      if (var2 == null) {
         return null;
      }

      EntityRenderState var3 = var2.createRenderState();
      var2.extractRenderState(var1, var3, mc.getDeltaTracker().getGameTimeDeltaPartialTick(false));
      return var3;
   }

   private boolean isValidTarget(Entity var1) {
      if (!(var1 instanceof LivingEntity var2 && var1 != mc.player && !(var1 instanceof ArmorStand) && var2.isAlive())) {
         return false;
      } else if (!(var1 instanceof Player var3)) {
         return true;
      } else {
         if (DeepSeekClient.getInstance().getFriendManager().isFriend(var3.getName().getString())) {
            return false;
         }

         AntiBot var4 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AntiBot.class);
         return var4 == null || !var4.isEnabled() || !var4.isBot(var3);
      }
   }

   private boolean isInRange() {
      return mc.player != null && this.trackedPos != null && this.trackedPos.distanceToSqr(mc.player.position()) <= this.distance.get() * this.distance.get();
   }

   private void onClientPacket(Packet<?> var1, Entity var2) {
      if (this.trackedPos == null) {
         this.trackedPos = var2.position();
         this.trackedYaw = var2.getYRot();
         this.trackedPitch = var2.getXRot();
         this.trackedHeadYaw = var2 instanceof LivingEntity var3 ? var3.yHeadRot : this.trackedYaw;
      }

      if (var1 instanceof ClientboundMoveEntityPacket var3_5) {
         if (var3_5.hasPosition()) {
            this.trackedPos = this.trackedPos.add(var3_5.getXa() / 4096.0, var3_5.getYa() / 4096.0, var3_5.getZa() / 4096.0);
         }

         if (var3_5.hasRotation()) {
            this.trackedYaw = var3_5.getYRot();
            this.trackedPitch = var3_5.getXRot();
         }
      } else if (var1 instanceof ClientboundEntityPositionSyncPacket var3_4) {
         this.trackedPos = var3_4.values().position();
         this.trackedYaw = var3_4.values().yRot();
         this.trackedPitch = var3_4.values().xRot();
      } else if (var1 instanceof ClientboundTeleportEntityPacket var3_3) {
         PositionMoveRotation var4 = new PositionMoveRotation(this.trackedPos, var2.getDeltaMovement(), this.trackedYaw, this.trackedPitch);
         PositionMoveRotation var5 = PositionMoveRotation.calculateAbsolute(var4, var3_3.change(), var3_3.relatives());
         this.trackedPos = var5.position();
         this.trackedYaw = var5.yRot();
         this.trackedPitch = var5.xRot();
      } else {
         if (var1 instanceof ClientboundRotateHeadPacket var3_2) {
            this.trackedHeadYaw = var3_2.getYHeadRot();
         }
      }
   }

   public Backtrack() {
      super(BACKTRACK, DELAY_TARGET_MOVEMENT, Category.Combat);
      this.distance = new NumberSetting(DISTANCE, 4.0F, 3.0F, 10.0F, 0.1F);
      this.delay = new NumberSetting(DELAY, 4.0F, 1.0F, 20.0F, 1.0F);
      this.afterHit = new NumberSetting(AFTER_HIT, 10.0F, 0.0F, 20.0F, 1.0F);
      this.showPosition = new BooleanSetting(SHOW_POSITION, true);
      this.color = new IntSetting(COLOR, true, -1258334857, this.showPosition::get);
      this.deque = new ArrayDeque<>();
      this.targetId = -1;
      EventBus.subscribe(this, AttackEvent.class, this::onAttack, 4);
      EventBus.subscribe(this, ClientPacketEvent.class, this::onClientPacket, 0);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, WorldRenderEvent.class, this::onWorldRender);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      this.addSettings(this.distance, this.delay, this.afterHit, this.showPosition, this.color);
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.deque.clear();
      this.resetTarget();
   }

   private record DelayedPacket(Packet<?> packet, int tick) {
   }
}
