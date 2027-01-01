package sg.mx;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ContainerKeyEvent;
import sg.ec.EventBus;
import sg.ec.KeyInputEvent;
import sg.ec.MinecraftAccess;

@Mixin(KeyboardHandler.class)
public class KeyboardHandlerMixin {
   @Unique
   private final Set<Integer> trackedKeys = new HashSet<>();
   @Unique
   private final Set<Integer> handledContainerKeys = new HashSet<>();

   @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
   private void onKeyInject(long var1, int var3, KeyEvent var4, CallbackInfo var5) {
      if (var1 == MinecraftAccess.mc.getWindow().handle()) {
         int var6 = var4.key();
         if (var6 >= 0) {
            if (this.handledContainerKeys.contains(var6)) {
               if (var3 == 0) {
                  this.handledContainerKeys.remove(var6);
               }

               var5.cancel();
            } else if (var3 == 1) {
               if (MinecraftAccess.mc.gui.screen() != null && !this.trackedKeys.contains(var6)) {
                  if (MinecraftAccess.mc.gui.screen() instanceof AbstractContainerScreen<?> var7) {
                     ContainerKeyEvent var8 = new ContainerKeyEvent(var7, var6);
                     EventBus.post(var8);
                     if (var8.isCancelled()) {
                        this.handledContainerKeys.add(var6);
                        var5.cancel();
                     }
                  }
               } else {
                  this.trackedKeys.add(var6);
                  EventBus.post(new KeyInputEvent(var6, true, true, false));
               }
            } else {
               if (var3 == 0) {
                  if (!this.trackedKeys.remove(var6)) {
                     return;
                  }

                  EventBus.post(new KeyInputEvent(var6, false, false, true));
               }
            }
         }
      }
   }
}
