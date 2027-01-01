package sg.ec;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Items;
import net.minecraft.world.scores.Objective;

public class AnarchySwitcher implements MinecraftAccess {
   private static final Stopwatch STEP_STOPWATCH = new Stopwatch();
   private static AnarchySwitcher.SwitchStep state = AnarchySwitcher.SwitchStep.IDLE;
   private static int currentGrief = -1;
   private static final String GRIEFER_SURVIVAL = "ГРИФЕРСКОЕ ВЫЖИВАНИЕ (1.16.5-1.20.4)";
   private static Integer targetGrief = null;
   private static final String GRIEF = "ГРИФ #";

   public static void setTargetGrief(int var0) {
      targetGrief = var0;
   }

   public static void startSwitch() {
      if (mc.player != null) {
         currentGrief = targetGrief != null ? targetGrief : findGriefNumber();
         if (currentGrief > 0) {
            state = AnarchySwitcher.SwitchStep.SENT_HUB;
            mc.player.connection.sendChat("/hub");
            STEP_STOPWATCH.reset();
         }
      }
   }

   public static void clearTarget() {
      targetGrief = null;
   }

   private static void resetState() {
      state = AnarchySwitcher.SwitchStep.IDLE;
      currentGrief = -1;
      STEP_STOPWATCH.reset();
   }

   private void clickSlot(int var1) {
      if (mc.player != null && mc.gameMode != null) {
         int var2 = mc.player.containerMenu.containerId;
         mc.gameMode.handleContainerInput(var2, var1, 0, ContainerInput.PICKUP, mc.player);
         STEP_STOPWATCH.reset();
      }
   }

   public AnarchySwitcher() {
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
   }

   private void switchToCompass() {
      if (mc.player != null && mc.gameMode != null) {
         InteractionHelper.findBestFood(Items.COMPASS);
      }
   }

   public static int findGriefNumber() {
      if (mc.level == null) {
         return -1;
      }

      for (Objective var1 : mc.level.getScoreboard().getObjectives()) {
         String var2 = var1.getDisplayName().getString();
         if (var2.contains(GRIEF)) {
            try {
               return Integer.parseInt(var2.split("#")[1].replace(" ", ""));
            } catch (Exception var3) {
               return -1;
            }
         }
      }

      return -1;
   }

   public void onUpdate(UpdateEvent var1) {
      if (state != AnarchySwitcher.SwitchStep.IDLE) {
         if (state == AnarchySwitcher.SwitchStep.SENT_HUB && STEP_STOPWATCH.hasElapsed(500L)) {
            this.switchToCompass();
            state = AnarchySwitcher.SwitchStep.USED_COMPASS;
            STEP_STOPWATCH.reset();
         } else if (state == AnarchySwitcher.SwitchStep.USED_COMPASS && !(mc.gui.screen() instanceof AbstractContainerScreen)) {
            if (STEP_STOPWATCH.hasElapsed(500L)) {
               this.switchToCompass();
               STEP_STOPWATCH.reset();
            }
         } else if (mc.gui.screen() instanceof AbstractContainerScreen<?> var2) {
            for (int var5 = 0; var5 < var2.getMenu().slots.size(); var5++) {
               Slot var4 = (Slot)var2.getMenu().slots.get(var5);
               if (!var4.getItem().isEmpty()) {
                  if (state == AnarchySwitcher.SwitchStep.USED_COMPASS && var4.getItem().getHoverName().getString().contains(GRIEFER_SURVIVAL)) {
                     this.clickSlot(var5);
                     state = AnarchySwitcher.SwitchStep.CLICKED_GRIEF_SURVIVAL;
                     break;
                  }

                  if (state == AnarchySwitcher.SwitchStep.CLICKED_GRIEF_SURVIVAL
                     && var4.getItem().getHoverName().getString().contains("ГРИФ #" + currentGrief + " (1.16.5+)")
                     && STEP_STOPWATCH.hasElapsed(50L)) {
                     this.clickSlot(var5);
                     resetState();
                     break;
                  }
               }
            }
         }
      }
   }

   private enum SwitchStep {
      IDLE,
      SENT_HUB,
      USED_COMPASS,
      CLICKED_GRIEF_SURVIVAL;
   }
}
