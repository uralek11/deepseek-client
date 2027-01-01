package sg.ec;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class CosmeticRenderer implements MinecraftAccess {
   private static final Logger LOGGER = LoggerFactory.getLogger("DeepSeek Cosmetics Render");
   // Чтобы не спамить лог 20 раз в секунду одной и той же ошибкой, если Clawd всё же падает.
   private static boolean clawdErrorLogged;

   private static void renderClawdSafely(HumanoidRenderEvent var1, AvatarRenderState var2) {
      try {
         ClawdPetRenderer.renderOnBody(var1.getPoseStack(), var1.getSubmitNodeCollector(), var2.lightCoords, var1.getModel());
      } catch (Throwable var3) {
         if (!clawdErrorLogged) {
            clawdErrorLogged = true;
            LOGGER.error("Clawd pet render failed, it will stay invisible until this is fixed", var3);
         }
      }
   }

   public void onHumanoidRender(HumanoidRenderEvent var1) {
      if (mc.player != null && var1.getRenderState() instanceof AvatarRenderState var2) {
         if (!var2.isSpectator && !var2.isInvisible) {
            CosmeticManager var3 = DeepSeekClient.getInstance().getCosmeticManager();
            CosmeticEntry var4 = EntityRenderDataCache.removeEntry(var1.getRenderState());
            if (var4 == null) {
               for (CosmeticEntry var6 : var3.getEquippedEntries(var2.id)) {
                  if (var6.getCategory() == CosmeticCategory.PET && var6.getId() == ClawdPetRenderer.COSMETIC_ID) {
                     renderClawdSafely(var1, var2);
                  } else {
                     CosmeticModel var7 = var3.getEquippedEntries(var6);
                     CosmeticModelRenderer.renderCube().renderCube(var7, var1.getPoseStack(), var1.getSubmitNodeCollector(), var2.lightCoords, var1.getModel());
                  }
               }
            } else if (var4.getCategory() == CosmeticCategory.PET && var4.getId() == ClawdPetRenderer.COSMETIC_ID) {
               renderClawdSafely(var1, var2);
            } else if (var4.getCategory() != CosmeticCategory.CAPE) {
               CosmeticModel var5 = var3.getEquippedEntries(var4);
               CosmeticModelRenderer.renderCube().renderCube(var5, var1.getPoseStack(), var1.getSubmitNodeCollector(), var2.lightCoords, var1.getModel());
            }
         }
      }
   }

   public CosmeticRenderer() {
      EventBus.subscribe(this, HumanoidRenderEvent.class, this::onHumanoidRender);
   }
}
