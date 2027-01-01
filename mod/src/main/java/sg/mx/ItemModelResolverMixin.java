package sg.mx;

import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.CosmeticCategory;
import sg.ec.CosmeticEntry;
import sg.ec.CosmeticManager;
import sg.ec.ItemIconRenderer;
import sg.ec.DeepSeekClient;

@Mixin(ItemModelResolver.class)
public final class ItemModelResolverMixin {
   private static final String DEEPSEEK = "deepseek";
   private static final String ITEM_REPLACER_SWORD = "item_replacer/sword/";

   @Inject(method = "updateForTopItem", at = @At("RETURN"))
   private void deepseek$claimCosmeticPreview(
      ItemStackRenderState var1, ItemStack var2, ItemDisplayContext var3, @Nullable Level var4, @Nullable ItemOwner var5, int var6, CallbackInfo var7
   ) {
      ItemIconRenderer.storePendingBounds(var1);
   }

   @ModifyVariable(method = "appendItemLayers", at = @At("STORE"), ordinal = 0)
   private Identifier deepseek$replaceSwordModel(
      Identifier var1, ItemStackRenderState var2, ItemStack var3, ItemDisplayContext var4, @Nullable Level var5, @Nullable ItemOwner var6, int var7
   ) {
      if (!var3.is(ItemTags.SWORDS)) {
         return var1;
      }

      if (var1 != null && var1.getNamespace().equals(DEEPSEEK) && var1.getPath().startsWith(ITEM_REPLACER_SWORD)) {
         return var1;
      }

      DeepSeekClient var8 = DeepSeekClient.getInstance();
      if (var8 == null) {
         return var1;
      }

      CosmeticManager var9 = var8.getCosmeticManager();
      if (var9 == null) {
         return var1;
      }

      CosmeticEntry var10 = var6 instanceof Player var11
         ? var9.resolveDefaultType(CosmeticCategory.SWORD, var11)
         : (var6 == null && var4 == ItemDisplayContext.GUI ? var9.resolveDefaultType(CosmeticCategory.SWORD) : null);
      return var10 != null && var10.getItemModel() != null ? var10.getItemModel() : var1;
   }
}
