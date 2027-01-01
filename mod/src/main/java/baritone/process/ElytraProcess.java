package baritone.process;

import baritone.Baritone;
import baritone.api.IBaritone;
import baritone.api.event.events.BlockChangeEvent;
import baritone.api.event.events.ChunkEvent;
import baritone.api.event.events.PacketEvent;
import baritone.api.event.events.RenderEvent;
import baritone.api.event.events.TickEvent;
import baritone.api.event.events.WorldEvent;
import baritone.api.event.events.type.EventState;
import baritone.api.event.listener.AbstractGameEventListener;
import baritone.api.pathing.goals.Goal;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalXZ;
import baritone.api.pathing.goals.GoalYLevel;
import baritone.api.pathing.movement.IMovement;
import baritone.api.pathing.path.IPathExecutor;
import baritone.api.process.IBaritoneProcess;
import baritone.api.process.IElytraProcess;
import baritone.api.process.PathingCommand;
import baritone.api.process.PathingCommandType;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.Rotation;
import baritone.api.utils.RotationUtils;
import baritone.api.utils.input.Input;
import baritone.pathing.movement.CalculationContext;
import baritone.pathing.movement.movements.MovementFall;
import baritone.process.elytra.ElytraBehavior;
import baritone.process.elytra.NetherPathfinderContext;
import baritone.process.elytra.NullElytraProcess;
import baritone.utils.BaritoneProcessHelper;
import baritone.utils.PathingCommandContext;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import java.util.Comparator;
import java.util.HashSet;
import java.util.PriorityQueue;
import java.util.Queue;
import java.util.Set;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AirBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class ElytraProcess extends BaritoneProcessHelper implements IElytraProcess, IBaritoneProcess, AbstractGameEventListener {
   public ElytraProcess.State state;
   private boolean goingToLandingSpot;
   private BetterBlockPos landingSpot;
   private boolean reachedGoal;
   private Goal goal;
   private ElytraBehavior behavior;
   private boolean predictingTerrain;
   private static final String AUTO_JUMP_FAILURE_MSG = "Failed to compute a walking path to a spot to jump off from. Consider starting from a higher location, near an overhang. Or, you can disable elytraAutoJump and just manually begin gliding.";
   private static final int LANDING_COLUMN_HEIGHT = 15;
   private Set<BetterBlockPos> badLandingSpots = new HashSet<>();

   private void destroyBehaviorAsync() {
      ElytraBehavior var1 = this.behavior;
      if (var1 != null) {
         this.behavior = null;
         Baritone.getExecutor().execute(var1::destroy);
      }
   }

   @Override
   public void onChunkEvent(ChunkEvent var1) {
      if (this.behavior != null) {
         this.behavior.onChunkEvent(var1);
      }
   }

   @Override
   public void onBlockChange(BlockChangeEvent var1) {
      if (this.behavior != null) {
         this.behavior.onBlockChange(var1);
      }
   }

   @Override
   public boolean isSafeToCancel() {
      return !this.isActive() || this.state != ElytraProcess.State.FLYING && this.state != ElytraProcess.State.START_FLYING;
   }

   @Override
   public void pathTo(Goal var1) {
      int var2;
      int var3;
      int var4;
      if (var1 instanceof GoalXZ var5) {
         var2 = var5.getX();
         var3 = 64;
         var4 = var5.getZ();
      } else {
         if (!(var1 instanceof GoalBlock var5_2)) {
            throw new IllegalArgumentException("The goal must be a GoalXZ or GoalBlock");
         }

         var2 = var5_2.x;
         var3 = var5_2.y;
         var4 = var5_2.z;
      }

      if (var3 > 0 && var3 < 128) {
         this.pathTo(new BlockPos(var2, var3, var4));
      } else {
         throw new IllegalArgumentException("The y of the goal is not between 0 and 128");
      }
   }

   private void pathTo0(BlockPos var1, boolean var2) {
      if (this.ctx.player() != null && this.ctx.player().level().dimension() == Level.NETHER) {
         this.onLostControl();
         this.predictingTerrain = Baritone.settings().elytraPredictTerrain.value;
         this.behavior = new ElytraBehavior(this.baritone, this, var1, var2);
         if (this.ctx.world() != null) {
            this.behavior.repackChunks();
         }

         this.behavior.pathTo();
      }
   }

   @Override
   public PathingCommand onTick(boolean var1, boolean var2) {
      long var3 = Baritone.settings().elytraNetherSeed.value;
      if (var3 != this.behavior.context.getSeed()) {
         this.logDirect("Nether seed changed, recalculating path");
         this.resetState();
      }

      if (this.predictingTerrain != Baritone.settings().elytraPredictTerrain.value) {
         this.logDirect("elytraPredictTerrain setting changed, recalculating path");
         this.predictingTerrain = Baritone.settings().elytraPredictTerrain.value;
         this.resetState();
      }

      this.behavior.onTick();
      if (var1) {
         this.onLostControl();
         this.logDirect(
            "Failed to compute a walking path to a spot to jump off from. Consider starting from a higher location, near an overhang. Or, you can disable elytraAutoJump and just manually begin gliding."
         );
         return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
      }

      boolean var5 = false;
      if (this.ctx.player().isFallFlying() && this.shouldLandForSafety()) {
         if (Baritone.settings().elytraAllowEmergencyLand.value) {
            this.logDirect("Emergency landing - almost out of elytra durability or fireworks");
            var5 = true;
         } else {
            this.logDirect("almost out of elytra durability or fireworks, but I'm going to continue since elytraAllowEmergencyLand is false");
         }
      }

      if (this.ctx.player().isFallFlying() && this.state != ElytraProcess.State.LANDING && (this.behavior.pathManager.isComplete() || var5)) {
         BetterBlockPos var6 = this.behavior.pathManager.path.getLast();
         if (var6 != null
            && (var6.distToCenterSqr(this.ctx.player().position()) < 2304.0 || var5)
            && (!this.goingToLandingSpot || var5 && this.landingSpot == null)) {
            this.logDirect("Path complete, picking a nearby safe landing spot...");
            BetterBlockPos var7_4 = this.findSafeLandingSpot(this.ctx.playerFeet());
            if (var7_4 != null) {
               this.pathTo0(var7_4, true);
               this.landingSpot = var7_4;
            }

            this.goingToLandingSpot = true;
         }

         if (var6 != null && var6.distToCenterSqr(this.ctx.player().position()) < 1.0) {
            if (Baritone.settings().notificationOnPathComplete.value && !this.reachedGoal) {
               this.logNotification("Pathing complete", false);
            }

            if (Baritone.settings().disconnectOnArrival.value && !this.reachedGoal) {
               this.onLostControl();
               if (this.ctx.world() instanceof ClientLevel var7_2) {
                  var7_2.disconnect(Component.literal("[Baritone] Arrived at goal!"));
               }

               return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
            }

            this.reachedGoal = true;
            if (this.goingToLandingSpot) {
               this.state = ElytraProcess.State.LANDING;
               this.logDirect("Above the landing spot, landing...");
            }
         }
      }

      if (this.state == ElytraProcess.State.LANDING) {
         BetterBlockPos var6 = this.landingSpot != null ? this.landingSpot : this.behavior.pathManager.path.getLast();
         if (this.ctx.player().isFallFlying() && var6 != null) {
            Vec3 var7 = this.ctx.player().position();
            Vec3 var8 = new Vec3(var6.x + 0.5, var7.y, var6.z + 0.5);
            Rotation var9 = RotationUtils.calcRotationFromVec3d(var7, var8, this.ctx.playerRotations());
            this.baritone.getLookBehavior().updateTarget(new Rotation(var9.getYaw(), 0.0F), false);
            if (this.ctx.player().position().y < var6.y - 15) {
               this.logDirect("bad landing spot, trying again...");
               this.landingSpotIsBad(var6);
            }
         }
      }

      if (this.ctx.player().isFallFlying()) {
         this.behavior.landingMode = this.state == ElytraProcess.State.LANDING;
         this.goal = null;
         this.baritone.getInputOverrideHandler().clearAllKeys();
         this.behavior.tick();
         return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
      }

      if (this.state == ElytraProcess.State.LANDING) {
         if (this.ctx.playerMotion().multiply(1.0, 0.0, 1.0).length() > 0.001) {
            this.logDirect("Landed, but still moving, waiting for velocity to die down... ");
            this.baritone.getInputOverrideHandler().setInputForceState(Input.SNEAK, true);
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         } else {
            this.logDirect("Done :)");
            this.baritone.getInputOverrideHandler().clearAllKeys();
            this.onLostControl();
            return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
         }
      } else {
         if (this.state == ElytraProcess.State.FLYING || this.state == ElytraProcess.State.START_FLYING) {
            this.state = this.ctx.player().onGround() && Baritone.settings().elytraAutoJump.value
               ? ElytraProcess.State.LOCATE_JUMP
               : ElytraProcess.State.START_FLYING;
         }

         if (this.state == ElytraProcess.State.LOCATE_JUMP) {
            if (this.shouldLandForSafety()) {
               this.logDirect("Not taking off, because elytra durability or fireworks are so low that I would immediately emergency land anyway.");
               this.onLostControl();
               return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
            }

            if (this.goal == null) {
               this.goal = new GoalYLevel(31);
            }

            IPathExecutor var6_2 = this.baritone.getPathingBehavior().getCurrent();
            if (var6_2 != null && var6_2.getPath().getGoal() == this.goal) {
               IMovement var7_3 = var6_2.getPath().movements().stream().filter(var0 -> var0 instanceof MovementFall).findFirst().orElse(null);
               if (var7_3 == null) {
                  this.onLostControl();
                  this.logDirect(
                     "Failed to compute a walking path to a spot to jump off from. Consider starting from a higher location, near an overhang. Or, you can disable elytraAutoJump and just manually begin gliding."
                  );
                  return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
               }

               BetterBlockPos var8_2 = new BetterBlockPos(
                  (var7_3.getSrc().x + var7_3.getDest().x) / 2, (var7_3.getSrc().y + var7_3.getDest().y) / 2, (var7_3.getSrc().z + var7_3.getDest().z) / 2
               );
               this.behavior.pathManager.pathToDestination(var8_2).whenComplete((var1x, var2x) -> {
                  if (var2x == null) {
                     this.state = ElytraProcess.State.GET_TO_JUMP;
                  } else {
                     this.onLostControl();
                  }
               });
               this.state = ElytraProcess.State.PAUSE;
            }

            return new PathingCommandContext(this.goal, PathingCommandType.SET_GOAL_AND_PAUSE, new ElytraProcess.WalkOffCalculationContext(this.baritone));
         } else {
            if (this.state == ElytraProcess.State.PAUSE) {
               return new PathingCommand(null, PathingCommandType.REQUEST_PAUSE);
            }

            if (this.state == ElytraProcess.State.GET_TO_JUMP) {
               IPathExecutor var6_2 = this.baritone.getPathingBehavior().getCurrent();
               boolean var7_5 = this.ctx.player().getDeltaMovement().y < -0.377
                  && !var2
                  && var6_2 != null
                  && var6_2.getPath().movements().get(var6_2.getPosition()) instanceof MovementFall;
               if (!var7_5) {
                  return new PathingCommand(null, PathingCommandType.SET_GOAL_AND_PATH);
               }

               this.state = ElytraProcess.State.START_FLYING;
            }

            if (this.state == ElytraProcess.State.START_FLYING) {
               if (!var2) {
                  this.baritone.getPathingBehavior().secretInternalSegmentCancel();
               }

               this.baritone.getInputOverrideHandler().clearAllKeys();
               if (this.ctx.player().getDeltaMovement().y < -0.377) {
                  this.baritone.getInputOverrideHandler().setInputForceState(Input.JUMP, true);
               }
            }

            return new PathingCommand(null, PathingCommandType.CANCEL_AND_SET_GOAL);
         }
      }
   }

   private boolean hasAirBubble(BlockPos var1) {
      int var2 = 4;
      MutableBlockPos var3 = new MutableBlockPos();

      for (int var4 = -4; var4 <= 4; var4++) {
         for (int var5 = -4; var5 <= 4; var5++) {
            for (int var6 = -4; var6 <= 4; var6++) {
               var3.set(var1.getX() + var4, var1.getY() + var5, var1.getZ() + var6);
               if (!(this.ctx.world().getBlockState(var3).getBlock() instanceof AirBlock)) {
                  return false;
               }
            }
         }
      }

      return true;
   }

   @Override
   public boolean isActive() {
      return this.behavior != null;
   }

   @Override
   public String displayName0() {
      return "Elytra - " + this.state.description;
   }

   @Override
   public void pathTo(BlockPos var1) {
      this.pathTo0(var1, false);
   }

   @Override
   public void repackChunks() {
      if (this.behavior != null) {
         this.behavior.repackChunks();
      }
   }

   private boolean shouldLandForSafety() {
      ItemStack var1 = this.ctx.player().getItemBySlot(EquipmentSlot.CHEST);
      if (var1.getItem() == Items.ELYTRA && var1.getMaxDamage() - var1.getDamageValue() >= Baritone.settings().elytraMinimumDurability.value) {
         NonNullList<ItemStack> var2 = this.ctx.player().getInventory().getNonEquipmentItems();
         int var3 = 0;

         for (int var4 = 0; var4 < 36; var4++) {
            if (ElytraBehavior.isFireworks((ItemStack)var2.get(var4))) {
               var3 += ((ItemStack)var2.get(var4)).getCount();
            }
         }

         return var3 <= Baritone.settings().elytraMinFireworksBeforeLanding.value;
      } else {
         return true;
      }
   }

   private boolean isColumnAir(BlockPos var1, int var2) {
      MutableBlockPos var3 = new MutableBlockPos(var1.getX(), var1.getY(), var1.getZ());
      int var4 = var3.getY() + var2;

      for (int var5 = var3.getY() + 1; var5 <= var4; var5++) {
         var3.set(var3.getX(), var5, var3.getZ());
         if (!(this.ctx.world().getBlockState(var3).getBlock() instanceof AirBlock)) {
            return false;
         }
      }

      return true;
   }

   @Override
   public void onReceivePacket(PacketEvent var1) {
      if (this.behavior != null) {
         this.behavior.onReceivePacket(var1);
      }
   }

   private BetterBlockPos checkLandingSpot(BlockPos var1, LongOpenHashSet var2) {
      MutableBlockPos var3 = new MutableBlockPos(var1.getX(), var1.getY(), var1.getZ());

      while (var3.getY() >= 0) {
         if (var2.contains(var3.asLong())) {
            return null;
         }

         var2.add(var3.asLong());
         Block var4 = this.ctx.world().getBlockState(var3).getBlock();
         if (this.isSafeBlock(var4)) {
            if (!this.isAtEdge(var3)) {
               return new BetterBlockPos(var3);
            }

            return null;
         }

         if (var4 != Blocks.AIR) {
            return null;
         }

         var3.set(var3.getX(), var3.getY() - 1, var3.getZ());
      }

      return null;
   }

   private boolean isSafeBlock(BlockPos var1) {
      return this.isSafeBlock(this.ctx.world().getBlockState(var1).getBlock());
   }

   public void landingSpotIsBad(BetterBlockPos var1) {
      this.badLandingSpots.add(var1);
      this.goingToLandingSpot = false;
      this.landingSpot = null;
      this.state = ElytraProcess.State.FLYING;
   }

   private static boolean isInBounds(BlockPos var0) {
      return var0.getY() >= 0 && var0.getY() < 128;
   }

   @Override
   public boolean isLoaded() {
      return true;
   }

   @Override
   public void onRenderPass(RenderEvent var1) {
      if (this.behavior != null) {
         this.behavior.onRenderPass(var1);
      }
   }

   @Override
   public void resetState() {
      BlockPos var1 = this.currentDestination();
      this.onLostControl();
      if (var1 != null) {
         this.pathTo(var1);
         this.repackChunks();
      }
   }

   @Override
   public double priority() {
      return 0.0;
   }

   private ElytraProcess(Baritone var1) {
      super(var1);
      var1.getGameEventHandler().registerEventListener(this);
   }

   @Override
   public void onLostControl() {
      this.state = ElytraProcess.State.START_FLYING;
      this.goingToLandingSpot = false;
      this.landingSpot = null;
      this.reachedGoal = false;
      this.goal = null;
      this.destroyBehaviorAsync();
   }

   @Override
   public void onPostTick(TickEvent var1) {
      IBaritoneProcess var2 = this.baritone.getPathingControlManager().mostRecentInControl().orElse(null);
      if (this.behavior != null && var2 == this) {
         this.behavior.onPostTick(var1);
      }
   }

   public static IElytraProcess create(Baritone var0) {
      return NetherPathfinderContext.isSupported() ? new ElytraProcess(var0) : new NullElytraProcess(var0);
   }

   @Override
   public void onWorldEvent(WorldEvent var1) {
      if (var1.getWorld() != null && var1.getState() == EventState.POST) {
         this.destroyBehaviorAsync();
      }
   }

   private BetterBlockPos findSafeLandingSpot(BetterBlockPos var1) {
      Queue<BetterBlockPos> var2 = new PriorityQueue<>(
         Comparator.<BetterBlockPos>comparingInt(var1x -> (var1x.x - var1.x) * (var1x.x - var1.x) + (var1x.z - var1.z) * (var1x.z - var1.z))
            .thenComparingInt(var0 -> -var0.y)
      );
      Set<BetterBlockPos> var3 = new HashSet<>();
      LongOpenHashSet var4 = new LongOpenHashSet();
      var2.add(var1);

      while (!var2.isEmpty()) {
         BetterBlockPos var5 = var2.poll();
         if (this.ctx.world().isLoaded(var5) && isInBounds(var5) && this.ctx.world().getBlockState(var5).getBlock() == Blocks.AIR) {
            BetterBlockPos var6 = this.checkLandingSpot(var5, var4);
            if (var6 != null && this.isColumnAir(var6, 15) && this.hasAirBubble(var6.above(15)) && !this.badLandingSpots.contains(var6.above(15))) {
               return var6.above(15);
            }

            if (var3.add(var5.north())) {
               var2.add(var5.north());
            }

            if (var3.add(var5.east())) {
               var2.add(var5.east());
            }

            if (var3.add(var5.south())) {
               var2.add(var5.south());
            }

            if (var3.add(var5.west())) {
               var2.add(var5.west());
            }

            if (var3.add(var5.above())) {
               var2.add(var5.above());
            }

            if (var3.add(var5.below())) {
               var2.add(var5.below());
            }
         }
      }

      return null;
   }

   private boolean isSafeBlock(Block var1) {
      return var1 == Blocks.NETHERRACK || var1 == Blocks.GRAVEL || var1 == Blocks.NETHER_BRICKS && Baritone.settings().elytraAllowLandOnNetherFortress.value;
   }

   private boolean isAtEdge(BlockPos var1) {
      return !this.isSafeBlock(var1.north())
         || !this.isSafeBlock(var1.south())
         || !this.isSafeBlock(var1.east())
         || !this.isSafeBlock(var1.west())
         || !this.isSafeBlock(var1.north().west())
         || !this.isSafeBlock(var1.north().east())
         || !this.isSafeBlock(var1.south().west())
         || !this.isSafeBlock(var1.south().east());
   }

   @Override
   public BlockPos currentDestination() {
      return this.behavior != null ? this.behavior.destination : null;
   }

   public enum State {
      LOCATE_JUMP("Finding spot to jump off"),
      PAUSE("Waiting for elytra path"),
      GET_TO_JUMP("Walking to takeoff"),
      START_FLYING("Begin flying"),
      FLYING("Flying"),
      LANDING("Landing");

      public final String description;

      State(String var3) {
         this.description = var3;
      }
   }

   public static final class WalkOffCalculationContext extends CalculationContext {
      @Override
      public double costOfPlacingAt(int var1, int var2, int var3, BlockState var4) {
         return 1000000.0;
      }

      @Override
      public double placeBucketCost() {
         return 1000000.0;
      }

      @Override
      public double breakCostMultiplierAt(int var1, int var2, int var3, BlockState var4) {
         return 1000000.0;
      }

      public WalkOffCalculationContext(IBaritone var1) {
         super(var1, true);
         this.allowFallIntoLava = true;
         this.minFallHeight = 8;
         this.maxFallHeightNoWater = 10000;
      }
   }
}
