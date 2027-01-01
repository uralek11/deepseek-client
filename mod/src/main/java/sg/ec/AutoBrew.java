package sg.ec;

import baritone.api.BaritoneAPI;
import baritone.api.pathing.goals.GoalGetToBlock;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.IntFunction;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.protocol.game.ClientboundLevelEventPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.BrewingStandMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BrewingStandBlockEntity;
import net.minecraft.world.level.block.entity.SignBlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;

public class AutoBrew extends Module {
   private static final String MSG_INVENTORY_FULL_MAKE_ROOM = "AutoBrew: инвентарь забит, освобождаю место перед %s";
   private static final String MSG_REACHED_CHEST_AIMING = "AutoBrew: дошел до сундука, навожусь";
   private static final double MAX_CHEST_ANGLE_DELTA = 4.0;
   private static final String MSG_HEADING_TO_CHEST = "AutoBrew: иду к сундуку %s";
   private final Set<BlockPos> expectedBrewStands;
   private static final String MSG_INGREDIENT_NOT_NEEDED = "AutoBrew: для этапа %s ресурс %s не нужен";
   private static final String MSG_RESOURCE_EXHAUSTED = "AutoBrew: ресурс %s закончился, завершаю текущий проход";
   private static final String MSG_WAITING_STAGE_END = "AutoBrew: жду окончания стадии %s";
   private static final String MSG_FUEL_INSERT_FAILED = "AutoBrew: не смог положить blaze powder в слот топлива";
   private static final String MSG_EXTRAS_STORED_HEADING = "AutoBrew: убрал лишние ресурсы, иду за %s";
   private static final String MSG_NO_ACTIVE_STANDS = "AutoBrew: нет активных зельеварок для ожидания стадии %s";
   private static final String MSG_RETURN_FAILED = "AutoBrew: не смог вернуть %s, проверь место в сундуке";
   private static final int STAND_SLOT_COUNT = 5;
   private static final String MSG_HEADING_TO_STAND = "AutoBrew: иду к зельеварке %s";
   private static final String MSG_OPENING_STAND = "AutoBrew: открываю зельеварку %s";
   private static final String MSG_STAGE_DONE_RECALC = "AutoBrew: стадия завершена, пересчитываю %s";
   private static final String MODULE_DESCRIPTION = "Авто варка зелий через сундук и зельеварки";
   private static final String MSG_BLAZE_POWDER_MISSING = "AutoBrew: не хватает blaze powder для разряженных зельеварок";
   private static final String MODE_SPEED = "Скорка";
   private static final String MSG_NO_STANDS_NEARBY = "AutoBrew: рядом не найдено зельеварок";
   private static final float CHEST_ROTATION_SPEED = 180.0F;
   private static final double MAX_STAND_ANGLE_DELTA = 4.0;
   private BlockPos openedChestPos;
   private static final int SCAN_INTERVAL_TICKS = 20;
   private static final String MSG_INVENTORY_FULL_JUNK = "AutoBrew: инвентарь забит посторонними предметами, освободи место для %s";
   private AutoBrew.BrewTravelState brewState;
   private BlockPos bottleChestPos;
   private static final String MSG_PREP_FOUND_TAKE_BOTTLES = "AutoBrew: подготовка найдена, сначала беру бутылки";
   private BlockPos ingredientChestPos;
   private static final String MSG_ITEM_MISSING_FOR_STAGE = "AutoBrew: предмет не найден: %s (нужно %s)";
   private static final String MODE_INVISIBILITY = "Невидимость";
   private static final String MSG_NO_STANDS_FOUND = "AutoBrew: рядом не найдено зельеварок";
   private final List<BlockPos> bottledStands;
   private int ingredientIndex;
   private static final String MSG_ALL_STAGES_DONE = "AutoBrew: все этапы для %s завершены";
   private final List<BlockPos> brewingStands;
   private static final String MSG_NOT_ENOUGH_FOR_STANDS = "AutoBrew: не хватает %s для загрузки зельеварок";
   private static final String MODE_STRENGTH = "Силка";
   private static final String MSG_NO_BOTTLED_STANDS = "AutoBrew: нет зельеварок с бутылками для варки";
   private static final String BOTTLE_PATTERN = "бутыл";
   private final List<BlockPos> targetStands;
   private static final String MSG_STAND_READY_HEARD = "AutoBrew: услышал готовность зельеварки %s (%s/%s)";
   private int actionCooldown;
   private static final String MSG_STORING_EXTRAS = "AutoBrew: складываю лишние предметы обратно в сундук";
   private static final String BOTTLE_SIGN_LABEL = "бутыл";
   private static final int FUEL_SLOT = 4;
   private static final String MSG_OPENING_CHEST = "AutoBrew: пытаюсь открыть сундук";
   private static final String SETTING_POTION = "Зелье";
   private int brewWaitTimer;
   private static final String MSG_WAITING_BREW_SOUND = "AutoBrew: жду звук завершения варки у всех зельеварок (%s)";
   private static final String MSG_FOUND_STANDS_FOR_STAGE = "AutoBrew: найдено подходящих зельеварок для %s: %s";
   private static final String INGREDIENTS = "ингредиенты";
   private static final float YAW_OFFSET_DEGREES = 90.0F;
   private int interactCooldown;
   private static final String MODULE_NAME = "Auto Brew";
   private static final double DEGREES_PER_RADIAN = 180.0 / Math.PI;
   private static final double MAX_SEARCH_DISTANCE = Double.MAX_VALUE;
   private static final float STAND_ROTATION_SPEED = 180.0F;
   private final List<BlockPos> activeStands;
   private BlockPos targetStandPos;
   private static final String DEFAULT_MODE_STRENGTH = "Силка";
   private static final String MSG_STAGE_SUMMARY = "AutoBrew: этап %s, целей %s, нужно %s %s";
   private static final String MSG_CHEST_FOUND = "AutoBrew: найден сундук %s";
   private static final String MSG_TOOK_ITEMS = "AutoBrew: взял %s x%s для этапа %s";
   private static final double RADIANS_TO_DEGREES = 180.0 / Math.PI;
   private static final String MSG_STANDS_FOUND = "AutoBrew: найдено зельеварок %s";
   private static final String INGREDIENT_SIGN_LABEL = "ингредиенты";
   private int chestActionCooldown;
   private AutoBrew.BrewTask stage;
   private final Set<BlockPos> signaledStands;
   private static final String MSG_RETURNED_ITEMS = "AutoBrew: вернул обратно %s x%s";
   private static final double CHEST_ARRIVAL_DISTANCE = 2.5;
   private static final String MSG_WRONG_CHEST = "AutoBrew: открыт не тот сундук, иду к нужному для %s";
   private static final double STAND_ARRIVAL_DISTANCE = 2.5;
   private final ModeSetting potion;
   private static final String MSG_WAITING_SIGN_CHESTS = "AutoBrew: жду сундуки с табличками ингредиенты и бутыл";
   private final List<BlockPos> standsNeedingFuel;
   private static final String MSG_INGREDIENT_INSERT_FAILED = "AutoBrew: не смог положить %s в слот ингредиента";
   private boolean pathing;

   private BlockHitResult raycastBlock(BlockPos var1) {
      Vec3 var2 = mc.player.getEyePosition(1.0F);
      Vec3 var3 = Vec3.atCenterOf(var1);
      ClipContext var4 = new ClipContext(var2, var3, Block.OUTLINE, Fluid.NONE, mc.player);
      return mc.level.clip(var4);
   }

   private int countEmptyBottleSlots(IntFunction<ItemStack> var1) {
      int var2 = 0;

      for (int var3 = 0; var3 < 3; var3++) {
         if (var1.apply(var3).isEmpty()) {
            var2++;
         }
      }

      return var2;
   }

   private List<BlockPos> getFuelledBottleStands() {
      List<BlockPos> var1 = new ArrayList<>();

      for (BlockPos var3 : this.bottledStands) {
         if (!this.standsNeedingFuel.contains(var3)) {
            var1.add(var3.immutable());
         }
      }

      return var1;
   }

   private void addIfAbsent(Collection<BlockPos> var1, BlockPos var2) {
      if (var2 != null && !var1.contains(var2)) {
         var1.add(var2.immutable());
      }
   }

   private BlockPos findNearestTargetStand() {
      BlockPos var1 = mc.player.blockPosition();
      return this.targetStands
         .stream()
         .filter(this::isBrewingStandBlock)
         .min(Comparator.comparingDouble(var1x -> var1x.distSqr(var1)))
         .<BlockPos>map(BlockPos::immutable)
         .orElse(null);
   }

   private int computeRequiredAmount(Item var1) {
      List<BlockPos> var2 = this.findStandsForItem(var1);

      int var3 = switch (this.stage) {
         case TAKE_BOTTLES -> this.addIfAbsent(var2);
         default -> 0;
         case TAKE_BLAZE_POWDER, TAKE_NETHER_WART, TAKEGLOWSTONE -> var2.size();
      };
      ChatUtil.sendPrefixedMessage(MSG_STAGE_SUMMARY, this.stage, var2.size(), var3, new ItemStack(var1).getHoverName().getString());
      return var3;
   }

   private List<BlockPos> getUnfuelledStands() {
      List<BlockPos> var1 = new ArrayList<>();

      for (BlockPos var3 : this.standsNeedingFuel) {
         BrewingStandBlockEntity var4 = this.getBrewingStandAt(var3);
         if (var4 != null && var4.getItem(4).isEmpty()) {
            var1.add(var3.immutable());
         }
      }

      return var1;
   }

   private List<BlockPos> getStandsReadyForIngredient() {
      List<BlockPos> var1 = new ArrayList<>();

      for (BlockPos var3 : this.getActiveStands()) {
         BrewingStandBlockEntity var4 = this.getBrewingStandAt(var3);
         if (var4 != null && this.raycastBlock(var4)) {
            var1.add(var3.immutable());
         }
      }

      return var1;
   }

   private boolean canAcceptPotion(BrewingStandBlockEntity var1) {
      return var1.getItem(3).isEmpty() && this.hasPotions(var1);
   }

   private void recordStandState(BrewingStandMenu var1) {
      if (this.menuHasPotions(var1)) {
         this.addIfAbsent(this.bottledStands, this.targetStandPos);
         if (this.computeRequiredAmount(var1)) {
            this.addIfAbsent(this.standsNeedingFuel, this.targetStandPos);
         }
      }
   }

   public AutoBrew() {
      super(MODULE_NAME, MODULE_DESCRIPTION, Category.Player);
      this.potion = new ModeSetting(SETTING_POTION, DEFAULT_MODE_STRENGTH, MODE_STRENGTH, MODE_SPEED, MODE_INVISIBILITY);
      this.brewingStands = new ArrayList<>();
      this.targetStands = new ArrayList<>();
      this.bottledStands = new ArrayList<>();
      this.activeStands = new ArrayList<>();
      this.standsNeedingFuel = new ArrayList<>();
      this.expectedBrewStands = new LinkedHashSet<>();
      this.signaledStands = new LinkedHashSet<>();
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::isBrewingStandBlock);
      this.addSettings(this.potion);
   }

   private void resetState() {
      this.ingredientChestPos = null;
      this.bottleChestPos = null;
      this.targetStandPos = null;
      this.openedChestPos = null;
      this.pathing = false;
      this.actionCooldown = 0;
      this.interactCooldown = 0;
      this.chestActionCooldown = 0;
      this.brewWaitTimer = 0;
      this.ingredientIndex = 0;
      this.brewingStands.clear();
      this.targetStands.clear();
      this.bottledStands.clear();
      this.activeStands.clear();
      this.standsNeedingFuel.clear();
      this.expectedBrewStands.clear();
      this.signaledStands.clear();
      this.brewState = AutoBrew.BrewTravelState.PATHING_TO_CHEST;
      this.stage = AutoBrew.BrewTask.FIND_STANDS_AND_CHESTS;
   }

   private boolean awaitsIngredient(BrewingStandBlockEntity var1) {
      return !var1.getItem(3).isEmpty() ? false : this.menuHasAwkwardPotions(var1);
   }

   private boolean hasPotions(BrewingStandBlockEntity var1) {
      return this.addIfAbsent(var1::getItem, false);
   }

   private List<BlockPos> getStandsForIngredient() {
      List<BlockPos> var1 = this.getStandsReadyForIngredient();
      if (!var1.isEmpty()) {
         return var1;
      }

      Item var2 = this.getNextIngredient();
      return var2 == null ? var1 : this.getActiveStands();
   }

   private void advanceAfterBrew() {
      switch (this.stage) {
         case LOAD_BOTTLES_AND_SCAN_STANDS:
            this.addIfAbsent(AutoBrew.BrewTask.RETURN_BOTTLES);
            break;
         case RETURN_BOTTLES:
         case TAKE_BLAZE_POWDER:
         case RETURN_BLAZE_POWDER:
         case TAKE_NETHER_WART:
         case RETURN_NETHER_WART:
         case TAKEGLOWSTONE:
         default:
            this.addIfAbsent(AutoBrew.BrewTask.FINISH);
            break;
         case FUEL_EMPTY_STANDS:
            this.addIfAbsent(AutoBrew.BrewTask.RETURN_BLAZE_POWDER);
            break;
         case LOAD_NETHER_WART:
            this.addIfAbsent(AutoBrew.BrewTask.RETURN_NETHER_WART);
            break;
         case LOAD_GLOWSTONE:
            this.addIfAbsent(AutoBrew.BrewTask.RETURN_GLOWSTONE);
      }
   }

   private boolean addIfAbsent(SignBlockEntity var1, String var2) {
      for (int var3 = 0; var3 < 4; var3++) {
         if (this.isKnownStand(var1.getFrontText().getMessage(var3, false).getString()).contains(var2)) {
            return true;
         }

         if (this.isKnownStand(var1.getBackText().getMessage(var3, false).getString()).contains(var2)) {
            return true;
         }
      }

      return false;
   }

   private List<BlockPos> findStandsForItem(Item var1) {
      List<BlockPos> var2 = switch (this.stage) {
         case TAKE_BOTTLES -> this.getStandsWithFreeBottleSlots();
         default -> new ArrayList();
         case TAKE_BLAZE_POWDER -> this.getUnfuelledStands();
         case TAKE_NETHER_WART -> this.getFuelledBottleStands();
         case TAKEGLOWSTONE -> this.getStandsForIngredient();
      };
      ChatUtil.sendPrefixedMessage(MSG_FOUND_STANDS_FOR_STAGE, new ItemStack(var1).getHoverName().getString(), var2.size());
      return var2;
   }

   private void tickInitialScan() {
      if (this.actionCooldown-- <= 0) {
         this.actionCooldown = 20;
         this.scanBrewingStands();
         this.locateSignChests();
         if (this.brewingStands.isEmpty()) {
            ChatUtil.sendPrefixedMessage(MSG_NO_STANDS_FOUND);
         } else if (this.ingredientChestPos != null && this.bottleChestPos != null) {
            this.addIfAbsent(AutoBrew.BrewTask.TAKE_BOTTLES);
            ChatUtil.sendPrefixedMessage(MSG_PREP_FOUND_TAKE_BOTTLES);
         } else {
            ChatUtil.sendPrefixedMessage(MSG_WAITING_SIGN_CHESTS);
         }
      }
   }

   private boolean areStandsReadyForStage() {
      for (BlockPos var3 : this.activeStands.isEmpty() ? this.bottledStands : this.activeStands) {
         if (mc.level.hasChunkAt(var3) && mc.level.getBlockEntity(var3) instanceof BrewingStandBlockEntity var5) {
            if (this.ingredientIndex == 0 && !this.awaitsIngredient(var5)) {
               return false;
            }

            if (this.ingredientIndex > 0 && !var5.getItem(3).isEmpty()) {
               return false;
            }
         }
      }

      return true;
   }

   private boolean menuHasAwkwardPotions(BrewingStandMenu var1) {
      return this.addIfAbsent(var1x -> var1.getSlot(var1x).getItem(), true);
   }

   private void depositBottles(BrewingStandMenu var1) {
      if (!this.menuHasEmptyBottleSlot(var1)) {
         this.recordStandState(var1);
         this.finishStandTask();
      } else {
         int var2 = this.findMenuSlotWithItem(var1, Items.POTION);
         if (var2 == -1) {
            this.recordStandState(var1);
            this.finishStandTask();
         } else {
            mc.gameMode.handleContainerInput(var1.containerId, var2, 0, ContainerInput.QUICK_MOVE, mc.player);
            this.chestActionCooldown = 4;
            if (!this.menuHasEmptyBottleSlot(var1)) {
               this.recordStandState(var1);
               this.finishStandTask();
            }
         }
      }
   }

   private int addIfAbsent(List<BlockPos> var1) {
      int var2 = 0;

      for (BlockPos var4 : var1) {
         BrewingStandBlockEntity var5 = this.getBrewingStandAt(var4);
         if (var5 != null) {
            var2 += this.countFreeBottleSlots(var5);
         }
      }

      return var2;
   }

   private boolean menuHasEmptyBottleSlot(BrewingStandMenu var1) {
      return this.countEmptyBottleSlots(var1x -> var1.getSlot(var1x).getItem()) > 0;
   }

   private boolean hasExtraIngredients(Item var1) {
      Inventory var2 = mc.player.getInventory();

      for (int var3 = 0; var3 <= 40; var3++) {
         ItemStack var4 = var2.getItem(var3);
         if (!var4.isEmpty()) {
            Item var5 = var4.getItem();
            if (var5 != var1 && this.awaitsIngredient(var5) && var5 != Items.POTION) {
               return true;
            }
         }
      }

      return false;
   }

   private boolean haveAllStandsSignaled() {
      return !this.expectedBrewStands.isEmpty() && this.signaledStands.size() >= this.expectedBrewStands.size();
   }

   private void addIfAbsent(AutoBrew.BrewTask var1) {
      this.stage = var1;
      this.targetStandPos = null;
      this.pathing = false;
      this.interactCooldown = 0;
      if (var1 != AutoBrew.BrewTask.FIND_STANDS_AND_CHESTS && var1 != AutoBrew.BrewTask.FINISH) {
         this.brewState = AutoBrew.BrewTravelState.PATHING_TO_CHEST;
      }
   }

   private BlockPos addIfAbsent(String var1) {
      BlockPos var2 = mc.player.blockPosition();
      BlockPos var3 = null;
      double var4 = MAX_SEARCH_DISTANCE;

      for (BlockPos var7 : BlockPos.betweenClosed(var2.offset(-32, -32, -32), var2.offset(32, 32, 32))) {
         if (mc.level.hasChunkAt(var7) && mc.level.getBlockEntity(var7) instanceof SignBlockEntity var9 && this.addIfAbsent(var9, var1)) {
            for (Direction var13 : Direction.values()) {
               BlockPos var14 = var7.relative(var13);
               if (this.isChest(var14)) {
                  double var15 = var14.distSqr(var2);
                  if (var15 < var4) {
                     var4 = var15;
                     var3 = var14.immutable();
                  }
               }
            }
         }
      }

      if (var3 != null) {
         ChatUtil.sendPrefixedMessage(MSG_CHEST_FOUND, var3);
      }

      return var3;
   }

   private boolean hasIngredientLoaded(BlockPos var1) {
      if (!mc.level.hasChunkAt(var1)) {
         return false;
      } else {
         return mc.level.getBlockEntity(var1) instanceof BrewingStandBlockEntity var3 ? !var3.getItem(3).isEmpty() : false;
      }
   }

   private void loadIngredient(BrewingStandMenu var1, Item var2) {
      if (this.stage == AutoBrew.BrewTask.LOAD_NETHER_WART && !this.canLoadIngredient(var1)) {
         this.closeContainer();
         this.startBrewWait();
      } else if (this.stage == AutoBrew.BrewTask.LOAD_GLOWSTONE && !this.awaitsIngredient(var1)) {
         this.closeContainer();
         this.startBrewWait();
      } else {
         ItemStack var3 = var1.getSlot(3).getItem();
         if (!var3.isEmpty()) {
            if (var3.is(var2)) {
               this.addIfAbsent(this.activeStands, this.targetStandPos);
            }

            this.finishStandTask();
         } else {
            int var4 = this.findMenuSlotWithItem(var1, var2);
            if (var4 == -1) {
               ChatUtil.sendPrefixedMessage(MSG_NOT_ENOUGH_FOR_STANDS, new ItemStack(var2).getHoverName().getString());
               this.closeContainer();
               this.toggle();
            } else if (!this.addIfAbsent(var1, var4, 3)) {
               ChatUtil.sendPrefixedMessage(MSG_INGREDIENT_INSERT_FAILED, new ItemStack(var2).getHoverName().getString());
               this.closeContainer();
               this.toggle();
            } else {
               this.chestActionCooldown = 4;
               if (!var1.getSlot(3).getItem().isEmpty()) {
                  if (var1.getSlot(3).getItem().is(var2)) {
                     this.addIfAbsent(this.activeStands, this.targetStandPos);
                  }

                  this.finishStandTask();
               }
            }
         }
      }
   }

   private void tickBrewingMenu(BrewingStandMenu var1) {
      if (this.targetStandPos == null) {
         this.closeContainer();
         this.brewState = AutoBrew.BrewTravelState.PATHING_TO_BREWING;
      } else {
         Item var2 = this.getStageItem();
         if (var2 == null) {
            this.closeContainer();
            this.toggle();
         } else {
            switch (this.stage) {
               case LOAD_BOTTLES_AND_SCAN_STANDS:
                  this.depositBottles(var1);
                  break;
               case RETURN_BOTTLES:
               case TAKE_BLAZE_POWDER:
               case RETURN_BLAZE_POWDER:
               case TAKE_NETHER_WART:
               case RETURN_NETHER_WART:
               case TAKEGLOWSTONE:
               default:
                  this.closeContainer();
                  this.brewState = AutoBrew.BrewTravelState.PATHING_TO_CHEST;
                  break;
               case FUEL_EMPTY_STANDS:
                  this.addIfAbsent(var1, this.computeRequiredAmount(var1));
                  break;
               case LOAD_NETHER_WART:
               case LOAD_GLOWSTONE:
                  this.loadIngredient(var1, var2);
            }
         }
      }
   }

   private BlockPos findSourceChest(Item var1) {
      boolean var2 = this.hasExtraIngredients(var1);
      if (var2 && this.ingredientChestPos != null) {
         return this.ingredientChestPos;
      }

      boolean var3 = this.hasPotions(var1);
      return var3 && this.bottleChestPos != null ? this.bottleChestPos : null;
   }

   private List<BlockPos> getStandsWithFreeBottleSlots() {
      List<BlockPos> var1 = new ArrayList<>();

      for (BlockPos var3 : this.brewingStands) {
         BrewingStandBlockEntity var4 = this.getBrewingStandAt(var3);
         if (var4 != null && this.countFreeBottleSlots(var4) > 0) {
            var1.add(var3.immutable());
         }
      }

      return var1;
   }

   private void tickBrewWait() {
      if (this.brewWaitTimer-- <= 0) {
         if (this.expectedBrewStands.isEmpty() && this.signaledStands.isEmpty()) {
            this.collectExpectedBrewStands();
            if (!this.expectedBrewStands.isEmpty()) {
               ChatUtil.sendPrefixedMessage(MSG_WAITING_BREW_SOUND, this.expectedBrewStands.size());
            }
         }

         if (!this.areStandsReadyForStage() && !this.haveAllStandsSignaled()) {
            this.brewWaitTimer = 20;
         } else {
            this.expectedBrewStands.clear();
            this.signaledStands.clear();
            this.ingredientIndex++;
            if (this.getCurrentIngredient() == null) {
               this.addIfAbsent(AutoBrew.BrewTask.FINISH);
            } else {
               ChatUtil.sendPrefixedMessage(MSG_STAGE_DONE_RECALC, new ItemStack(this.getCurrentIngredient()).getHoverName().getString());
               if (this.menuHasAwkwardPotions(this.getCurrentIngredient()) > 0) {
                  this.addIfAbsent(AutoBrew.BrewTask.LOAD_GLOWSTONE, this.getActiveStands());
               } else {
                  this.addIfAbsent(AutoBrew.BrewTask.TAKEGLOWSTONE);
               }
            }
         }
      }
   }

   private boolean raycastBlock(BrewingStandBlockEntity var1) {
      return var1.getItem(3).isEmpty() && this.areBottlesReadyForStage(var1::getItem);
   }

   private BlockPos awaitsIngredient() {
      Item var1 = this.getStageItem();
      if (this.stage == AutoBrew.BrewTask.TAKE_BOTTLES
         || this.stage == AutoBrew.BrewTask.TAKE_BLAZE_POWDER
         || this.stage == AutoBrew.BrewTask.TAKE_NETHER_WART
         || this.stage == AutoBrew.BrewTask.TAKEGLOWSTONE) {
         BlockPos var2 = this.findSourceChest(var1);
         if (var2 != null) {
            return var2;
         }
      }

      return this.getFallbackChest(var1);
   }

   private void closeContainer() {
      mc.getConnection().send(new ServerboundContainerClosePacket(mc.player.containerMenu.containerId));
      mc.player.closeContainer();
      this.openedChestPos = null;
   }

   private boolean awaitsIngredient(BrewingStandMenu var1) {
      return var1.getBrewingTicks() <= 0 && var1.getSlot(3).getItem().isEmpty() && this.areBottlesReadyForStage(var1x -> var1.getSlot(var1x).getItem());
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.level != null && mc.gameMode != null) {
         if (this.stage == AutoBrew.BrewTask.FIND_STANDS_AND_CHESTS) {
            this.tickInitialScan();
         } else if (this.stage == AutoBrew.BrewTask.FINISH) {
            ChatUtil.sendPrefixedMessage(MSG_ALL_STAGES_DONE, this.potion.get());
            this.toggle();
         } else if (mc.gui.screen() instanceof AbstractContainerScreen && mc.player.containerMenu instanceof ChestMenu var2_2) {
            this.brewState = AutoBrew.BrewTravelState.LOOTING_CHEST;
            this.tickChestInteraction(var2_2);
         } else if (mc.gui.screen() instanceof AbstractContainerScreen && mc.player.containerMenu instanceof BrewingStandMenu var2) {
            this.brewState = AutoBrew.BrewTravelState.HANDLING_BREWING;
            this.tickBrewingMenu(var2);
         } else if (this.brewState == AutoBrew.BrewTravelState.PATHING_TO_BREWING || this.brewState == AutoBrew.BrewTravelState.OPENING_BREWING) {
            this.tickTravelToBrewing();
         } else if (this.brewState == AutoBrew.BrewTravelState.WAITING_FOR_BREW) {
            this.tickBrewWait();
         } else {
            this.tickTravelToChest();
         }
      }
   }

   private void addIfAbsent(BrewingStandMenu var1, boolean var2) {
      if (!var2) {
         this.standsNeedingFuel.remove(this.targetStandPos);
         this.finishStandTask();
      } else {
         int var3 = this.findMenuSlotWithItem(var1, Items.BLAZE_POWDER);
         if (var3 == -1) {
            ChatUtil.sendPrefixedMessage(MSG_BLAZE_POWDER_MISSING);
            this.closeContainer();
            this.toggle();
         } else if (!this.addIfAbsent(var1, var3, 4)) {
            ChatUtil.sendPrefixedMessage(MSG_FUEL_INSERT_FAILED);
            this.closeContainer();
            this.toggle();
         } else {
            this.chestActionCooldown = 4;
            if (var1.getFuel() > 0 || !var1.getSlot(4).getItem().isEmpty()) {
               this.standsNeedingFuel.remove(this.targetStandPos);
               this.finishStandTask();
            }
         }
      }
   }

   private void tickTravelToBrewing() {
      Item var1 = this.getStageItem();
      if (var1 == null) {
         this.toggle();
      } else if ((
            this.stage == AutoBrew.BrewTask.LOAD_BOTTLES_AND_SCAN_STANDS
               || this.stage == AutoBrew.BrewTask.FUEL_EMPTY_STANDS
               || this.stage == AutoBrew.BrewTask.LOAD_NETHER_WART
               || this.stage == AutoBrew.BrewTask.LOAD_GLOWSTONE
         )
         && this.menuHasAwkwardPotions(var1) <= 0) {
         ChatUtil.sendPrefixedMessage(MSG_RESOURCE_EXHAUSTED, new ItemStack(var1).getHoverName().getString());
         this.targetStands.clear();
         this.advanceAfterBrew();
      } else if (this.targetStands.isEmpty()) {
         this.advanceAfterBrew();
      } else {
         if (this.targetStandPos == null || !this.isBrewingStandBlock(this.targetStandPos) || !this.targetStands.contains(this.targetStandPos)) {
            this.targetStandPos = this.findNearestTargetStand();
            this.interactCooldown = 0;
            this.pathing = false;
            if (this.targetStandPos == null) {
               this.targetStands.clear();
               return;
            }
         }

         if (!this.pathing) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalGetToBlock(this.targetStandPos));
            ChatUtil.sendPrefixedMessage(MSG_HEADING_TO_STAND, this.targetStandPos);
            this.pathing = true;
         }

         if (mc.player.blockPosition().closerThan(this.targetStandPos, STAND_ARRIVAL_DISTANCE)) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
            this.brewState = AutoBrew.BrewTravelState.OPENING_BREWING;
            this.pathing = false;
         }

         if (this.brewState == AutoBrew.BrewTravelState.OPENING_BREWING) {
            Angle var2 = this.calculateAngleTo(this.targetStandPos);
            this.getRotationManager().rotateTo(var2, STAND_ROTATION_SPEED, 5);
            if (new Angle(mc.player).lerpVector(var2) > MAX_STAND_ANGLE_DELTA) {
               return;
            }

            if (this.interactCooldown-- > 0) {
               return;
            }

            this.interactCooldown = 5;
            if (this.interactBlock(this.targetStandPos)) {
               ChatUtil.sendPrefixedMessage(MSG_OPENING_STAND, this.targetStandPos);
            }
         }
      }
   }

   private boolean addIfAbsent(BrewingStandMenu var1, int var2, int var3) {
      Slot var4 = var1.getSlot(var2);
      Slot var5 = var1.getSlot(var3);
      if (var4 != null && var5 != null && var4.hasItem()) {
         int var6 = var4.getItem().getCount();
         int var7 = var5.hasItem() ? var5.getItem().getCount() : 0;
         mc.gameMode.handleContainerInput(var1.containerId, var2, 0, ContainerInput.PICKUP, mc.player);
         if (mc.player.containerMenu.getCarried().isEmpty()) {
            return false;
         }

         mc.gameMode.handleContainerInput(var1.containerId, var3, 1, ContainerInput.PICKUP, mc.player);
         boolean var8 = false;
         Slot var9 = var1.getSlot(var2);
         Slot var10 = var1.getSlot(var3);
         if (var10 != null && var10.hasItem()) {
            int var11 = var10.getItem().getCount();
            var8 = var11 > var7;
         }

         if (!var8 && var9 != null && var9.hasItem()) {
            var8 = var9.getItem().getCount() < var6;
         }

         if (!var8 && var9 != null && var9.getItem().isEmpty()) {
            var8 = var6 == 1;
         }

         if (!mc.player.containerMenu.getCarried().isEmpty()) {
            mc.gameMode.handleContainerInput(var1.containerId, var2, 0, ContainerInput.PICKUP, mc.player);
         }

         return var8;
      } else {
         return false;
      }
   }

   private void tickTravelToChest() {
      BlockPos var1 = this.awaitsIngredient();
      if (var1 == null || !this.isChest(var1)) {
         if (this.actionCooldown-- > 0) {
            return;
         }

         this.actionCooldown = 20;
         this.locateSignChests();
         this.pathing = false;
         var1 = this.awaitsIngredient();
         if (var1 == null) {
            return;
         }
      }

      if (this.brewState == AutoBrew.BrewTravelState.PATHING_TO_CHEST) {
         if (!this.pathing) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getCustomGoalProcess().setGoalAndPath(new GoalGetToBlock(var1));
            ChatUtil.sendPrefixedMessage(MSG_HEADING_TO_CHEST, var1);
            this.pathing = true;
         }

         if (mc.player.blockPosition().closerThan(var1, CHEST_ARRIVAL_DISTANCE)) {
            BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
            this.brewState = AutoBrew.BrewTravelState.OPENING_CHEST;
            this.pathing = false;
            this.interactCooldown = 0;
            ChatUtil.sendPrefixedMessage(MSG_REACHED_CHEST_AIMING);
         }
      } else {
         if (this.brewState == AutoBrew.BrewTravelState.OPENING_CHEST) {
            Angle var2 = this.calculateAngleTo(var1);
            this.getRotationManager().rotateTo(var2, CHEST_ROTATION_SPEED, 5);
            if (new Angle(mc.player).lerpVector(var2) > MAX_CHEST_ANGLE_DELTA) {
               return;
            }

            if (this.interactCooldown-- > 0) {
               return;
            }

            this.interactCooldown = 5;
            if (this.interactBlock(var1)) {
               this.openedChestPos = var1.immutable();
               ChatUtil.sendPrefixedMessage(MSG_OPENING_CHEST);
            }
         }
      }
   }

   private void advanceAfterChest() {
      switch (this.stage) {
         case TAKE_BOTTLES:
            this.addIfAbsent(AutoBrew.BrewTask.LOAD_BOTTLES_AND_SCAN_STANDS, this.getStandsWithFreeBottleSlots());
            break;
         case LOAD_BOTTLES_AND_SCAN_STANDS:
         case RETURN_BOTTLES:
         case FUEL_EMPTY_STANDS:
         case RETURN_BLAZE_POWDER:
         case LOAD_NETHER_WART:
         case RETURN_NETHER_WART:
         default:
            this.addIfAbsent(AutoBrew.BrewTask.FINISH);
            break;
         case TAKE_BLAZE_POWDER:
            this.addIfAbsent(AutoBrew.BrewTask.FUEL_EMPTY_STANDS, this.getUnfuelledStands());
            break;
         case TAKE_NETHER_WART:
            this.addIfAbsent(AutoBrew.BrewTask.LOAD_NETHER_WART, this.getFuelledBottleStands());
            break;
         case TAKEGLOWSTONE:
            this.startBrewWait();
      }
   }

   private int countFreeBottleSlots(BrewingStandBlockEntity var1) {
      return this.countEmptyBottleSlots(var1::getItem);
   }

   private Item getNextIngredient() {
      Item[] var1 = this.getStageIngredients();
      int var2 = this.ingredientIndex + 1;
      return var2 >= 0 && var2 < var1.length ? var1[var2] : null;
   }

   private void tickChestInteraction(ChestMenu var1) {
      if (this.chestActionCooldown-- <= 0) {
         Item var2 = this.getStageItem();
         if (var2 == null) {
            this.closeContainer();
            this.addIfAbsent(AutoBrew.BrewTask.FINISH);
         } else if (this.stage != AutoBrew.BrewTask.RETURN_BOTTLES
            && this.stage != AutoBrew.BrewTask.RETURN_BLAZE_POWDER
            && this.stage != AutoBrew.BrewTask.RETURN_NETHER_WART
            && this.stage != AutoBrew.BrewTask.RETURN_GLOWSTONE) {
            BlockPos var3 = this.findSourceChest(var2);
            if (var3 == null || this.openedChestPos == null || !this.openedChestPos.equals(var3)) {
               BlockPos var4 = this.getFallbackChest(var2);
               if (var4 != null && this.openedChestPos != null && !this.openedChestPos.equals(var4)) {
                  this.closeContainer();
                  this.pathing = false;
                  this.interactCooldown = 0;
                  this.brewState = AutoBrew.BrewTravelState.PATHING_TO_CHEST;
                  ChatUtil.sendPrefixedMessage(MSG_WRONG_CHEST, new ItemStack(var2).getHoverName().getString());
               } else {
                  int var5 = this.computeRequiredAmount(var2);
                  if (var5 <= 0) {
                     ChatUtil.sendPrefixedMessage(MSG_INGREDIENT_NOT_NEEDED, this.stage, new ItemStack(var2).getHoverName().getString());
                     this.closeContainer();
                     this.advanceAfterChest();
                  } else {
                     int var6 = this.addIfAbsent(var1, var2, var5);
                     if (var6 > 0) {
                        this.chestActionCooldown = 4;
                        ChatUtil.sendPrefixedMessage(MSG_TOOK_ITEMS, new ItemStack(var2).getHoverName().getString(), var6, this.stage);
                        this.closeContainer();
                        this.advanceAfterChest();
                     } else if (this.menuHasAwkwardPotions(var2) > 0) {
                        this.closeContainer();
                        this.advanceAfterChest();
                     } else if (this.getEmptyInventorySlots(var1).isEmpty()) {
                        if (this.findSourceChest(var2) == null) {
                           ChatUtil.sendPrefixedMessage(MSG_INVENTORY_FULL_JUNK, new ItemStack(var2).getHoverName().getString());
                           this.closeContainer();
                           this.toggle();
                        } else {
                           this.closeContainer();
                           this.pathing = false;
                           this.interactCooldown = 0;
                           this.brewState = AutoBrew.BrewTravelState.PATHING_TO_CHEST;
                           ChatUtil.sendPrefixedMessage(MSG_INVENTORY_FULL_MAKE_ROOM, new ItemStack(var2).getHoverName().getString());
                        }
                     } else if (this.stage == AutoBrew.BrewTask.TAKE_BOTTLES) {
                        this.closeContainer();
                        this.advanceAfterChest();
                     } else {
                        ChatUtil.sendPrefixedMessage(MSG_ITEM_MISSING_FOR_STAGE, new ItemStack(var2).getHoverName().getString(), var5);
                        this.closeContainer();
                        this.toggle();
                     }
                  }
               }
            } else if (this.raycastBlock(var1, var2)) {
               this.chestActionCooldown = 4;
            } else {
               this.closeContainer();
               this.pathing = false;
               this.interactCooldown = 0;
               this.brewState = AutoBrew.BrewTravelState.PATHING_TO_CHEST;
               ChatUtil.sendPrefixedMessage(MSG_EXTRAS_STORED_HEADING, new ItemStack(var2).getHoverName().getString());
            }
         } else if (this.withdrawItemStack(var1, var2)) {
            this.chestActionCooldown = 4;
         } else if (this.menuHasAwkwardPotions(var2) > 0) {
            ChatUtil.sendPrefixedMessage(MSG_RETURN_FAILED, new ItemStack(var2).getHoverName().getString());
            this.closeContainer();
            this.toggle();
         } else {
            this.closeContainer();
            this.advanceAfterStorage();
         }
      }
   }

   private boolean isChest(BlockPos var1) {
      return mc.level.getBlockState(var1).is(Blocks.CHEST) || mc.level.getBlockState(var1).is(Blocks.TRAPPED_CHEST);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.resetState();
      if (mc.player != null && mc.level != null) {
         if (!this.scanBrewingStands()) {
            ChatUtil.sendPrefixedMessage(MSG_NO_STANDS_NEARBY);
            this.toggle();
         }
      } else {
         this.toggle();
      }
   }

   private int addIfAbsent(ChestMenu var1, Item var2, int var3) {
      if (var3 <= 0) {
         return 0;
      }

      int var4 = var1.getRowCount() * 9;
      int var5 = 0;
      boolean var6 = var2.getDefaultMaxStackSize() > 1;
      Integer var7 = var6 ? this.findStorageSlot(var1, var2) : null;
      List<Integer> var8 = var6 ? List.of() : this.getEmptyInventorySlots(var1);
      if (var6 && var7 == null) {
         return 0;
      }

      for (int var9 = 0; var9 < var4 && var5 < var3; var9++) {
         Slot var10 = (Slot)var1.slots.get(var9);
         if (var10 != null && var10.hasItem() && var10.getItem().is(var2)) {
            int var11 = var10.index;
            if (var6) {
               var5 += this.addIfAbsent(var1, var11, var7, var3 - var5);
            } else {
               while (var5 < var3 && !var8.isEmpty() && var10.hasItem() && var10.getItem().is(var2)) {
                  int var12 = var8.remove(0);
                  mc.gameMode.handleContainerInput(var1.containerId, var11, 0, ContainerInput.PICKUP, mc.player);
                  if (mc.player.containerMenu.getCarried().isEmpty()) {
                     break;
                  }

                  mc.gameMode.handleContainerInput(var1.containerId, var12, 0, ContainerInput.PICKUP, mc.player);
                  var5++;
               }
            }
         }
      }

      return var5;
   }

   private BrewingStandBlockEntity getBrewingStandAt(BlockPos var1) {
      if (var1 != null && mc.level.hasChunkAt(var1)) {
         return mc.level.getBlockEntity(var1) instanceof BrewingStandBlockEntity var3 ? var3 : null;
      } else {
         return null;
      }
   }

   private boolean addIfAbsent(Item var1, Item var2, boolean var3, boolean var4) {
      if (!this.awaitsIngredient(var1) || var1 == var2) {
         return false;
      } else if (var4) {
         return var1 == Items.POTION;
      } else {
         return var3 ? var1 != Items.POTION : false;
      }
   }

   private Angle calculateAngleTo(BlockPos var1) {
      Vec3 var2 = mc.player.getEyePosition(1.0F);
      Vec3 var3 = Vec3.atCenterOf(var1);
      double var4 = var3.x - var2.x;
      double var6 = var3.y - var2.y;
      double var8 = var3.z - var2.z;
      float var10 = (float)(Mth.atan2(var8, var4) * RADIANS_TO_DEGREES) - YAW_OFFSET_DEGREES;
      float var11 = (float)(-(Mth.atan2(var6, Mth.sqrt((float)(var4 * var4 + var8 * var8))) * DEGREES_PER_RADIAN));
      return new Angle(var10, var11);
   }

   private boolean raycastBlock(ChestMenu var1, Item var2) {
      int var3 = var1.getRowCount() * 9;
      boolean var4 = this.openedChestPos != null && this.openedChestPos.equals(this.ingredientChestPos);
      boolean var5 = this.openedChestPos != null && this.openedChestPos.equals(this.bottleChestPos);
      boolean var6 = false;

      for (int var7 = var3; var7 < var1.slots.size(); var7++) {
         Slot var8 = (Slot)var1.slots.get(var7);
         if (var8 != null && var8.hasItem()) {
            Item var9 = var8.getItem().getItem();
            if (this.addIfAbsent(var9, var2, var4, var5)) {
               mc.gameMode.handleContainerInput(var1.containerId, var7, 0, ContainerInput.QUICK_MOVE, mc.player);
               var6 = true;
            }
         }
      }

      if (var6) {
         ChatUtil.sendPrefixedMessage(MSG_STORING_EXTRAS);
      }

      return var6;
   }

   private int addIfAbsent(ChestMenu var1, int var2, int var3, int var4) {
      int var5 = 0;
      mc.gameMode.handleContainerInput(var1.containerId, var2, 0, ContainerInput.PICKUP, mc.player);
      if (mc.player.containerMenu.getCarried().isEmpty()) {
         return 0;
      }

      while (var5 < var4 && !mc.player.containerMenu.getCarried().isEmpty()) {
         Slot var6 = (Slot)var1.slots.get(var3);
         int var7 = mc.player.containerMenu.getCarried().getCount();
         int var8 = var6 != null && var6.hasItem() ? var6.getItem().getCount() : 0;
         mc.gameMode.handleContainerInput(var1.containerId, var3, 1, ContainerInput.PICKUP, mc.player);
         int var9 = mc.player.containerMenu.getCarried().getCount();
         int var10 = var6 != null && var6.hasItem() ? var6.getItem().getCount() : 0;
         if (var9 == var7 && var10 == var8) {
            break;
         }

         var5 += Math.max(0, var7 - var9);
      }

      if (!mc.player.containerMenu.getCarried().isEmpty()) {
         mc.gameMode.handleContainerInput(var1.containerId, var2, 0, ContainerInput.PICKUP, mc.player);
      }

      return var5;
   }

   private void locateSignChests() {
      this.ingredientChestPos = this.addIfAbsent(INGREDIENT_SIGN_LABEL);
      this.bottleChestPos = this.addIfAbsent(BOTTLE_SIGN_LABEL);
   }

   private boolean isKnownStand(BlockPos var1) {
      return this.expectedBrewStands.contains(var1) || this.activeStands.contains(var1) || this.bottledStands.contains(var1);
   }

   private int findMenuSlotWithItem(BrewingStandMenu var1, Item var2) {
      for (int var3 = 5; var3 < var1.slots.size(); var3++) {
         Slot var4 = var1.getSlot(var3);
         if (var4 != null && var4.hasItem() && var4.getItem().is(var2)) {
            return var3;
         }
      }

      return -1;
   }

   private boolean awaitsIngredient(Item var1) {
      if (var1 == null) {
         return false;
      }

      if (var1 == Items.POTION) {
         return true;
      }

      for (Item var5 : this.getStageIngredients()) {
         if (var5 == var1) {
            return true;
         }
      }

      return var1 == Items.BLAZE_POWDER;
   }

   private List<Integer> getEmptyInventorySlots(ChestMenu var1) {
      List<Integer> var2 = new ArrayList<>();
      int var3 = var1.getRowCount() * 9;

      for (int var4 = var3; var4 < var1.slots.size(); var4++) {
         Slot var5 = (Slot)var1.slots.get(var4);
         if (var5 != null && var5.getItem().isEmpty()) {
            var2.add(var4);
         }
      }

      return var2;
   }

   private boolean isBrewingStandBlock(BlockPos var1) {
      return mc.level.getBlockState(var1).is(Blocks.BREWING_STAND);
   }

   private boolean scanBrewingStands() {
      this.brewingStands.clear();
      this.targetStands.clear();
      this.bottledStands.clear();
      this.activeStands.clear();
      this.standsNeedingFuel.clear();
      BlockPos var1 = mc.player.blockPosition();

      for (BlockPos var3 : BlockPos.betweenClosed(var1.offset(-32, -32, -32), var1.offset(32, 32, 32))) {
         if (mc.level.hasChunkAt(var3) && this.isBrewingStandBlock(var3)) {
            this.brewingStands.add(var3.immutable());
         }
      }

      this.brewingStands.sort(Comparator.comparingDouble(var1x -> var1x.distSqr(var1)));
      this.targetStands.addAll(this.brewingStands);
      ChatUtil.sendPrefixedMessage(MSG_STANDS_FOUND, this.brewingStands.size());
      return !this.brewingStands.isEmpty();
   }

   private boolean hasPotions(Item var1) {
      Inventory var2 = mc.player.getInventory();

      for (int var3 = 0; var3 <= 40; var3++) {
         ItemStack var4 = var2.getItem(var3);
         if (!var4.isEmpty()) {
            Item var5 = var4.getItem();
            if (var5 != var1 && var5 == Items.POTION) {
               return true;
            }
         }
      }

      return false;
   }

   private void finishStandTask() {
      this.targetStands.remove(this.targetStandPos);
      this.targetStandPos = null;
      this.closeContainer();
      this.brewState = AutoBrew.BrewTravelState.PATHING_TO_BREWING;
   }

   private Item getStageItem() {
      return switch (this.stage) {
         case TAKE_BOTTLES, LOAD_BOTTLES_AND_SCAN_STANDS, RETURN_BOTTLES -> Items.POTION;
         case TAKE_BLAZE_POWDER, FUEL_EMPTY_STANDS, RETURN_BLAZE_POWDER -> Items.BLAZE_POWDER;
         case TAKE_NETHER_WART, LOAD_NETHER_WART, RETURN_NETHER_WART -> Items.NETHER_WART;
         case TAKEGLOWSTONE -> this.getNextIngredient();
         case LOAD_GLOWSTONE, RETURN_GLOWSTONE -> this.getCurrentIngredient();
         default -> null;
      };
   }

   private int menuHasAwkwardPotions(Item var1) {
      Inventory var2 = mc.player.getInventory();
      int var3 = 0;

      for (int var4 = 0; var4 <= 40; var4++) {
         ItemStack var5 = var2.getItem(var4);
         if (!var5.isEmpty() && var5.is(var1)) {
            var3 += var5.getCount();
         }
      }

      return var3;
   }

   private boolean isAwkwardPotion(ItemStack var1) {
      PotionContents var2 = (PotionContents)var1.getOrDefault(DataComponents.POTION_CONTENTS, PotionContents.EMPTY);
      return var2.is(Potions.AWKWARD);
   }

   private Item[] getStageIngredients() {
      return switch (this.potion.getModeIndex()) {
         case 1 -> new Item[]{Items.NETHER_WART, Items.BLAZE_POWDER, Items.GLOWSTONE_DUST};
         case 2 -> new Item[]{Items.NETHER_WART, Items.SUGAR, Items.REDSTONE};
         case 3 -> new Item[]{Items.NETHER_WART, Items.GOLDEN_CARROT, Items.FERMENTED_SPIDER_EYE, Items.REDSTONE};
         default -> new Item[]{Items.NETHER_WART, Items.BLAZE_POWDER, Items.GLOWSTONE_DUST};
      };
   }

   private boolean computeRequiredAmount(BrewingStandMenu var1) {
      return var1.getFuel() <= 0 && var1.getSlot(4).getItem().isEmpty();
   }

   private void addIfAbsent(AutoBrew.BrewTask var1, List<BlockPos> var2) {
      this.targetStands.clear();
      this.targetStands.addAll(var2);
      this.targetStandPos = null;
      this.pathing = false;
      this.interactCooldown = 0;
      this.stage = var1;
      if (var1 == AutoBrew.BrewTask.LOAD_NETHER_WART || var1 == AutoBrew.BrewTask.LOAD_GLOWSTONE) {
         this.activeStands.clear();
      }

      this.brewState = AutoBrew.BrewTravelState.PATHING_TO_BREWING;
   }

   private boolean menuHasPotions(BrewingStandMenu var1) {
      return this.addIfAbsent(var1x -> var1.getSlot(var1x).getItem(), false);
   }

   private void collectExpectedBrewStands() {
      this.expectedBrewStands.clear();
      this.signaledStands.clear();

      for (BlockPos var3 : this.activeStands.isEmpty() ? this.bottledStands : this.activeStands) {
         if (this.hasIngredientLoaded(var3)) {
            this.expectedBrewStands.add(var3.immutable());
         }
      }
   }

   private boolean areBottlesReadyForStage(IntFunction<ItemStack> var1) {
      Item var2 = this.getCurrentIngredient();
      if (var2 == null) {
         return false;
      } else if (var2 == Items.NETHER_WART) {
         return this.addIfAbsent(var1, false);
      } else {
         return this.ingredientIndex == 1 ? this.addIfAbsent(var1, true) : this.addIfAbsent(var1, false);
      }
   }

   private boolean canLoadIngredient(BrewingStandMenu var1) {
      return var1.getBrewingTicks() <= 0 && var1.getSlot(3).getItem().isEmpty() && this.menuHasPotions(var1) && !this.computeRequiredAmount(var1);
   }

   public void isBrewingStandBlock(PacketDirectionEvent var1) {
      if (this.brewState == AutoBrew.BrewTravelState.WAITING_FOR_BREW && var1.isReceive()) {
         if (var1.getPacket() instanceof ClientboundLevelEventPacket var2) {
            if (!var2.isGlobalEvent() && var2.getType() == 1035) {
               BlockPos var3 = var2.getPos();
               if (this.isKnownStand(var3) && !this.signaledStands.contains(var3)) {
                  this.addIfAbsent(this.expectedBrewStands, var3);
                  this.signaledStands.add(var3.immutable());
                  this.brewWaitTimer = 0;
                  ChatUtil.sendPrefixedMessage(MSG_STAND_READY_HEARD, var3, this.signaledStands.size(), this.expectedBrewStands.size());
               }
            }
         }
      }
   }

   private List<BlockPos> getActiveStands() {
      List<BlockPos> var1 = this.activeStands.isEmpty() ? this.bottledStands : this.activeStands;
      return new ArrayList<>(var1);
   }

   private Integer findStorageSlot(ChestMenu var1, Item var2) {
      int var3 = var1.getRowCount() * 9;
      Integer var4 = null;

      for (int var5 = var3; var5 < var1.slots.size(); var5++) {
         Slot var6 = (Slot)var1.slots.get(var5);
         if (var6 != null) {
            if (var6.hasItem() && var6.getItem().is(var2) && var6.getItem().getCount() < var6.getItem().getMaxStackSize()) {
               return var5;
            }

            if (var4 == null && var6.getItem().isEmpty()) {
               var4 = var5;
            }
         }
      }

      return var4;
   }

   private boolean menuHasAwkwardPotions(BrewingStandBlockEntity var1) {
      return this.addIfAbsent(var1::getItem, true);
   }

   private boolean withdrawItemStack(ChestMenu var1, Item var2) {
      if (var2 == null) {
         return false;
      }

      int var3 = var1.getRowCount() * 9;
      boolean var4 = false;
      int var5 = 0;

      for (int var6 = var3; var6 < var1.slots.size(); var6++) {
         Slot var7 = (Slot)var1.slots.get(var6);
         if (var7 != null && var7.hasItem() && var7.getItem().is(var2)) {
            var5 += var7.getItem().getCount();
            mc.gameMode.handleContainerInput(var1.containerId, var6, 0, ContainerInput.QUICK_MOVE, mc.player);
            var4 = true;
         }
      }

      if (var4) {
         ChatUtil.sendPrefixedMessage(MSG_RETURNED_ITEMS, new ItemStack(var2).getHoverName().getString(), var5);
      }

      return var4;
   }

   private boolean interactBlock(BlockPos var1) {
      BlockHitResult var2 = this.raycastBlock(var1);
      if (var2 != null && var2.getType() != Type.MISS && var1.equals(var2.getBlockPos())) {
         mc.gameMode.useItemOn(mc.player, InteractionHand.MAIN_HAND, var2);
         return true;
      } else {
         return false;
      }
   }

   private Item getCurrentIngredient() {
      Item[] var1 = this.getStageIngredients();
      return this.ingredientIndex >= 0 && this.ingredientIndex < var1.length ? var1[this.ingredientIndex] : null;
   }

   private boolean addIfAbsent(IntFunction<ItemStack> var1, boolean var2) {
      boolean var3 = false;

      for (int var4 = 0; var4 < 3; var4++) {
         ItemStack var5 = var1.apply(var4);
         if (!var5.isEmpty()) {
            if (!var5.is(Items.POTION)) {
               return false;
            }

            if (var2 && !this.isAwkwardPotion(var5)) {
               return false;
            }

            var3 = true;
         }
      }

      return var3;
   }

   private void startBrewWait() {
      if (this.activeStands.isEmpty()) {
         ChatUtil.sendPrefixedMessage(MSG_NO_ACTIVE_STANDS, new ItemStack(this.getCurrentIngredient()).getHoverName().getString());
         this.toggle();
      } else {
         this.targetStandPos = null;
         this.brewWaitTimer = 0;
         this.collectExpectedBrewStands();
         this.brewState = AutoBrew.BrewTravelState.WAITING_FOR_BREW;
         ChatUtil.sendPrefixedMessage(MSG_WAITING_STAGE_END, new ItemStack(this.getCurrentIngredient()).getHoverName().getString());
      }
   }

   private void advanceAfterStorage() {
      switch (this.stage) {
         case RETURN_BOTTLES:
            if (this.bottledStands.isEmpty()) {
               ChatUtil.sendPrefixedMessage(MSG_NO_BOTTLED_STANDS);
               this.toggle();
               return;
            }

            if (this.standsNeedingFuel.isEmpty()) {
               this.addIfAbsent(AutoBrew.BrewTask.TAKE_NETHER_WART);
            } else {
               this.addIfAbsent(AutoBrew.BrewTask.TAKE_BLAZE_POWDER);
            }
            break;
         case TAKE_BLAZE_POWDER:
         case FUEL_EMPTY_STANDS:
         case TAKE_NETHER_WART:
         case LOAD_NETHER_WART:
         case TAKEGLOWSTONE:
         case LOAD_GLOWSTONE:
         default:
            this.addIfAbsent(AutoBrew.BrewTask.FINISH);
            break;
         case RETURN_BLAZE_POWDER:
            this.addIfAbsent(AutoBrew.BrewTask.TAKE_NETHER_WART);
            break;
         case RETURN_NETHER_WART:
         case RETURN_GLOWSTONE:
            if (this.getNextIngredient() == null) {
               this.startBrewWait();
            } else {
               this.addIfAbsent(AutoBrew.BrewTask.TAKEGLOWSTONE);
            }
      }
   }

   private String isKnownStand(String var1) {
      return var1 == null ? "" : var1.toLowerCase(Locale.ROOT).trim();
   }

   public void resetOnDisable() {
      BaritoneAPI.getProvider().getPrimaryBaritone().getPathingBehavior().cancelEverything();
      this.resetState();
      super.onDisable();
   }

   private BlockPos getFallbackChest(Item var1) {
      if (var1 == Items.POTION) {
         return this.bottleChestPos != null ? this.bottleChestPos : this.ingredientChestPos;
      } else {
         return this.ingredientChestPos;
      }
   }

   private enum BrewTask {
      FIND_STANDS_AND_CHESTS,
      TAKE_BOTTLES,
      LOAD_BOTTLES_AND_SCAN_STANDS,
      RETURN_BOTTLES,
      TAKE_BLAZE_POWDER,
      FUEL_EMPTY_STANDS,
      RETURN_BLAZE_POWDER,
      TAKE_NETHER_WART,
      LOAD_NETHER_WART,
      RETURN_NETHER_WART,
      TAKEGLOWSTONE,
      LOAD_GLOWSTONE,
      RETURN_GLOWSTONE,
      FINISH;
   }

   private enum BrewTravelState {
      PATHING_TO_CHEST,
      OPENING_CHEST,
      LOOTING_CHEST,
      PATHING_TO_BREWING,
      OPENING_BREWING,
      HANDLING_BREWING,
      WAITING_FOR_BREW;
   }
}
