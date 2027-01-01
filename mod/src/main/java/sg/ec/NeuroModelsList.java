package sg.ec;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class NeuroModelsList {
   private float width;
   private static final String ADD_JSON_TO_MODELS_DIR = "Add ready .json files to DeepSeek/trained/models.";
   private static final String UE102 = "\ue102";
   private static final String UE109 = "\ue109";
   private static final String UE105 = "\ue105";
   private String selectedModel;
   private static final String JSON = ".json";
   private static final String NEURO_MODELS = "Модели Neuro";
   private static final String CREATE_MODEL_TRAINING_TAB = "Создай модель на вкладке Обучение.";
   private float panelX;
   private float panelY;
   private final Map<String, Animation> animations = new HashMap<>();
   private static final String BUILT_IN = "встроенная";
   private int scrollOffset;
   private static final String NO_MODELS = "Моделей пока нет";
   private List<String> models = List.of();

   public boolean handleScroll(float var1, float var2, double var3) {
      if (this.models.size() > 4 && TextRenderer.drawRightAlignedText(var1, var2, this.panelX, this.panelY + 22.0F, this.width, 108.0F)) {
         this.scrollOffset = Math.clamp(this.scrollOffset - (int)Math.signum(var3), 0, Math.max(0, this.models.size() - 4));
         return true;
      } else {
         return false;
      }
   }

   public NeuroModelsList() {
      this.selectedModel = "";
   }

   public void setSelectedModel(String var1) {
      this.selectedModel = var1;
   }

   public boolean isEmpty() {
      return this.models.isEmpty();
   }

   public void handleScroll(List<String> var1, String var2) {
      this.models = List.copyOf(var1);
      if (!this.models.contains(this.selectedModel)) {
         this.selectedModel = this.models.contains(var2) ? var2 : (this.models.isEmpty() ? "" : this.models.getFirst());
      }

      int var3 = this.models.indexOf(this.selectedModel);
      this.scrollOffset = var3 < 0 ? 0 : Math.clamp(this.scrollOffset, Math.max(0, var3 - 3), Math.min(var3, Math.max(0, this.models.size() - 4)));
   }

   public void render(GuiGraphicsExtractor var1, float var2, float var3, String var4, float var5) {
      TextRenderer.drawText(var1, NEURO_MODELS, this.panelX, this.panelY + 2.5F, 15, GuiTheme.getInactiveText(), var5);
      if (this.models.isEmpty()) {
         TextRenderer.drawText(var1, UE102, this.panelX + 10.0F, this.panelY + 62.0F, 18, GuiTheme.getInactiveText(), 0.7F, var5);
         TextRenderer.drawText(var1, NO_MODELS, this.panelX + 30.0F, this.panelY + 51.0F, 15, GuiTheme.getHeaderText(), var5);
         TextRenderer.drawText(
            var1,
            TextRenderer.truncateText(CREATE_MODEL_TRAINING_TAB, this.width - 30.0F, 12),
            this.panelX + 30.0F,
            this.panelY + 67.0F,
            14,
            GuiTheme.getInactiveText(),
            var5
         );
         TextRenderer.drawText(
            var1, TextRenderer.truncateText(ADD_JSON_TO_MODELS_DIR, this.width, 12), this.panelX, this.panelY + 111.0F, 14, GuiTheme.getDimmedText(), var5
         );
      } else {
         for (int var6 = 0; var6 < Math.min(4, this.models.size() - this.scrollOffset); var6++) {
            String var7 = this.models.get(var6 + this.scrollOffset);
            float var8 = this.panelY + 22.0F + var6 * 27;
            boolean var9 = var7.equals(this.selectedModel);
            boolean var10 = TextRenderer.drawRightAlignedText(var2, var3, this.panelX, var8, this.width, 26.0F);
            float var11 = this.render("model-hover:" + var7, var10);
            float var12 = this.render("model-selected:" + var7, var9);
            RoundedRectShader.drawBlurRectUniformDefault(
               this.panelX, var8, this.width, 26.0F, 4.0F, TextRenderer.drawText(GuiTheme.getModuleBackground(), 0.85F * var11, var5)
            );
            RoundedRectShader.drawBlurRectUniformDefault(
               this.panelX, var8, this.width, 26.0F, 4.0F, TextRenderer.drawText(GuiTheme.drawBackground(), 0.1F * var12, var5)
            );
            RoundedRectShader.drawBlurRectUniformDefault(
               this.panelX, var8 + 7.0F, 1.5F, 12.0F, 0.75F, TextRenderer.drawText(GuiTheme.drawBackground(), var12, var5)
            );
            TextRenderer.drawText(
               var1, UE109, this.panelX + 14.0F, var8 + 13.0F, 12, ColorUtil.rgb(GuiTheme.getInactiveText(), GuiTheme.drawBackground(), var12), 1.0F, var5
            );
            TextRenderer.drawText(
               var1, TextRenderer.truncateText(var7, this.width - 62.0F, 14), this.panelX + 28.0F, var8 + 4.0F, 14, GuiTheme.getHeaderText(), var5
            );
            TextRenderer.drawText(
               var1, NeuroPaths.builtinModels.contains(var7) ? BUILT_IN : JSON, this.panelX + 28.0F, var8 + 14.0F, 13, GuiTheme.getDimmedText(), var5
            );
            TextRenderer.drawText(
               var1,
               UE105,
               this.panelX + this.width - 14.0F,
               var8 + 13.0F,
               12,
               GuiTheme.drawBackground(),
               this.render("model-active:" + var7, var7.equals(var4)),
               var5
            );
            CursorManager.requestHand(var10);
         }

         if (this.models.size() > 4) {
            RoundedRectShader.drawBlurRectUniformDefault(
               this.panelX + this.width + 4.0F,
               this.panelY + 24.0F + 80.0F * this.scrollOffset / (this.models.size() - 4),
               1.0F,
               22.0F,
               0.5F,
               TextRenderer.drawText(GuiTheme.getInactiveText(), 0.5F, var5)
            );
         }
      }
   }

   public void setBounds(float var1, float var2, float var3) {
      this.panelX = var1;
      this.panelY = var2;
      this.width = var3;
   }

   private float render(String var1, boolean var2) {
      Animation var3 = this.animations.computeIfAbsent(var1, var0 -> new Animation(0.0F, 7.0F, Easing.easeOutSine));
      var3.update(var2 ? 1.0F : 0.0F);
      return var3.getValue();
   }

   public boolean hasSelection() {
      return this.models.contains(this.selectedModel);
   }

   public String getSelectedModel() {
      return this.selectedModel;
   }

   public void moveSelection(int var1) {
      if (!this.models.isEmpty()) {
         int var2 = Math.clamp(this.models.indexOf(this.selectedModel) + var1, 0, this.models.size() - 1);
         this.selectedModel = this.models.get(var2);
         this.scrollOffset = Math.clamp(this.scrollOffset, Math.max(0, var2 - 3), Math.min(var2, Math.max(0, this.models.size() - 4)));
      }
   }

   public void handleScroll(float var1, float var2) {
      if (TextRenderer.drawRightAlignedText(var1, var2, this.panelX, this.panelY + 22.0F, this.width, 108.0F)) {
         int var3 = (int)((var2 - this.panelY - 22.0F) / 27.0F);
         if (var3 < 4 && var3 + this.scrollOffset < this.models.size()) {
            this.selectedModel = this.models.get(var3 + this.scrollOffset);
         }
      }
   }
}
