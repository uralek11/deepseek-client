package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.CapeLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.CosmeticCategory;
import sg.ec.CosmeticEntry;
import sg.ec.EntityRenderDataCache;
import sg.ec.DeepSeekClient;

@Mixin(CapeLayer.class)
public abstract class CapeLayerMixin {
   @Shadow
   @Final
   private HumanoidModel<AvatarRenderState> model;

   @Shadow
   private boolean hasLayer(ItemStack var1, LayerType var2) {
      throw new AssertionError();
   }

   @Inject(
      method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/AvatarRenderState;FF)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private void renderCosmeticCape(PoseStack var1, SubmitNodeCollector var2, int var3, AvatarRenderState var4, float var5, float var6, CallbackInfo var7) {
      CosmeticEntry var8 = EntityRenderDataCache.getEntry(var4);
      if (var8 == null || var8.getCategory() == CosmeticCategory.CAPE) {
         if (var8 == null) {
            DeepSeekClient var9 = DeepSeekClient.getInstance();
            if (var9 == null || var9.getCosmeticManager() == null) {
               return;
            }

            var8 = var9.getCosmeticManager().resolveDefaultType(CosmeticCategory.CAPE, var4.id);
         }

         Identifier var9_2 = var8 == null ? null : var8.getTexture();
         if (var9_2 != null) {
            var7.cancel();
            if (!var4.isInvisible && !var4.isSpectator && var4.showCape && !this.hasLayer(var4.chestEquipment, LayerType.WINGS)) {
               var1.pushPose();
               if (this.hasLayer(var4.chestEquipment, LayerType.HUMANOID)) {
                  var1.translate(0.0F, -0.053125F, 0.06875F);
               }

               var2.submitModel(this.model, var4, var1, RenderTypes.entitySolid(var9_2), var3, OverlayTexture.NO_OVERLAY, var4.outlineColor, null);
               var1.popPose();
            }
         }
      }
   }
}
