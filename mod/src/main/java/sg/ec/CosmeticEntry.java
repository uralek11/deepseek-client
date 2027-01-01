package sg.ec;

import com.google.gson.JsonObject;
import net.minecraft.resources.Identifier;

public final class CosmeticEntry {
   private final int id;
   private final Identifier itemModel;
   private CosmeticModel cosmeticModel;
   private final Identifier texture;
   private final int hash;
   private static final String NAMESPACE = "deepseek";
   private final JsonObject data;
   private final String name;
   private final CosmeticCategory category;

   public int getId() {
      return this.id;
   }

   public CosmeticEntry(int var1, int var2, String var3, Identifier var4, CosmeticCategory var5) {
      this.id = var1;
      this.hash = var2;
      this.name = var3;
      this.category = var5;
      this.data = new JsonObject();
      this.texture = var4;
      this.itemModel = null;
   }

   public Identifier getItemModel() {
      return this.itemModel;
   }

   public int getHash() {
      return this.hash;
   }

   public CosmeticModel getModel() {
      return this.cosmeticModel;
   }

   public CosmeticCategory getCategory() {
      return this.category;
   }

   public CosmeticEntry(int var1, int var2, String var3, Identifier var4, JsonObject var5) {
      this.id = var1;
      this.hash = var2;
      this.name = var3;
      this.category = CosmeticCategory.SWORD;
      this.data = var5;
      this.texture = null;
      this.itemModel = var4;
   }

   public void setModel(CosmeticModel var1) {
      this.cosmeticModel = var1;
   }

   public CosmeticEntry(int var1, int var2, String var3, CosmeticCategory var4, JsonObject var5) {
      this.id = var1;
      this.hash = var2;
      this.name = var3;
      this.category = var4;
      this.data = var5;
      this.texture = Identifier.fromNamespaceAndPath(NAMESPACE, "textures/cosmetics/cosmetic_" + var1 + ".png");
      this.itemModel = null;
   }

   public JsonObject getData() {
      return this.data;
   }

   public Identifier getTexture() {
      return this.texture;
   }

   public String getName() {
      return this.name;
   }
}
