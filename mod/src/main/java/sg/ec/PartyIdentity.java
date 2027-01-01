package sg.ec;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PrivateKey;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.Base64.Decoder;

public final class PartyIdentity {
   private static final String ED25519 = "Ed25519";
   private static final String TEMP = "temp";
   private static final String PARTY_KEY_FILE_CORRUPTED = "файл ключа Party повреждён";
   private final PublicKey publicKey;
   private static final String PRIVATEKEY = "privateKey";
   private final PrivateKey privateKey;
   private static final Path IDENTITY_FILE = Path.of(ClientPaths.SYSTEM_DRIVE, TEMP, PartyIdentity.PARTY_IDENTITY_KEY);
   private static final String PARTY_IDENTITY_KEY = "party_identity.key";
   private static final String PROBE = "probe";
   private static final String VERSION = "version";
   private static final String PARTY_KEYPAIR_CORRUPTED = "пара ключей Party повреждена";
   private static final String PUBLICKEY = "publicKey";
   private static final String PARTY_IDENTITY = "party_identity_";

   public String sign(String var1, String var2, String var3) throws Exception {
      Signature var4 = Signature.getInstance(ED25519);
      var4.initSign(this.privateKey);
      var4.update(buildPayload(var1, var2, var3));
      return Base64.getEncoder().encodeToString(var4.sign());
   }

   private void save() throws Exception {
      Path var1 = IDENTITY_FILE.getParent();
      Files.createDirectories(var1);
      JsonObject var2 = new JsonObject();
      var2.addProperty(VERSION, 1);
      var2.addProperty(PRIVATEKEY, Base64.getEncoder().encodeToString(this.privateKey.getEncoded()));
      var2.addProperty(PUBLICKEY, Base64.getEncoder().encodeToString(this.publicKey.getEncoded()));
      Path var3 = Files.createTempFile(var1, PARTY_IDENTITY, ".tmp");

      try {
         Files.writeString(var3, var2.toString(), StandardCharsets.UTF_8);

         try {
            Files.move(var3, IDENTITY_FILE, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException var4) {
            Files.move(var3, IDENTITY_FILE);
         }
      } finally {
         Files.deleteIfExists(var3);
      }
   }

   private void verifyKeyPair() throws Exception {
      byte[] var1 = buildPayload(PROBE, PROBE, PROBE);
      Signature var2 = Signature.getInstance(ED25519);
      var2.initSign(this.privateKey);
      var2.update(var1);
      Signature var3 = Signature.getInstance(ED25519);
      var3.initVerify(this.publicKey);
      var3.update(var1);
      if (!var3.verify(var2.sign())) {
         throw new IllegalStateException(PARTY_KEYPAIR_CORRUPTED);
      }
   }

   public String getPublicKeyBase64() {
      return Base64.getEncoder().encodeToString(this.publicKey.getEncoded());
   }

   private static byte[] buildPayload(String var0, String var1, String var2) {
      String var3 = "deepseek-party-v2\n" + var0 + "\n" + var1 + "\n" + var2;
      return var3.getBytes(StandardCharsets.UTF_8);
   }

   public static synchronized PartyIdentity loadOrCreate() throws Exception {
      if (Files.exists(IDENTITY_FILE)) {
         return load();
      }

      KeyPairGenerator var0 = KeyPairGenerator.getInstance(ED25519);
      KeyPair var1 = var0.generateKeyPair();
      PartyIdentity var2 = new PartyIdentity(var1.getPrivate(), var1.getPublic());
      var2.verifyKeyPair();
      var2.save();
      return var2;
   }

   private static PartyIdentity load() throws Exception {
      JsonObject var0 = JsonParser.parseString(Files.readString(IDENTITY_FILE, StandardCharsets.UTF_8)).getAsJsonObject();
      if (var0.has(PRIVATEKEY) && var0.has(PUBLICKEY)) {
         Decoder var1 = Base64.getDecoder();
         KeyFactory var2 = KeyFactory.getInstance(ED25519);
         PrivateKey var3 = var2.generatePrivate(new PKCS8EncodedKeySpec(var1.decode(var0.get(PRIVATEKEY).getAsString())));
         PublicKey var4 = var2.generatePublic(new X509EncodedKeySpec(var1.decode(var0.get(PUBLICKEY).getAsString())));
         PartyIdentity var5 = new PartyIdentity(var3, var4);
         var5.verifyKeyPair();
         return var5;
      } else {
         throw new IllegalStateException(PARTY_KEY_FILE_CORRUPTED);
      }
   }

   private PartyIdentity(PrivateKey var1, PublicKey var2) {
      this.privateKey = var1;
      this.publicKey = var2;
   }
}
