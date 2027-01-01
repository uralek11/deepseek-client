package sg.ec;

import java.lang.ref.WeakReference;
import java.util.Locale;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Items;

public class AttackCooldownTracker implements MinecraftAccess {
   private float personaScale;
   private static final String FUNTIME = "funtime";
   private static final int maxTickCounter = Integer.MAX_VALUE;
   private static final String HOLYWORLD = "holyworld";
   private String personaLabel;
   private int jitterIntervalTicks;
   private PingGenerator pingGenerator;
   private WeakReference<Object> connectionRef;
   private static final String DILDO = "dildo";
   private static final String SPOOKYTIME = "spookytime";
   private boolean serverSideMode;
   private final Stopwatch stopwatch = new Stopwatch();
   private int tickCounter;

   public void tick() {
      this.stopwatch.reset();
      if (this.serverSideMode) {
         this.getPingGenerator().advance();
      } else if (isTimingPersonaServer()) {
         TimingPersonaManager.shouldAttack().reset();
      }

      if (this.isJitterReady()) {
         if (this.tickCounter > 0) {
            this.tickCounter = 0;
            this.jitterIntervalTicks = isTimingPersonaServer() ? randomInt(10, 12) : randomInt(2, 5);
         }
      } else if (this.tickCounter < maxTickCounter) {
         this.tickCounter++;
      }
   }

   public boolean canAttack(long var1) {
      if (mc.player == null) {
         return false;
      }

      long var3 = var1;
      if (!this.serverSideMode && isTimingPersonaServer()) {
         TimingPersonaManager var5 = TimingPersonaManager.shouldAttack();
         var5.shouldAttack(this.personaLabel, this.personaScale);
         if (this.isHoldingMace()) {
            return this.stopwatch.hasElapsed(this.getMaceCooldownMillis() + var3);
         }

         if (!this.stopwatch.hasElapsed(0L)) {
            return false;
         }

         if (this.isJitterReady()) {
            var3 += 240L;
         }

         float var6 = mc.player.getAttackStrengthScale(1.0F);
         boolean var7 = mc.player.fallDistance > 0.0;
         return var5.shouldAttack(var6, var3 + 30L, var7, this.stopwatch.getElapsed());
      } else {
         return this.stopwatch.hasElapsed(this.getCooldownMillis() + var3);
      }
   }

   private static boolean isFuntimeServer() {
      return serverNameContains(FUNTIME) || serverNameContains(HOLYWORLD);
   }

   private static boolean isTimingPersonaServer() {
      return serverNameContains(FUNTIME) || serverNameContains(HOLYWORLD);
   }

   private static boolean isSpookyTimeServer() {
      return serverNameContains(SPOOKYTIME) || serverNameContains(DILDO);
   }

   public void applyPersona(String var1, float var2) {
      this.serverSideMode = false;
      this.personaLabel = var1;
      this.personaScale = Math.max(0.0F, var2);
   }

   private boolean isHoldingMace() {
      return mc.player == null ? false : mc.player.getMainHandItem().is(Items.MACE) || mc.player.getOffhandItem().is(Items.MACE);
   }

   public float getChargeProgress() {
      if (mc.player == null) {
         return 0.0F;
      }

      if (!this.serverSideMode && isFuntimeServer()) {
         return mc.player.getAttackStrengthScale(1.0F);
      }

      long var1 = this.getCooldownMillis();
      return var1 <= 0L ? 1.0F : Math.min((float)this.stopwatch.getElapsed() / (float)var1, 1.0F);
   }

   private boolean isJitterReady() {
      return this.tickCounter >= this.jitterIntervalTicks;
   }

   private PingGenerator getPingGenerator() {
      Object var1 = mc.getConnection();
      if (this.pingGenerator == null || this.connectionRef.get() != var1) {
         String var2 = mc.getUser() == null ? "" : mc.getUser().getName();
         long var3 = var2.hashCode() * -7046029254386353131L ^ System.currentTimeMillis();
         this.pingGenerator = new PingGenerator(var3);
         this.connectionRef = new WeakReference<>(var1);
      }

      return this.pingGenerator;
   }

   private static int randomInt(int var0, int var1) {
      return var0 + (int)(Math.random() * (var1 - var0 + 1));
   }

   public long getCooldownMillis() {
      if (mc.player == null) {
         return 450L;
      }

      if (this.serverSideMode && !isSpookyTimeServer()) {
         return this.getPingGenerator().getCurrentPing();
      }

      double var1 = mc.player.getAttributeValue(Attributes.ATTACK_SPEED);
      long var3 = (long)(1000.0 / var1 * 0.8);
      if (var1 == 4.0 || var1 == 4.4000000059604645 || var1 == 4.800000011920929) {
         var3 = 450L;
      }

      boolean var5 = isSpookyTimeServer();
      var3 = Math.max(var3, var5 ? 512L : 450L);
      if (var5 && this.isJitterReady()) {
         var3 += 100L;
      }

      if (serverNameContains(FUNTIME)) {
         var3 = Math.min(600L, var3);
      }

      return var3;
   }

   private long getMaceCooldownMillis() {
      if (mc.player == null) {
         return 350L;
      }

      if (mc.player.fallDistance > 0.0) {
         return 350L;
      }

      double var1 = mc.player.getAttributeValue(Attributes.ATTACK_SPEED);
      return (long)(1000.0 / var1 * 0.816);
   }

   public boolean isCoolingDown() {
      return !this.canAttack(-140L);
   }

   public void enableServerSideMode() {
      this.serverSideMode = true;
   }

   public AttackCooldownTracker() {
      this.jitterIntervalTicks = 3;
      this.personaScale = 1.0F;
      this.connectionRef = new WeakReference<>(null);
   }

   private static boolean serverNameContains(String var0) {
      return EntityTargetHelper.getServerIp().toLowerCase(Locale.ROOT).contains(var0.toLowerCase(Locale.ROOT));
   }
}
