package sg.mx;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.BlockPlaceEvent;
import sg.ec.EventBus;
import sg.ec.ObsidianPlaceEvent;

@Mixin(Block.class)
public abstract class BlockMixin {
   @Inject(method = "setPlacedBy", at = @At("HEAD"))
   private void setPlacedBy(Level var1, BlockPos var2, BlockState var3, @Nullable LivingEntity var4, ItemStack var5, CallbackInfo var6) {
      if (var1.isClientSide() && var4 instanceof LocalPlayer && var4.level() == var1) {
         EventBus.post(new BlockPlaceEvent(var2.immutable(), var3));
      }

      if (var3.is(Blocks.OBSIDIAN)) {
         EventBus.post(new ObsidianPlaceEvent((Block)(Object) this, var2));
      }
   }
}
