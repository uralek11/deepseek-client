package sg.ec;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class AutoTrap extends Module {
   private static final float MAX_ROTATION_SPEED = 9999.0F;
   private static final String DESCRIPTION = "Окружает цель блоками с предиктом движения";
   private AutoTrap.PendingTrapPlacement pendingPlacement;
   private long lastPlaceTime;
   private static final String DELAY_TICKS_LABEL = "Задержка в тиках";
   private static final float DEFAULT_TARGET_RADIUS = 8.0F;
   private static final double MAX_ANGLE_DIFF = 2.0;
   private static final String OBSIDIAN_IN_STOCK = "Обсидиан в запасе";
   private static final String YIELD_TO_CRYSTAL_ANCHOR = "Уступать Crystal/Anchor";
   private int lastPlaceTick;
   private static final float YIELD_WINDOW_MAX = 5.0F;
   private final NumberSetting delayInTicks;
   private static final float DEFAULT_PLACE_RANGE = 4.5F;
   private final BooleanSetting visualization;
   private static final float FADE_DURATION_FLOAT = 280.0F;
   private static final String TARGET_RADIUS = "Радиус цели";
   private static final float MS_PER_TICK = 50.0F;
   private static final String YIELD_WINDOW = "Окно уступки";
   private static final String TICK_PREDICT_LABEL = "Предикт тиков";
   private static final float TARGET_RADIUS_STEP = 0.5F;
   private final NumberSetting placeRange;
   private final BooleanSetting closeTop;
   private final BooleanSetting dirtInStock;
   private static final double DEFLATE_AMOUNT = 0.25;
   private final List<AutoTrap.TrapPlacementMark> placedBlocks;
   private static final float MAX_TARGET_RADIUS = 12.0F;
   private static final float MAX_DELAY_TICKS = 5.0F;
   private static final float MAX_PLACE_RANGE = 6.0F;
   private static final float MAX_ALPHA = 200.0F;
   private final NumberSetting tickPredict;
   private static final float MIN_PLACE_RANGE = 3.0F;
   private final BooleanSetting yieldToCrystalAnchor;
   private static final String CLOSE_BOTTOM = "Закрывать снизу";
   private final BooleanSetting closeBottom;
   private static final String NAME = "Auto Trap";
   private static final long FADE_TIME_MS = 280L;
   private static final int RENDER_COLOR = 4638840;
   private static final float PLACE_RANGE_STEP = 0.1F;
   private final BooleanSetting obsidianInStock;
   private static final String VISUALIZATION = "Визуализация";
   private static final String DIRT_IN_STOCK = "Земля в запасе";
   private static final String PLACE_RANGE = "Дальность установки";
   private BlockPos lastSupportPos;
   private static final double MAX_DISTANCE = Double.MAX_VALUE;
   private final NumberSetting targetRadius;
   private static final String CLOSE_TOP = "Закрывать сверху";
   private static final float MAX_TICK_PREDICT = 4.0F;
   private static final float MIN_TARGET_RADIUS = 4.0F;
   private final NumberSetting yieldWindow;

   private void onUpdate(UpdateEvent var1) {
      this.pendingPlacement = null;

      try {
         this.tick();
      } finally {
         if (this.pendingPlacement == null) {
            this.getBlockBreakUtil().setRotationTarget(this);
         }
      }
   }

   private boolean tryPlace(BlockPos var1, Item var2) {
      BlockUtil.PlacementTarget var3 = this.findPlacement(var1);
      if (var3 != null && this.getBlockBreakUtil().placeBlock(this, var3.aim(), MAX_ROTATION_SPEED, 1)) {
         Angle var4 = Angle.fromVector(var3.aim().subtract(mc.player.getEyePosition()));
         if (new Angle(mc.player).lerpVector(var4) > MAX_ANGLE_DIFF) {
            return false;
         }

         this.pendingPlacement = new AutoTrap.PendingTrapPlacement(var1, var2, mc.player.tickCount);
         return true;
      } else {
         return false;
      }
   }

   private boolean shouldYield() {
      return this.yieldToCrystalAnchor.get() && this.getBlockBreakUtil().clearActionOwner(this.yieldWindow.get().intValue());
   }

   private Item findBlockItem() {
      Item[] var1 = new Item[3];
      int[] var2 = new int[]{-1, -1, -1};

      for (int var3 = 0; var3 < 9; var3++) {
         ItemStack var4 = mc.player.getInventory().getItem(var3);
         if (!var4.isEmpty() && var4.getItem() instanceof BlockItem var5) {
            BlockState var6 = var5.getBlock().defaultBlockState();
            if (var6.isRedstoneConductor(mc.level, mc.player.blockPosition())) {
               boolean var7 = var6.is(Blocks.OBSIDIAN) || var6.is(Blocks.CRYING_OBSIDIAN);
               boolean var8 = var6.is(BlockTags.DIRT) || var6.getBlock() instanceof FallingBlock;
               if ((!var7 || this.obsidianInStock.get()) && (!var8 || this.dirtInStock.get())) {
                  int var9 = var6.is(BlockTags.PLANKS) ? 0 : (!var7 && !var8 ? 1 : 2);
                  if (var4.getCount() > var2[var9]) {
                     var2[var9] = var4.getCount();
                     var1[var9] = var4.getItem();
                  }
               }
            }
         }
      }

      for (Item var6_2 : var1) {
         if (var6_2 != null) {
            return var6_2;
         }
      }

      return null;
   }

   private BlockUtil.PlacementTarget findPlacement(BlockPos var1) {
      BlockUtil.PlacementTarget var2 = BlockUtil.canPlaceBlock(var1, mc.player.getEyePosition(), this.placeRange.get().floatValue());
      return var2 != null && var2.support().equals(this.lastSupportPos) && mc.player.tickCount - this.lastPlaceTick < 2 ? null : var2;
   }

   private boolean canRun() {
      return mc.player != null
         && mc.level != null
         && mc.gameMode != null
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && !mc.player.isPassenger()
         && !mc.player.isUsingItem()
         && mc.gui.screen() == null;
   }

   private BlockPos tryPlace(BlockPos var1) {
      Set<BlockPos> var2 = new HashSet<>();
      var2.add(var1);
      List<BlockPos> var3 = List.of(var1);

      for (int var4 = 0; var4 < 2; var4++) {
         List<BlockPos> var5 = new ArrayList<>();
         BlockPos var6 = null;
         double var7 = MAX_DISTANCE;

         for (BlockPos var10 : var3) {
            for (Direction var14 : Direction.values()) {
               BlockPos var15 = var10.relative(var14);
               if (var2.add(var15) && this.isPlaceable(var15)) {
                  if (this.findPlacement(var15) == null) {
                     var5.add(var15);
                  } else {
                     double var16 = mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(var15));
                     if (var16 < var7) {
                        var7 = var16;
                        var6 = var15;
                     }
                  }
               }
            }
         }

         if (var6 != null) {
            return var6;
         }

         if (var5.isEmpty()) {
            return null;
         }

         var3 = var5;
      }

      return null;
   }

   @Override
   public void onDisable() {
      this.reset();
      super.onDisable();
   }

   public AutoTrap() {
      super(NAME, DESCRIPTION, Category.Combat);
      this.targetRadius = new NumberSetting(TARGET_RADIUS, DEFAULT_TARGET_RADIUS, MIN_TARGET_RADIUS, MAX_TARGET_RADIUS, TARGET_RADIUS_STEP);
      this.placeRange = new NumberSetting(PLACE_RANGE, DEFAULT_PLACE_RANGE, MIN_PLACE_RANGE, MAX_PLACE_RANGE, PLACE_RANGE_STEP);
      this.tickPredict = new NumberSetting(TICK_PREDICT_LABEL, 1.0F, 0.0F, MAX_TICK_PREDICT, 1.0F);
      this.delayInTicks = new NumberSetting(DELAY_TICKS_LABEL, 0.0F, 0.0F, MAX_DELAY_TICKS, 1.0F);
      this.closeTop = new BooleanSetting(CLOSE_TOP, true);
      this.closeBottom = new BooleanSetting(CLOSE_BOTTOM, true);
      this.obsidianInStock = new BooleanSetting(OBSIDIAN_IN_STOCK, true);
      this.dirtInStock = new BooleanSetting(DIRT_IN_STOCK, true);
      this.yieldToCrystalAnchor = new BooleanSetting(YIELD_TO_CRYSTAL_ANCHOR, true);
      this.yieldWindow = new NumberSetting(YIELD_WINDOW, 1.0F, 0.0F, YIELD_WINDOW_MAX, 1.0F, this.yieldToCrystalAnchor::get);
      this.visualization = new BooleanSetting(VISUALIZATION, true);
      this.placedBlocks = new ArrayList<>();
      this.addSettings(
         this.targetRadius,
         this.placeRange,
         this.tickPredict,
         this.delayInTicks,
         this.closeTop,
         this.closeBottom,
         this.obsidianInStock,
         this.dirtInStock,
         this.yieldToCrystalAnchor,
         this.yieldWindow,
         this.visualization
      );
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate, 3);
      EventBus.subscribe(this, PlayerTickEvent.class, this::onPlayerTick, 3);
      EventBus.subscribe(this, WorldRenderEvent.class, this::render);
      EventBus.subscribe(this, WorldLoadEvent.class, var1 -> this.reset());
   }

   private void render(WorldRenderEvent var1) {
      if (this.visualization.get() && mc.level != null) {
         long var2 = System.currentTimeMillis();
         this.placedBlocks.removeIf(var2x -> var2 - var2x.time >= FADE_TIME_MS);

         for (AutoTrap.TrapPlacementMark var5 : this.placedBlocks) {
            float var6 = (float)(var2 - var5.time) / FADE_DURATION_FLOAT;
            WorldEspShader.flushShapes(
               new AABB(var5.pos).deflate((1.0F - var6) * DEFLATE_AMOUNT), (int)((1.0F - var6) * MAX_ALPHA) << 24 | RENDER_COLOR, true, true
            );
         }

         WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix());
      } else {
         this.placedBlocks.clear();
      }
   }

   private BlockBreakUtil getBlockBreakUtil() {
      return DeepSeekClient.getInstance().getHandlerManager().getBlockBreakUtil();
   }

   private void tick() {
      if (this.canRun() && !this.shouldYield() && !((float)(System.currentTimeMillis() - this.lastPlaceTime) < this.delayInTicks.get() * MS_PER_TICK)) {
         Player var1 = BlockUtil.canPlaceBlock(this.targetRadius.get().floatValue(), false)
            .stream()
            .min(Comparator.comparingDouble(mc.player::distanceToSqr))
            .orElse(null);
         Item var2 = this.findBlockItem();
         if (var1 != null && var2 != null) {
            AABB var3 = MovementSimulator.backOffFromEdge(var1, this.tickPredict.get().intValue());
            List<BlockPos> var4 = PlacementHelper.isDamageAcceptable(
                  var3.minX, var3.minY, var3.minZ, var3.maxX, var3.maxY, var3.maxZ, this.closeTop.get(), this.closeBottom.get()
               )
               .stream()
               .map(var0 -> new BlockPos(var0.x(), var0.y(), var0.z()))
               .toList();

            for (BlockPos var6 : var4) {
               if (this.isPlaceable(var6) && this.findPlacement(var6) != null && this.tryPlace(var6, var2)) {
                  return;
               }
            }

            for (BlockPos var6 : var4) {
               if (this.isPlaceable(var6) && this.findPlacement(var6) == null) {
                  BlockPos var7 = this.tryPlace(var6);
                  if (var7 != null && this.tryPlace(var7, var2)) {
                     return;
                  }
               }
            }
         }
      }
   }

   private void reset() {
      this.pendingPlacement = null;
      this.lastSupportPos = null;
      this.lastPlaceTime = 0L;
      this.placedBlocks.clear();
      this.getBlockBreakUtil().setRotationTarget(this);
   }

   private boolean isPlaceable(BlockPos var1) {
      return BlockUtil.randomJitter(var1)
         && !mc.player.getBoundingBox().intersects(new AABB(var1))
         && (!this.yieldToCrystalAnchor.get() || !this.getBlockBreakUtil().setActionOwner(var1))
         && mc.player.getEyePosition().distanceToSqr(Vec3.atCenterOf(var1)) <= this.placeRange.get() * this.placeRange.get();
   }

   private void onPlayerTick(PlayerTickEvent var1) {
      AutoTrap.PendingTrapPlacement var2 = this.pendingPlacement;
      this.pendingPlacement = null;
      if (var2 != null
         && this.canRun()
         && var2.tick == mc.player.tickCount
         && !this.shouldYield()
         && this.isPlaceable(var2.pos)
         && this.findPlacement(var2.pos) != null) {
         if (this.getBlockBreakUtil().placeBlock(this, var2.pos, var2.item, this.placeRange.get().floatValue())) {
            this.lastPlaceTime = System.currentTimeMillis();
            this.lastSupportPos = var2.pos;
            this.lastPlaceTick = mc.player.tickCount;
            this.placedBlocks.add(new AutoTrap.TrapPlacementMark(var2.pos, this.lastPlaceTime));
         }
      }
   }

   private record PendingTrapPlacement(BlockPos pos, Item item, int tick) {
   }

   private record TrapPlacementMark(BlockPos pos, long time) {
   }
}
