package sg.ec;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import java.util.UUID;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Entity.RemovalReason;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

public final class FakePlayerCommand extends Command implements MinecraftAccess {
   private static final String FAKEPLAYER = "fakeplayer";
   private static final String FAKEPLAYER_ONLY_IN_WORLD = "FakePlayer можно создать только находясь в мире.";
   private static final String DELETE = "delete";
   private static final String FAKEPLAYER_NOT_CREATED = "FakePlayer не создан.";
   private static final String FAKEPLAYER_CREATED = "FakePlayer создан.";
   private static final int FAKE_PLAYER_ID = -1337001;
   private static final String FAKEPLAYER_REMOVED = "FakePlayer удалён.";
   private static final String FAKEPLAYER_ALREADY_CREATED = "FakePlayer уже создан.";
   private static final String FAKEPLAYER_NAME = "FakePlayer";
   private static RemotePlayer fakePlayer;

   @Override
   public void run(LiteralArgumentBuilder<SharedSuggestionProvider> var1) {
      var1.executes(var1x -> this.showUsageError(var1x));
      var1.then(literal("add").executes(var0 -> spawnFakePlayer()));
      var1.then(literal(DELETE).executes(var0 -> removeFakePlayer(true)));
   }

   public static void discardFakePlayer() {
      removeFakePlayer(false);
   }

   private static boolean isFakePlayerInLevel(ClientLevel var0) {
      return fakePlayer != null && !fakePlayer.isRemoved() && fakePlayer.level() == var0 && var0.getEntity(fakePlayer.getId()) == fakePlayer;
   }

   public FakePlayerCommand() {
      super(FAKEPLAYER);
   }

   private static int spawnFakePlayer() {
      if (mc.player == null || mc.level == null) {
         ChatUtil.sendPrefixedMessage(FAKEPLAYER_ONLY_IN_WORLD);
         return 1;
      }

      if (isFakePlayerInLevel(mc.level)) {
         ChatUtil.sendPrefixedMessage(FAKEPLAYER_ALREADY_CREATED);
         return 1;
      }

      removeFakePlayer(false);
      GameProfile var0 = new GameProfile(UUID.randomUUID(), FAKEPLAYER_NAME, mc.player.getGameProfile().properties());
      RemotePlayer var1 = new RemotePlayer(mc.level, var0);
      var1.setId(-1337001);
      var1.copyPosition(mc.player);
      var1.setPose(mc.player.getPose());
      var1.yBodyRot = mc.player.yBodyRot;
      var1.yBodyRotO = mc.player.yBodyRotO;
      var1.yHeadRot = mc.player.yHeadRot;
      var1.yHeadRotO = mc.player.yHeadRotO;
      var1.setHealth(20.0F);
      var1.setAbsorptionAmount(0.0F);
      var1.setShiftKeyDown(mc.player.isShiftKeyDown());
      var1.setSprinting(mc.player.isSprinting());
      var1.setSwimming(mc.player.isSwimming());
      var1.setDeltaMovement(Vec3.ZERO);

      for (int var2 = 0; var2 < var1.getInventory().getContainerSize(); var2++) {
         var1.getInventory().setItem(var2, mc.player.getInventory().getItem(var2).copy());
      }

      var1.getInventory().setSelectedSlot(mc.player.getInventory().getSelectedSlot());
      fakePlayer = var1;
      mc.level.addEntity(var1);
      ChatUtil.sendPrefixedMessage(FAKEPLAYER_CREATED);
      return 1;
   }

   private static int removeFakePlayer(boolean var0) {
      RemotePlayer var1 = fakePlayer;
      fakePlayer = null;
      if (var1 == null) {
         if (var0) {
            ChatUtil.sendPrefixedMessage(FAKEPLAYER_NOT_CREATED);
         }

         return 1;
      } else {
         if (var1.level() instanceof ClientLevel var2 && var2.getEntity(var1.getId()) == var1) {
            var2.removeEntity(var1.getId(), RemovalReason.DISCARDED);
         } else if (!var1.isRemoved()) {
            var1.remove(RemovalReason.DISCARDED);
         }

         if (var0) {
            ChatUtil.sendPrefixedMessage(FAKEPLAYER_REMOVED);
         }

         return 1;
      }
   }

   public static boolean isFakePlayer(Entity var0) {
      return var0 != null && var0 == fakePlayer;
   }

   public static void removeFakePlayer(Player var0) {
      RemotePlayer var1 = fakePlayer;
      if (var0 != null && var1 != null && !var1.isRemoved() && var1.level() == mc.level) {
         float var2 = var0.getAttackStrengthScale(0.5F);
         float var3 = (float)var0.getAttributeValue(Attributes.ATTACK_DAMAGE);
         var3 *= 0.2F + var2 * var2 * 0.8F;
         boolean var4 = var2 > 0.9F
            && var0.fallDistance > 0.0
            && !var0.onGround()
            && !var0.onClimbable()
            && !var0.isInWater()
            && !var0.isPassenger()
            && !var0.isSprinting();
         if (var4) {
            var3 *= 1.5F;
         }

         var3 = Math.max(0.1F, var3);
         var1.animateHurt(var0.getYRot());
         if (var2 > 0.9F && var0.isSprinting()) {
            mc.level.playLocalSound(var0, SoundEvents.PLAYER_ATTACK_KNOCKBACK, var0.getSoundSource(), 1.0F, 1.0F);
         }

         if (var4) {
            var0.crit(var1);
            mc.level.playLocalSound(var0, SoundEvents.PLAYER_ATTACK_CRIT, var0.getSoundSource(), 1.0F, 1.0F);
         } else {
            mc.level.playLocalSound(var0, var2 > 0.9F ? SoundEvents.PLAYER_ATTACK_STRONG : SoundEvents.PLAYER_ATTACK_WEAK, var0.getSoundSource(), 1.0F, 1.0F);
         }

         float var5 = var1.getHealth() - var3;
         if (var5 <= 0.0F) {
            var1.setHealth(20.0F);
            var1.setAbsorptionAmount(0.0F);
            mc.particleEngine.createTrackingEmitter(var1, ParticleTypes.TOTEM_OF_UNDYING, 30);
         } else {
            var1.setHealth(var5);
         }

         var0.resetAttackStrengthTicker();
      }
   }
}
