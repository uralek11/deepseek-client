package sg.ec;

import baritone.api.BaritoneAPI;
import baritone.api.IBaritone;
import baritone.api.pathing.goals.GoalBlock;
import baritone.api.pathing.goals.GoalNear;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Queue;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.entity.ShulkerBoxBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class AppleFarmer extends Module {
   private static final double MAX_SIGN_SEARCH_DISTANCE = Double.MAX_VALUE;
   private static final String MSG_FREE_OFFHAND_FOR_REPAIR = "Освободите офф-хенд или место в инвентаре для починки";
   private int lastOffhandDamage;
   private static final double FACE_STEP_Z = 0.5;
   private boolean flag;
   private final Stopwatch pathRetryTimer;
   private static final long CHEST_OPEN_DELAY_MS = 200L;
   private static final String AUTO_REFILL_LABEL = "Авто-пополнение из сундуков";
   private static final float EXPERIENCE_THROW_PITCH = 90.0F;
   private final NumberSetting chestSearchRadius;
   private static final String MSG_REPAIR_NOT_WORKING = "Инструмент не чинится (нет «Починки»?)";
   private static final String MSG_NO_SAPLINGS = "Нет саженцев";
   private static final double ORIGIN_ARRIVE_DISTANCE = 0.7;
   private static final String CHEST_RADIUS_LABEL = "Радиус поиска сундуков";
   private static final float AIM_ROTATE_PITCH_SPEED = 65.0F;
   private static final String LABEL_BONES = "кости";
   private int facingAttempts;
   private boolean navigatingToOrigin;
   private static final double FACE_BASE_Y = 0.5;
   private static final String MSG_APPLE_CHEST_FULL = "Сундук «яблоки» переполнен — некуда разгружать";
   private final List<BlockPos> breakTargets;
   private static final String KEYWORD_APPLES = "яблок";
   private static final float YAW_NORTH = 180.0F;
   private static final String EXCLUDE_APPLES_FOR_REPAIR = "яблок";
   private static final double FACE_STEP_X = 0.5;
   private final Stopwatch repairStallTimer;
   private final Stopwatch interactionTimer;
   private static final String MSG_STAND_FACING_PLANT_SPOT = "Встаньте напротив места посадки: земля должна быть через один блок перед вами";
   private AppleFarmer.FarmAction treeState;
   private boolean originInitialized;
   private static final float BREAK_ROTATE_PITCH_SPEED = 65.0F;
   private static final float YAW_EAST = -90.0F;
   private Direction direction;
   private static final float DISTANCE_DEFAULT = 4.5F;
   private static final float BREAK_ROTATE_YAW_SPEED = 65.0F;
   private static final double BREAK_ANGLE_TOLERANCE = 6.0;
   private static final double HIT_OFFSET_LOW = 0.2;
   private static final String EXCLUDE_BONES_FOR_BONEMEAL = "кост";
   private static final long CHEST_TRAVEL_TIMEOUT_MS = 15000L;
   private static final long FACING_RETRY_INTERVAL_MS = 2500L;
   private static final float YAW_WEST = 90.0F;
   private static final float REPAIR_DURABILITY_MAX = 1000.0F;
   private static final float SCAN_RANGE_LIMIT = 4.5F;
   private final Stopwatch actionCooldown;
   private static final float REPAIR_DURABILITY_STEP = 10.0F;
   private IBaritone baritone;
   private AppleFarmer.ChestTripPhase chestState;
   private static final long CHEST_PATH_RETRY_MS = 1500L;
   private static final float CHEST_RADIUS_DEFAULT = 12.0F;
   private BlockPos chestPos;
   private int savedHotbarSlot;
   private static final long RETURN_TRAVEL_TIMEOUT_MS = 20000L;
   private static final long REPAIR_STALL_TIMEOUT_MS = 4000L;
   private static final String KEYWORD_BONES = "кост";
   private static final String KEYWORD_EXPERIENCE = "опыт";
   private static final String MODULE_NAME = "Apple Farmer";
   private float savedPitch;
   private final Stopwatch navigationTimeout;
   private int hotbarRefillTicks;
   private static final float REACH_LIMIT_Z = 4.5F;
   private boolean chestItemMoved;
   private static final String MSG_NEED_CLEAR_BLOCK = "Между вами и местом посадки должен быть свободный блок";
   private static final float REPAIR_DURABILITY_MIN = 20.0F;
   private static final float UNLOAD_SLOTS_DEFAULT = 3.0F;
   private static final double DISTANCE_SCORE_WEIGHT = 100.0;
   private static final String COLOR_CODE_REGEX = "§.";
   private static final float DISTANCE_MIN = 3.0F;
   private static final String LABEL_EXPERIENCE = "опыт";
   private static final long EXPERIENCE_THROW_COOLDOWN_MS = 120L;
   private static final String EXCLUDE_APPLES_FOR_SAPLING = "яблок";
   private static final double HIT_OFFSET_HIGH = 0.8;
   private static final String EXCLUDE_BONES_FOR_REPAIR = "кост";
   private static final String MSG_NO_BONE_MEAL = "Нет костной муки";
   private final Stopwatch unloadCooldown;
   private BlockPos farmSpot;
   private static final float REACH_LIMIT_X = 4.5F;
   private static final String MODULE_DESCRIPTION = "Автоматически фармит для вас яблоки";
   private final Queue<Runnable> actionQueue;
   private static final long UNLOAD_RETRY_COOLDOWN_MS = 30000L;
   private static final String EXCLUDE_EXPERIENCE_FOR_BONEMEAL = "опыт";
   private int actionDelayTicks;
   private static final double HIT_OFFSET_CENTER = 0.5;
   private static final String DISTANCE_LABEL = "Дистанция";
   private static final double FACE_BASE_X = 0.5;
   private static final long RETURN_PATH_RETRY_MS = 1500L;
   private static final float UNLOAD_SLOTS_MAX = 10.0F;
   private static final double MAX_CHEST_SEARCH_DISTANCE = Double.MAX_VALUE;
   private static final long REFILL_MOVE_COOLDOWN_MS = 120L;
   private final NumberSetting distance;
   private static final double AIM_ANGLE_TOLERANCE = 6.0;
   private final NumberSetting repairBelowDurability;
   private static final String UNLOAD_SLOTS_LABEL = "Разгрузка при свободных слотах ≤";
   private static final String REPAIR_DURABILITY_LABEL = "Чинить при прочности <";
   private static final long UNLOAD_MOVE_COOLDOWN_MS = 120L;
   private static final float REPAIR_DURABILITY_DEFAULT = 150.0F;
   private BlockPos breakingPos;
   private static final String EXCLUDE_EXPERIENCE_FOR_SAPLING = "опыт";
   private static final double FACE_STEP_Y = 0.5;
   private static final float DISTANCE_STEP = 0.1F;
   private static final float DISTANCE_MAX = 4.5F;
   private static final String LABEL_APPLES = "яблоки";
   private BlockPos originPos;
   private final NumberSetting unloadOnFreeSlots;
   private static final float AIM_ROTATE_YAW_SPEED = 65.0F;
   private final BooleanSetting autoRefillFromChests;
   private static final long QUEUE_STEP_COOLDOWN_MS = 90L;
   private static final double FACE_BASE_Z = 0.5;
   private AppleFarmer.ChestTask refillType;
   private static final float CHEST_RADIUS_MIN = 4.0F;
   private boolean unloadCooldownActive;
   private static final float CHEST_RADIUS_MAX = 40.0F;

   private int findSwapHotbarSlot() {
      for (int var1 = 0; var1 < 9; var1++) {
         if (mc.player.getInventory().getItem(var1).isEmpty()) {
            return var1;
         }
      }

      for (int var1 = 0; var1 < 9; var1++) {
         Item var2 = mc.player.getInventory().getItem(var1).getItem();
         if (!(var2 instanceof AxeItem)
            && !(var2 instanceof HoeItem)
            && var2 != Items.OAK_SAPLING
            && var2 != Items.BONE_MEAL
            && var2 != Items.BONE
            && var2 != Items.BONE_BLOCK
            && var2 != Items.EXPERIENCE_BOTTLE) {
            return var1;
         }
      }

      return -1;
   }

   private void tickExperienceRepair() {
      if (mc.gui.screen() == null) {
         int var1 = mc.player.inventoryMenu.containerId;
         if (!this.flag) {
            int var2 = this.findToolToRepair();
            if (var2 == -1) {
               this.beginChestReturn();
            } else if (this.countItem(Items.EXPERIENCE_BOTTLE) == 0) {
               this.chestState = AppleFarmer.ChestTripPhase.FIND_CHEST;
            } else if (!mc.player.getOffhandItem().isEmpty()) {
               int var3 = this.findEmptyInventorySlot();
               if (var3 == -1) {
                  this.stopWithMessage(MSG_FREE_OFFHAND_FOR_REPAIR);
               } else {
                  mc.gameMode.handleContainerInput(var1, 45, 0, ContainerInput.PICKUP, mc.player);
                  mc.gameMode.handleContainerInput(var1, var3, 0, ContainerInput.PICKUP, mc.player);
               }
            } else {
               this.savedHotbarSlot = var2;
               this.savedPitch = mc.player.getXRot();
               mc.player.getInventory().setSelectedSlot(var2);
               mc.gameMode.handleContainerInput(var1, 45, var2, ContainerInput.SWAP, mc.player);
               if (!this.selectExperienceBottle()) {
                  this.restoreOffhandItem();
                  this.chestState = AppleFarmer.ChestTripPhase.FIND_CHEST;
               } else {
                  this.flag = true;
                  this.lastOffhandDamage = -1;
                  this.repairStallTimer.reset();
                  this.actionCooldown.reset();
               }
            }
         } else {
            ItemStack var2_2 = mc.player.getOffhandItem();
            if (!var2_2.isEmpty() && var2_2.isDamageableItem() && var2_2.getDamageValue() != 0) {
               if (!mc.player.getMainHandItem().is(Items.EXPERIENCE_BOTTLE) && !this.selectExperienceBottle()) {
                  this.restoreOffhandItem();
                  this.chestState = AppleFarmer.ChestTripPhase.FIND_CHEST;
               } else {
                  int var3 = var2_2.getDamageValue();
                  if (this.lastOffhandDamage != -1 && var3 >= this.lastOffhandDamage) {
                     if (this.repairStallTimer.hasElapsed(REPAIR_STALL_TIMEOUT_MS)) {
                        this.restoreOffhandItem();
                        this.stopWithMessage(MSG_REPAIR_NOT_WORKING);
                        return;
                     }
                  } else {
                     this.lastOffhandDamage = var3;
                     this.repairStallTimer.reset();
                  }

                  if (this.actionCooldown.hasElapsed(EXPERIENCE_THROW_COOLDOWN_MS)) {
                     mc.player.setXRot(EXPERIENCE_THROW_PITCH);
                     mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
                     mc.player.swing(InteractionHand.MAIN_HAND);
                     this.actionCooldown.reset();
                  }
               }
            } else {
               this.restoreOffhandItem();
               this.beginChestReturn();
            }
         }
      }
   }

   private void resetFarmState() {
      if (this.baritone != null) {
         this.baritone.getPathingBehavior().cancelEverything();
      }

      this.resetChestTrip();
      this.treeState = AppleFarmer.FarmAction.FIND_SPOT;
      this.actionDelayTicks = 0;
      this.breakingPos = null;
      this.breakTargets.clear();
   }

   private int findToolToRepair() {
      for (int var1 = 0; var1 < 9; var1++) {
         ItemStack var2 = mc.player.getInventory().getItem(var1);
         if (var2.isDamageableItem()
            && (var2.getItem() instanceof AxeItem || var2.getItem() instanceof HoeItem)
            && var2.getMaxDamage() - var2.getDamageValue() <= this.repairBelowDurability.get()) {
            return var1;
         }
      }

      return -1;
   }

   private int scoreBreakTarget(BlockPos var1) {
      return this.findBlockHit(mc.level.getBlockState(var1))
         ? 1000 + var1.getY()
         : (int)(mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(var1)) * DISTANCE_SCORE_WEIGHT);
   }

   private int findExperienceBottleSlot() {
      for (int var1 = 9; var1 <= 44; var1++) {
         if (mc.player.inventoryMenu.getSlot(var1).getItem().is(Items.EXPERIENCE_BOTTLE)) {
            return var1;
         }
      }

      return -1;
   }

   private boolean isItemForTask(Item var1, AppleFarmer.ChestTask var2) {
      return switch (var2) {
         case REPAIR -> var1 == Items.EXPERIENCE_BOTTLE;
         case BONEMEAL -> var1 == Items.BONE_MEAL || var1 == Items.BONE || var1 == Items.BONE_BLOCK;
         case SAPLING -> var1 == Items.OAK_SAPLING;
         default -> false;
      };
   }

   private void scanBreakTargets() {
      this.breakTargets.clear();
      if (this.farmSpot == null) {
         this.isItemForTask(AppleFarmer.FarmAction.PLACE);
      } else {
         int var1 = (int)Math.ceil(Math.min(this.distance.get(), SCAN_RANGE_LIMIT)) + 1;
         BlockPos var2 = this.originInitialized ? this.originPos : mc.player.blockPosition();

         for (BlockPos var4 : BlockPos.betweenClosed(var2.offset(-var1, -2, -var1), var2.offset(var1, 8, var1))) {
            if (this.isTreeBlock(var4) && this.isWithinReach(var4) && (!this.findBlockHit(mc.level.getBlockState(var4)) || this.isNearFarmSpot(var4))) {
               this.breakTargets.add(var4.immutable());
            }
         }

         if (this.breakTargets.isEmpty()) {
            this.isItemForTask(AppleFarmer.FarmAction.PLACE);
         } else {
            this.breakTargets.sort(Comparator.comparingInt(this::scoreBreakTarget));
            this.breakingPos = null;
            this.treeState = AppleFarmer.FarmAction.BREAKING;
         }
      }
   }

   private float isItemForTask(Direction var1) {
      return switch (var1) {
         case SOUTH -> 0.0F;
         case WEST -> YAW_WEST;
         case NORTH -> YAW_NORTH;
         case EAST -> YAW_EAST;
         default -> mc.player.getYRot();
      };
   }

   private void beginChestReturn() {
      this.chestState = AppleFarmer.ChestTripPhase.RETURNING;
      this.pathRetryTimer.reset();
      this.navigationTimeout.reset();
      this.interactionTimer.reset();
      this.actionCooldown.reset();
      this.actionQueue.clear();
   }

   private boolean isNearFarmSpot(BlockPos var1) {
      return Math.abs(var1.getX() - this.farmSpot.getX()) <= 4 && Math.abs(var1.getZ() - this.farmSpot.getZ()) <= 4;
   }

   private void resetChestTrip() {
      this.refillType = AppleFarmer.ChestTask.NONE;
      this.chestState = AppleFarmer.ChestTripPhase.FIND_CHEST;
      this.chestPos = null;
      this.navigatingToOrigin = false;
      this.chestItemMoved = false;
      this.flag = false;
      this.savedHotbarSlot = -1;
      this.lastOffhandDamage = -1;
      this.actionQueue.clear();
   }

   private boolean isWithinReach(BlockPos var1) {
      return mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(var1))
         <= Math.min(this.distance.get(), REACH_LIMIT_X) * Math.min(this.distance.get(), REACH_LIMIT_Z);
   }

   private void tickReturnToOrigin() {
      if (this.navigatingToOrigin && this.originPos != null) {
         if (mc.player.position().distanceTo(Vec3.atCenterOf(this.originPos)) > ORIGIN_ARRIVE_DISTANCE) {
            if (!this.baritone.getCustomGoalProcess().isActive() || this.pathRetryTimer.hasElapsed(RETURN_PATH_RETRY_MS)) {
               this.baritone.getCustomGoalProcess().setGoalAndPath(new GoalBlock(this.originPos));
               this.pathRetryTimer.reset();
            }

            if (this.navigationTimeout.hasElapsed(RETURN_TRAVEL_TIMEOUT_MS)) {
               this.baritone.getPathingBehavior().cancelEverything();
               this.chestState = AppleFarmer.ChestTripPhase.FACING;
            }
         } else {
            this.baritone.getPathingBehavior().cancelEverything();
            this.chestState = AppleFarmer.ChestTripPhase.FACING;
            this.interactionTimer.reset();
         }
      } else {
         this.chestState = AppleFarmer.ChestTripPhase.FACING;
      }
   }

   private void tickAwaitGuiOpen() {
      if (!(mc.gui.screen() instanceof AbstractContainerScreen)) {
         if (this.interactionTimer.hasElapsed(FACING_RETRY_INTERVAL_MS)) {
            if (++this.facingAttempts > 3) {
               this.stopWithMessage("Не удалось открыть сундук «" + this.getRefillLabel(this.refillType) + "»");
            } else {
               this.chestState = AppleFarmer.ChestTripPhase.ROTATING;
               this.interactionTimer.reset();
            }
         }
      }
   }

   private boolean isTreeBlock(BlockPos var1) {
      return this.isLogOrLeaves(mc.level.getBlockState(var1));
   }

   private boolean isPlantableGround(BlockPos var1) {
      Block var2 = mc.level.getBlockState(var1).getBlock();
      return var2 == Blocks.GRASS_BLOCK || var2 == Blocks.DIRT || var2 == Blocks.COARSE_DIRT || var2 == Blocks.PODZOL;
   }

   private void isItemForTask(AppleFarmer.FarmAction var1) {
      this.treeState = var1;
      this.actionDelayTicks = 0;
   }

   private void finishChestInteraction() {
      this.closeContainerScreen();

      this.chestState = switch (this.refillType) {
         case REPAIR -> AppleFarmer.ChestTripPhase.REPAIRING;
         case BONEMEAL -> AppleFarmer.ChestTripPhase.CRAFTING;
         default -> AppleFarmer.ChestTripPhase.RETURNING;
      };
      this.pathRetryTimer.reset();
      this.navigationTimeout.reset();
      this.interactionTimer.reset();
      this.actionCooldown.reset();
      this.actionQueue.clear();
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null && !mc.player.isUsingItem()) {
         if (this.autoRefillFromChests.get()) {
            if (this.refillType != AppleFarmer.ChestTask.NONE && mc.gui.screen() instanceof AbstractContainerScreen && mc.player.containerMenu != null) {
               AbstractContainerMenu var2 = mc.player.containerMenu;
               int var3 = var2.slots.size() - 36;
               if (var3 > 0) {
                  if (this.refillType == AppleFarmer.ChestTask.UNLOAD) {
                     this.isLogOrLeaves(var2, var3);
                  } else {
                     this.isItemForTask(var2, var3);
                  }

                  return;
               }
            }

            if (this.refillType == AppleFarmer.ChestTask.NONE && this.originInitialized && mc.gui.screen() == null) {
               AppleFarmer.ChestTask var2_2 = this.isItemForTask();
               if (var2_2 != AppleFarmer.ChestTask.NONE) {
                  this.refillType = var2_2;
                  this.startRefillTrip();
               }
            }

            if (this.refillType != AppleFarmer.ChestTask.NONE) {
               this.tickChestTrip();
               return;
            }
         }

         if (mc.gui.screen() == null) {
            if (++this.hotbarRefillTicks > 4) {
               this.refillHotbar();
               this.hotbarRefillTicks = 0;
            }

            if (this.treeState == AppleFarmer.FarmAction.BREAKING || ++this.actionDelayTicks >= 2) {
               switch (this.treeState) {
                  case FIND_SPOT:
                     this.determineFarmSpot();
                     break;
                  case PLACE:
                     this.tickPlantSapling();
                     break;
                  case BONEMEAL:
                     this.tickApplyBoneMeal();
                     break;
                  case SCAN_TREE:
                     this.scanBreakTargets();
                     break;
                  case BREAKING:
                     this.tickBreakTree();
               }
            }
         }
      }
   }

   private void tickOpenChest() {
      if (this.interactionTimer.hasElapsed(CHEST_OPEN_DELAY_MS)) {
         this.useItemOnBlock(this.chestPos);
         this.chestState = AppleFarmer.ChestTripPhase.WAIT_GUI;
         this.interactionTimer.reset();
      }
   }

   private void useItemOnBlock(BlockPos var1) {
      if (var1 != null) {
         BlockHitResult var2 = new BlockHitResult(this.isItemForTask(var1, Direction.UP), Direction.UP, var1, false);
         mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var2);
         mc.player.swing(InteractionHand.MAIN_HAND);
      }
   }

   private int prepareHotbarItem(Item var1) {
      int var2 = this.findHotbarItemSlot(var1);
      if (var2 != -1) {
         return var2;
      }

      int var3 = -1;

      for (int var4 = 9; var4 < 36; var4++) {
         if (mc.player.getInventory().getItem(var4).is(var1)) {
            var3 = var4;
            break;
         }
      }

      int var4 = this.findSwapHotbarSlot();
      if (var3 != -1 && var4 != -1) {
         mc.gameMode.handleContainerInput(mc.player.inventoryMenu.containerId, var3, var4, ContainerInput.SWAP, mc.player);
         return var4;
      } else {
         return -1;
      }
   }

   private void selectAxeOrHoe(boolean var1) {
      ItemStack var2 = mc.player.getMainHandItem();
      if ((!var1 || !(var2.getItem() instanceof AxeItem)) && (var1 || !(var2.getItem() instanceof HoeItem))) {
         for (int var3 = 0; var3 < 9; var3++) {
            Item var4 = mc.player.getInventory().getItem(var3).getItem();
            if (var1 && var4 instanceof AxeItem || !var1 && var4 instanceof HoeItem) {
               mc.player.getInventory().setSelectedSlot(var3);
               return;
            }
         }
      }
   }

   @Override
   public void onDisable() {
      if (mc.player != null && this.flag) {
         this.restoreOffhandItem();
      }

      if (this.baritone != null) {
         this.baritone.getPathingBehavior().cancelEverything();
      }

      this.resetChestTrip();
      this.breakingPos = null;
      super.onDisable();
   }

   private void tickCraftBoneMeal() {
      if (mc.gui.screen() == null) {
         if (!this.actionQueue.isEmpty()) {
            if (this.actionCooldown.hasElapsed(QUEUE_STEP_COOLDOWN_MS)) {
               this.actionQueue.poll().run();
               this.actionCooldown.reset();
            }
         } else if (this.countItem(Items.BONE_MEAL) < 128 && this.findBoneSlot() != -1) {
            int var1 = this.findBoneSlot();
            int var2 = mc.player.inventoryMenu.containerId;
            this.actionQueue.add(() -> mc.gameMode.handleContainerInput(var2, var1, 0, ContainerInput.PICKUP, mc.player));
            this.actionQueue.add(() -> mc.gameMode.handleContainerInput(var2, 1, 0, ContainerInput.PICKUP, mc.player));
            this.actionQueue.add(() -> mc.gameMode.handleContainerInput(var2, 0, 0, ContainerInput.QUICK_MOVE, mc.player));
            this.actionQueue.add(this::collectCraftingOutput);
         } else {
            this.beginChestReturn();
         }
      }
   }

   private int countFreeSlots() {
      int var1 = 0;

      for (int var2 = 0; var2 < 36; var2++) {
         if (mc.player.getInventory().getItem(var2).isEmpty()) {
            var1++;
         }
      }

      return var1;
   }

   private boolean isStorageBlock(BlockPos var1) {
      BlockEntity var2 = mc.level.getBlockEntity(var1);
      return var2 instanceof ChestBlockEntity || var2 instanceof BarrelBlockEntity || var2 instanceof ShulkerBoxBlockEntity;
   }

   private String readSignText(BlockPos var1) {
      SignBlockEntity var2 = null;
      double var3 = MAX_SIGN_SEARCH_DISTANCE;

      for (BlockPos var6 : BlockPos.betweenClosed(var1.offset(-1, -1, -1), var1.offset(1, 1, 1))) {
         if (mc.level.getBlockEntity(var6) instanceof SignBlockEntity var7 && var6.distSqr(var1) < var3) {
            var2 = var7;
            var3 = var6.distSqr(var1);
         }
      }

      if (var2 == null) {
         return "";
      }

      StringBuilder var5 = new StringBuilder();

      for (int var6_2 = 0; var6_2 < 4; var6_2++) {
         var5.append(var2.getFrontText().getMessage(var6_2, false).getString()).append(' ');
         var5.append(var2.getBackText().getMessage(var6_2, false).getString()).append(' ');
      }

      return var5.toString().replaceAll(COLOR_CODE_REGEX, "").trim();
   }

   private BlockHitResult findBlockHit(BlockPos var1) {
      Vec3 var2 = mc.player.getEyePosition();
      double[] var3 = new double[]{HIT_OFFSET_CENTER, HIT_OFFSET_LOW, HIT_OFFSET_HIGH};

      for (double var7 : var3) {
         for (double var12 : var3) {
            for (double var17 : var3) {
               BlockHitResult var19 = mc.level
                  .clip(
                     new ClipContext(
                        var2,
                        new Vec3(var1.getX() + var7, var1.getY() + var12, var1.getZ() + var17),
                        net.minecraft.world.level.ClipContext.Block.OUTLINE,
                        Fluid.NONE,
                        mc.player
                     )
                  );
               if (var19.getType() == Type.BLOCK && var19.getBlockPos().equals(var1)) {
                  return var19;
               }
            }
         }
      }

      return null;
   }

   private int findBoneSlot() {
      for (int var1 = 9; var1 <= 44; var1++) {
         Item var2 = mc.player.inventoryMenu.getSlot(var1).getItem().getItem();
         if (var2 == Items.BONE || var2 == Items.BONE_BLOCK) {
            return var1;
         }
      }

      return -1;
   }

   private boolean hasSufficientStock() {
      return switch (this.refillType) {
         case REPAIR -> this.countItem(Items.EXPERIENCE_BOTTLE) >= 64;
         case BONEMEAL -> this.countBoneMealEquivalent() >= 128;
         case SAPLING -> this.countItem(Items.OAK_SAPLING) >= 64;
         default -> true;
      };
   }

   private boolean isItemForTask(BlockPos var1, AppleFarmer.ChestTask var2) {
      String var3 = this.readSignText(var1).toLowerCase(Locale.ROOT);
      if (var3.isEmpty()) {
         return false;
      }

      String var4;
      String[] var5;
      switch (var2) {
         case REPAIR:
            var4 = KEYWORD_EXPERIENCE;
            var5 = new String[]{EXCLUDE_BONES_FOR_REPAIR, EXCLUDE_APPLES_FOR_REPAIR};
            break;
         case BONEMEAL:
            var4 = KEYWORD_BONES;
            var5 = new String[]{EXCLUDE_EXPERIENCE_FOR_SAPLING, EXCLUDE_APPLES_FOR_SAPLING};
            break;
         case SAPLING:
         case UNLOAD:
            var4 = KEYWORD_APPLES;
            var5 = new String[]{EXCLUDE_EXPERIENCE_FOR_BONEMEAL, EXCLUDE_BONES_FOR_BONEMEAL};
            break;
         default:
            return false;
      }

      if (!var3.contains(var4)) {
         return false;
      }

      for (String var9 : var5) {
         if (var3.contains(var9)) {
            return false;
         }
      }

      return true;
   }

   private void startRefillTrip() {
      this.chestItemMoved = false;
      this.navigatingToOrigin = false;
      this.facingAttempts = 0;
      this.chestPos = null;
      this.flag = false;
      this.breakingPos = null;
      this.breakTargets.clear();
      this.actionQueue.clear();
      this.interactionTimer.reset();
      this.pathRetryTimer.reset();
      this.navigationTimeout.reset();
      this.actionCooldown.reset();
      this.chestState = this.refillType == AppleFarmer.ChestTask.REPAIR && this.countItem(Items.EXPERIENCE_BOTTLE) > 0
         ? AppleFarmer.ChestTripPhase.REPAIRING
         : (
            this.refillType == AppleFarmer.ChestTask.BONEMEAL && this.hasBoneMaterial()
               ? AppleFarmer.ChestTripPhase.CRAFTING
               : AppleFarmer.ChestTripPhase.FIND_CHEST
         );
   }

   private void tickPlantSapling() {
      if (this.farmSpot == null) {
         this.isItemForTask(AppleFarmer.FarmAction.FIND_SPOT);
      } else {
         if (mc.level.getBlockState(this.farmSpot).is(Blocks.OAK_SAPLING)) {
            this.isItemForTask(AppleFarmer.FarmAction.BONEMEAL);
         } else if (!mc.level.getBlockState(this.farmSpot).canBeReplaced()) {
            this.isItemForTask(AppleFarmer.FarmAction.FIND_SPOT);
         } else {
            int var1 = this.prepareHotbarItem(Items.OAK_SAPLING);
            if (var1 == -1) {
               if (this.autoRefillFromChests.get()) {
                  this.isItemForTask(AppleFarmer.FarmAction.FIND_SPOT);
               } else {
                  this.stopWithMessage(MSG_NO_SAPLINGS);
               }

               return;
            }

            if (this.isPlantableGround(this.farmSpot.below())) {
               int var2 = mc.player.getInventory().getSelectedSlot();
               mc.player.getInventory().setSelectedSlot(var1);
               this.useItemOnBlock(this.farmSpot.below());
               mc.player.getInventory().setSelectedSlot(var2);
               this.isItemForTask(AppleFarmer.FarmAction.BONEMEAL);
            }
         }
      }
   }

   private boolean isReplaceable(BlockPos var1) {
      return mc.level.getBlockState(var1).isAir() || mc.level.getBlockState(var1).canBeReplaced();
   }

   public AppleFarmer() {
      super(MODULE_NAME, MODULE_DESCRIPTION, Category.Player);
      this.distance = new NumberSetting(DISTANCE_LABEL, DISTANCE_DEFAULT, DISTANCE_MIN, DISTANCE_MAX, DISTANCE_STEP);
      this.autoRefillFromChests = new BooleanSetting(AUTO_REFILL_LABEL, true);
      this.repairBelowDurability = new NumberSetting(
         REPAIR_DURABILITY_LABEL,
         REPAIR_DURABILITY_DEFAULT,
         REPAIR_DURABILITY_MIN,
         REPAIR_DURABILITY_MAX,
         REPAIR_DURABILITY_STEP,
         this.autoRefillFromChests::get
      );
      this.chestSearchRadius = new NumberSetting(
         CHEST_RADIUS_LABEL, CHEST_RADIUS_DEFAULT, CHEST_RADIUS_MIN, CHEST_RADIUS_MAX, 1.0F, this.autoRefillFromChests::get
      );
      this.unloadOnFreeSlots = new NumberSetting(UNLOAD_SLOTS_LABEL, UNLOAD_SLOTS_DEFAULT, 0.0F, UNLOAD_SLOTS_MAX, 1.0F, this.autoRefillFromChests::get);
      this.breakTargets = new ArrayList<>();
      this.savedHotbarSlot = -1;
      this.lastOffhandDamage = -1;
      this.actionQueue = new ArrayDeque<>();
      this.interactionTimer = new Stopwatch();
      this.pathRetryTimer = new Stopwatch();
      this.navigationTimeout = new Stopwatch();
      this.actionCooldown = new Stopwatch();
      this.repairStallTimer = new Stopwatch();
      this.unloadCooldown = new Stopwatch();
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.distance, this.autoRefillFromChests, this.repairBelowDurability, this.chestSearchRadius, this.unloadOnFreeSlots);
   }

   private void tickNavigateToChest() {
      if (this.chestPos != null && this.isStorageBlock(this.chestPos)) {
         if (mc.player.position().distanceTo(Vec3.atCenterOf(this.chestPos)) <= this.distance.get().floatValue() && this.findBlockHit(this.chestPos) != null) {
            if (this.baritone != null) {
               this.baritone.getPathingBehavior().cancelEverything();
            }

            this.chestState = AppleFarmer.ChestTripPhase.ROTATING;
            this.interactionTimer.reset();
         } else {
            if (this.baritone != null && (!this.baritone.getCustomGoalProcess().isActive() || this.pathRetryTimer.hasElapsed(CHEST_PATH_RETRY_MS))) {
               this.baritone.getCustomGoalProcess().setGoalAndPath(new GoalNear(this.chestPos, 2));
               this.pathRetryTimer.reset();
            }

            if (this.navigationTimeout.hasElapsed(CHEST_TRAVEL_TIMEOUT_MS)) {
               this.stopWithMessage("Не удалось дойти до сундука «" + this.getRefillLabel(this.refillType) + "»");
            }
         }
      } else {
         this.chestState = AppleFarmer.ChestTripPhase.FIND_CHEST;
      }
   }

   private void collectCraftingOutput() {
      int var1 = mc.player.inventoryMenu.containerId;

      for (int var2 = 1; var2 <= 4; var2++) {
         if (mc.player.inventoryMenu.getSlot(var2).hasItem()) {
            mc.gameMode.handleContainerInput(var1, var2, 0, ContainerInput.QUICK_MOVE, mc.player);
         }
      }

      if (!mc.player.inventoryMenu.getCarried().isEmpty()) {
         int var2 = this.findEmptyInventorySlot();
         if (var2 != -1) {
            mc.gameMode.handleContainerInput(var1, var2, 0, ContainerInput.PICKUP, mc.player);
         }
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.baritone = BaritoneAPI.getProvider().getPrimaryBaritone();
      this.treeState = AppleFarmer.FarmAction.FIND_SPOT;
      this.resetChestTrip();
      this.breakTargets.clear();
      this.breakingPos = null;
      this.originPos = null;
      this.originInitialized = false;
      this.actionDelayTicks = 0;
      this.hotbarRefillTicks = 0;
      this.unloadCooldownActive = false;
   }

   private void tickChestTrip() {
      if (mc.gui.screen() == null || mc.gui.screen() instanceof AbstractContainerScreen) {
         switch (this.chestState) {
            case FIND_CHEST:
               this.tickLocateChest();
               break;
            case GOING:
               this.tickNavigateToChest();
               break;
            case ROTATING:
               this.tickAimAtChest();
               break;
            case OPENING:
               this.tickOpenChest();
               break;
            case WAIT_GUI:
               this.tickAwaitGuiOpen();
               break;
            case CRAFTING:
               this.tickCraftBoneMeal();
               break;
            case REPAIRING:
               this.tickExperienceRepair();
               break;
            case RETURNING:
               this.tickReturnToOrigin();
               break;
            case FACING:
               this.tickRestoreOrientation();
         }
      }
   }

   private int findHotbarItemSlot(Item var1) {
      for (int var2 = 0; var2 < 9; var2++) {
         if (mc.player.getInventory().getItem(var2).is(var1)) {
            return var2;
         }
      }

      return -1;
   }

   private boolean isLogOrLeaves(BlockState var1) {
      return this.findBlockHit(var1) || var1.is(Blocks.OAK_LEAVES);
   }

   private void tickApplyBoneMeal() {
      if (this.farmSpot != null) {
         if (this.findBlockHit(mc.level.getBlockState(this.farmSpot))) {
            this.isItemForTask(AppleFarmer.FarmAction.SCAN_TREE);
         } else if (mc.level.getBlockState(this.farmSpot).canBeReplaced()) {
            this.isItemForTask(AppleFarmer.FarmAction.PLACE);
         } else if (!mc.level.getBlockState(this.farmSpot).is(Blocks.OAK_SAPLING)) {
            this.isItemForTask(AppleFarmer.FarmAction.FIND_SPOT);
         } else {
            int var1 = this.prepareHotbarItem(Items.BONE_MEAL);
            if (var1 == -1) {
               if (this.autoRefillFromChests.get()) {
                  this.isItemForTask(AppleFarmer.FarmAction.FIND_SPOT);
               } else {
                  this.stopWithMessage(MSG_NO_BONE_MEAL);
               }
            } else if (this.isWithinReach(this.farmSpot)) {
               int var2 = mc.player.getInventory().getSelectedSlot();
               mc.player.getInventory().setSelectedSlot(var1);
               this.useItemOnBlock(this.farmSpot);
               mc.player.getInventory().setSelectedSlot(var2);
               this.actionDelayTicks = 0;
            }
         }
      }
   }

   private Vec3 isItemForTask(BlockPos var1, Direction var2) {
      return new Vec3(
         var1.getX() + FACE_BASE_X + var2.getStepX() * FACE_STEP_X,
         var1.getY() + FACE_BASE_Y + var2.getStepY() * FACE_STEP_Y,
         var1.getZ() + FACE_BASE_Z + var2.getStepZ() * FACE_STEP_Z
      );
   }

   private void closeContainerScreen() {
      mc.player.closeContainer();
   }

   private boolean isItemForTask(AbstractContainerMenu var1, int var2, ItemStack var3) {
      for (int var4 = 0; var4 < var2; var4++) {
         ItemStack var5 = var1.getSlot(var4).getItem();
         if (var5.isEmpty() || var5.is(var3.getItem()) && var5.getCount() < var5.getMaxStackSize()) {
            return true;
         }
      }

      return false;
   }

   private void isLogOrLeaves(AbstractContainerMenu var1, int var2) {
      if (this.actionCooldown.hasElapsed(UNLOAD_MOVE_COOLDOWN_MS)) {
         for (int var3 = var2; var3 < var1.slots.size(); var3++) {
            ItemStack var4 = var1.getSlot(var3).getItem();
            if (this.isUnloadableItem(var4) && this.isItemForTask(var1, var2, var4)) {
               mc.gameMode.handleContainerInput(var1.containerId, var3, 0, ContainerInput.QUICK_MOVE, mc.player);
               this.chestItemMoved = true;
               this.actionCooldown.reset();
               return;
            }
         }

         if (!this.chestItemMoved) {
            this.unloadCooldownActive = true;
            this.unloadCooldown.reset();
            ChatUtil.sendPrefixedMessage(MSG_APPLE_CHEST_FULL);
         }

         this.closeContainerScreen();
         this.beginChestReturn();
      }
   }

   private void stopWithMessage(String var1) {
      ChatUtil.sendPrefixedMessage(var1);
      if (this.baritone != null) {
         this.baritone.getPathingBehavior().cancelEverything();
      }

      this.resetFarmState();
      this.toggle();
   }

   private void tickLocateChest() {
      this.chestPos = this.findNearestChest(this.refillType);
      if (this.chestPos == null) {
         this.stopWithMessage("Не найден сундук «" + this.getRefillLabel(this.refillType) + "» в радиусе " + this.chestSearchRadius.get().intValue() + " бл.");
      } else if (this.isWithinReach(this.chestPos) && this.findBlockHit(this.chestPos) != null) {
         this.chestState = AppleFarmer.ChestTripPhase.ROTATING;
         this.interactionTimer.reset();
      } else {
         this.navigatingToOrigin = true;
         this.chestState = AppleFarmer.ChestTripPhase.GOING;
         this.pathRetryTimer.reset();
         this.navigationTimeout.reset();
      }
   }

   private AppleFarmer.ChestTask isItemForTask() {
      if (this.shouldUnload()) {
         return AppleFarmer.ChestTask.UNLOAD;
      } else if (this.findToolToRepair() != -1) {
         return AppleFarmer.ChestTask.REPAIR;
      } else if (this.treeState == AppleFarmer.FarmAction.FIND_SPOT && this.countItem(Items.BONE_MEAL) == 0) {
         return AppleFarmer.ChestTask.BONEMEAL;
      } else {
         return this.treeState == AppleFarmer.FarmAction.FIND_SPOT && this.countItem(Items.OAK_SAPLING) == 0
            ? AppleFarmer.ChestTask.SAPLING
            : AppleFarmer.ChestTask.NONE;
      }
   }

   private boolean hasBoneMaterial() {
      return this.countItem(Items.BONE) > 0 || this.countItem(Items.BONE_BLOCK) > 0;
   }

   private boolean selectExperienceBottle() {
      int var1 = this.findExperienceBottleSlot();
      if (var1 == -1) {
         return false;
      }

      if (var1 >= 36 && var1 <= 44) {
         mc.player.getInventory().setSelectedSlot(var1 - 36);
      } else {
         mc.gameMode
            .handleContainerInput(mc.player.inventoryMenu.containerId, var1, mc.player.getInventory().getSelectedSlot(), ContainerInput.SWAP, mc.player);
      }

      return true;
   }

   private int findEmptyInventorySlot() {
      for (int var1 = 9; var1 <= 44; var1++) {
         if (!mc.player.inventoryMenu.getSlot(var1).hasItem()) {
            return var1;
         }
      }

      return -1;
   }

   private BlockPos findNearestChest(AppleFarmer.ChestTask var1) {
      BlockPos var2 = this.originInitialized ? this.originPos : mc.player.blockPosition();
      int var3 = this.chestSearchRadius.get().intValue();
      BlockPos var4 = null;
      double var5 = MAX_CHEST_SEARCH_DISTANCE;

      for (BlockPos var8 : BlockPos.betweenClosed(var2.offset(-var3, -5, -var3), var2.offset(var3, 5, var3))) {
         if (this.isStorageBlock(var8) && this.isItemForTask(var8, var1)) {
            double var9 = mc.player.position().distanceTo(Vec3.atCenterOf(var8));
            if (var9 < var5) {
               var5 = var9;
               var4 = var8.immutable();
            }
         }
      }

      return var4;
   }

   private void tickRestoreOrientation() {
      if (this.originInitialized) {
         mc.player.setYRot(this.isItemForTask(this.direction));
         mc.player.setXRot(0.0F);
      }

      this.resetFarmState();
   }

   private boolean findBlockHit(BlockState var1) {
      return var1.is(Blocks.OAK_LOG);
   }

   private boolean shouldUnload() {
      if (this.unloadCooldownActive) {
         if (!this.unloadCooldown.hasElapsed(UNLOAD_RETRY_COOLDOWN_MS)) {
            return false;
         }

         this.unloadCooldownActive = false;
      }

      return this.countFreeSlots() <= this.unloadOnFreeSlots.get().intValue()
         && (this.countItem(Items.OAK_LOG) > 0 || this.countItem(Items.APPLE) > 0 || this.countItem(Items.STICK) > 0 || this.countItem(Items.OAK_SAPLING) > 64);
   }

   private int countBoneMealEquivalent() {
      return this.countItem(Items.BONE_MEAL) + this.countItem(Items.BONE) * 3 + this.countItem(Items.BONE_BLOCK) * 9;
   }

   private boolean isUnloadableItem(ItemStack var1) {
      return !var1.isEmpty()
         && (var1.is(Items.OAK_LOG) || var1.is(Items.APPLE) || var1.is(Items.STICK) || var1.is(Items.OAK_SAPLING) && this.countItem(Items.OAK_SAPLING) > 64);
   }

   private void refillHotbar() {
      for (int var1 = 0; var1 < 9; var1++) {
         ItemStack var2 = mc.player.getInventory().getItem(var1);
         if ((var2.is(Items.BONE_MEAL) || var2.is(Items.OAK_SAPLING)) && var2.getCount() < 64) {
            for (int var3 = 9; var3 < 36; var3++) {
               ItemStack var4 = mc.player.getInventory().getItem(var3);
               if (var4.is(var2.getItem()) && var4.getCount() > var2.getCount()) {
                  mc.gameMode.handleContainerInput(mc.player.inventoryMenu.containerId, var3, var1, ContainerInput.SWAP, mc.player);
                  this.hotbarRefillTicks = 0;
                  return;
               }
            }
         }
      }
   }

   private void tickBreakTree() {
      this.breakTargets.removeIf(var1x -> !this.isTreeBlock(var1x) || !this.isWithinReach(var1x));
      if (this.breakTargets.isEmpty()) {
         this.breakingPos = null;
         this.isItemForTask(AppleFarmer.FarmAction.PLACE);
      } else {
         BlockPos var1 = this.breakTargets.stream().filter(var1x -> this.findBlockHit(var1x) != null).findFirst().orElse(null);
         if (var1 == null) {
            this.breakingPos = null;
            this.isItemForTask(AppleFarmer.FarmAction.SCAN_TREE);
         } else {
            BlockHitResult var2 = this.findBlockHit(var1);
            boolean var3 = this.findBlockHit(mc.level.getBlockState(var1));
            this.selectAxeOrHoe(var3);
            Angle var4 = this.isItemForTask(var2.getLocation());
            this.getRotationManager().rotateTo(var4, BREAK_ROTATE_YAW_SPEED, BREAK_ROTATE_PITCH_SPEED, 2);
            if (!(new Angle(mc.player).lerpVector(var4) > BREAK_ANGLE_TOLERANCE)) {
               if (!var1.equals(this.breakingPos)) {
                  mc.gameMode.startDestroyBlock(var1, var2.getDirection());
                  this.breakingPos = var1;
               } else {
                  mc.gameMode.continueDestroyBlock(var1, var2.getDirection());
               }

               mc.player.swing(InteractionHand.MAIN_HAND);
            }
         }
      }
   }

   private Angle isItemForTask(Vec3 var1) {
      Vec3 var2 = mc.player.getEyePosition();
      double var3 = var1.x - var2.x;
      double var5 = var1.y - var2.y;
      double var7 = var1.z - var2.z;
      return new Angle((float)Math.toDegrees(Math.atan2(-var3, var7)), (float)(-Math.toDegrees(Math.atan2(var5, Math.hypot(var3, var7)))));
   }

   private int isItemForTask(AbstractContainerMenu var1, int var2, AppleFarmer.ChestTask var3) {
      for (int var4 = 0; var4 < var2; var4++) {
         if (this.isItemForTask(var1.getSlot(var4).getItem().getItem(), var3)) {
            return var4;
         }
      }

      return -1;
   }

   private void isItemForTask(AbstractContainerMenu var1, int var2) {
      if (this.actionCooldown.hasElapsed(REFILL_MOVE_COOLDOWN_MS)) {
         if (this.hasSufficientStock()) {
            this.finishChestInteraction();
         } else {
            int var3 = this.isItemForTask(var1, var2, this.refillType);
            if (var3 == -1) {
               if (this.chestItemMoved) {
                  this.finishChestInteraction();
               } else {
                  this.stopWithMessage("В сундуке «" + this.getRefillLabel(this.refillType) + "» нет нужных предметов");
               }
            } else {
               mc.gameMode.handleContainerInput(var1.containerId, var3, 0, ContainerInput.QUICK_MOVE, mc.player);
               this.chestItemMoved = true;
               this.actionCooldown.reset();
            }
         }
      }
   }

   private String getRefillLabel(AppleFarmer.ChestTask var1) {
      return switch (var1) {
         case REPAIR -> LABEL_EXPERIENCE;
         case BONEMEAL -> LABEL_BONES;
         case SAPLING, UNLOAD -> LABEL_APPLES;
         default -> "";
      };
   }

   private void restoreOffhandItem() {
      if (mc.player != null && this.savedHotbarSlot >= 0) {
         int var1 = mc.player.inventoryMenu.containerId;
         mc.gameMode.handleContainerInput(var1, 45, this.savedHotbarSlot, ContainerInput.SWAP, mc.player);
         mc.player.getInventory().setSelectedSlot(this.savedHotbarSlot);
         mc.player.setXRot(this.savedPitch);
         if (!mc.player.getOffhandItem().isEmpty()) {
            int var2 = this.findEmptyInventorySlot();
            if (var2 != -1) {
               mc.gameMode.handleContainerInput(var1, 45, 0, ContainerInput.PICKUP, mc.player);
               mc.gameMode.handleContainerInput(var1, var2, 0, ContainerInput.PICKUP, mc.player);
            }
         }

         this.flag = false;
         this.savedHotbarSlot = -1;
      } else {
         this.flag = false;
      }
   }

   private void determineFarmSpot() {
      if (!this.originInitialized) {
         this.originPos = mc.player.blockPosition();
         this.direction = mc.player.getDirection();
         this.originInitialized = true;
      }

      BlockPos var1 = this.originPos.relative(this.direction);
      BlockPos var2 = this.originPos.relative(this.direction, 2);
      if (this.isReplaceable(var1) && this.isReplaceable(var1.above())) {
         if (mc.level.getBlockState(var2).is(Blocks.OAK_SAPLING)) {
            this.farmSpot = var2;
            this.isItemForTask(AppleFarmer.FarmAction.BONEMEAL);
         } else if (this.isTreeBlock(var2)) {
            this.farmSpot = var2;
            this.isItemForTask(AppleFarmer.FarmAction.SCAN_TREE);
         } else if (this.isPlantableGround(var2.below()) && mc.level.getBlockState(var2).canBeReplaced()) {
            this.farmSpot = var2;
            this.isItemForTask(AppleFarmer.FarmAction.PLACE);
         } else {
            this.stopWithMessage(MSG_STAND_FACING_PLANT_SPOT);
         }
      } else {
         this.stopWithMessage(MSG_NEED_CLEAR_BLOCK);
      }
   }

   private int countItem(Item var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < 36; var3++) {
         ItemStack var4 = mc.player.getInventory().getItem(var3);
         if (var4.is(var1)) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   private void tickAimAtChest() {
      if (this.chestPos == null) {
         this.chestState = AppleFarmer.ChestTripPhase.FIND_CHEST;
      } else {
         Angle var1 = this.isItemForTask(this.isItemForTask(this.chestPos, Direction.UP));
         this.getRotationManager().rotateTo(var1, AIM_ROTATE_YAW_SPEED, AIM_ROTATE_PITCH_SPEED, 2);
         if (new Angle(mc.player).lerpVector(var1) <= AIM_ANGLE_TOLERANCE) {
            this.chestState = AppleFarmer.ChestTripPhase.OPENING;
            this.interactionTimer.reset();
         }
      }
   }

   private enum ChestTask {
      NONE,
      REPAIR,
      BONEMEAL,
      SAPLING,
      UNLOAD;
   }

   private enum ChestTripPhase {
      FIND_CHEST,
      GOING,
      ROTATING,
      OPENING,
      WAIT_GUI,
      CRAFTING,
      REPAIRING,
      RETURNING,
      FACING;
   }

   private enum FarmAction {
      FIND_SPOT,
      PLACE,
      BONEMEAL,
      SCAN_TREE,
      BREAKING;
   }
}
