package sg.ec;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.File;
import java.nio.file.Files;
import java.util.function.Consumer;

public abstract class JsonConfigStore<T> {
   protected static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   protected T data;
   protected final File file;
   protected final boolean encrypted;
   protected static final String baseDirectory = ClientPaths.SYSTEM_DRIVE;

   public void load() {
      if (this.file.exists()) {
         try {
            String var1_2 = Files.readString(this.file.toPath());
            String var2 = this.encrypted ? ConfigCipher.decrypt(var1_2) : var1_2;
            JsonObject var3 = JsonParser.parseString(var2).getAsJsonObject();
            this.serializeConfig(var3);
         } catch (Exception var1) {
            System.err.println("Не удалось загрузить конфиг из " + this.file.getName() + ": " + var1.getMessage());
            if (this.data == null) {
               this.resetDefaults();
            }
         }
      }
   }

   protected void setData(T var1) {
      this.data = var1;
   }

   protected abstract JsonObject serializeConfig();

   public boolean deleteFile() {
      return this.file.exists() && this.file.delete();
   }

   protected void ensureDirectory() {
      File var1 = this.file.getParentFile();
      if (var1 != null && !var1.exists()) {
         var1.mkdirs();
      }
   }

   public T getData() {
      return this.data;
   }

   protected JsonConfigStore(String var1) {
      this(var1, true);
   }

   public void init() {
      this.ensureDirectory();
      this.resetDefaults();
      this.load();
   }

   protected static void getData(JsonObject var0, String var1, Consumer<JsonElement> var2) {
      JsonElement var3 = var0.get(var1);
      if (var3 != null && !var3.isJsonNull()) {
         var2.accept(var3);
      }
   }

   public void save() {
      try {
         this.ensureDirectory();
         JsonObject var1_2 = this.serializeConfig();
         String var2 = GSON.toJson(var1_2);
         String var3 = this.encrypted ? ConfigCipher.encrypt(var2) : var2;
         Files.writeString(this.file.toPath(), var3);
      } catch (Exception var1) {
         System.err.println("Не удалось сохранить конфиг в " + this.file.getName() + ": " + var1.getMessage());
      }
   }

   protected abstract void resetDefaults();

   protected abstract void serializeConfig(JsonObject var1);

   protected JsonConfigStore(String var1, boolean var2) {
      this.file = new File(baseDirectory + var1);
      this.encrypted = var2;
   }
}
