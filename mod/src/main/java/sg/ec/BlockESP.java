package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

public class BlockESP extends Module {
   private int updateTimer;
   private static final String BLOCK_ESP = "Подсвечивает выбранные блоки через стены";
   private static final String BLOCK_ESP_NAME = "Block ESP";
   private final BooleanSetting minecartLabels;
   private final List<BlockESP.EspBox> blockBoxes;
   private static final String RADIUS_SETTING = "Радиус";
   private final NumberSetting radius;
   private final Map<Identifier, Integer> blockColors;
   private static final String FILL = "Заливка";
   private final BooleanSetting fill;
   private static final String MINECART_LABELS = "Подписи вагонеток";

   public void renderMinecartLabels(HudRenderEvent var1) {
      if (this.isEnabled() && this.minecartLabels.get() && mc.level != null && mc.player != null) {
         if (!this.blockColors.isEmpty()) {
            float var2 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
            int var3 = this.radius.get().intValue();

            for (Entity var5 : mc.level.entitiesForRendering()) {
               Integer var6 = this.getEntityColor(var5);
               if (var6 != null && !(var5.distanceTo(mc.player) > var3)) {
                  Identifier var7 = BuiltInRegistries.ENTITY_TYPE.getKey(var5.getType());
                  String var8 = MinecartNames.getDisplayName(var7);
                  if (var8 != null) {
                     double var9 = Mth.lerp(var2, var5.xo, var5.getX());
                     double var11 = Mth.lerp(var2, var5.yo, var5.getY());
                     double var13 = Mth.lerp(var2, var5.zo, var5.getZ());
                     Vec3 var15 = new Vec3(var9, var11 + var5.getBbHeight() + 0.4, var13);
                     Vector2f var16 = ProjectionHelper.createEntityBox(var15);
                     if (var16 != null) {
                        float var17 = FontManager.animatedFont[15].getStringWidth(var8);
                        FontManager.animatedFont[15].drawComponent(var1.getGraphics(), var8, var16.x - var17 / 2.0F, var16.y, 0xFF000000 | var6 & 16777215);
                     }
                  }
               }
            }
         }
      }
   }

   public BlockESP() {
      super(BLOCK_ESP_NAME, BLOCK_ESP, Category.Visuals);
      this.radius = new NumberSetting(RADIUS_SETTING, 32.0F, 8.0F, 128.0F, 1.0F);
      this.fill = new BooleanSetting(FILL, true);
      this.minecartLabels = new BooleanSetting(MINECART_LABELS, true);
      this.blockBoxes = new ArrayList<>();
      this.blockColors = new HashMap<>();
      this.updateTimer = 0;
      EventBus.subscribe(this, UpdateEvent.class, this::refreshCache);
      EventBus.subscribe(this, WorldRenderEvent.class, this::getEntityColor);
      EventBus.subscribe(this, HudRenderEvent.class, this::renderMinecartLabels);
      this.addSettings(this.radius, this.fill, this.minecartLabels);
   }

   private Integer getEntityColor(Entity var1) {
      if (this.blockColors.isEmpty()) {
         return null;
      }

      Identifier var2 = BuiltInRegistries.ENTITY_TYPE.getKey(var1.getType());
      return this.blockColors.get(var2);
   }

   public void getEntityColor(WorldRenderEvent var1) {
      if (this.isEnabled() && mc.level != null && mc.player != null) {
         boolean var2 = !this.blockColors.isEmpty();
         if (!this.blockBoxes.isEmpty() || var2) {
            for (BlockESP.EspBox var4 : this.blockBoxes) {
               WorldEspShader.flushShapes(var4.box(), var4.color(), this.fill.get(), true);
            }

            if (var2) {
               float var3 = var1.getDeltaTracker().getGameTimeDeltaPartialTick(false);
               int var4_2 = this.radius.get().intValue();

               for (Entity var6 : mc.level.entitiesForRendering()) {
                  Integer var7 = this.getEntityColor(var6);
                  if (var7 != null && !(var6.distanceTo(mc.player) > var4_2)) {
                     AABB var8 = this.getEntityColor(var6, var3).inflate(0.001);
                     WorldEspShader.flushShapes(var8, var7, this.fill.get(), true);
                  }
               }
            }

            WorldEspShader.render(var1.getModelViewMatrix(), var1.getProjectionMatrix());
         }
      }
   }

   public void refreshCache(UpdateEvent var1) {
      if (mc.level != null && mc.player != null) {
         if (++this.updateTimer >= 5) {
            this.updateTimer = 0;
            BlockESPManager var2 = DeepSeekClient.getInstance().getBlockESPManager();
            if (var2 == null) {
               this.blockBoxes.clear();
               this.blockColors.clear();
            } else {
               List<BlockESPManager.EspBlockEntry> var3 = var2.getBlocks();
               if (var3.isEmpty()) {
                  this.blockBoxes.clear();
                  this.blockColors.clear();
               } else {
                  Map<Block, Integer> var4 = new HashMap<>();
                  this.blockColors.clear();

                  for (BlockESPManager.EspBlockEntry var6_2 : var3) {
                     String var7_2 = var6_2.getBlock();
                     if (var7_2 != null && !var7_2.isEmpty()) {
                        Identifier var8 = IdentifierHelper.resolveBlockId(var7_2);
                        if (var8 != null) {
                           Block var9_2 = BuiltInRegistries.BLOCK.get(var8).<Block>map(Reference::value).orElse(null);
                           if (var9_2 != null && var9_2 != Blocks.AIR) {
                              var4.put(var9_2, var6_2.getColor());
                           }
                        } else {
                           Identifier var9 = MinecartNames.resolveMinecartId(var7_2);
                           if (var9 != null) {
                              this.blockColors.put(var9, var6_2.getColor());
                           }
                        }
                     }
                  }

                  this.blockBoxes.clear();
                  if (!var4.isEmpty()) {
                     int var5 = this.radius.get().intValue();
                     BlockPos var6 = mc.player.blockPosition();

                     for (int var7 = -var5; var7 <= var5; var7++) {
                        for (int var8_2 = -var5; var8_2 <= var5; var8_2++) {
                           for (int var9_3 = -var5; var9_3 <= var5; var9_3++) {
                              BlockPos var10 = var6.offset(var7, var8_2, var9_3);
                              if (mc.level.hasChunkAt(var10)) {
                                 Block var11 = mc.level.getBlockState(var10).getBlock();
                                 Integer var12 = var4.get(var11);
                                 if (var12 != null) {
                                    AABB var13 = new AABB(var10.getX(), var10.getY(), var10.getZ(), var10.getX() + 1, var10.getY() + 1, var10.getZ() + 1)
                                       .inflate(0.001);
                                    this.blockBoxes.add(new BlockESP.EspBox(var13, var12));
                                 }
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      } else {
         this.blockBoxes.clear();
         this.blockColors.clear();
      }
   }

   private AABB getEntityColor(Entity var1, float var2) {
      double var3 = Mth.lerp(var2, var1.xo, var1.getX());
      double var5 = Mth.lerp(var2, var1.yo, var1.getY());
      double var7 = Mth.lerp(var2, var1.zo, var1.getZ());
      return var1.getBoundingBox().move(var3 - var1.getX(), var5 - var1.getY(), var7 - var1.getZ());
   }

   private record EspBox(AABB box, int color) {
   }
}
