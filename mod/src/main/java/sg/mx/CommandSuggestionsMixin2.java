package sg.mx;

import com.mojang.brigadier.ParseResults;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.suggestion.Suggestions;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.gui.components.CommandSuggestions;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.CommandSuggestions.SuggestionsList;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.util.FormattedCharSequence;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import sg.ec.CommandManager;
import sg.ec.DeepSeekClient;
import sg.ec.MinecraftAccess;

@Mixin(CommandSuggestions.class)
public abstract class CommandSuggestionsMixin2 implements MinecraftAccess {
   @Final
   @Shadow
   private EditBox input;
   @Shadow
   private ParseResults<?> currentParse;
   @Shadow
   private CompletableFuture<Suggestions> pendingSuggestions;
   @Shadow
   private SuggestionsList suggestions;
   @Shadow
   private boolean keepSuggestions;
   @Shadow
   private boolean onlyShowIfCursorPastError;
   @Shadow
   private List<FormattedCharSequence> commandUsage;

   @Shadow
   public abstract void showSuggestions(boolean var1);

   @Shadow
   private void updateUsageInfo(ParseResults<?> var1, Suggestions var2) {
   }

   @Inject(
      method = "updateCommandInfo",
      at = @At(value = "INVOKE", target = "Lcom/mojang/brigadier/StringReader;canRead()Z", remap = false),
      cancellable = true,
      locals = LocalCapture.CAPTURE_FAILHARD
   )
   private void refreshHook(CallbackInfo var1, String var2, StringReader var3) {
      DeepSeekClient var4 = DeepSeekClient.getInstance();
      if (var4 != null && var4.getCommandManager() != null && mc.player != null && mc.player.connection != null) {
         CommandManager var5 = var4.getCommandManager();
         String var6 = var5.getPrefix();
         if (!var6.isEmpty() && var2.startsWith(var6)) {
            if (this.currentParse != null && !this.currentParse.getReader().getString().equals(var2)) {
               this.currentParse = null;
            }

            if (!this.keepSuggestions) {
               this.input.setSuggestion(null);
               this.suggestions = null;
            }

            this.commandUsage.clear();
            StringReader var7 = new StringReader(var2);
            var7.setCursor(var6.length());
            if (this.currentParse == null || !this.currentParse.getReader().getString().equals(var2)) {
               this.currentParse = var5.getDispatcher().parse(var7, mc.player.connection.getSuggestionsProvider());
            }

            int var8 = this.input.getCursorPosition();
            int var9 = this.onlyShowIfCursorPastError ? var7.getCursor() : 1;
            if (var8 >= var9 && (this.suggestions == null || !this.keepSuggestions)) {
               ParseResults<?> var10 = this.currentParse;
               CompletableFuture<Suggestions> var11 = var5.getDispatcher().getCompletionSuggestions((ParseResults<SharedSuggestionProvider>)var10, var8);
               this.pendingSuggestions = var11;
               var11.thenAccept(var3x -> {
                  if (this.pendingSuggestions == var11 && this.currentParse == var10) {
                     this.updateUsageInfo(var10, var3x);
                  }
               });
            }

            var1.cancel();
         }
      }
   }
}
