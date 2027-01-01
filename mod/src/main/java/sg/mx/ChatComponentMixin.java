package sg.mx;

import java.util.List;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import net.minecraft.client.multiplayer.chat.GuiMessageSource;
import net.minecraft.client.multiplayer.chat.GuiMessageTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MessageSignature;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import sg.ec.ChatClearEvent;
import sg.ec.ChatNameHighlighter;
import sg.ec.ChatReceiveEvent;
import sg.ec.EventBus;

@Mixin(ChatComponent.class)
public abstract class ChatComponentMixin {
   @Shadow
   @Final
   private List<GuiMessage> allMessages;
   private boolean cancelAddedMessage;

   @Shadow
   protected abstract void refreshTrimmedMessages();

   @ModifyVariable(
      method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0
   )
   private Component collapseRepeats(Component var1) {
      ChatReceiveEvent var2 = new ChatReceiveEvent(var1, this.allMessages, this::refreshTrimmedMessages);
      EventBus.post(var2);
      this.cancelAddedMessage = var2.isCancelled();
      return ChatNameHighlighter.replaceNameInText(var2.getMessage());
   }

   @Inject(
      method = "addMessage(Lnet/minecraft/network/chat/Component;Lnet/minecraft/network/chat/MessageSignature;Lnet/minecraft/client/multiplayer/chat/GuiMessageSource;Lnet/minecraft/client/multiplayer/chat/GuiMessageTag;)V",
      at = @At("RETURN")
   )
   private void cancelAddedMessage(Component var1, MessageSignature var2, GuiMessageSource var3, GuiMessageTag var4, CallbackInfo var5) {
      if (this.cancelAddedMessage) {
         this.cancelAddedMessage = false;
         if (!this.allMessages.isEmpty()) {
            this.allMessages.remove(0);
            this.refreshTrimmedMessages();
         }
      }
   }

   @Inject(method = "clearMessages", at = @At("HEAD"), cancellable = true)
   private void keepHistory(boolean var1, CallbackInfo var2) {
      ChatClearEvent var3 = new ChatClearEvent(var1);
      EventBus.post(var3);
      if (var3.isCancelled()) {
         var2.cancel();
      }
   }
}
