package sg.ec;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public final class NeuroPythonSetup {
   private static final String JSON = ".json";
   private static final String HTTPS_DOWNLOAD_PYTORCH_ORG_WHL_CU128 = "https://download.pytorch.org/whl/cu128";
   private volatile boolean running;
   private static final String EXTRA_INDEX_URL = "--extra-index-url";
   private static final String MODEL_READY = "модель готова";
   private static final String IMPORT_SYS_PRINT_SYS_EXECUTABLE = "import sys; print(sys.executable)";
   private static final String EPOCHS = "--epochs";
   private static final String PYTHON_PYTORCH_CHECK = "проверка Python и PyTorch";
   private static final String PYTHONIOENCODING_ENV = "PYTHONIOENCODING";
   private static final String UTF_8 = "UTF-8";
   private static final String UPGRADE = "--upgrade";
   private static final String PROGRESS_BAR = "--progress-bar";
   private static final String NUMPY = "numpy";
   private static final String PROGRESS = "progress ";
   private static final String TRAINING_ALREADY_STARTED = "Обучение уже запущено";
   private static final String PYTHON_START = "запуск Python";
   private static final String PYTHON_NOT_IN_PATH = "Python не найден в PATH";
   private static final String[] STRING_TABLE = new String[]{NeuroPythonSetup.PYTHON, "py", NeuroPythonSetup.PYTHON3};
   private static final String PYTORCH_CHECK = "проверка установленного PyTorch";
   private static final String PYTHON3 = "python3";
   private volatile Process process;
   private static final String IMPORT_SHUTIL_SUBPROCESS_SYS_NTRY_N_IMPORT_NUMPY = "import shutil, subprocess, sys\ntry:\n    import numpy\n    import torch\nexcept Exception:\n    sys.exit(10)\nhas_nvidia = bool(shutil.which(\"nvidia-smi\"))\nif has_nvidia:\n    try:\n        has_nvidia = subprocess.run([\"nvidia-smi\", \"-L\"], stdout=subprocess.DEVNULL,\n                                    stderr=subprocess.DEVNULL).returncode == 0\n    except Exception:\n        has_nvidia = False\nif has_nvidia and torch.version.cuda is None:\n    sys.exit(11)\nif torch.cuda.is_available():\n    major, minor = torch.cuda.get_device_capability()\n    arch = f\"sm_{major}{minor}\"\n    supported = set(torch.cuda.get_arch_list())\n    if arch not in supported and f\"compute_{major}{minor}\" not in supported:\n        sys.exit(11)\n    try:\n        torch.zeros(1, device=\"cuda\").cpu()\n    except Exception:\n        sys.exit(11)\nsys.exit(0)\n";
   private static final String TORCH_2_11_0_CU128 = "torch==2.11.0+cu128";
   private static final String PYTHONUTF8 = "PYTHONUTF8";
   private volatile String errorMessage;
   private static final String PYTORCH_INSTALL = "установка PyTorch 2.11.0+cu128 (около 3 ГБ)";
   private static final String DATA = "--data";
   private static final String INSTALL = "install";
   private volatile float progress;
   private static final String TIMEOUT = "--timeout";
   private static final String PYTORCH_GPU_UNSUPPORTED = "PyTorch установлен, но не поддерживает доступную видеокарту";
   private volatile boolean cancelRequested;
   private static final String NEURO_PYTORCH_TRAINING = "Neuro-PyTorch-Training";
   private static final String PYTHON = "python";
   private static final String NEURO_MODEL = ".neuro-model-";
   private static final String RETRIES = "--retries";
   private volatile long etaMillis;
   private volatile String statusMessage = "";
   private static final String NEURO_DATA = ".neuro-data-";

   private String findPythonExecutable() {
      for (String var4 : STRING_TABLE) {
         try {
            Process var5 = new ProcessBuilder(var4, "-c", IMPORT_SYS_PRINT_SYS_EXECUTABLE).redirectErrorStream(true).start();
            BufferedReader var6 = new BufferedReader(new InputStreamReader(var5.getInputStream(), StandardCharsets.UTF_8));

            try {
               while (var6.readLine() != null) {
               }
            } catch (Throwable var10) {
               try {
                  var6.close();
               } catch (Throwable var9) {
                  var10.addSuppressed(var9);
               }

               throw var10;
            }

            var6.close();
            if (var5.waitFor() == 0) {
               return var4;
            }
         } catch (Exception var11) {
         }
      }

      return null;
   }

   public synchronized void cancel() {
      if (this.running) {
         this.cancelRequested = true;
         Process var1 = this.process;
         if (var1 != null) {
            var1.destroyForcibly();
         }
      }
   }

   private void runTraining(NeuroPaths var1, String var2, String var3, int var4, Consumer<NeuroModel> var5) {
      Path var6 = null;
      Path var7 = null;
      long var8 = System.currentTimeMillis();

      try {
         if (this.cancelRequested) {
            return;
         }

         var1.initializeStorage();
         var6 = Files.createTempDirectory(var1.getRootDir(), NEURO_DATA);
         Files.copy(var1.getDatasetPath(var2), var6.resolve(var2 + ".csv"));
         var7 = Files.createTempFile(var1.getModelsDir(), NEURO_MODEL, JSON);
         String var10 = this.findPythonExecutable();
         if (var10 == null) {
            throw new IOException(PYTHON_NOT_IN_PATH);
         }

         if (this.cancelRequested) {
            return;
         }

         this.ensurePyTorch(var10, var1.getTrainScriptPath().getParent());
         if (this.cancelRequested) {
            return;
         }

         this.process = this.ensurePyTorch(var10, var1.getTrainScriptPath(), var6, var7, var4);
         if (this.cancelRequested) {
            this.process.destroyForcibly();
            return;
         }

         BufferedReader var11 = new BufferedReader(new InputStreamReader(this.process.getInputStream(), StandardCharsets.UTF_8));

         String var12_2;
         try {
            while ((var12_2 = var11.readLine()) != null) {
               String var13 = var12_2.strip();
               if (!var13.isEmpty()) {
                  if (var13.startsWith(PROGRESS)) {
                     this.ensurePyTorch(var13, var8);
                  } else {
                     this.statusMessage = var13;
                  }
               }
            }
         } catch (Throwable var48) {
            try {
               var11.close();
            } catch (Throwable var47) {
               var48.addSuppressed(var47);
            }

            throw var48;
         }

         var11.close();
         int var51 = this.process.waitFor();
         if (!this.cancelRequested) {
            if (var51 != 0) {
               throw new IOException("тренер завершился с кодом " + var51 + (this.statusMessage.isEmpty() ? "" : ": " + this.statusMessage));
            }

            if (Files.isRegularFile(var7) && Files.size(var7) != 0L) {
               NeuroModel var12 = NeuroModel.loadFromStream(var7);
               Files.move(var7, var1.getModelPath(var3), StandardCopyOption.REPLACE_EXISTING);
               var7 = null;
               this.progress = 1.0F;
               this.etaMillis = 0L;
               this.statusMessage = MODEL_READY;
               var5.accept(var12);
               return;
            }

            throw new IOException("тренер не создал модель" + (this.statusMessage.isEmpty() ? "" : ": " + this.statusMessage));
         }
      } catch (Exception var10_2) {
         if (!this.cancelRequested) {
            this.errorMessage = var10_2.getMessage() == null ? var10_2.toString() : var10_2.getMessage();
         }

         return;
      } finally {
         this.process = null;
         this.running = false;
         this.etaMillis = 0L;
         if (var7 != null) {
            try {
               Files.deleteIfExists(var7);
            } catch (Exception var46) {
            }
         }

         if (var6 != null) {
            try {
               Files.deleteIfExists(var6.resolve(var2 + ".csv"));
            } catch (Exception var45) {
            }

            try {
               Files.deleteIfExists(var6);
            } catch (Exception var44) {
            }
         }
      }
   }

   public float getProgress() {
      return this.progress;
   }

   private void ensurePyTorch(String var1, Path var2) throws InterruptedException, IOException {
      this.statusMessage = PYTHON_PYTORCH_CHECK;
      int var3 = this.ensurePyTorch(List.of(var1, "-c", IMPORT_SHUTIL_SUBPROCESS_SYS_NTRY_N_IMPORT_NUMPY), var2, false);
      if (var3 != 0) {
         if (!this.cancelRequested) {
            this.statusMessage = PYTORCH_INSTALL;
            List<String> var4 = List.of(
               var1,
               "-m",
               "pip",
               INSTALL,
               UPGRADE,
               TIMEOUT,
               "120",
               RETRIES,
               "10",
               PROGRESS_BAR,
               "on",
               NUMPY,
               TORCH_2_11_0_CU128,
               EXTRA_INDEX_URL,
               HTTPS_DOWNLOAD_PYTORCH_ORG_WHL_CU128
            );
            int var5 = this.ensurePyTorch(var4, var2, true);
            if (!this.cancelRequested) {
               if (var5 != 0) {
                  throw new IOException(
                     "не удалось автоматически установить PyTorch (код " + var5 + ")" + (this.statusMessage.isBlank() ? "" : ": " + this.statusMessage)
                  );
               }

               this.statusMessage = PYTORCH_CHECK;
               int var6 = this.ensurePyTorch(List.of(var1, "-c", IMPORT_SHUTIL_SUBPROCESS_SYS_NTRY_N_IMPORT_NUMPY), var2, false);
               if (var6 != 0) {
                  throw new IOException(PYTORCH_GPU_UNSUPPORTED);
               }
            }
         }
      }
   }

   public float getDownloadProgress() {
      return Float.NaN;
   }

   private void ensurePyTorch(String var1, long var2) {
      String[] var4 = var1.split(" ", 3);
      if (var4.length >= 2) {
         try {
            float var5 = Math.clamp(Float.parseFloat(var4[1]), 0.0F, 1.0F);
            this.progress = var5;
            if (var4.length > 2 && !var4[2].isBlank()) {
               this.statusMessage = var4[2];
            }

            if (var5 > 0.0F) {
               this.etaMillis = (long)((float)(System.currentTimeMillis() - var2) * (1.0F - var5) / var5);
            }
         } catch (NumberFormatException var6) {
         }
      }
   }

   public String getStatus() {
      return this.statusMessage;
   }

   public String getErrorMessage() {
      return this.errorMessage;
   }

   private Process ensurePyTorch(String var1, Path var2, Path var3, Path var4, int var5) throws IOException {
      List<String> var6 = new ArrayList<>();
      var6.add(var1);
      var6.add("-u");
      var6.add(var2.toString());
      var6.add(DATA);
      var6.add(var3.toString());
      var6.add("--out");
      var6.add(var4.toString());
      var6.add(EPOCHS);
      var6.add(Integer.toString(var5));
      ProcessBuilder var7 = new ProcessBuilder(var6).directory(var2.getParent().toFile()).redirectErrorStream(true);
      var7.environment().put(PYTHONIOENCODING_ENV, UTF_8);
      var7.environment().put(PYTHONUTF8, "1");
      return var7.start();
   }

   private int ensurePyTorch(List<String> var1, Path var2, boolean var3) throws InterruptedException, IOException {
      ProcessBuilder var4 = new ProcessBuilder(var1).directory(var2.toFile()).redirectErrorStream(true);
      var4.environment().put(PYTHONIOENCODING_ENV, UTF_8);
      var4.environment().put(PYTHONUTF8, "1");
      Process var5 = var4.start();
      this.process = var5;

      String var7;
      try (BufferedReader var6_2 = new BufferedReader(new InputStreamReader(var5.getInputStream(), StandardCharsets.UTF_8))) {
         while ((var7 = var6_2.readLine()) != null) {
            if (this.cancelRequested) {
               var5.destroyForcibly();
               break;
            }

            String var8 = var7.strip();
            if (var3 && !var8.isEmpty()) {
               this.statusMessage = var8;
            }
         }
      }

      int var11 = var5.waitFor();
      this.process = null;
      return var11;
   }

   public long getEtaMillis() {
      return this.etaMillis;
   }

   public synchronized void ensurePyTorch(NeuroPaths var1, String var2, String var3, int var4, Consumer<NeuroModel> var5) {
      if (this.running) {
         throw new IllegalStateException(TRAINING_ALREADY_STARTED);
      }

      NeuroPaths.validateName(var2);
      NeuroPaths.validateName(var3);
      if (!Files.isRegularFile(var1.getDatasetPath(var2))) {
         throw new IllegalArgumentException("Датасет " + var2 + ".csv не найден");
      }

      this.running = true;
      this.cancelRequested = false;
      this.progress = 0.0F;
      this.etaMillis = 0L;
      this.errorMessage = null;
      this.statusMessage = PYTHON_START;
      Thread var6 = new Thread(() -> this.runTraining(var1, var2, var3, var4, var5), NEURO_PYTORCH_TRAINING);
      var6.setDaemon(true);
      var6.start();
   }

   public boolean isRunning() {
      return this.running;
   }
}
