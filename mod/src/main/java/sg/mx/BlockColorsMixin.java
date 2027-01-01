package sg.mx;

import java.util.List;
import java.util.Set;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import sg.ec.Ambience;

@Mixin(BlockColors.class)
public class BlockColorsMixin {
   @Unique
   private static final Block[] allLeaves = new Block[]{
      Blocks.OAK_LEAVES,
      Blocks.SPRUCE_LEAVES,
      Blocks.BIRCH_LEAVES,
      Blocks.JUNGLE_LEAVES,
      Blocks.ACACIA_LEAVES,
      Blocks.CHERRY_LEAVES,
      Blocks.DARK_OAK_LEAVES,
      Blocks.PALE_OAK_LEAVES,
      Blocks.MANGROVE_LEAVES,
      Blocks.AZALEA_LEAVES,
      Blocks.FLOWERING_AZALEA_LEAVES
   };

   @Inject(method = "createDefault", at = @At("RETURN"))
   private static void installAmbienceLeafTints(CallbackInfoReturnable<BlockColors> var0) {
      BlockColors var1 = (BlockColors)var0.getReturnValue();

      for (Block var5 : allLeaves) {
         BlockState var6 = var5.defaultBlockState();
         BlockTintSource var7 = var1.getTintSource(var6, 0);
         var1.register(List.of(wrapWithAmbience(var7)), new Block[]{var5});
      }
   }

   @Unique
   private static BlockTintSource wrapWithAmbience(final BlockTintSource var0) {
      return new BlockTintSource() {
         public int color(BlockState var1) {
            int var2 = var0 == null ? -1 : var0.color(var1);
            return Ambience.tintColor(var2, Ambience.TintTarget.FOLIAGE);
         }

         public int colorInWorld(BlockState var1, BlockAndTintGetter var2, BlockPos var3) {
            int var4 = var0 == null ? -1 : var0.colorInWorld(var1, var2, var3);
            return Ambience.tintColor(var4, Ambience.TintTarget.FOLIAGE);
         }

         public int colorAsTerrainParticle(BlockState var1, BlockAndTintGetter var2, BlockPos var3) {
            int var4 = var0 == null ? -1 : var0.colorAsTerrainParticle(var1, var2, var3);
            return Ambience.tintColor(var4, Ambience.TintTarget.FOLIAGE);
         }

         public Set<Property<?>> relevantProperties() {
            return var0 == null ? Set.of() : var0.relevantProperties();
         }
      };
   }
}
