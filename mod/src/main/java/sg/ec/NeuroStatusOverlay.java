package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class NeuroStatusOverlay implements MinecraftAccess {
   private static final int COLOR_000000 = -1342177280;
   private static final String MODE_NEURO = "Neuro";
   private final NeuroTrainer trainer;

   public NeuroStatusOverlay(NeuroTrainer var1) {
      this.trainer = var1;
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.trainer.pauseRecording();
   }

   public void onHudRender(HudRenderEvent var1) {
      if (mc.player != null && !mc.gui.hud.isHidden()) {
         AttackAura var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(AttackAura.class);
         if (this.trainer.isRecording() || this.trainer.isTraining() || var2 != null && var2.isEnabled() && var2.getRotation().isMode(MODE_NEURO)) {
            String var3 = this.trainer.getStatusText();
            var3 = mc.font.plainSubstrByWidth(var3, window.getGuiScaledWidth() - 24);
            GuiGraphicsExtractor var4 = var1.getGraphics();
            int var5 = mc.font.width(var3);
            int var6 = (window.getGuiScaledWidth() - var5) / 2;
            var4.fill(var6 - 6, 13, var6 + var5 + 6, 23 + 9, COLOR_000000);
            var4.text(mc.font, var3, var6, 18, -1, true);
         }
      }
   }
}
