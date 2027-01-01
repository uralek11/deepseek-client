package sg.ec;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.components.Button.Plain;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;

public final class ResetPositionButton {
   private static final String RESET_LAYOUT = "Сбросить расположение";
   private static final int BUTTON_MARGIN = 4;

   private ResetPositionButton() {
   }

   public static Button createButton(int var0) {
      int var1 = Math.max(4, var0 - 37);
      return new ResetPositionButton.NonFocusableButton(
         4, var1, 120, 20, Component.literal(RESET_LAYOUT), var0x -> DeepSeekClient.getInstance().getDraggingManager().saveLayout()
      );
   }

   private static final class NonFocusableButton extends Plain {
      private NonFocusableButton(int var1, int var2, int var3, int var4, Component var5, OnPress var6) {
         super(var1, var2, var3, var4, var5, var6, DEFAULT_NARRATION);
      }

      public boolean shouldTakeFocusAfterInteraction() {
         return false;
      }

      public boolean keyPressed(KeyEvent var1) {
         return false;
      }

      public @Nullable ComponentPath nextFocusPath(FocusNavigationEvent var1) {
         return null;
      }
   }
}
