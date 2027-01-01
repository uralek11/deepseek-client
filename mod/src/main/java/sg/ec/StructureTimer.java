package sg.ec;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;
import sg.mx.BossHealthOverlayMixin;

public class StructureTimer extends Module {
   private final Map<BlockPos, Long> structureTimers;
   private static final int MIN_VERTICAL_HEIGHT = 4;
   private final List<StructureTimer.BlockChangeEntry> pendingDetections;
   private final Map<BlockPos, Long> structureExpiry;
   private final Map<BlockPos, BlockState> structureStates = new ConcurrentHashMap<>();
   private static final String SINGULAR = "Сингулярный";
   private static final int MIN_Y_INIT = Integer.MAX_VALUE;
   private static final String SINISTER = "Зловещий";
   private static final String NIGHTMARE = "Кошмарный";
   private static final String TRAP_TIMER = "Таймер трапок и пластов";
   private static final int MIN_X_INIT = Integer.MAX_VALUE;
   private static final String DEADLY = "Смертельный";
   private final List<StructureTimer.DetectedStructure> activeTimers;
   private static final String ROYAL = "Царский";
   private static final String NORMAL = "Обычный";
   private static final int MAX_Z_INIT = Integer.MIN_VALUE;
   private static final int MIN_TRAP_BLOCKS = 7;
   private static final String CUNNING = "Коварный";
   private static final String GHOSTLY = "Призрачный";
   private static final String INEVITABLE = "Неизбежный";
   private static final String AGONIZING = "Мучительный";
   private static final String PEARL = "Жемчужный";
   private static final int CLUSTER_RADIUS = 6;
   private static final int CHUNK_RADIUS = 9;
   private static final int MAX_Y_INIT = Integer.MIN_VALUE;
   private static final String CRUEL = "Жестокий";
   private static final int MAX_X_INIT = Integer.MIN_VALUE;
   private static final String STRUCTURE_TIMER = "Structure Timer";
   private static final int MIN_Z_INIT = Integer.MAX_VALUE;
   private static final String MYSTIC = "Мистический";
   private static final String DRAGON = "Драконий";
   private static final String CURSED = "Проклятый";
   private static final List<StructureTimer.StructurePattern> STRUCTURE_PATTERNS = Arrays.asList(
      new StructureTimer.StructurePattern(
         DRAGON, 30000L, Blocks.POLISHED_BASALT, Blocks.LODESTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE, Blocks.SMOOTH_STONE
      ),
      new StructureTimer.StructurePattern(
         MYSTIC, 15000L, Blocks.PURPUR_BLOCK, (Block)Blocks.STAINED_GLASS.purple(), Blocks.END_STONE_BRICKS, Blocks.PURPUR_PILLAR
      ),
      new StructureTimer.StructurePattern(DEADLY, 15000L, Blocks.MAGMA_BLOCK, Blocks.CHISELED_NETHER_BRICKS, Blocks.RED_NETHER_BRICKS, Blocks.NETHER_BRICKS),
      new StructureTimer.StructurePattern(
         CRUEL, 15000L, Blocks.GILDED_BLACKSTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.NETHERITE_BLOCK, Blocks.CRYING_OBSIDIAN
      ),
      new StructureTimer.StructurePattern(
         CUNNING, 15000L, Blocks.RED_NETHER_BRICKS, Blocks.CHISELED_NETHER_BRICKS, Blocks.NETHER_BRICKS, Blocks.NETHER_WART_BLOCK
      ),
      new StructureTimer.StructurePattern(CURSED, 15000L, Blocks.RESPAWN_ANCHOR, Blocks.CHISELED_POLISHED_BLACKSTONE, Blocks.BLACKSTONE, Blocks.CRYING_OBSIDIAN),
      new StructureTimer.StructurePattern(AGONIZING, 15000L, Blocks.NETHERITE_BLOCK, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.BLACKSTONE, Blocks.COAL_BLOCK),
      new StructureTimer.StructurePattern(
         ROYAL, 15000L, Blocks.NETHERITE_BLOCK, Blocks.POLISHED_DIORITE, Blocks.DIORITE, (Block)Blocks.STAINED_GLASS.lightGray()
      ),
      new StructureTimer.StructurePattern(NORMAL, 15000L, Blocks.COBBLESTONE, Blocks.ANDESITE, Blocks.DEAD_TUBE_CORAL_BLOCK),
      new StructureTimer.StructurePattern(NIGHTMARE, 15000L, Blocks.BLACKSTONE, Blocks.BONE_BLOCK, Blocks.POLISHED_BASALT),
      new StructureTimer.StructurePattern(SINISTER, 15000L, Blocks.INFESTED_MOSSY_STONE_BRICKS, Blocks.INFESTED_CRACKED_STONE_BRICKS, Blocks.LODESTONE),
      new StructureTimer.StructurePattern(PEARL, 15000L, Blocks.PRISMARINE, Blocks.PRISMARINE_BRICKS, Blocks.DARK_PRISMARINE),
      new StructureTimer.StructurePattern("Ледяная", 15000L, Blocks.PACKED_ICE, Blocks.ICE, Blocks.BLUE_ICE),
      new StructureTimer.StructurePattern(GHOSTLY, 15000L, Blocks.QUARTZ_PILLAR, Blocks.CHISELED_QUARTZ_BLOCK, (Block)Blocks.STAINED_GLASS.white()),
      new StructureTimer.StructurePattern(INEVITABLE, 15000L, Blocks.ANDESITE, Blocks.DEAD_TUBE_CORAL_BLOCK, Blocks.POLISHED_BASALT),
      new StructureTimer.StructurePattern(SINGULAR, 15000L, Blocks.COAL_BLOCK, (Block)Blocks.CONCRETE.black())
   );
   private static final int MAX_VERTICAL_HEIGHT = 5;
   private boolean pendingProcessing;

   private void processPendingDetections(long var1) {
      if (!this.pendingDetections.isEmpty()) {
         List<StructureTimer.BlockChangeEntry> var3 = this.dedupeByPosition(this.pendingDetections);
         this.pendingDetections.clear();

         for (List<StructureTimer.BlockChangeEntry> var5 : this.clusterDetections(var3)) {
            this.processGroup(var5, var1);
         }
      }
   }

   public void onBlockUpdate(BlockUpdateEvent var1) {
      if (mc.player != null && mc.level != null) {
         long var2 = System.currentTimeMillis();
         this.removeExpiredTimers();
         this.pruneCache(var2);
         if (this.findRoot(var1.getPos(), var1.getOldState(), var1.getNewState(), var2, this.pendingDetections)) {
            this.pendingProcessing = true;
         }
      }
   }

   public void onUpdate(UpdateEvent var1) {
      if (this.pendingProcessing && mc.player != null && mc.level != null) {
         this.pendingProcessing = false;
         this.processPendingDetections(System.currentTimeMillis());
      }
   }

   private List<List<StructureTimer.BlockChangeEntry>> clusterDetections(List<StructureTimer.BlockChangeEntry> var1) {
      if (var1.size() <= 1) {
         return List.of(var1);
      }

      int var2 = var1.size();
      int[] var3 = new int[var2];
      int var4 = 0;

      while (var4 < var2) {
         var3[var4] = var4++;
      }

      for (int var4x = 0; var4x < var2; var4x++) {
         for (int var5 = var4x + 1; var5 < var2; var5++) {
            if (this.findRoot(var1.get(var4x).pos, var1.get(var5).pos)) {
               this.findRoot(var3, var4x, var5);
            }
         }
      }

      Map<Integer, List<StructureTimer.BlockChangeEntry>> var4_2 = new HashMap<>();

      for (int var5 = 0; var5 < var2; var5++) {
         var4_2.computeIfAbsent(this.findRoot(var3, var5), var0 -> new ArrayList<>()).add(var1.get(var5));
      }

      return new ArrayList<>(var4_2.values());
   }

   private int findRoot(int[] var1, int var2) {
      while (var1[var2] != var2) {
         var1[var2] = var1[var1[var2]];
         var2 = var1[var2];
      }

      return var2;
   }

   private boolean hasTrapLikeBlock(List<StructureTimer.BlockChangeEntry> var1) {
      for (StructureTimer.BlockChangeEntry var3 : var1) {
         Block var4 = var3.block;
         if (var4 == Blocks.SNOW_BLOCK || this.findRoot(var4) || this.onBlockUpdate(var4)) {
            return true;
         }
      }

      return false;
   }

   private long resolveDuration(List<StructureTimer.BlockChangeEntry> var1) {
      StructureTimer.StructurePattern var2 = this.matchPattern(var1);
      return var2 != null ? var2.durationMillis : 15000L;
   }

   private boolean findRoot(Block var1) {
      return !(var1 instanceof SlabBlock)
         ? false
         : var1 != Blocks.OAK_SLAB
            && var1 != Blocks.SPRUCE_SLAB
            && var1 != Blocks.BIRCH_SLAB
            && var1 != Blocks.JUNGLE_SLAB
            && var1 != Blocks.ACACIA_SLAB
            && var1 != Blocks.DARK_OAK_SLAB
            && var1 != Blocks.CRIMSON_SLAB
            && var1 != Blocks.WARPED_SLAB;
   }

   public void onHudRender(HudRenderEvent var1) {
      if (mc.player != null && mc.level != null) {
         this.removeExpiredTimers();
         GuiGraphicsExtractor var2 = var1.getGraphics();
         int var3 = 0;
         if (mc.gui != null && mc.gui.hud.getBossOverlay() != null) {
            var3 = ((BossHealthOverlayMixin)mc.gui.hud.getBossOverlay()).getEvents().size();
         }

         int var4 = mc.getWindow().getGuiScaledWidth();
         int var5 = 12 + var3 * 19;

         for (StructureTimer.DetectedStructure var7 : this.activeTimers) {
            AABB var8 = this.getTimerBounds(var7);
            if (var8 != null) {
               long var9 = Math.max(0L, var7.durationMillis - var7.stopwatch.getElapsed());
               int var11 = (int)Math.ceil((float)var9 / 1000.0F);
               if (this.findRoot(var8)) {
                  int var12 = var4 / 2 - 91;
                  RoundedRectShader.drawBlurRectUniformDefault(var12, var5, 182.0F, 5.0F, ColorUtil.rgb(0, 0, 0, 120));
                  float var13_2 = Math.max(0.0F, Math.min(1.0F, 1.0F - (float)var7.stopwatch.getElapsed() / (float)var7.durationMillis));
                  int var14 = (int)(var13_2 * 182.0F);
                  if (var14 > 0) {
                     RoundedRectShader.drawBlurRectUniformDefault(var12, var5, var14, 5.0F, ColorUtil.rgb(255, 255, 255, 200));
                  }

                  String var15 = var7.kind.displayName + " | Осталось: " + var11 + " сек.";
                  int var16_2 = mc.font.width(var15);
                  var2.text(mc.font, var15, var4 / 2 - var16_2 / 2, var5 - 9, -1);
                  var5 += 10 + 9;
               } else {
                  Vec3 var12_2 = ProjectionHelper.getAabbCenter(var8);
                  Vector2f var13 = ProjectionHelper.createEntityBox(new Vec3(var12_2.x, var12_2.y + 0.5, var12_2.z));
                  if (var13 != null) {
                     String var14_2 = var7.kind.displayName + ": " + var11 + "с";
                     float var15_2 = 2.0F;
                     float var16 = FontManager.animatedFont[12].getStringWidth(var14_2);
                     float var17 = FontManager.animatedFont[12].getLineHeight();
                     float var18 = var16 + var15_2 * 2.0F;
                     float var19 = var17 + var15_2 * 2.0F;
                     float var20 = var13.x - var18 / 2.0F;
                     float var21 = var13.y - var19 / 2.0F;
                     ItemStack var22 = new ItemStack(var7.kind.iconItem);
                     float var23 = 0.75F;
                     float var24 = 16.0F * var23;
                     float var25 = var20 - var24 - 3.0F;
                     float var26 = var21 + (var19 - var24) / 2.0F;
                     RoundedRectShader.drawBlurRectUniformDefault(var25 - 1.5F, var26 - 1.5F, var24 + 3.0F, var24 + 3.0F, 0.0F, ColorUtil.rgb(0, 0, 0, 120));
                     var2.pose().pushMatrix();
                     var2.pose().translate(var25, var26);
                     var2.pose().scale(var23, var23);
                     var2.item(var22, 0, 0);
                     var2.pose().popMatrix();
                     RoundedRectShader.drawBlurRectUniformDefault(var20, var21, var18, var19, 0.0F, ColorUtil.rgb(0, 0, 0, 120));
                     FontManager.animatedFont[12].drawComponent(var2, var14_2, var20 + (var18 - var16) / 2.0F, var21 + (var19 - var17) / 2.0F, -1);
                  }
               }
            }
         }
      }
   }

   private boolean isTrapGroup(List<StructureTimer.BlockChangeEntry> var1) {
      if (this.hasTrapLikeBlock(var1)) {
         return true;
      }

      for (StructureTimer.BlockChangeEntry var3 : var1) {
         if (var3.block == Blocks.RESPAWN_ANCHOR) {
            return true;
         }
      }

      return false;
   }

   private boolean hasRecentNearbyPos(List<StructureTimer.BlockChangeEntry> var1, long var2) {
      if (this.structureExpiry.isEmpty()) {
         return false;
      }

      this.structureExpiry.entrySet().removeIf(var2x -> var2 - (Long)var2x.getValue() > 10000L);

      for (StructureTimer.BlockChangeEntry var5 : var1) {
         for (BlockPos var7 : this.structureExpiry.keySet()) {
            int var8 = Math.abs(var5.pos.getX() - var7.getX());
            int var9 = Math.abs(var5.pos.getY() - var7.getY());
            int var10 = Math.abs(var5.pos.getZ() - var7.getZ());
            if (var8 <= 5 && var9 <= 5 && var10 <= 5) {
               return true;
            }
         }
      }

      return false;
   }

   private void findRoot(int[] var1, int var2, int var3) {
      int var4 = this.findRoot(var1, var2);
      int var5 = this.findRoot(var1, var3);
      if (var4 != var5) {
         var1[var5] = var4;
      }
   }

   private void processGroup(List<StructureTimer.BlockChangeEntry> var1, long var2) {
      if (!var1.isEmpty()) {
         if (var1.size() == 1) {
            this.structureExpiry.put(var1.getFirst().pos.immutable(), var2);
         } else {
            boolean var4 = this.hasRecentNearbyPos(var1, var2);
            StructureTimer.StructurePattern var5 = this.matchPattern(var1);
            if (var5 != null) {
               boolean var6 = this.isTrapGroup(var1);
               if (var6) {
                  if (var1.size() >= 7) {
                     this.findRoot(var1, StructureTimer.StructureKind.TRAP, var5.name, var5.durationMillis, var2);
                  }
               } else {
                  List<StructureTimer.BlockChangeEntry> var7 = this.filterSolidBlocks(var1);
                  int var8 = var4 ? Math.max(3, 4) : 7;
                  if (var7.size() >= var8) {
                     StructureTimer.StructureKind var9 = this.classifyStructure(var7);
                     if (var9 == null) {
                        var9 = StructureTimer.StructureKind.HORZ;
                     }

                     this.findRoot(var7, var9, var5.name, var9.durationMillis, var2);
                  }
               }
            }
         }
      }
   }

   private boolean findRoot(BlockPos var1, ClientLevel var2) {
      return var2.hasChunk(var1.getX() >> 4, var1.getZ() >> 4);
   }

   private boolean findRoot(StructureTimer.DetectedStructure var1, StructureTimer.DetectedStructure var2, long var3) {
      if (Math.abs(var1.startTimeMillis - var2.startTimeMillis) > var3) {
         return false;
      }

      AABB var5 = this.getTimerBounds(var1);
      AABB var6 = this.getTimerBounds(var2);
      if (var5 != null && var6 != null) {
         if (var5.inflate(1.5).intersects(var6.inflate(1.5))) {
            return true;
         }

         Vec3 var7 = ProjectionHelper.getAabbCenter(var5);
         Vec3 var8 = ProjectionHelper.getAabbCenter(var6);
         int var9 = (int)Math.abs(var7.x - var8.x);
         int var10 = (int)Math.abs(var7.y - var8.y);
         int var11 = (int)Math.abs(var7.z - var8.z);
         return Math.max(Math.max(var9, var10), var11) <= 4;
      } else {
         return false;
      }
   }

   private boolean findRoot(AABB var1) {
      return mc.player != null && mc.player.getBoundingBox().intersects(var1.inflate(0.5));
   }

   private void pruneCache(long var1) {
      if (!this.structureTimers.isEmpty()) {
         this.structureTimers.entrySet().removeIf(var2 -> var1 > var2.getValue());
      }
   }

   public StructureTimer() {
      super(STRUCTURE_TIMER, TRAP_TIMER, Category.Visuals);
      this.structureTimers = new ConcurrentHashMap<>();
      this.structureExpiry = new ConcurrentHashMap<>();
      this.activeTimers = new CopyOnWriteArrayList<>();
      this.pendingDetections = new ArrayList<>();
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      EventBus.subscribe(this, BlockUpdateEvent.class, this::onBlockUpdate);
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
   }

   private StructureTimer.StructureKind classifyStructure(List<StructureTimer.BlockChangeEntry> var1) {
      int var2 = MIN_Y_INIT;
      int var3 = MAX_Y_INIT;
      int var4 = MIN_X_INIT;
      int var5 = MAX_X_INIT;
      int var6 = MIN_Z_INIT;
      int var7 = MAX_Z_INIT;

      for (StructureTimer.BlockChangeEntry var9_2 : var1) {
         int var10 = var9_2.pos.getX();
         int var11 = var9_2.pos.getY();
         int var12 = var9_2.pos.getZ();
         var2 = Math.min(var2, var11);
         var3 = Math.max(var3, var11);
         var4 = Math.min(var4, var10);
         var5 = Math.max(var5, var10);
         var6 = Math.min(var6, var12);
         var7 = Math.max(var7, var12);
      }

      int var8 = var3 - var2 + 1;
      int var9 = Math.max(0, var5 - var4);
      int var10 = Math.max(0, var7 - var6);
      if (var8 >= 4 && var8 <= 5) {
         return StructureTimer.StructureKind.VERT;
      } else if (var8 == 2) {
         return StructureTimer.StructureKind.HORZ;
      } else if (var8 > 2 || var9 < 2 && var10 < 2) {
         return var8 >= 4 ? StructureTimer.StructureKind.VERT : null;
      } else {
         return StructureTimer.StructureKind.HORZ;
      }
   }

   private boolean findRoot(BlockPos var1, int var2) {
      ChunkPos var3 = ChunkPos.containing(mc.player.blockPosition());
      ChunkPos var4 = ChunkPos.containing(var1);
      return Math.abs(var3.x() - var4.x()) <= var2 && Math.abs(var3.z() - var4.z()) <= var2;
   }

   private boolean findRoot(BlockPos var1, BlockPos var2) {
      int var3 = Math.abs(var1.getX() - var2.getX());
      int var4 = Math.abs(var1.getY() - var2.getY());
      int var5 = Math.abs(var1.getZ() - var2.getZ());
      return var3 <= 6 && var4 <= 6 && var5 <= 6;
   }

   private List<StructureTimer.BlockChangeEntry> filterSolidBlocks(List<StructureTimer.BlockChangeEntry> var1) {
      List<StructureTimer.BlockChangeEntry> var2 = new ArrayList<>();

      for (StructureTimer.BlockChangeEntry var4 : var1) {
         if (var4.block != null && var4.block.defaultBlockState().blocksMotion()) {
            var2.add(var4);
         }
      }

      return var2;
   }

   private StructureTimer.StructurePattern matchPattern(List<StructureTimer.BlockChangeEntry> var1) {
      StructureTimer.StructurePattern var2 = this.matchDragonPattern(var1);
      if (var2 != null) {
         return var2;
      }

      Set<Block> var3 = this.collectPatternBlocks(var1);

      for (StructureTimer.StructurePattern var5 : STRUCTURE_PATTERNS) {
         if (var3.containsAll(var5.blocks)) {
            return var5;
         }
      }

      return null;
   }

   @Override
   public void onDisable() {
      this.structureStates.clear();
      this.structureTimers.clear();
      this.structureExpiry.clear();
      this.activeTimers.clear();
      this.pendingDetections.clear();
      this.pendingProcessing = false;
   }

   private List<StructureTimer.BlockChangeEntry> dedupeByPosition(List<StructureTimer.BlockChangeEntry> var1) {
      Map<BlockPos, StructureTimer.BlockChangeEntry> var2 = new HashMap<>();

      for (StructureTimer.BlockChangeEntry var4 : var1) {
         var2.put(var4.pos, var4);
      }

      return new ArrayList<>(var2.values());
   }

   private List<BlockPos> collectPositions(List<StructureTimer.BlockChangeEntry> var1) {
      List<BlockPos> var2 = new ArrayList<>(var1.size());

      for (StructureTimer.BlockChangeEntry var4 : var1) {
         var2.add(var4.pos);
      }

      return var2;
   }

   private boolean onBlockUpdate(Block var1) {
      return !(var1 instanceof StairBlock)
         ? false
         : var1 != Blocks.OAK_STAIRS
            && var1 != Blocks.SPRUCE_STAIRS
            && var1 != Blocks.BIRCH_STAIRS
            && var1 != Blocks.JUNGLE_STAIRS
            && var1 != Blocks.ACACIA_STAIRS
            && var1 != Blocks.DARK_OAK_STAIRS
            && var1 != Blocks.CRIMSON_STAIRS
            && var1 != Blocks.WARPED_STAIRS;
   }

   private StructureTimer.StructurePattern matchDragonPattern(List<StructureTimer.BlockChangeEntry> var1) {
      Set<Block> var2 = new HashSet<>();

      for (StructureTimer.BlockChangeEntry var4 : var1) {
         if (var4.block != null) {
            var2.add(var4.block);
         }
      }

      Set<Block> var3 = new HashSet<>(
         Arrays.asList(Blocks.POLISHED_BASALT, Blocks.LODESTONE, Blocks.POLISHED_BLACKSTONE_BRICKS, Blocks.POLISHED_BLACKSTONE, Blocks.SMOOTH_STONE)
      );
      boolean var4_2 = var2.contains(Blocks.RESPAWN_ANCHOR);
      boolean var5 = var2.contains(Blocks.SMOOTH_STONE_SLAB);
      int var6 = 0;

      for (Block var8 : var3) {
         if (var2.contains(var8)) {
            var6++;
         }
      }

      return var6 >= 3 && (var4_2 || var5) && this.hasTrapLikeBlock(var1) ? STRUCTURE_PATTERNS.getFirst() : null;
   }

   private List<BlockPos> collectPlacedInAirPositions(List<StructureTimer.BlockChangeEntry> var1) {
      List<BlockPos> var2 = new ArrayList<>();

      for (StructureTimer.BlockChangeEntry var4 : var1) {
         if (var4.placedInAir) {
            var2.add(var4.pos);
         }
      }

      return var2;
   }

   private Set<Block> collectPatternBlocks(List<StructureTimer.BlockChangeEntry> var1) {
      Set<Block> var2 = new HashSet<>();

      for (StructureTimer.BlockChangeEntry var4 : var1) {
         if (var4.block != null && !this.findRoot(var4.block) && !this.onBlockUpdate(var4.block) && var4.block != Blocks.SNOW_BLOCK) {
            var2.add(var4.block);
         }
      }

      return var2;
   }

   private StructureTimer.DetectedStructure mergeNearbyTimers(StructureTimer.DetectedStructure var1) {
      if (this.activeTimers.isEmpty()) {
         return var1;
      }

      long var2 = 500L;
      if (this.computeBounds(var1.blockChanges) == null) {
         return var1;
      }

      StructureTimer.DetectedStructure var4 = var1;

      while (true) {
         List<StructureTimer.DetectedStructure> var5 = new ArrayList<>();

         for (StructureTimer.DetectedStructure var7_2 : this.activeTimers) {
            if (this.findRoot(var4, var7_2, 500L)) {
               var5.add(var7_2);
            }
         }

         if (var5.isEmpty()) {
            return var4;
         }

         Map<BlockPos, StructureTimer.BlockChangeEntry> var6 = new HashMap<>();

         for (StructureTimer.BlockChangeEntry var8_3 : var4.blockChanges) {
            var6.put(var8_3.pos, var8_3);
         }

         for (StructureTimer.DetectedStructure var8 : var5) {
            for (StructureTimer.BlockChangeEntry var10_2 : var8.blockChanges) {
               var6.putIfAbsent(var10_2.pos, var10_2);
            }
         }

         List<StructureTimer.BlockChangeEntry> var7 = new ArrayList<>(var6.values());
         StructureTimer.StructureKind var8_2 = var4.kind;
         if (var8_2 != StructureTimer.StructureKind.TRAP) {
            boolean var9_2 = false;

            for (StructureTimer.DetectedStructure var11 : var5) {
               if (var11.kind == StructureTimer.StructureKind.TRAP) {
                  var9_2 = true;
                  break;
               }
            }

            if (var9_2) {
               var8_2 = StructureTimer.StructureKind.TRAP;
            } else {
               StructureTimer.StructureKind var10 = this.classifyStructure(var7);
               if (var10 != null) {
                  var8_2 = var10;
               }
            }
         }

         String var9 = var4.patternName;
         if (var9 == null) {
            for (StructureTimer.DetectedStructure var11 : var5) {
               if (var11.patternName != null) {
                  var9 = var11.patternName;
                  break;
               }
            }
         }

         long var10_3 = var4.startTimeMillis;

         for (StructureTimer.DetectedStructure var13 : var5) {
            var10_3 = Math.min(var10_3, var13.startTimeMillis);
         }

         long var12 = var8_2 == StructureTimer.StructureKind.TRAP ? this.resolveDuration(var7) : var8_2.durationMillis;
         var4 = new StructureTimer.DetectedStructure(var7, var8_2, var9, var12, var10_3);
         this.activeTimers.removeAll(var5);
      }
   }

   private void findRoot(List<StructureTimer.BlockChangeEntry> var1, StructureTimer.StructureKind var2, String var3, long var4, long var6) {
      StructureTimer.DetectedStructure var8 = new StructureTimer.DetectedStructure(new ArrayList<>(var1), var2, var3, var4, var6);
      StructureTimer.DetectedStructure var9 = this.mergeNearbyTimers(var8);
      this.activeTimers.add(var9);
   }

   private boolean findRoot(BlockPos var1, BlockState var2, BlockState var3, long var4, List<StructureTimer.BlockChangeEntry> var6) {
      BlockPos var7 = var1.immutable();
      if (!this.findRoot(var7, 9)) {
         return false;
      }

      if (!this.findRoot(var7, mc.level)) {
         return false;
      }

      Long var8 = this.structureTimers.get(var7);
      if (var8 != null && var4 <= var8) {
         return false;
      }

      BlockState var9 = this.structureStates.get(var7);
      if (var3 != null && !var3.isAir()) {
         if (var9 != null && var9.getBlock() == var3.getBlock()) {
            return false;
         }

         this.structureStates.put(var7, var3);
         this.structureTimers.put(var7, var4 + 5000L);
         boolean var10 = var2 != null && var2.isAir();
         var6.add(new StructureTimer.BlockChangeEntry(var7, var3.getBlock(), var4, var10));
         return true;
      } else {
         this.structureStates.put(var7, var3);
         return false;
      }
   }

   private void removeExpiredTimers() {
      if (!this.activeTimers.isEmpty()) {
         this.activeTimers.removeIf(var0 -> var0.stopwatch.hasElapsed(var0.durationMillis));
      }
   }

   private AABB computeBounds(List<StructureTimer.BlockChangeEntry> var1) {
      List<BlockPos> var2 = this.collectPlacedInAirPositions(var1);
      return var2.isEmpty() ? ProjectionHelper.createEntityBox(this.collectPositions(var1)) : ProjectionHelper.createEntityBox(var2);
   }

   private AABB getTimerBounds(StructureTimer.DetectedStructure var1) {
      List<BlockPos> var2 = this.collectPlacedInAirPositions(var1.blockChanges);
      return var2.isEmpty() ? ProjectionHelper.createEntityBox(this.collectPositions(var1.blockChanges)) : ProjectionHelper.createEntityBox(var2);
   }

   private static final class BlockChangeEntry {
      final long changedAtMillis;
      final boolean placedInAir;
      final Block block;
      final BlockPos pos;

      BlockChangeEntry(BlockPos var1, Block var2, long var3, boolean var5) {
         this.pos = var1.immutable();
         this.block = var2;
         this.changedAtMillis = var3;
         this.placedInAir = var5;
      }
   }

   private static final class DetectedStructure {
      final long durationMillis;
      final List<StructureTimer.BlockChangeEntry> blockChanges;
      final Stopwatch stopwatch;
      final long startTimeMillis;
      final String patternName;
      final StructureTimer.StructureKind kind;

      DetectedStructure(List<StructureTimer.BlockChangeEntry> var1, StructureTimer.StructureKind var2, String var3, long var4, long var6) {
         this.blockChanges = var1;
         this.kind = var2;
         this.patternName = var3;
         this.durationMillis = var4;
         this.startTimeMillis = var6;
         this.stopwatch = new Stopwatch();
      }
   }

   private enum StructureKind {
      TRAP(15000L, "Трапка", Items.NETHERITE_SCRAP),
      VERT(20000L, "Пласт", Items.DRIED_KELP),
      HORZ(60000L, "Пласт", Items.DRIED_KELP);

      final long durationMillis;
      final String displayName;
      final Item iconItem;

      StructureKind(long var3, String var5, Item var6) {
         this.durationMillis = var3;
         this.displayName = var5;
         this.iconItem = var6;
      }
   }

   private static final class StructurePattern {
      final long durationMillis;
      final String name;
      final Set<Block> blocks;

      StructurePattern(String var1, long var2, Block... var4) {
         this.name = var1;
         this.durationMillis = var2;
         this.blocks = new HashSet<>(Arrays.asList(var4));
      }
   }
}
