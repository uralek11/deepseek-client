package sg.ec;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public final class NeuroTrainer implements MinecraftAccess {
   private boolean paused;
   private static final String RECORDING_ALREADY = "Запись уже идёт";
   private static final String TRAINING_IN_PROGRESS = "Обучение уже идёт";
   private volatile String statusMessage;
   private static final String TRAINING = "обучение";
   private final NeuroPythonSetup pythonSetup;
   private String modelName;
   private static final String UNKNOWN_NEURO_ERROR = "Неизвестная ошибка Neuro";
   private static final String TRAINING_CANCELLED = "Обучение отменено";
   private boolean initialized;
   private static final String STOP_TRAINING_RECORDING_FIRST = "Сначала останови запись в GUI обучения";
   private static final String WAIT_TRAINING_OR_CANCEL = "Сначала дождись обучения или отмени его";
   private static final String STOP_RECORDING_FIRST = "Сначала останови запись";
   private NeuroModel neuroModel;
   private static final String TRAINED = "trained";
   private final NeuroPaths neuroPaths;
   private String datasetName;
   private static final String NEURO = "Neuro";
   private static final String LOAD_NEURO_PRESETS = "Загрузка готовых нейро-пресетов";
   private static final String PAUSE = " (пауза)";
   private static final String TRAINING_PROGRESS = "Обучение %.0f%% | %s%s";
   private final AttackRecorder attackRecorder;

   public String getModelName() {
      this.ensureInitialized();
      return this.modelName;
   }

   public String getStatusText() {
      if (this.isRecording()) {
         return "Запись "
            + this.datasetName
            + (this.paused ? PAUSE : "")
            + ": "
            + this.attackRecorder.getSampleCount()
            + " тиков, ударов "
            + this.attackRecorder.getAttackCount();
      } else if (this.pythonSetup.isRunning()) {
         String var1 = this.pythonSetup.getStatus().isBlank() ? TRAINING : this.pythonSetup.getStatus();
         long var2 = this.pythonSetup.getEtaMillis() / 1000L;
         return String.format(Locale.ROOT, TRAINING_PROGRESS, this.pythonSetup.getProgress() * 100.0F, var1, var2 > 0L ? " | ~" + var2 + " с" : "");
      } else {
         return this.pythonSetup.getErrorMessage() != null ? "Ошибка обучения: " + this.pythonSetup.getErrorMessage() : this.statusMessage;
      }
   }

   public void setStatusMessage(String var1) {
      this.statusMessage = var1 == null ? UNKNOWN_NEURO_ERROR : var1;
      String var2 = this.statusMessage;
      mc.execute(() -> {
         if (mc.player != null) {
            ChatUtil.sendPrefixedMessage(Component.literal("[Neuro] " + var2));
         }
      });
   }

   public void stopRecording() {
      if (this.isRecording()) {
         this.paused = false;
         this.setStatusMessage(this.attackRecorder.getStatusText());
      }
   }

   public boolean isPaused() {
      return this.isRecording() && this.paused;
   }

   public void startRecording(String var1) throws IOException {
      this.ensureInitialized();
      if (this.isRecording()) {
         throw new IllegalStateException(RECORDING_ALREADY);
      }

      if (this.isTraining()) {
         throw new IllegalStateException(WAIT_TRAINING_OR_CANCEL);
      }

      this.datasetName = NeuroPaths.validateName(var1);
      this.attackRecorder.distanceToBox(this.neuroPaths.getDatasetPath(this.datasetName), this.datasetName);
      this.paused = false;
      this.setStatusMessage("Запись " + this.datasetName + ": наводись и бей руками");
   }

   public NeuroPythonSetup getPythonSetup() {
      return this.pythonSetup;
   }

   public void recordAttack(Entity var1) {
      if (this.isRecording() && !this.paused) {
         this.attackRecorder.onAttack(var1);
      }
   }

   public AttackRecorder getAttackRecorder() {
      return this.attackRecorder;
   }

   public boolean isTraining() {
      return this.pythonSetup.isRunning();
   }

   public NeuroPaths getNeuroPaths() {
      this.ensureInitialized();
      return this.neuroPaths;
   }

   public NeuroModel getNeuroModel() {
      this.ensureInitialized();
      return this.neuroModel;
   }

   public void pauseRecording() {
      if (this.isRecording() && !this.paused) {
         this.paused = true;

         try {
            this.attackRecorder.resetAttackTracking();
         } catch (RuntimeException var1) {
            this.paused = false;
            this.setStatusMessage(var1.getMessage());
         }
      }
   }

   public void ensureInitialized() {
      if (!this.initialized) {
         this.initialized = true;

         try {
            this.neuroPaths.initializeStorage();
            String var1 = this.neuroPaths.readSelectedModel();
            this.loadModel(!var1.isEmpty() && this.neuroPaths.getDatasetPath(true).contains(var1) ? var1 : "ft");
         } catch (Exception var1_2) {
            this.setStatusMessage("Не удалось загрузить нейро-пресеты: " + var1_2.getMessage());
         }
      }
   }

   public void cancelTraining() {
      if (this.isTraining()) {
         this.pythonSetup.cancel();
         this.statusMessage = TRAINING_CANCELLED;
      }
   }

   public void startTraining(String var1, String var2, int var3) {
      this.ensureInitialized();
      if (this.isRecording()) {
         throw new IllegalStateException(STOP_RECORDING_FIRST);
      }

      if (this.isTraining()) {
         throw new IllegalStateException(TRAINING_IN_PROGRESS);
      }

      NeuroPaths.validateName(var1);
      NeuroPaths.validateName(var2);
      if (this.neuroPaths.isBuiltinModel(var2)) {
         throw new IllegalArgumentException("Имя " + var2 + " занято встроенной моделью");
      }

      this.setStatusMessage("Обучение " + var2 + " на датасете " + var1 + " запущено");
      this.pythonSetup.ensurePyTorch(this.neuroPaths, var1, var2, Math.max(10, Math.min(2000, var3)), var2x -> mc.execute(() -> {
         try {
            this.neuroPaths.saveSelectedModel(var2);
            this.neuroModel = var2x;
            this.modelName = var2;
            this.setStatusMessage("Обучение завершено, выбрана модель " + var2);
         } catch (IOException var3x) {
            this.setStatusMessage("Модель сохранена, но не выбрана: " + var3x.getMessage());
         }
      }));
   }

   public boolean isRecording() {
      return this.attackRecorder.isRecording();
   }

   public void updateRecording(AttackAura var1) {
      this.ensureInitialized();
      if (this.isRecording()) {
         if (mc.player != null && mc.level != null && var1.isEnabled() && var1.getRotation().isMode(NEURO)) {
            this.paused = false;

            try {
               this.attackRecorder.distanceToBox(var1);
            } catch (Exception var2) {
               this.setStatusMessage(var2.getMessage());
            }
         } else {
            this.pauseRecording();
         }
      }
   }

   public NeuroTrainer() {
      this.neuroPaths = new NeuroPaths(Path.of(ClientPaths.SYSTEM_DRIVE, TRAINED));
      this.attackRecorder = new AttackRecorder();
      this.pythonSetup = new NeuroPythonSetup();
      this.modelName = "";
      this.datasetName = "";
      this.statusMessage = LOAD_NEURO_PRESETS;
   }

   public void loadModel(String var1) throws IOException {
      this.ensureInitialized();
      NeuroPaths.validateName(var1);
      if (this.isRecording()) {
         throw new IllegalStateException(STOP_TRAINING_RECORDING_FIRST);
      }

      NeuroModel var2 = this.neuroPaths.loadModel(var1);
      this.neuroPaths.saveSelectedModel(var1);
      this.neuroModel = var2;
      this.modelName = var1;
      this.statusMessage = "Модель: " + var1;
   }
}
