package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec2;

public final class NeuroTrainerScreen extends Screen implements MinecraftAccess {
   private static final String ENTER_EPOCHS_10_TO_2000 = "Укажи число эпох от 10 до 2000";
   private static final String UE107 = "\ue107";
   private static final String JOIN_WORLD_TO_RECORD = "Для записи нужно зайти в мир.";
   private float maxScroll;
   private final Screen parent;
   private TextFieldWidget textFieldWidget;
   private static final String UE106 = "\ue106";
   private static final String UE100 = "\ue100";
   private static final String EPOCHS = "Эпохи";
   private boolean closing;
   private final Animation scrollAnimation;
   private final TextButton closeButton;
   private final TextButton cancelTrainingButton;
   private static final String CANCEL_TRAINING = "Отменить обучение";
   private static final String MANUAL_RECORD = "Ручная запись";
   private static final String UE105 = "\ue105";
   private String errorMessage;
   private static String savedModelNameText;
   private static final String TRAINING = "Обучение";
   private boolean closeToGame;
   private final Animation fadeAnimation = new Animation(0.0F, 4.5F, Easing.easeInOutSine);
   private static final String APPEND_RECORDING_WARNING = "Повторная запись дополнит выбранный файл.";
   private static final String USE_MODEL = "Использовать модель";
   private final AttackAura attackAura;
   private static final String TRAIN_MODEL = "Обучить модель";
   private String knownModelName;
   private float contentX;
   private static final String WAIT_TRAINING_FINISH = "Дождись завершения обучения.";
   private static final String PREPARING_DATA = "Подготовка данных";
   private final NeuroTrainer trainer;
   private static final String SESSION = "session";
   private final NeuroRecordsList recordsList;
   private static final String JSON = ".json";
   private float contentWidth;
   private boolean tabAnimating;
   private final TextButton trainButton;
   private int tabDirection;
   private boolean wasTraining;
   private static final float SCROLLBAR_BASE_ALPHA = 0.5F;
   private int currentTab;
   private final NeuroTabBar tabBar;
   private final NeuroModelsList modelsList;
   private static final String MODEL_SAVED_AFTER_TRAINING = "Модель сохранится после завершения обучения.";
   private static final String START_RECORDING = "Начать запись";
   private static final String MODEL_SELECTED = "Модель выбрана";
   private float alpha;
   private static final String UE108 = "\ue108";
   private final Animation progressAnimation;
   private final TextButton recordButton;
   private static final String FILE_WILL_BE_OVERWRITTEN = "Существующий файл с этим именем будет заменён.";
   private TextFieldWidget draggedField;
   private static final String EPOCHS_RANGE_ERROR = "Число эпох должно быть от 10 до 2000";
   private static final String MODEL_NAME = "Имя модели";
   private final Animation tabAnimation = new Animation(1.0F, 8.0F, Easing.easeInOutSine);
   private static final String UE103 = "\ue103";
   private static final String TRAINING_RECORDING = "Запись для обучения";
   private static final String RECORDING_NAME = "Имя записи";
   private final Animation trainingAnimation = new Animation(0.0F, 7.0F, Easing.easeOutSine);
   private static final String UE104 = "\ue104";
   private float panelX;
   private float panelY;
   private final TextButton useModelButton;
   private float contentHeight;
   private float contentY;
   private static final String TICKS_RECORDED = "Записано тиков";
   private float panelHeight;
   private static final String ACTION_FAILED = "Не удалось выполнить действие";
   private static final String STOP_AND_SAVE = "Остановить и сохранить";
   private static final String RECORD_MOUSE_MOVEMENTS = "Запиши свои движения мышью для обучения.";
   private static final String NEURO_TRAINING = "Neuro Training";
   private static final String UE102 = "\ue102";
   private final ModelStatusOverlay statusOverlay;
   private static final String TRAINED = "Trained";
   private TextFieldWidget epochsField;
   private float scrollOffset;
   private final TextButton openPickerButton;
   private static String savedRecordingName = SESSION;
   private int targetTab;
   private static final String BEST_40_50K_TICKS = "лучше от 40-50к тиков";
   private static String savedEpochsText = "400";
   private TextFieldWidget recordingNameField;
   private static final String NEURO = "Neuro";
   private static final String AIM_AT_TARGET_HINT = "После старта меню закроется. Наводись на цель.";
   private float panelWidth;
   private static final String MY_MODEL = "my_model";
   private final List<TextButton> buttons;
   private final TextButton refreshButton;
   private static final String STOP_RECORDING_TO_SAVE = "Останови запись, чтобы сохранить движения.";

   private List<TextFieldWidget> fields() {
      return this.currentTab == 0
         ? List.of(this.recordingNameField)
         : (this.currentTab == 1 ? List.of(this.recordingNameField, this.textFieldWidget, this.epochsField) : List.of());
   }

   private boolean pageBusy() {
      return this.tabAnimating || this.targetTab != this.currentTab || this.tabAnimation.getValue() < 0.999F;
   }

   private void train() {
      int var1;
      try {
         var1 = Integer.parseInt(this.epochsField.getValue());
      } catch (NumberFormatException var2) {
         throw new IllegalArgumentException(ENTER_EPOCHS_10_TO_2000);
      }

      if (var1 >= 10 && var1 <= 2000) {
         this.trainer.startTraining(this.recordingNameField.getValue(), this.textFieldWidget.getValue(), var1);
      } else {
         throw new IllegalArgumentException(EPOCHS_RANGE_ERROR);
      }
   }

   private void refreshModels() throws Exception {
      this.modelsList.handleScroll(this.trainer.getNeuroPaths().getDatasetPath(true), this.trainer.getModelName());
   }

   private void acceptDataset(String var1) {
      if (var1 != null) {
         this.recordingNameField.setValue(var1);
         this.errorMessage = "";
      }
   }

   private boolean pickerVisible() {
      return this.recordsList.isActive();
   }

   private void execute(TextButton.ButtonAction var1) {
      try {
         this.errorMessage = "";
         var1.execute();
      } catch (Exception var2) {
         this.errorMessage = var2.getMessage() == null ? ACTION_FAILED : var2.getMessage();
      }
   }

   public NeuroTrainerScreen(Screen var1, AttackAura var2) {
      super(Component.literal(TRAINED));
      this.scrollAnimation = new Animation(0.0F, 9.0F, Easing.easeOutCubic);
      this.progressAnimation = new Animation(0.0F, 5.0F, Easing.easeOutSine);
      this.buttons = new ArrayList<>();
      this.closeButton = this.control("", UE104, this::onClose);
      this.openPickerButton = this.control("", UE103, this::openPicker);
      this.recordButton = this.control(START_RECORDING, UE100, this::toggleRecording);
      this.trainButton = this.control(TRAIN_MODEL, UE107, this::train);
      this.useModelButton = this.control(USE_MODEL, UE105, this::select);
      this.cancelTrainingButton = this.control(CANCEL_TRAINING, UE106, this::cancelTraining);
      this.refreshButton = this.control("", UE108, this::refreshModels);
      this.tabBar = new NeuroTabBar();
      this.modelsList = new NeuroModelsList();
      this.recordsList = new NeuroRecordsList();
      this.statusOverlay = new ModelStatusOverlay();
      this.errorMessage = "";
      this.knownModelName = "";
      this.tabDirection = 1;
      this.parent = var1;
      this.attackAura = var2;
      this.trainer = var2.getNeuroTrainer();
   }

   public void extractBackground(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
   }

   public void onClose() {
      this.closing = true;
      this.blurFields();
      this.recordsList.hide();
   }

   private void cancelTraining() {
      this.trainer.cancelTraining();
   }

   private void changeTab(int var1) {
      if (this.targetTab != var1) {
         this.blurFields();
         this.recordsList.hide();
         this.targetTab = var1;
         if (!this.tabAnimating) {
            this.tabDirection = this.tabAnimation.getValue() < 0.999F ? -this.tabDirection : Integer.signum(var1 - this.currentTab);
         }

         this.tabAnimating = true;
      }
   }

   private void layout() {
      this.panelWidth = Math.max(160, Math.min(386, GuiScaleHelper.getScaledWidth() - 16));
      this.panelHeight = Math.max(130, Math.min(266, GuiScaleHelper.getScaledHeight() - 16));
      this.panelX = (GuiScaleHelper.getScaledWidth() - this.panelWidth) / 2.0F;
      this.panelY = (GuiScaleHelper.getScaledHeight() - this.panelHeight) / 2.0F + 8.0F * (1.0F - this.fadeAnimation.getValue());
      this.contentX = this.panelX + 14.0F + (this.tabAnimating ? -1 : 1) * this.tabDirection * 28 * (1.0F - this.tabAnimation.getValue());
      this.contentWidth = this.panelWidth - 28.0F;
      this.contentHeight = this.panelHeight - 100.0F;
      this.maxScroll = Math.max(0.0F, 160.0F - this.contentHeight);
      this.scrollOffset = Math.clamp(this.scrollOffset, 0.0F, this.maxScroll);
      this.scrollAnimation.update(this.scrollOffset);
      this.contentY = this.panelY + 72.0F - Math.clamp(this.scrollAnimation.getValue(), 0.0F, this.maxScroll);

      for (TextButton var2_2 : this.buttons) {
         var2_2.hide();
      }

      this.closeButton.setBounds(this.panelX + this.panelWidth - 30.0F, this.panelY + 5.0F, 22.0F, 22.0F);
      this.closeButton.setText(true);
      boolean var1 = this.trainer.isRecording();
      boolean var2 = this.trainer.isTraining();
      boolean var3 = !var1 && !var2;
      this.recordingNameField.setEnabled(var3);
      this.textFieldWidget.setEnabled(var3);
      this.epochsField.setEnabled(var3);
      if (this.currentTab < 2) {
         this.recordingNameField.setBounds(this.contentX, this.contentY + 14.0F, this.contentWidth - 32.0F);
         this.openPickerButton.setBounds(this.contentX + this.contentWidth - 26.0F, this.contentY + 14.0F, 26.0F, 25.0F);
         this.openPickerButton.setEnabled(var3);
      }

      if (this.currentTab == 0) {
         this.recordButton.setBounds(this.contentX, this.contentY + 136.0F, this.contentWidth, 24.0F);
         this.recordButton.setText(var1 ? STOP_AND_SAVE : START_RECORDING);
         this.recordButton.setIcon(var1 ? UE106 : UE100);
         this.recordButton.setGhost(!var1);
         this.recordButton.setEnabled(var1 || !var2 && mc.player != null);
      } else if (this.currentTab == 1) {
         float var4 = Math.min(90.0F, this.contentWidth * 0.3F);
         this.textFieldWidget.setBounds(this.contentX, this.contentY + 66.0F, this.contentWidth - var4 - 10.0F);
         this.epochsField.setBounds(this.contentX + this.contentWidth - var4, this.contentY + 66.0F, var4);
         this.trainButton.setBounds(this.contentX, this.contentY + 136.0F, this.contentWidth, 24.0F);
         this.cancelTrainingButton.setBounds(this.contentX, this.contentY + 136.0F, this.contentWidth, 24.0F);
         this.trainButton.setAlpha(1.0F - this.trainingAnimation.getValue());
         this.cancelTrainingButton.setAlpha(this.trainingAnimation.getValue());
         this.trainButton.setGhost(true);
         this.trainButton.setEnabled(var3);
         this.cancelTrainingButton.setEnabled(var2);
      } else {
         this.refreshButton.setBounds(this.contentX + this.contentWidth - 21.0F, this.contentY - 4.0F, 21.0F, 21.0F);
         this.refreshButton.setText(true);
         this.useModelButton.setBounds(this.contentX, this.contentY + 136.0F, this.contentWidth, 24.0F);
         boolean var4_2 = !this.modelsList.getSelectedModel().isEmpty()
            && this.modelsList.getSelectedModel().equals(this.trainer.getModelName())
            && this.attackAura.getRotation().isMode(NEURO);
         this.useModelButton.setText(var4_2 ? MODEL_SELECTED : USE_MODEL);
         this.useModelButton.setGhost(!var4_2);
         this.useModelButton.setEnabled(!var1 && this.modelsList.hasSelection() && !var4_2);
      }

      this.tabBar.setBounds(this.panelX, this.panelY, this.panelWidth);
      this.modelsList.setBounds(this.contentX, this.contentY, this.contentWidth);
      this.statusOverlay.setBounds(this.panelX, this.panelY, this.panelWidth, this.panelHeight, this.contentX);
      if (this.recordsList.isActive()) {
         this.recordsList.updateLayout(this.contentX, this.contentY, this.contentWidth, this.panelY, this.panelHeight);
      }
   }

   public boolean charTyped(CharacterEvent var1) {
      if (!this.closing && !this.pickerVisible() && !this.pageBusy()) {
         for (TextFieldWidget var3 : this.fields()) {
            if (var3.charTyped(var1)) {
               this.errorMessage = "";
               return true;
            }
         }

         return false;
      } else {
         return true;
      }
   }

   private void select() throws Exception {
      this.trainer.loadModel(this.modelsList.getSelectedModel());
      this.attackAura.getRotation().setValue(NEURO);
   }

   private void blurFields() {
      if (this.recordingNameField != null) {
         this.recordingNameField.setFocused(false);
         this.textFieldWidget.setFocused(false);
         this.epochsField.setFocused(false);
      }

      this.draggedField = null;
   }

   private TextButton control(String var1, String var2, TextButton.ButtonAction var3) {
      TextButton var4 = new TextButton(var1, var2, var3);
      this.buttons.add(var4);
      return var4;
   }

   protected void init() {
      this.trainer.ensureInitialized();
      if (this.recordingNameField == null) {
         this.recordingNameField = new TextFieldWidget(RECORDING_NAME, savedRecordingName, 64, false);
         this.textFieldWidget = new TextFieldWidget(
            MODEL_NAME,
            savedModelNameText != null ? savedModelNameText : (this.trainer.getModelName().isEmpty() ? MY_MODEL : this.trainer.getModelName()),
            64,
            false
         );
         this.epochsField = new TextFieldWidget(EPOCHS, savedEpochsText, 4, true);
         this.knownModelName = this.trainer.getModelName();
         this.modelsList.setSelectedModel(this.knownModelName);
         this.currentTab = this.targetTab = this.trainer.isTraining() ? 1 : 0;
         this.tabBar.selectTab(this.currentTab);
         this.wasTraining = this.trainer.isTraining();
         this.execute(this::refreshModels);
      }

      this.layout();
   }

   public void removed() {
      if (this.recordingNameField != null) {
         savedRecordingName = this.recordingNameField.getValue();
         savedModelNameText = this.textFieldWidget.getValue();
         savedEpochsText = this.epochsField.getValue();
      }

      CursorManager.resetCursor();
      super.removed();
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      if (!this.closing && !this.pageBusy()) {
         Vec2 var9 = GuiScaleHelper.scaleMouse((float)var1, (float)var3);
         if (this.pickerVisible() && !this.recordsList.isShown()) {
            return true;
         }

         if (this.recordsList.isShown()) {
            this.recordsList.updateLayout(var7);
            return true;
         }

         if (!this.inBody(var9.x, var9.y)) {
            return false;
         }

         if (this.currentTab == 2 && this.modelsList.handleScroll(var9.x, var9.y, var7)) {
            return true;
         }

         this.scrollOffset = Math.clamp(this.scrollOffset - (float)var7 * 23.0F, 0.0F, this.maxScroll);
         return true;
      } else {
         return true;
      }
   }

   public void extractRenderState(GuiGraphicsExtractor var1, int var2, int var3, float var4) {
      boolean var5 = this.trainer.isTraining();
      String var6 = this.trainer.getModelName();
      if (this.wasTraining && !var5 || !var6.equals(this.knownModelName)) {
         if (!var6.equals(this.knownModelName)) {
            this.modelsList.setSelectedModel(var6);
         }

         this.execute(this::refreshModels);
      }

      this.wasTraining = var5;
      this.knownModelName = var6;
      this.fadeAnimation.update(this.closing ? 0.0F : 1.0F);
      this.alpha = this.fadeAnimation.getValue();
      this.tabAnimation.update(this.tabAnimating ? 0.0F : 1.0F);
      if (this.tabAnimating && this.tabAnimation.getValue() <= 0.001F) {
         this.tabDirection = this.targetTab == this.currentTab ? -this.tabDirection : Integer.signum(this.targetTab - this.currentTab);
         this.currentTab = this.targetTab;
         this.tabAnimating = false;
         this.scrollOffset = 0.0F;
         this.scrollAnimation.snapTo(0.0F);
         if (this.currentTab == 2) {
            this.execute(this::refreshModels);
         }
      }

      this.recordsList.updateHoverAnimation(!this.closing && !this.pageBusy());
      this.trainingAnimation.update(var5 ? 1.0F : 0.0F);
      this.tabBar.setIndicatorTarget(this.targetTab);
      this.layout();
      if (this.closing && this.alpha < 0.001F) {
         mc.gui.setScreen(this.closeToGame ? null : this.parent);
      } else {
         Vec2 var7 = GuiScaleHelper.scaleMouse(var2, var3);
         CursorManager.resetState();
         RenderTaskQueue.runTaskLists(RenderTaskQueue.RenderStage.SCREEN);

         try {
            RoundedRectShader.drawBlurRectUniformDefault(
               0.0F,
               0.0F,
               GuiScaleHelper.getScaledWidth(),
               GuiScaleHelper.getScaledHeight(),
               ColorUtil.applyAlphaFactor(GuiTheme.PANEL_BACKGROUND, this.alpha - 0.67F)
            );
            RoundedRectShader.drawBlurRectUniformDefault(
               this.panelX, this.panelY, this.panelWidth, this.panelHeight, 7.0F, TextRenderer.drawText(GuiTheme.getPanelBackground(), 1.0F, this.alpha)
            );
            RoundedRectShader.drawGlowRectCorners(
               this.panelX, this.panelY, this.panelWidth, this.panelHeight, 7.0F, 0.5F, GuiTheme.getBorder(), this.alpha * 0.7F
            );
            this.header(var1, this.closing ? -10000.0F : var7.x, var7.y);
            boolean var8 = this.inBody(var7.x, var7.y) && !this.pickerVisible() && !this.pageBusy() && !this.closing;
            float var9 = var8 ? var7.x : -10000.0F;
            float var10 = var8 ? var7.y : -10000.0F;
            ScissorStack.push(this.panelX + 8.0F, this.panelY + 70.0F, this.panelWidth - 16.0F, this.contentHeight + 4.0F);
            float var11 = this.alpha;
            this.alpha = this.alpha * this.tabAnimation.getValue();

            try {
               if (this.currentTab == 0) {
                  this.recordingPage(var1, var9, var10);
               } else if (this.currentTab == 1) {
                  this.trainingPage(var1, var9, var10);
               } else {
                  this.modelsList.render(var1, var9, var10, this.trainer.getModelName(), this.alpha);
               }

               for (TextButton var13 : this.buttons) {
                  if (var13 != this.closeButton) {
                     var13.render(var1, var9, var10, this.alpha);
                  }
               }
            } finally {
               this.alpha = var11;
               ScissorStack.pop();
            }

            if (this.maxScroll > 0.0F) {
               float var12 = Math.max(12.0F, this.contentHeight * this.contentHeight / 160.0F);
               RoundedRectShader.drawBlurRectUniformDefault(
                  this.panelX + this.panelWidth - 5.0F,
                  this.panelY + 72.0F + Math.clamp(this.scrollAnimation.getValue() / this.maxScroll, 0.0F, 1.0F) * (this.contentHeight - var12),
                  1.5F,
                  var12,
                  0.75F,
                  TextRenderer.drawText(GuiTheme.getInactiveText(), SCROLLBAR_BASE_ALPHA, this.alpha)
               );
            }

            this.statusOverlay
               .render(
                  var1,
                  var7.x,
                  var7.y,
                  this.trainer.getStatusText(),
                  this.errorMessage,
                  this.trainer.getPythonSetup().getErrorMessage() != null,
                  !this.closing && !this.pickerVisible() && !this.pageBusy(),
                  this.alpha
               );
            this.recordsList.updateLayout(var1, var7.x, var7.y, this.recordingNameField.getValue(), this.alpha * this.tabAnimation.getValue());
         } finally {
            RenderTaskQueue.popPass();
            CursorManager.updateCursor();
         }
      }
   }

   private void recordingPage(GuiGraphicsExtractor var1, float var2, float var3) {
      TextRenderer.drawText(var1, RECORDING_NAME, ".csv", this.contentX, this.contentY, this.contentWidth, this.alpha);
      this.recordingNameField.render(var1, var2, var3, this.alpha);
      TextRenderer.drawText(
         var1,
         TextRenderer.truncateText(RECORD_MOUSE_MOVEMENTS, this.contentWidth, 13),
         this.contentX,
         this.contentY + 55.0F,
         15,
         GuiTheme.getInactiveText(),
         this.alpha
      );
      TextRenderer.drawText(
         var1,
         TextRenderer.truncateText(APPEND_RECORDING_WARNING, this.contentWidth, 12),
         this.contentX,
         this.contentY + 68.0F,
         14,
         GuiTheme.getDimmedText(),
         this.alpha
      );
      TextRenderer.drawSeparator(this.contentX, this.contentY + 92.0F, this.contentWidth, this.alpha);
      String var4 = this.trainer.isRecording() ? TICKS_RECORDED : MANUAL_RECORD;
      TextRenderer.drawText(var1, var4, this.contentX, this.contentY + 105.0F, 16, GuiTheme.getHeaderText(), this.alpha);
      String var5 = this.trainer.isRecording() ? Integer.toString(this.trainer.getAttackRecorder().getSampleCount()) : BEST_40_50K_TICKS;
      TextRenderer.drawRightAlignedText(
         var1,
         var5,
         this.contentX + this.contentWidth,
         this.contentY + 105.0F,
         16,
         this.trainer.isRecording() ? GuiTheme.drawBackground() : GuiTheme.getInactiveText(),
         this.alpha
      );
      String var6 = this.trainer.isRecording()
         ? STOP_RECORDING_TO_SAVE
         : (this.trainer.isTraining() ? WAIT_TRAINING_FINISH : (mc.player == null ? JOIN_WORLD_TO_RECORD : AIM_AT_TARGET_HINT));
      TextRenderer.drawText(
         var1, TextRenderer.truncateText(var6, this.contentWidth, 12), this.contentX, this.contentY + 120.0F, 14, GuiTheme.getInactiveText(), this.alpha
      );
   }

   public boolean mouseReleased(MouseButtonEvent var1) {
      this.draggedField = null;
      return true;
   }

   public boolean mouseClicked(MouseButtonEvent var1, boolean var2) {
      if (this.closing) {
         return true;
      }

      this.layout();
      Vec2 var3 = GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y());
      if (var1.button() != 0) {
         return false;
      }

      if (this.closeButton.isMouseOver(var3.x, var3.y)) {
         this.onClose();
         return true;
      }

      if (this.pickerVisible()) {
         this.acceptDataset(this.recordsList.updateLayout(var3.x, var3.y));
         return true;
      }

      this.blurFields();
      int var4 = this.tabBar.createAnimations(var3.x, var3.y);
      if (var4 >= 0) {
         this.changeTab(var4);
         return true;
      }

      if (this.pageBusy()) {
         return true;
      }

      for (TextButton var6 : this.buttons) {
         if ((var6 == this.closeButton || this.inBody(var3.x, var3.y)) && var6.canClick(var3.x, var3.y)) {
            this.execute(var6::runAction);
            return true;
         }
      }

      if (this.inBody(var3.x, var3.y)) {
         if (this.currentTab == 2) {
            this.modelsList.handleScroll(var3.x, var3.y);
         }

         for (TextFieldWidget var6_2 : this.fields()) {
            if (var6_2.mouseClicked(var3.x, var3.y, var1.hasShiftDown(), var2)) {
               this.draggedField = var6_2;
               return true;
            }
         }
      }

      return true;
   }

   private boolean inBody(float var1, float var2) {
      return TextRenderer.drawRightAlignedText(var1, var2, this.panelX + 8.0F, this.panelY + 70.0F, this.panelWidth - 16.0F, this.contentHeight + 4.0F);
   }

   public boolean isPauseScreen() {
      return false;
   }

   private void trainingPage(GuiGraphicsExtractor var1, float var2, float var3) {
      TextRenderer.drawText(var1, TRAINING_RECORDING, ".csv", this.contentX, this.contentY, this.contentWidth, this.alpha);
      this.recordingNameField.render(var1, var2, var3, this.alpha);
      float var4 = Math.min(90.0F, this.contentWidth * 0.3F);
      float var5 = this.contentWidth - var4 - 10.0F;
      TextRenderer.drawText(var1, MODEL_NAME, JSON, this.contentX, this.contentY + 52.0F, var5, this.alpha);
      TextRenderer.drawText(var1, EPOCHS, "10-2000", this.contentX + var5 + 10.0F, this.contentY + 52.0F, var4, this.alpha);
      this.textFieldWidget.render(var1, var2, var3, this.alpha);
      this.epochsField.render(var1, var2, var3, this.alpha);
      float var6 = this.alpha;
      float var7 = this.trainer.getPythonSetup().isRunning() ? Math.clamp(this.trainer.getPythonSetup().getProgress(), 0.0F, 1.0F) : 0.0F;
      this.progressAnimation.update(var7);
      this.alpha = var6 * this.trainingAnimation.getValue();
      if (this.alpha > 0.001F) {
         TextRenderer.drawText(
            var1, var7 == 0.0F ? PREPARING_DATA : TRAINING, this.contentX, this.contentY + 105.0F, 15, GuiTheme.getInactiveText(), this.alpha
         );
         TextRenderer.drawRightAlignedText(
            var1,
            String.format(Locale.ROOT, "%.0f%%", var7 * 100.0F),
            this.contentX + this.contentWidth,
            this.contentY + 105.0F,
            15,
            GuiTheme.drawBackground(),
            this.alpha
         );
         RoundedRectShader.drawBlurRectUniformDefault(
            this.contentX, this.contentY + 124.0F, this.contentWidth, 2.0F, 1.0F, TextRenderer.drawText(GuiTheme.getBorder(), 0.8F, this.alpha)
         );
         if (this.progressAnimation.getValue() > 0.001F) {
            RoundedRectShader.drawBlurRectUniformDefault(
               this.contentX,
               this.contentY + 124.0F,
               Math.max(2.0F, this.contentWidth * this.progressAnimation.getValue()),
               2.0F,
               1.0F,
               TextRenderer.drawText(GuiTheme.drawBackground(), 1.0F, this.alpha)
            );
         }
      }

      this.alpha = var6 * (1.0F - this.trainingAnimation.getValue());
      if (this.alpha > 0.001F) {
         TextRenderer.drawText(
            var1,
            TextRenderer.truncateText(MODEL_SAVED_AFTER_TRAINING, this.contentWidth, 12),
            this.contentX,
            this.contentY + 103.0F,
            14,
            GuiTheme.getInactiveText(),
            this.alpha
         );
         TextRenderer.drawText(
            var1,
            TextRenderer.truncateText(FILE_WILL_BE_OVERWRITTEN, this.contentWidth, 12),
            this.contentX,
            this.contentY + 115.0F,
            14,
            GuiTheme.getDimmedText(),
            this.alpha
         );
      }

      this.alpha = var6;
   }

   public boolean mouseDragged(MouseButtonEvent var1, double var2, double var4) {
      if (this.draggedField != null && var1.button() == 0) {
         this.draggedField.moveCursorToMouse(GuiScaleHelper.scaleMouse((float)var1.x(), (float)var1.y()).x);
         return true;
      } else {
         return false;
      }
   }

   private void openPicker() throws Exception {
      this.recordsList.setRecords(this.trainer.getNeuroPaths().getDatasetPath(false));
      this.layout();
      this.recordsList.selectRecord(this.recordingNameField.getValue());
      this.blurFields();
   }

   private void toggleRecording() throws Exception {
      if (this.trainer.isRecording()) {
         this.trainer.stopRecording();
      } else {
         this.attackAura.startNeuroTraining(this.recordingNameField.getValue());
         this.closeToGame = true;
         this.onClose();
      }
   }

   public boolean keyPressed(KeyEvent var1) {
      if (this.closing) {
         return true;
      }

      if (var1.key() == 256) {
         if (this.recordsList.isShown()) {
            this.recordsList.hide();
         } else {
            this.onClose();
         }

         return true;
      } else {
         if (var1.key() == 258 && var1.hasControlDown() && !this.pickerVisible()) {
            this.changeTab(Math.floorMod(this.targetTab + (var1.hasShiftDown() ? -1 : 1), 3));
            return true;
         }

         if (!this.pageBusy() && (!this.pickerVisible() || this.recordsList.isShown())) {
            if (this.recordsList.isShown()) {
               this.acceptDataset(this.recordsList.updateLayout(var1));
               return true;
            }

            if (var1.key() == 258) {
               List<TextFieldWidget> var2 = this.fields();
               int var3 = -1;

               for (int var4 = 0; var4 < var2.size(); var4++) {
                  if (var2.get(var4).isFocused()) {
                     var3 = var4;
                  }
               }

               this.blurFields();

               for (int var4 = 1; var4 <= var2.size(); var4++) {
                  int var5 = Math.floorMod((var3 < 0 && var1.hasShiftDown() ? 0 : var3) + (var1.hasShiftDown() ? -var4 : var4), var2.size());
                  if (var2.get(var5).isEnabled()) {
                     var2.get(var5).setFocused(true);
                     this.scrollOffset = var5 == 0 ? 0.0F : Math.clamp(91.0F - this.contentHeight, 0.0F, this.maxScroll);
                     break;
                  }
               }

               return true;
            } else {
               if (this.currentTab == 2 && !this.modelsList.isEmpty()) {
                  if (var1.key() == 265 || var1.key() == 264) {
                     this.modelsList.moveSelection(var1.key() == 265 ? -1 : 1);
                     return true;
                  }

                  if (var1.key() == 257) {
                     this.layout();
                     if (this.useModelButton.isEnabled()) {
                        this.execute(this::select);
                     }

                     return true;
                  }
               }

               for (TextFieldWidget var3_2 : this.fields()) {
                  if (var3_2.setBounds(var1)) {
                     this.errorMessage = "";
                     return true;
                  }
               }

               return super.keyPressed(var1);
            }
         } else {
            return true;
         }
      }
   }

   private void header(GuiGraphicsExtractor var1, float var2, float var3) {
      TextRenderer.drawText(var1, UE102, this.panelX + 20.0F, this.panelY + 17.0F, 13, GuiTheme.drawBackground(), 1.0F, this.alpha);
      FontManager.semiboldFont[18]
         .drawComponent(var1, NEURO_TRAINING, this.panelX + 33.0F, this.panelY + 11.5F, TextRenderer.drawText(GuiTheme.getHeaderText(), 1.0F, this.alpha));
      this.closeButton.render(var1, var2, var3, this.alpha);
      TextRenderer.drawSeparator(this.panelX + 1.0F, this.panelY + 32.0F, this.panelWidth - 2.0F, this.alpha);
      this.tabBar.createAnimations(var1, var2, var3, this.targetTab, !this.closing && !this.pickerVisible(), this.alpha);
   }
}
