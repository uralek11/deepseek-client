package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.HopperMenu;
import net.minecraft.world.inventory.Slot;

public class ChestStealer extends Module {
   private final NumberSetting delaySetting;
   private static final String CHEST_STEALER = "Chest Stealer";
   private static final String DELAY = "Задержка";
   private static final String PICKUP_DESCRIPTION = "Автоматически перекладывает предметы из сундуков и воронок в инвентарь";
   private final Stopwatch delayTimer;
   private final BooleanSetting randomization;
   private static final String RANDOMIZATION = "Рандомизация";

   public ChestStealer() {
      super(CHEST_STEALER, PICKUP_DESCRIPTION, Category.Player);
      this.delaySetting = new NumberSetting(DELAY, 100.0F, 0.0F, 1000.0F, 1.0F);
      this.randomization = new BooleanSetting(RANDOMIZATION, false);
      this.delayTimer = new Stopwatch();
      EventBus.subscribe(this, UpdateEvent.class, this::onUpdate);
      this.addSettings(this.delaySetting, this.randomization);
   }

   private void onUpdate(UpdateEvent var1) {
      if (mc.player != null && mc.gameMode != null) {
         AbstractContainerMenu var2 = mc.player.containerMenu;
         if (var2 instanceof ChestMenu || var2 instanceof HopperMenu) {
            List<Slot> var3 = var2.slots;
            int var4 = var3.size() - 36;
            if (var4 > 0) {
               if (this.delayTimer.hasElapsed(this.delaySetting.get().longValue())) {
                  Slot var5 = this.findStealSlot(var3, var4);
                  if (var5 != null) {
                     if (mc.player.containerMenu == var2) {
                        mc.gameMode.handleContainerInput(var2.containerId, var5.index, 0, ContainerInput.QUICK_MOVE, mc.player);
                        this.delayTimer.reset();
                     }
                  }
               }
            }
         }
      }
   }

   private Slot findStealSlot(List<Slot> var1, int var2) {
      if (mc.player == null) {
         return null;
      }

      if (!this.randomization.get()) {
         for (int var3 = 0; var3 < var2; var3++) {
            Slot var4_2 = var1.get(var3);
            if (this.canSteal(var4_2)) {
               return var4_2;
            }
         }

         return null;
      } else {
         List<Slot> var3_2 = new ArrayList<>();

         for (int var4 = 0; var4 < var2; var4++) {
            Slot var5 = var1.get(var4);
            if (this.canSteal(var5)) {
               var3_2.add(var5);
            }
         }

         return var3_2.isEmpty() ? null : var3_2.get(ThreadLocalRandom.current().nextInt(var3_2.size()));
      }
   }

   private boolean canSteal(Slot var1) {
      return var1.getItem().isEmpty() ? false : !mc.player.getCooldowns().isOnCooldown(var1.getItem());
   }
}
