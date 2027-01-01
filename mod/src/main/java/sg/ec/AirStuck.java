package sg.ec;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ServerboundAcceptTeleportationPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.PosRot;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket.Rot;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import sg.mx.LocalPlayerMixin4;

public class AirStuck extends Module {
   private boolean savedNoGravity;
   private LocalPlayer savedPlayer;
   private boolean teleportPending;
   private Input savedInput;
   private static final String AIR_STUCK = "Air Stuck";
   private static final String FREE_LOOK_STOP = "Останавливает движение игрока со свободным обзором";
   private ServerType serverType;
   private boolean rotationStarted;
   private Vec3 stuckPosition;
   private final ModeSetting type;
   private static final String TYPE = "Тип";
   private LocalPlayer localPlayer;
   private static final String REALLYWORLD = "ReallyWorld";
   private Vec3 savedMotion;

   private void captureStuckPosition() {
      this.stuckPosition = mc.player.position();
      if (this.serverType.supportsClientLoaded && mc.player.connection.hasClientLoaded()) {
         LocalPlayerMixin4 var1 = (LocalPlayerMixin4)mc.player;
         Vec3 var2 = new Vec3(var1.getXLast(), var1.getYLast(), var1.getZLast());
         if (Double.isFinite(var2.x) && Double.isFinite(var2.y) && Double.isFinite(var2.z) && var2.distanceToSqr(this.stuckPosition) <= 16.0) {
            this.stuckPosition = var2;
         }
      }
   }

   private void freezePosition() {
      if (this.canOperate() && this.stuckPosition != null) {
         mc.player.setPos(this.stuckPosition);
         mc.player.setDeltaMovement(Vec3.ZERO);
      }
   }

   @Override
   public void onDisable() {
      if (this.serverType == ServerType.REALLY_WORLD && this.savedPlayer == mc.player && mc.player != null) {
         if (!mc.player.onGround()) {
            mc.player.setDeltaMovement(this.savedMotion);
         }

         mc.player.setNoGravity(this.savedNoGravity);
      }

      if (this.localPlayer != null && this.localPlayer == mc.player && this.savedInput != null) {
         ((LocalPlayerMixin4)this.localPlayer).setLastSentInput(this.savedInput);
      }

      this.localPlayer = null;
      this.savedInput = null;
      this.stuckPosition = null;
      this.teleportPending = false;
      this.savedMotion = Vec3.ZERO;
      this.savedNoGravity = false;
      this.savedPlayer = null;
      if (this.rotationStarted) {
         this.getRotationHandler().endRotation();
      }

      this.rotationStarted = false;
      super.onDisable();
   }

   private boolean canOperate() {
      return mc.player != null && mc.level != null && mc.player.connection != null;
   }

   private void freezeMotion() {
      if (this.canOperate()) {
         mc.player.setDeltaMovement(Vec3.ZERO);
         mc.player.setNoGravity(true);
      }
   }

   public void onSprint(SprintEvent var1) {
      if (this.serverType.cancelsInputPacket) {
         var1.setSprinting(false);
      }
   }

   public void onPacket(PacketDirectionEvent var1) {
      if (this.isEnabled() && this.canOperate() && var1.isSend()) {
         if (this.serverType == ServerType.REALLY_WORLD) {
            if (var1.getPacket() instanceof ServerboundMovePlayerPacket var2 && !(var2 instanceof Rot)) {
               var1.setCancelled(true);
            }
         } else if (var1.getPacket() instanceof ServerboundPlayerInputPacket && this.serverType.cancelsInputPacket) {
            var1.setCancelled(true);
         } else if (var1.getPacket() instanceof ServerboundAcceptTeleportationPacket) {
            this.stuckPosition = mc.player.position();
            this.teleportPending = !var1.isCancelled();
         } else if (var1.getPacket() instanceof ServerboundMovePlayerPacket var2) {
            if (this.teleportPending
               && this.stuckPosition != null
               && var2 instanceof PosRot
               && var2.getX(0.0) == this.stuckPosition.x
               && var2.getY(0.0) == this.stuckPosition.y
               && var2.getZ(0.0) == this.stuckPosition.z) {
               this.teleportPending = false;
            } else {
               var1.setCancelled(true);
            }
         }
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      if (!this.canOperate()) {
         this.setEnabled(false);
      } else {
         this.serverType = ServerType.getDisplayNames(this.type.get());
         this.teleportPending = false;
         if (this.serverType == ServerType.REALLY_WORLD) {
            this.savedPlayer = mc.player;
            this.savedMotion = mc.player.getDeltaMovement();
            this.savedNoGravity = mc.player.isNoGravity();
            this.freezeMotion();
         } else {
            if (this.serverType.cancelsInputPacket) {
               this.localPlayer = mc.player;
               this.savedInput = this.localPlayer.getLastSentInput();
               if (this.savedInput == null) {
                  this.savedInput = Input.EMPTY;
               }
            }

            this.captureStuckPosition();
            this.freezePosition();
            this.rotationStarted = !this.getRotationHandler().isActive();
            if (this.rotationStarted) {
               this.getRotationHandler().startRotation();
            }
         }
      }
   }

   public void onMovementPacket(MovementPacketEvent var1) {
      if (this.serverType != ServerType.REALLY_WORLD) {
         this.freezePosition();
         var1.setCancelled(true);
      }
   }

   public void onEntityTravel(EntityTravelEvent var1) {
      if (this.serverType != ServerType.REALLY_WORLD) {
         if (var1.getEntity() == mc.player) {
            this.freezePosition();
            var1.setCancelled(true);
         }
      }
   }

   public void onMovementInput(MovementInputEvent var1) {
      var1.setForwardImpulse(0.0F);
      var1.setStrafeImpulse(0.0F);
      var1.setForwardPressed(false);
      var1.setBackPressed(false);
      var1.setLeftPressed(false);
      var1.setRightPressed(false);
      var1.setJumpPressed(false);
      var1.setSneakPressed(false);
   }

   public void onUpdate(UpdateEvent var1) {
      if (!this.canOperate()) {
         this.setEnabled(false);
      } else {
         this.teleportPending = false;
         if (this.serverType == ServerType.REALLY_WORLD) {
            this.freezeMotion();
         } else {
            this.freezePosition();
         }
      }
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      if (this.isEnabled()) {
         this.setEnabled(false);
      }
   }

   public void onMove(MoveEvent var1) {
      if (this.serverType != ServerType.REALLY_WORLD) {
         var1.setCancelled(true);
      }
   }

   public AirStuck() {
      super(AIR_STUCK, FREE_LOOK_STOP, Category.Movement);
      this.type = new ModeSetting(TYPE, REALLYWORLD, ServerType.getDisplayNames());
      this.serverType = ServerType.REALLY_WORLD;
      this.savedMotion = Vec3.ZERO;
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacket, 4);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, MovementPacketEvent.class, this::onMovementPacket, 4);
      EventBus.subscribe(this, EntityTravelEvent.class, this::onEntityTravel);
      EventBus.subscribe(this, MoveEvent.class, this::onMove, 4);
      EventBus.subscribe(this, SprintEvent.class, this::onSprint, 4);
      EventBus.subscribe(this, MovementInputEvent.class, this::onMovementInput, 4);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.type);
      this.type.setOnChange(() -> {
         ServerType var1 = ServerType.getDisplayNames(this.type.get());
         if (!var1.displayName.equals(this.type.get())) {
            this.type.setValue(var1.displayName);
         } else if (this.serverType != var1) {
            if (this.isEnabled()) {
               this.setEnabled(false);
            }

            this.serverType = var1;
         }
      });
   }
}
