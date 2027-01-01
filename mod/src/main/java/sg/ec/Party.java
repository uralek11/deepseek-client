package sg.ec;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector2f;

public class Party extends Module {
   private static final String SPOONS = "Ложки";
   public static final String INVITATIONS = "Приглашения";
   private final BooleanSetting showPlayer;
   private static final String MARK_NOT_SET_CREATE_PARTY_FIRST = "[Party] Метка не поставлена: сначала создайте пати";
   private static final String NAME_TITLE = "Название";
   private static final String DISTANCE = "Дистанция";
   private static final String SPHINX = "sphinx";
   public static final String WORLD = "Мир";
   private static final String PRETZEL = "Крендель";
   private static final String LOTUS = "lotus";
   private static final String SEESAW = "seesaw";
   private final ModeSetting nsfwPose;
   private static final String SEPARATOR_DOT = " · ";
   private static final String STANDING = "standing";
   private static final String BUTTERFLY = "Бабочка";
   private static final String VERTICAL_LOTUS = "vertical_lotus";
   private static final String MARK_BIND = "Бинд метки";
   private static final String MARKER = "Метка";
   private static final String NSFW_POSE = "Поза 18+";
   public static final String DISTANCE_OPTION = "Дистанция";
   private static final String AUTHOR = "Автор";
   private static final String WATERFALL = "Водопад";
   private final BooleanSetting showTeammates;
   private static final String HIDDEN_MEMBERS = "Скрытые участники";
   private static final String SHEARS = "Ножницы";
   private static final String LOTUS_LABEL = "Лотос";
   private static final String SERVER = "Сервер";
   private static final String CART = "Тачка";
   private static final String RANDOM = "Случайная";
   public static final String DISTANCE_LABEL = "Дистанция";
   private static final String RIDER = "rider";
   private static final String SWING = "Качели";
   private static final String SPHINX_LABEL = "Сфинкс";
   private static final float maxHorizontalBound = Float.MAX_VALUE;
   private final BooleanGroupSetting hudLayout;
   public static final String SHOW_SELF = "Показывать себя";
   private static final String BRIDGE = "bridge";
   private static final String WHEELBARROW = "wheelbarrow";
   private static final String MANTIS = "Богомол";
   private static final String SCISSORS = "scissors";
   private static final String BRIDGE_LABEL = "Мост";
   private static final String CORKSCREW = "Штопор";
   private static final String PARTY = "Party";
   private static final String MANTIS_ID = "mantis";
   private static final String LYING = "На боку";
   private static final String PARTY_HUD_MARKERS_SYNC_ANIMATIONS = "Общее пати, настраиваемый HUD, метки и синхронные анимации";
   private static final String REVERSE_RIDER = "Обратная наездница";
   private static final String CORKSCREW_ID = "corkscrew";
   public static final String HIDDEN_MEMBERS_OPTION = "Скрытые участники";
   public static final String COORDINATES_LABEL = "Координаты";
   private static final String SHOW_PLAYER = "Отображать игрока";
   public static final String ICON = "Иконка";
   public static final String TITLE = "Заголовок";
   private static final String HUD_LAYOUT = "Состав HUD";
   private static final String CHAIR = "Стул";
   public static final String NICKNAMES = "Ники";
   private static final String MARK_NOT_SET_CONNECTION_LOST = "[Party] Метка не поставлена: соединение было потеряно";
   private static final String X_POSITION = "X-позиция";
   private final BooleanGroupSetting markersLayout;
   private static final String BUTTERFLY_ID = "butterfly";
   private static final String RANDOM_ID = "random";
   private static final String SIDE = "side";
   private static final String COORDINATES = "Координаты";
   private static final String VERTICAL_LOTUS_LABEL = "Вертикальный лотос";
   public static final String ACTIVE_POSE_OPTION = "Активная поза";
   private static final String RIDING_TOP = "Наездница";
   private static final String OWNER = "Владелец";
   private static final String MODE = "Режим";
   private static final String REVERSE_RIDER_ID = "reverse_rider";
   private static final String SHOW_TEAMMATES = "Показывать тимейтов";
   private static final String SYMBOL_DIAMOND = "◆";
   private static final String X_MARK = "x_mark";
   private static final String MARKERS_LAYOUT = "Состав меток";
   private static final String METERS_FORMAT = "%.0fм";
   public static final String AUTHOR_LABEL = "Автор";
   private static final String PRETZEL_ID = "pretzel";
   private static final String CLASSIC = "classic";
   private static final String CHAIR_ID = "chair";
   private static final String CLASSIC_LABEL = "Классическая";
   private static final String ACTIVE_POSE = "Активная поза";
   private final BooleanSetting partyMarkers;
   private static final String STANDING_LABEL = "Стоя";
   private static final String PARTY_MARKERS = "Метки пати";
   private final KeybindSetting markBind;
   public static final String NAME_LABEL = "Название";
   private static final String SPOONS_ID = "spoons";
   private static final String WATERFALL_ID = "waterfall";

   public boolean isMarkerOptionEnabled(String var1) {
      return this.markersLayout.enabledFor(var1);
   }

   @Override
   public void onEnable() {
      super.onEnable();
      this.getPartyManager().onEnable();
   }

   public String getPoseKey() {
      return switch ((String)this.nsfwPose.get()) {
         case CLASSIC_LABEL -> CLASSIC;
         case RIDING_TOP -> RIDER;
         case SPOONS -> SPOONS_ID;
         case STANDING_LABEL -> STANDING;
         case LYING -> SIDE;
         case LOTUS_LABEL -> LOTUS;
         case REVERSE_RIDER -> REVERSE_RIDER_ID;
         case BUTTERFLY -> BUTTERFLY_ID;
         case CART -> WHEELBARROW;
         case PRETZEL -> PRETZEL_ID;
         case BRIDGE_LABEL -> BRIDGE;
         case CHAIR -> CHAIR_ID;
         case SHEARS -> SCISSORS;
         case WATERFALL -> WATERFALL_ID;
         case X_POSITION -> X_MARK;
         case SPHINX_LABEL -> SPHINX;
         case CORKSCREW -> CORKSCREW_ID;
         case SWING -> SEESAW;
         case VERTICAL_LOTUS_LABEL -> VERTICAL_LOTUS;
         case MANTIS -> MANTIS_ID;
         default -> RANDOM_ID;
      };
   }

   private void renderTeammateMarkers(GuiGraphicsExtractor var1, Tags var2) {
      String var3 = this.getPartyManager().getCurrentWorld();

      for (PartyManager.PartyMember var5 : this.getPartyManager().getMembers()) {
         if (var5.sharing() && !this.getPartyManager().computePoseOffset(var5) && var5.world().equals(var3) && !this.onClientTick(var5)) {
            Vec3 var6 = new Vec3(var5.x(), var5.y() + 2.15, var5.z());
            Vector2f var7 = this.renderPartyMarkers(var6);
            boolean var8 = var7 == null;
            if (var8) {
               var7 = this.projectToScreenEdge(var6);
            }

            double var9 = Math.sqrt(mc.player.distanceToSqr(var5.x(), var5.y(), var5.z()));
            var2.renderStatusEffects(var1, var5.name(), var7.x, var7.y, var9, var5.owner(), var8);
         }
      }
   }

   public void onClientTick(ClientTickEvent var1) {
      this.getPartyManager().getMembers(this.showPlayer.get());
   }

   private Vector2f projectToScreenEdge(Vec3 var1) {
      Camera var2 = mc.gameRenderer.mainCamera();
      Vec3 var3 = var1.subtract(var2.position());
      double var4 = Math.toRadians(var2.yRot());
      double var6 = Math.cos(var4);
      double var8 = Math.sin(var4);
      double var10 = -(var3.z * var6 - var3.x * var8);
      double var12 = -(var3.x * var6 + var3.z * var8);
      double var14 = Math.atan2(var10, var12);
      float var16 = (float)Math.cos(var14);
      float var17 = (float)Math.sin(var14);
      float var18 = GuiScaleHelper.getScaledWidth() / 2.0F;
      float var19 = GuiScaleHelper.getScaledHeight() / 2.0F;
      float var20 = Math.max(1.0F, var18 - 16.0F);
      float var21 = Math.max(1.0F, var19 - 16.0F);
      float var22 = Math.abs(var16) < 1.0E-4F ? maxHorizontalBound : var20 / Math.abs(var16);
      float var23 = Math.abs(var17) < 1.0E-4F ? Float.MAX_VALUE : var21 / Math.abs(var17);
      float var24 = Math.min(var22, var23);
      return new Vector2f(var18 + var16 * var24, var19 + var17 * var24);
   }

   public boolean isHudOptionEnabled(String var1) {
      return this.hudLayout.enabledFor(var1);
   }

   public void onWorldLoad(WorldLoadEvent var1) {
      this.getPartyManager().onWorldLoad();
   }

   private PartyManager getPartyManager() {
      return DeepSeekClient.getInstance().getPartyManager();
   }

   public void onKeyInput(KeyInputEvent var1) {
      if (var1.setKeyCode() && mc.gui.screen() == null && mc.player != null && mc.level != null) {
         if (this.markBind.get() >= 0 && this.markBind.get() == var1.getKeyCode()) {
            PartyManager var2 = this.getPartyManager();
            if (!var2.isAvailable()) {
               ChatUtil.sendPrefixedMessage("[Party] Метка не поставлена: " + var2.getUnavailableReason());
            } else if (!var2.isInParty()) {
               ChatUtil.sendPrefixedMessage(MARK_NOT_SET_CREATE_PARTY_FIRST);
            } else {
               Vec3 var3 = mc.player.position();
               if (!var2.computePoseOffset(MARKER, var2.getCurrentWorld(), var3.x, var3.y, var3.z)) {
                  ChatUtil.sendPrefixedMessage(MARK_NOT_SET_CONNECTION_LOST);
               }
            }
         }
      }
   }

   private boolean onClientTick(PartyManager.PartyMember var1) {
      return mc.level
         .players()
         .stream()
         .anyMatch(var1x -> var1x.getUUID().toString().equalsIgnoreCase(var1.uuid()) || var1x.getName().getString().equalsIgnoreCase(var1.name()));
   }

   private void renderTeammateMarkers(GuiGraphicsExtractor var1, AnimatedFont var2, String var3, float var4, float var5) {
      float var6 = var2.getStringWidth(var3);
      float var7 = var2.getLineHeight();
      var4 = Math.clamp(var4, var6 / 2.0F + 5.0F, GuiScaleHelper.getScaledWidth() - var6 / 2.0F - 5.0F);
      var5 = Math.clamp(var5, var7 / 2.0F + 5.0F, GuiScaleHelper.getScaledHeight() - var7 / 2.0F - 5.0F);
      float var8 = var4 - var6 / 2.0F;
      float var9 = var5 - var7 / 2.0F;
      HudBackgroundRenderer.drawGradientBackground(var8 - 3.0F, var9 - 2.0F, var6 + 6.0F, var7 + 4.0F, 1.0F, 3.0F, 3.0F, 3.0F, 3.0F);
      var2.drawComponent(var1, var3, var8, var9, HudBackgroundRenderer.getTextColorWithAlpha(1.0F));
   }

   private void renderPartyMarkers(GuiGraphicsExtractor var1) {
      String var2 = this.getPartyManager().getCurrentWorld();
      AnimatedFont var3 = FontManager.semiboldFont[12];

      for (PartyManager.PartyMarker var5 : this.getPartyManager().getMarkers()) {
         if (var5.world().equals(var2)) {
            Vector2f var6 = this.renderPartyMarkers(new Vec3(var5.x(), var5.y() + 0.8, var5.z()));
            if (var6 != null) {
               double var7 = Math.sqrt(mc.player.distanceToSqr(var5.x(), var5.y(), var5.z()));
               List<String> var9 = new ArrayList<>();
               if (this.isMarkerOptionEnabled(NAME_TITLE)) {
                  var9.add("◆ " + var5.label());
               }

               if (this.isMarkerOptionEnabled(AUTHOR)) {
                  var9.add(var5.owner());
               }

               if (this.isMarkerOptionEnabled(DISTANCE)) {
                  var9.add(String.format(Locale.ROOT, METERS_FORMAT, var7));
               }

               String var10 = var9.isEmpty() ? SYMBOL_DIAMOND : String.join(SEPARATOR_DOT, var9);
               this.renderTeammateMarkers(var1, var3, var10, var6.x, var6.y);
            }
         }
      }
   }

   public Party() {
      super(PARTY, PARTY_HUD_MARKERS_SYNC_ANIMATIONS, Category.Player);
      this.showPlayer = new BooleanSetting(SHOW_PLAYER, true);
      this.showTeammates = new BooleanSetting(SHOW_TEAMMATES, true);
      this.partyMarkers = new BooleanSetting(PARTY_MARKERS, true);
      this.markersLayout = new BooleanGroupSetting(
         MARKERS_LAYOUT, this.partyMarkers::get, new BooleanSetting(NAME_TITLE, true), new BooleanSetting(AUTHOR, true), new BooleanSetting(DISTANCE, true)
      );
      this.markBind = new KeybindSetting(MARK_BIND);
      this.nsfwPose = new ModeSetting(
         NSFW_POSE,
         RANDOM,
         RANDOM,
         CLASSIC_LABEL,
         RIDING_TOP,
         SPOONS,
         STANDING_LABEL,
         LYING,
         LOTUS_LABEL,
         REVERSE_RIDER,
         BUTTERFLY,
         CART,
         PRETZEL,
         BRIDGE_LABEL,
         CHAIR,
         SHEARS,
         WATERFALL,
         X_POSITION,
         SPHINX_LABEL,
         CORKSCREW,
         SWING,
         VERTICAL_LOTUS_LABEL,
         MANTIS
      );
      this.hudLayout = new BooleanGroupSetting(
         HUD_LAYOUT,
         new BooleanSetting(TITLE, true),
         new BooleanSetting(ICON, true),
         new BooleanSetting(SHOW_SELF, true),
         new BooleanSetting(NICKNAMES, true),
         new BooleanSetting(OWNER, true),
         new BooleanSetting(INVITATIONS, true),
         new BooleanSetting(SERVER, true),
         new BooleanSetting(MODE, true),
         new BooleanSetting(WORLD, true),
         new BooleanSetting(COORDINATES, true),
         new BooleanSetting(DISTANCE, true),
         new BooleanSetting(HIDDEN_MEMBERS, true),
         new BooleanSetting(ACTIVE_POSE, true)
      );
      EventBus.subscribe(this, ClientTickEvent.class, this::onClientTick);
      EventBus.subscribe(this, WorldLoadEvent.class, this::onWorldLoad);
      EventBus.subscribe(this, KeyInputEvent.class, this::onKeyInput);
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
      this.addSettings(this.showPlayer, this.showTeammates, this.partyMarkers, this.markersLayout, this.markBind, this.nsfwPose, this.hudLayout);
   }

   private Vector2f renderPartyMarkers(Vec3 var1) {
      Vec3 var2 = mc.gameRenderer.mainCamera().position();
      Vec3 var3 = var1.subtract(var2);
      if (var3.lengthSqr() > 256.0) {
         var1 = var2.add(var3.normalize().scale(16.0));
      }

      return ProjectionHelper.createEntityBox(var1);
   }

   @Override
   public void onDisable() {
      this.getPartyManager().onDisable();
      super.onDisable();
   }

   public void onHudRender(HudRenderEvent var1) {
      if (mc.player != null && mc.level != null && this.getPartyManager().isAvailable()) {
         Tags var2 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(Tags.class);
         if (this.showTeammates.get() && var2 != null && var2.isEnabled()) {
            this.renderTeammateMarkers(var1.getGraphics(), var2);
         }

         if (this.partyMarkers.get()) {
            this.renderPartyMarkers(var1.getGraphics());
         }
      }
   }
}
