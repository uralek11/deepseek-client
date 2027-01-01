package sg.ec;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;

public interface GuiElement {
   default boolean handleKeyPressed(KeyEvent var1) {
      return false;
   }

   default boolean handleMouseScrolled(double var1, double var3, double var5, double var7) {
      return false;
   }

   default void render(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
   }

   default void close() {
   }

   default boolean handleCharTyped(CharacterEvent var1) {
      return false;
   }

   default boolean mouseReleased(MouseButtonEvent var1) {
      return false;
   }

   default void renderOverlay(GuiGraphicsExtractor var1, float var2, float var3, float var4) {
   }

   default boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      return false;
   }

   default boolean handleMouseScrolled(MouseButtonEvent var1, double var2, double var4) {
      return false;
   }

   default boolean mouseReleased(CharacterEvent var1) {
      return false;
   }

   default boolean handleMouseScrolled(MouseButtonEvent var1) {
      return false;
   }

   default boolean handleKeyReleased(KeyEvent var1) {
      return false;
   }

   default boolean handleMouseScrolled(MouseButtonEvent var1, boolean var2) {
      return false;
   }

   default boolean mouseReleased(MouseButtonEvent var1, double var2, double var4) {
      return false;
   }

   default boolean mouseReleased(double var1, double var3, double var5, double var7) {
      return false;
   }

   default boolean mouseReleased(KeyEvent var1) {
      return false;
   }

   default boolean keyReleased(KeyEvent var1) {
      return false;
   }
}
