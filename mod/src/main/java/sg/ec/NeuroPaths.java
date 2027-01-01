package sg.ec;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

public final class NeuroPaths {
   private static final String SELECTED = ".selected-";
   public static final String TEXT_FT = "ft";
   private static final String P_L_P_N_1_64 = "[\\p{L}\\p{N}_-]{1,64}";
   private static final String SELECTED_TXT = "selected.txt";
   private static final String JSON = ".json";
   private static final String CONST_DEFAULT = "default";
   private final Path path;
   private static final String ASSETS_DEEPSEEK_NEURO_TRAINER_TRAIN_AURA_PY = "assets/deepseek/neuro/trainer/train_aura.py";
   private static final String TOOLS = "tools";
   public static final List<String> builtinModels = List.of("ft", NeuroPaths.ARESMINE);
   private static final String DATASETS = "datasets";
   private static final String ARESMINE = "aresmine";
   private static final String MODELS = "models";
   private static final String COMMON_PY = "common.py";
   private static final String TRAIN_AURA_PY = "train_aura.py";
   private static final String ASSETS_DEEPSEEK_NEURO_TRAINER_COMMON_PY = "assets/deepseek/neuro/trainer/common.py";
   private static final String NAME_VALIDATION_HINT = "Имя: 1–64 буквы, цифры, _ или -";

   public Path getTrainScriptPath() {
      return this.getToolsDir().resolve(TRAIN_AURA_PY);
   }

   public Path getModelsDir() {
      return this.path.resolve(MODELS);
   }

   public static String validateName(String var0) {
      if (var0 != null && var0.matches(P_L_P_N_1_64)) {
         return var0;
      } else {
         throw new IllegalArgumentException(NAME_VALIDATION_HINT);
      }
   }

   public Path getDatasetPath(String var1) {
      return this.getDatasetsDir().resolve(validateName(var1) + ".csv");
   }

   public boolean isBuiltinModel(String var1) {
      return var1 != null && (var1.equalsIgnoreCase(CONST_DEFAULT) || builtinModels.stream().anyMatch(var1x -> var1x.equalsIgnoreCase(var1)));
   }

   public Path getToolsDir() {
      return this.path.resolve(TOOLS);
   }

   public NeuroModel loadModel(String var1) throws IOException {
      validateName(var1);
      if (!this.isBuiltinModel(var1)) {
         return NeuroModel.loadFromStream(this.getModelPath(var1));
      }

      String var2 = var1.equalsIgnoreCase(CONST_DEFAULT)
         ? "ft"
         : builtinModels.stream().filter(var1x -> var1x.equalsIgnoreCase(var1)).findFirst().orElseThrow();
      String var3 = "assets/deepseek/neuro/models/" + var2 + ".json";

      try (InputStream var4 = NeuroPaths.class.getClassLoader().getResourceAsStream(var3)) {
         if (var4 == null) {
            throw new IOException("В клиенте отсутствует встроенная модель " + var1);
         } else {
            return NeuroModel.loadFromStream(var4);
         }
      }
   }

   public String readSelectedModel() throws IOException {
      Path var1 = this.path.resolve(SELECTED_TXT);
      return Files.isRegularFile(var1) ? Files.readString(var1).strip() : "";
   }

   public Path getModelPath(String var1) {
      return this.getModelsDir().resolve(validateName(var1) + ".json");
   }

   public NeuroPaths(Path var1) {
      this.path = var1;
   }

   private static void getDatasetPath(String var0, Path var1, boolean var2) throws IOException {
      try (InputStream var3 = NeuroPaths.class.getClassLoader().getResourceAsStream(var0)) {
         if (var3 == null) {
            throw new IOException("В клиенте отсутствует ресурс " + var0);
         }

         if (!var2 && Files.isRegularFile(var1)) {
            return;
         }

         Files.createDirectories(var1.getParent());
         if (var2) {
            Files.copy(var3, var1, StandardCopyOption.REPLACE_EXISTING);
         } else {
            Files.copy(var3, var1);
         }
      }
   }

   public Path getRootDir() {
      return this.path;
   }

   public void saveSelectedModel(String var1) throws IOException {
      validateName(var1);
      Files.createDirectories(this.path);
      Path var2 = this.path.resolve(SELECTED_TXT);
      Path var3 = Files.createTempFile(this.path, SELECTED, ".tmp");

      try {
         Files.writeString(var3, var1);

         try {
            Files.move(var3, var2, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
         } catch (AtomicMoveNotSupportedException var4) {
            Files.move(var3, var2, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(var3);
      }
   }

   public List<String> getDatasetPath(boolean var1) throws IOException {
      Path var2 = var1 ? this.getModelsDir() : this.getDatasetsDir();
      if (!Files.isDirectory(var2)) {
         return var1 ? builtinModels : List.of();
      }

      String var3 = var1 ? JSON : ".csv";

      try (Stream<Path> var4 = Files.list(var2)) {
         List<String> var5 = var4.filter(var0 -> Files.isRegularFile(var0))
            .map(var0 -> var0.getFileName().toString())
            .filter(var1x -> var1x.endsWith(var3))
            .map(var1x -> var1x.substring(0, var1x.length() - var3.length()))
            .filter(var2x -> !var1 || !this.isBuiltinModel(var2x))
            .sorted()
            .toList();
         if (!var1) {
            return var5;
         }

         List<String> var6 = new ArrayList<>(builtinModels);
         var6.addAll(var5);
         return List.copyOf(var6);
      }
   }

   public void initializeStorage() throws IOException {
      Files.createDirectories(this.getModelsDir());
      Files.createDirectories(this.getDatasetsDir());
      Files.createDirectories(this.getToolsDir());
      getDatasetPath(ASSETS_DEEPSEEK_NEURO_TRAINER_TRAIN_AURA_PY, this.getTrainScriptPath(), true);
      getDatasetPath(ASSETS_DEEPSEEK_NEURO_TRAINER_COMMON_PY, this.getToolsDir().resolve(COMMON_PY), true);
   }

   public Path getDatasetsDir() {
      return this.path.resolve(DATASETS);
   }
}
