package sg.ec;

import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;

public class NoFluid extends Module {
   private static final String WATER_LABEL = "Вода";
   private static final String NO_RENDER_WATER_LAVA = "Не рисует воду и лаву по выбранным фильтрам (Не работает с Sodium)";
   private static final String LAVA_LABEL = "Лава";
   private static final String NOFLUID = "NoFluid";
   public static BooleanGroupSetting hideGroup = new BooleanGroupSetting(
      NoFluid.HIDE, new BooleanSetting(WATER_LABEL, true), new BooleanSetting(NoFluid.LAVA_LABEL, false)
   );
   private static final String HIDE = "Скрывать";
   private boolean hideWater;
   private boolean hideLava;

   private void onFluidRender(FluidRenderEvent var1) {
      if (hideGroup.enabledFor(WATER_LABEL) || hideGroup.enabledFor(LAVA_LABEL)) {
         FluidState var2 = var1.getFluidState();
         if (hideGroup.enabledFor(WATER_LABEL) && var2.is(FluidTags.WATER)) {
            var1.setCancelled(true);
         } else {
            if (hideGroup.enabledFor(LAVA_LABEL) && var2.is(FluidTags.LAVA)) {
               var1.setCancelled(true);
            }
         }
      }
   }

   @Override
   public void onDisable() {
      super.onDisable();
      this.reloadChunks();
   }

   private void reloadChunks() {
      if (mc.level != null && mc.levelRenderer != null) {
         mc.levelRenderer.invalidateCompiledGeometry(mc.level, mc.options, mc.gameRenderer.mainCamera(), mc.getBlockColors());
      }
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.hideWater = hideGroup.enabledFor(WATER_LABEL);
      this.hideLava = hideGroup.enabledFor(LAVA_LABEL);
      this.reloadChunks();
   }

   public NoFluid() {
      super(NOFLUID, NO_RENDER_WATER_LAVA, Category.Visuals);
      EventBus.subscribe(this, FluidRenderEvent.class, this::onFluidRender);
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(hideGroup);
   }

   private void onUpdate(UpdateEvent var1) {
      if (this.isEnabled()) {
         boolean var2 = hideGroup.enabledFor(WATER_LABEL);
         boolean var3 = hideGroup.enabledFor(LAVA_LABEL);
         if (var2 != this.hideWater || var3 != this.hideLava) {
            this.hideWater = var2;
            this.hideLava = var3;
            this.reloadChunks();
         }
      }
   }
}
