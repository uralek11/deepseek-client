package baritone.behavior;

import baritone.Baritone;
import baritone.api.Settings;
import baritone.api.behavior.ILookBehavior;
import baritone.api.behavior.look.IAimProcessor;
import baritone.api.behavior.look.ITickableAimProcessor;
import baritone.api.event.events.PacketEvent;
import baritone.api.event.events.PlayerUpdateEvent;
import baritone.api.event.events.RotationMoveEvent;
import baritone.api.event.events.TickEvent;
import baritone.api.event.events.WorldEvent;
import baritone.api.utils.IPlayerContext;
import baritone.api.utils.Rotation;
import baritone.behavior.look.ForkableRandom;
import java.util.Optional;
import net.minecraft.client.DeltaTracker;
import sg.ec.Angle;
import sg.ec.EventBus;
import sg.ec.DeepSeekClient;
import sg.ec.RotationHandler;
import sg.ec.UpdateEvent;

public final class LookBehavior extends Behavior implements ILookBehavior {
   private LookBehavior.Target target;
   private final LookBehavior.AimProcessor processor;

   @Override
   public void updateTarget(Rotation var1, boolean var2) {
      this.target = new LookBehavior.Target(var1, LookBehavior.Target.Mode.resolve(this.ctx, var2));
   }

   @Override
   public IAimProcessor getAimProcessor() {
      return this.processor;
   }

   public void onPlayerUpdate(UpdateEvent var1) {
      if (this.target != null) {
         Rotation var2 = this.processor.peekRotation(this.target.rotation);
         DeepSeekClient.getInstance().getHandlerManager().getRotationManager().rotateTo(new Angle(var2.getYaw(), var2.getPitch()), 120.0F, 5);
         this.target = null;
      }
   }

   public Optional<Rotation> getEffectiveRotation() {
      return Optional.empty();
   }

   public void pig() {
      if (this.target != null) {
         Rotation var1 = this.processor.peekRotation(this.target.rotation);
         DeepSeekClient.getInstance().getHandlerManager().getRotationManager().rotateTo(new Angle(var1.getYaw(), var1.getPitch()), 180.0F, 100);
      }
   }

   @Override
   public void onWorldEvent(WorldEvent var1) {
      this.target = null;
   }

   public LookBehavior(Baritone var1) {
      super(var1);
      EventBus.subscribe(this, UpdateEvent.class, this::onPlayerUpdate);
      this.processor = new LookBehavior.AimProcessor(var1.getPlayerContext());
      EventBus.register(this);
   }

   @Override
   public void onPlayerUpdate(PlayerUpdateEvent var1) {
   }

   @Override
   public void onSendPacket(PacketEvent var1) {
   }

   @Override
   public void onPlayerRotationMove(RotationMoveEvent var1) {
   }

   @Override
   public void onTick(TickEvent var1) {
      if (var1.getType() == TickEvent.Type.IN) {
         this.processor.tick();
      }
   }

   private abstract static class AbstractAimProcessor implements ITickableAimProcessor {
      protected final IPlayerContext ctx;
      private final ForkableRandom rand;
      private double randomYawOffset;
      private double randomPitchOffset;
      private float age;

      @Override
      public final void advance(int var1) {
         for (int var2 = 0; var2 < var1; var2++) {
            this.tick();
         }
      }

      @Override
      public final Rotation peekRotation(Rotation var1) {
         Rotation var2 = this.getPrevRotation();
         float var3 = var1.getYaw();
         float var4 = var1.getPitch();
         if (var4 == var2.getPitch()) {
            var4 = this.nudgeToLevel(var4);
         }

         var3 = (float)(var3 + this.randomYawOffset);
         var4 = (float)(var4 + this.randomPitchOffset);
         return new Rotation(this.calculateMouseMove(var2.getYaw(), var3), this.calculateMouseMove(var2.getPitch(), var4)).clamp();
      }

      protected abstract Rotation getPrevRotation();

      public AbstractAimProcessor(IPlayerContext var1) {
         this.ctx = var1;
         this.rand = new ForkableRandom();
         this.age = 0.0F;
      }

      private double angleToMouse(float var1) {
         float var2 = this.mouseToAngle(1.0);
         return Math.round(var1 / var2);
      }

      private float calculateMouseMove(float var1, float var2) {
         float var3 = var2 - var1;
         double var4 = this.angleToMouse(var3);
         return var1 + this.mouseToAngle(var4);
      }

      private float nudgeToLevel(float var1) {
         if (var1 < -20.0F) {
            return var1 + 1.0F;
         } else {
            return var1 > 10.0F ? var1 - 1.0F : var1;
         }
      }

      @Override
      public final ITickableAimProcessor fork() {
         return new LookBehavior.AbstractAimProcessor(this) {
            private Rotation prev = AbstractAimProcessor.this.getPrevRotation();

            @Override
            protected Rotation getPrevRotation() {
               return this.prev;
            }

            @Override
            public Rotation nextRotation(Rotation var1) {
               return this.prev = super.nextRotation(var1);
            }
         };
      }

      private AbstractAimProcessor(LookBehavior.AbstractAimProcessor var1) {
         this.ctx = var1.ctx;
         this.rand = var1.rand.fork();
         this.randomYawOffset = var1.randomYawOffset;
         this.randomPitchOffset = var1.randomPitchOffset;
         this.age = var1.age;
      }

      @Override
      public Rotation nextRotation(Rotation var1) {
         Rotation var2 = this.peekRotation(var1);
         this.tick();
         return var2;
      }

      private float mouseToAngle(double var1) {
         double var3 = (Double)this.ctx.minecraft().options.sensitivity().get() * 0.6F + 0.2F;
         return (float)(var1 * var3 * var3 * var3 * 8.0) * 0.15F;
      }

      @Override
      public final void tick() {
         DeltaTracker var1 = this.ctx.minecraft().getDeltaTracker();
         float var2 = var1.getGameTimeDeltaTicks();
         this.age += var2;
         this.randomYawOffset = (this.rand.nextDouble() - 0.5) * Baritone.settings().randomLooking.value;
         this.randomPitchOffset = (this.rand.nextDouble() - 0.5) * Baritone.settings().randomLooking.value;
         double var3 = this.rand.nextDouble() - 0.5;
         if (Math.abs(var3) < 0.1) {
            var3 *= 4.0;
         }

         this.randomYawOffset = this.randomYawOffset + var3 * Baritone.settings().randomLooking113.value;
         double var5 = Math.sin(this.age * 1.1) * 5.3;
         double var7 = Math.cos(this.age * 5.15) * 5.3;
         this.randomYawOffset = this.randomYawOffset + var5 * Baritone.settings().randomLooking.value;
         this.randomPitchOffset = this.randomPitchOffset + var7 * Baritone.settings().randomLooking.value;
      }
   }

   private static final class AimProcessor extends LookBehavior.AbstractAimProcessor {
      @Override
      protected Rotation getPrevRotation() {
         RotationHandler var1 = DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
         return var1.isActive() ? new Rotation(var1.resetRotation().x, var1.resetRotation().y) : this.ctx.playerRotations();
      }

      public AimProcessor(IPlayerContext var1) {
         super(var1);
      }
   }

   private static class Target {
      public final Rotation rotation;
      public final LookBehavior.Target.Mode mode;

      public Target(Rotation var1, LookBehavior.Target.Mode var2) {
         this.rotation = var1;
         this.mode = var2;
      }

      enum Mode {
         CLIENT,
         SERVER,
         NONE;

         static LookBehavior.Target.Mode resolve(IPlayerContext var0, boolean var1) {
            Settings var2 = Baritone.settings();
            boolean var3 = var2.antiCheatCompatibility.value;
            boolean var4 = var2.blockFreeLook.value;
            if (var0.player().isFallFlying()) {
               return var2.elytraFreeLook.value ? SERVER : CLIENT;
            }

            if (var2.freeLook.value) {
               if (var1) {
                  return var4 ? SERVER : CLIENT;
               } else {
                  return var3 ? SERVER : NONE;
               }
            } else {
               return CLIENT;
            }
         }
      }
   }
}
