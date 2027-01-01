package baritone.api.utils;

import baritone.api.BaritoneAPI;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

public interface IPlayerController {
   void windowClick(int var1, int var2, int var3, ContainerInput var4, Player var5);

   GameType getGameType();

   boolean onPlayerDamageBlock(BlockPos var1, Direction var2);

   void syncHeldItem();

   void setHittingBlock(boolean var1);

   InteractionResult processRightClick(LocalPlayer var1, Level var2, InteractionHand var3);

   boolean clickBlock(BlockPos var1, Direction var2);

   InteractionResult processRightClickBlock(LocalPlayer var1, Level var2, InteractionHand var3, BlockHitResult var4);

   default double getBlockReachDistance() {
      return this.getGameType().isCreative() ? 5.0 : BaritoneAPI.getSettings().blockReachDistance.value.floatValue();
   }

   boolean hasBrokenBlock();

   void resetBlockRemoving();
}
