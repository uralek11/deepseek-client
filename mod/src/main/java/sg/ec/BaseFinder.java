package sg.ec;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.AmethystClusterBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector2f;

public class BaseFinder extends Module {
   private int tickCounter;
   private final BooleanSetting tracers;
   private static final String COLOR = "Цвет";
   private static final String TRACERS = "Трассеры";
   private final Map<Long, Set<BlockPos>> baseBlocks;
   private boolean needsRescan;
   private static final float maxScreenX = Float.MAX_VALUE;
   private static final float maxScreenY = Float.MAX_VALUE;
   private static final String BASE_FINDER = "Позволяет искать базы на Funtime, SpookyTime, and other (Лучше это делать в аду на фт, там заебись все находит, на других серверах можно везде)";
   private static final String BASE_FINDER_NAME = "Base Finder";
   private final Set<Long> queuedChunks;
   private final BooleanSetting fill;
   private static final String RADIUS_SETTING = "Радиус";
   private static final String FILL = "Заливка";
   private final NumberSetting radius;
   private final IntSetting color;
   private final ArrayDeque<Long> scanQueue;

   public BaseFinder() {
      super(BASE_FINDER_NAME, BASE_FINDER, Category.Player);
      this.color = new IntSetting(COLOR, true, ColorUtil.rgb(130, 100, 255, 220));
      this.fill = new BooleanSetting(FILL, true);
      this.tracers = new BooleanSetting(TRACERS, true);
      this.radius = new NumberSetting(RADIUS_SETTING, 64.0F, 16.0F, 128.0F, 16.0F);
      this.baseBlocks = new HashMap<>();
      this.scanQueue = new ArrayDeque<>();
      this.queuedChunks = new HashSet<>();
      this.needsRescan = true;
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, BlockUpdateEvent.class, this::onBlockUpdate);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, WorldRenderEvent.class, this::renderEsp);
      EventBus.subscribe(this, HudRenderEvent.class, this::renderTracers);
      this.radius.setOnChange(this::onRadiusChange);
      this.addSettings(this.color, this.fill, this.tracers, this.radius);
   }

   private void resetState() {
      this.baseBlocks.clear();
      this.scanQueue.clear();
      this.queuedChunks.clear();
      this.needsRescan = true;
      this.tickCounter = 0;
   }

   public void onBlockUpdate(BlockUpdateEvent var1) {
      if (mc.level != null && mc.player != null) {
         long var2 = ChunkPos.pack(var1.getPos());
         Set<BlockPos> var4 = this.baseBlocks.get(var2);
         if (var4 != null) {
            if (onBlockUpdate(var1.getNewState())) {
               var4.add(var1.getPos().immutable());
            } else {
               var4.remove(var1.getPos());
            }
         }
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (mc.level != null && mc.player != null) {
         if (this.needsRescan || this.tickCounter++ >= 20) {
            this.tickCounter = 0;
            this.refreshChunkQueue();
         }

         this.processNextChunk();
      } else {
         this.resetState();
      }
   }

   private static boolean onBlockUpdate(BlockState var0) {
      if (!var0.is(Blocks.OAK_LOG) && !(var0.getBlock() instanceof AmethystClusterBlock)) {
         return var0.hasProperty(BlockStateProperties.AXIS) && var0.getValue(BlockStateProperties.AXIS) != Axis.Y
            ? true
            : var0.hasProperty(BlockStateProperties.FACING) && var0.getValue(BlockStateProperties.FACING) != Direction.NORTH;
      } else {
         return false;
      }
   }

   @Override
   public void onDisable() {
      this.resetState();
      super.onDisable();
   }

   private static boolean onBlockUpdate(long var0, int var2, int var3, int var4) {
      return Math.abs(ChunkPos.getX(var0) - var2) > var4 || Math.abs(ChunkPos.getZ(var0) - var3) > var4;
   }

   private static Vector2f onBlockUpdate(Vec3 var0, Camera var1) {
      Vec3 var2 = var0.subtract(var1.position());
      double var3 = Math.toRadians(var1.yRot());
      double var5 = Math.cos(var3);
      double var7 = Math.sin(var3);
      double var9 = -(var2.z * var5 - var2.x * var7);
      double var11 = -(var2.x * var5 + var2.z * var7);
      double var13 = Math.atan2(var9, var11);
      float var15 = (float)Math.cos(var13);
      float var16 = (float)Math.sin(var13);
      float var17 = GuiScaleHelper.getScaledWidth() / 2.0F;
      float var18 = GuiScaleHelper.getScaledHeight() / 2.0F;
      float var19 = Math.max(1.0F, var17);
      float var20 = Math.max(1.0F, var18);
      float var21 = Math.abs(var15) < 1.0E-4F ? maxScreenX : var19 / Math.abs(var15);
      float var22 = Math.abs(var16) < 1.0E-4F ? maxScreenY : var20 / Math.abs(var16);
      float var23 = Math.min(var21, var22);
      return new Vector2f(var17 + var15 * var23, var18 + var16 * var23);
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.resetState();
   }

   private static double onBlockUpdate(BlockPos var0, BlockPos var1) {
      double var2 = var0.getX() - var1.getX();
      double var4 = var0.getY() - var1.getY();
      double var6 = var0.getZ() - var1.getZ();
      return var2 * var2 + var4 * var4 + var6 * var6;
   }

   @Override
   public void onEnable() {
      this.onRadiusChange();
      super.onEnable();
   }

   private static int onBlockUpdate(long var0, int var2, int var3) {
      int var4 = ChunkPos.getX(var0) - var2;
      int var5 = ChunkPos.getZ(var0) - var3;
      return var4 * var4 + var5 * var5;
   }

   private AABB onBlockUpdate(BlockPos var1, BlockState var2) {
      VoxelShape var3 = var2.getShape(mc.level, var1);
      return !var3.isEmpty()
         ? var3.bounds().move(var1).inflate(0.002)
         : new AABB(var1.getX(), var1.getY(), var1.getZ(), var1.getX() + 1, var1.getY() + 1, var1.getZ() + 1).inflate(0.002);
   }

   private void processNextChunk() {
      if (mc.level != null && !this.scanQueue.isEmpty()) {
         long var1 = this.scanQueue.removeFirst();
         this.queuedChunks.remove(var1);
         int var3 = ChunkPos.getX(var1);
         int var4 = ChunkPos.getZ(var1);
         if (mc.level.hasChunk(var3, var4)) {
            LevelChunk var5 = mc.level.getChunk(var3, var4);
            Set<BlockPos> var6 = new HashSet<>();
            LevelChunkSection[] var7 = var5.getSections();

            for (int var8 = 0; var8 < var7.length; var8++) {
               LevelChunkSection var9 = var7[var8];
               if (var9 != null && !var9.hasOnlyAir()) {
                  int var10 = SectionPos.sectionToBlockCoord(var5.getSectionYFromSectionIndex(var8));

                  for (int var11 = 0; var11 < 16; var11++) {
                     for (int var12 = 0; var12 < 16; var12++) {
                        for (int var13 = 0; var13 < 16; var13++) {
                           BlockState var14 = var9.getBlockState(var12, var11, var13);
                           if (onBlockUpdate(var14)) {
                              var6.add(new BlockPos((var3 << 4) + var12, var10 + var11, (var4 << 4) + var13));
                           }
                        }
                     }
                  }
               }
            }

            this.baseBlocks.put(var1, var6);
         }
      }
   }

   public void renderTracers(HudRenderEvent var1) {
      if (mc.level != null && mc.player != null && !this.baseBlocks.isEmpty() && this.tracers.get()) {
         BlockPos var2 = mc.player.blockPosition();
         double var3 = this.radius.get() * this.radius.get();
         int var5 = this.color.get();
         Camera var6 = mc.gameRenderer.mainCamera();
         float var7 = GuiScaleHelper.getScaledWidth() / 2.0F;
         float var8 = GuiScaleHelper.getScaledHeight() / 2.0F;

         for (Set<BlockPos> var10 : this.baseBlocks.values()) {
            for (BlockPos var12 : var10) {
               if (!(onBlockUpdate(var2, var12) > var3)) {
                  BlockState var13 = mc.level.getBlockState(var12);
                  if (onBlockUpdate(var13)) {
                     Vec3 var14 = this.onBlockUpdate(var12, var13).getCenter();
                     Vector2f var15 = ProjectionHelper.createEntityBox(var14);
                     if (var15 == null) {
                        var15 = onBlockUpdate(var14, var6);
                     }

                     RoundedRectShader.drawLine(var7, var8, var15.x, var15.y, 1.0F, var5);
                  }
               }
            }
         }
      }
   }

   public void renderEsp(WorldRenderEvent var1) {
      if (mc.level != null && mc.player != null && !this.baseBlocks.isEmpty()) {
         BlockPos var2 = mc.player.blockPosition();
         double var3 = this.radius.get() * this.radius.get();
         int var5 = this.color.get();
         boolean var6 = false;

         for (Set<BlockPos> var8 : this.baseBlocks.values()) {
            for (BlockPos var10 : var8) {
               if (!(onBlockUpdate(var2, var10) > var3)) {
                  BlockState var11 = mc.level.getBlockState(var10);
                  if (onBlockUpdate(var11)) {
                     AABB var12 = this.onBlockUpdate(var10, var11);
                     WorldEspShader.flushShapes(var12, var5, this.fill.get(), true);
                     var6 = true;
                  }
               }
            }
         }

         if (var6) {
            WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix());
         }
      }
   }

   private void onRadiusChange() {
      this.needsRescan = true;
   }

   private void refreshChunkQueue() {
      if (mc.level != null && mc.player != null) {
         if (this.needsRescan) {
            this.baseBlocks.clear();
            this.scanQueue.clear();
            this.queuedChunks.clear();
            this.needsRescan = false;
         }

         int var1 = mc.player.blockPosition().getX() >> 4;
         int var2 = mc.player.blockPosition().getZ() >> 4;
         int var3 = Math.max(1, (int)Math.ceil(this.radius.get() / 16.0F));
         this.baseBlocks.keySet().removeIf(var3x -> onBlockUpdate(var3x, var1, var2, var3) || !mc.level.hasChunk(ChunkPos.getX(var3x), ChunkPos.getZ(var3x)));
         this.queuedChunks.removeIf(var3x -> onBlockUpdate(var3x, var1, var2, var3));
         this.scanQueue.removeIf(var3x -> onBlockUpdate(var3x, var1, var2, var3));
         List<Long> var4 = new ArrayList<>();

         for (int var5 = -var3; var5 <= var3; var5++) {
            for (int var6 = -var3; var6 <= var3; var6++) {
               int var7 = var1 + var5;
               int var8 = var2 + var6;
               if (mc.level.hasChunk(var7, var8)) {
                  long var9 = ChunkPos.pack(var7, var8);
                  if (!this.baseBlocks.containsKey(var9) && this.queuedChunks.add(var9)) {
                     var4.add(var9);
                  }
               }
            }
         }

         var4.sort(Comparator.comparingInt(var2x -> onBlockUpdate(var2x, var1, var2)));
         this.scanQueue.addAll(var4);
      }
   }
}
