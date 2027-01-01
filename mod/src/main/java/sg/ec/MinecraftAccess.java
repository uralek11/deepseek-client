package sg.ec;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;

public interface MinecraftAccess {
   Minecraft mc = Minecraft.getInstance();
   Window window = mc.getWindow();

   default RotationManager getRotationManager() {
      return DeepSeekClient.getInstance().getHandlerManager().getRotationManager();
   }

   default RotationHandler getRotationHandler() {
      return DeepSeekClient.getInstance().getHandlerManager().getRotationHandler();
   }

   default AttackCooldownTracker getAttackCooldownTracker() {
      return DeepSeekClient.getInstance().getHandlerManager().getAttackCooldownTracker();
   }
}
