package sg.mx;

import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Optional;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.EquipmentLayerRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.resources.model.EquipmentClientInfo.Dyeable;
import net.minecraft.client.resources.model.EquipmentClientInfo.Layer;
import net.minecraft.client.resources.model.EquipmentClientInfo.LayerType;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ARGB;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.equipment.EquipmentAsset;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ArmorRenderEvent;
import sg.ec.EventBus;

@Mixin(EquipmentLayerRenderer.class)
public class EquipmentLayerRendererMixin {
   @Unique
   private ArmorRenderEvent armorRenderEvent;

   @Inject(
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
      at = @At("HEAD"),
      cancellable = true
   )
   private <S> void captureArmorStack(
      LayerType var1,
      ResourceKey<EquipmentAsset> var2,
      Model<? super S> var3,
      S var4,
      ItemStack var5,
      PoseStack var6,
      SubmitNodeCollector var7,
      int var8,
      @Nullable Identifier var9,
      int var10,
      int var11,
      CallbackInfo var12
   ) {
      boolean var13 = var1 == LayerType.HUMANOID || var1 == LayerType.HUMANOID_BABY || var1 == LayerType.HUMANOID_LEGGINGS;
      this.armorRenderEvent = new ArmorRenderEvent(var5, var13 && var4 instanceof AvatarRenderState);
      EventBus.post(this.armorRenderEvent);
      if (this.armorRenderEvent.isCancelled()) {
         var12.cancel();
      }
   }

   @Redirect(
      method = "renderLayers(Lnet/minecraft/client/resources/model/EquipmentClientInfo$LayerType;Lnet/minecraft/resources/ResourceKey;Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/world/item/ItemStack;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/resources/Identifier;II)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/layers/EquipmentLayerRenderer;getColorForLayer(Lnet/minecraft/client/resources/model/EquipmentClientInfo$Layer;I)I"
      )
   )
   private int applyArmorRenderColor(Layer var1, int var2) {
      int var3 = colorForLayer(var1, var2);
      ArmorRenderEvent var4 = this.armorRenderEvent;
      if (var4 != null && var4.getColor() != -1) {
         var3 = ARGB.multiply(var3, var4.getColor());
      }

      return var3;
   }

   @Unique
   private static int colorForLayer(Layer var0, int var1) {
      Optional<Dyeable> var2 = var0.dyeable();
      if (var2.isPresent()) {
         int var3 = var2.get().colorWhenUndyed().<Integer>map(ARGB::opaque).orElse(0);
         return var1 != 0 ? var1 : var3;
      } else {
         return -1;
      }
   }
}
