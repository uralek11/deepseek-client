package sg.ec;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ChatScreen;

public class PartyInfoElement implements HudElement {
   private final Map<String, PartyInfoElement.MemberRowAnim> memberAnimations;
   private static final String MODE = "Режим";
   private static final String SEPARATOR_DOT = " · ";
   private static final String COORDINATES = "Координаты";
   private static final String PREVIEW_INVITE = "preview:invite";
   private static final String NICKNAMES = "Ники";
   private static final String HIDDEN_MEMBERS = "Скрытые участники";
   private static final String NETHER = "Незер";
   private static final String INVITATIONS = "Приглашения";
   private final Animation heightAnimation;
   private static final String WORLD = "Мир";
   private static final String DISTANCE = "Дистанция";
   private static final String SHOW_SELF = "Показывать себя";
   private static final String PREVIEW_SELF = "preview:self";
   private static final String MINECRAFT_OVERWORLD = "minecraft:overworld";
   private static final String ANARCHY = "anarchy";
   private final Animation widthAnimation = new Animation(0.0F, 10.0F);
   private static final String ACTIVE_POSE = "Активная поза";
   private final Animation visibilityAnimation;
   private static final String DISTANCE_12M = "12м";
   private static final String CLASSIC_TOP = "Классическая · сверху";
   private static final String TITLE = "Заголовок";
   private static final String TEAMMATE = "Тиммейт";
   private static final String OWNER = "Владелец";
   private static final String ANARCHY_1 = "Анархия-1";
   private static final String MINECRAFT_THE_END = "minecraft:the_end";
   private static final String GRIEF = "grief";
   private static final String SERVER = "Сервер";
   private static final String ICON = "Иконка";
   private static final String INVITATION = "Приглашение";
   private static final String HIDDEN = "Скрыт";
   private static final String PREVIEW_FRIEND = "preview:friend";
   private static final String PARTY = "Party";
   private final HudPanel panel;
   private static final String PLAYER = "Игрок";
   private static final String SYMBOL_STAR = "★ ";
   private static final String MINECRAFT_THE_NETHER = "minecraft:the_nether";
   private static final String SERVER_EXAMPLE = "server.example";

   private List<PartyInfoElement.PartyMemberEntry> collectEntries(PartyManager var1, Party var2) {
      List<PartyInfoElement.PartyMemberEntry> var3 = new ArrayList<>();
      if (var1 != null && var1.isAvailable()) {
         if (var1.isInParty()) {
            for (PartyManager.PartyMember var5 : var1.getMembers()) {
               if ((var2.isHudOptionEnabled(SHOW_SELF) || !var1.computePoseOffset(var5)) && (var5.sharing() || var2.isHudOptionEnabled(HIDDEN_MEMBERS))) {
                  String var6 = this.collectEntries(var1, var2, var5);
                  var3.add(
                     new PartyInfoElement.PartyMemberEntry(
                        "member:" + var5.uuid(),
                        var2.isHudOptionEnabled(NICKNAMES) ? var5.name() : "",
                        var6,
                        var5.owner() && var2.isHudOptionEnabled(OWNER),
                        false
                     )
                  );
               }
            }

            return var3;
         } else {
            if (var2.isHudOptionEnabled(INVITATIONS)) {
               for (PartyManager.PartyInvite var5_2 : var1.getPendingInvites()) {
                  var3.add(
                     new PartyInfoElement.PartyMemberEntry(
                        "invite:" + var5_2.player().toLowerCase(), var2.isHudOptionEnabled(NICKNAMES) ? var5_2.player() : "", INVITATION, false, true
                     )
                  );
               }
            }

            return var3;
         }
      } else {
         return var3;
      }
   }

   public PartyInfoElement(HudPanel var1) {
      this.heightAnimation = new Animation(0.0F, 10.0F);
      this.visibilityAnimation = new Animation(0.0F, 5.0F);
      this.memberAnimations = new HashMap<>();
      this.panel = var1;
   }

   private String collectEntries(PartyManager var1, Party var2, PartyManager.PartyMember var3) {
      List<String> var4 = new ArrayList<>();
      if (var3.sharing()) {
         if (var2.isHudOptionEnabled(SERVER) && !var3.server().isBlank()) {
            var4.add(var3.server());
         }

         if (var2.isHudOptionEnabled(MODE)) {
            String var5 = formatMode(var3.mode(), var3.modeNumber());
            if (!var5.isBlank()) {
               var4.add(var5);
            }
         }

         if (var2.isHudOptionEnabled(WORLD) && !var3.world().isBlank()) {
            var4.add(formatWorldName(var3.world()));
         }

         if (var2.isHudOptionEnabled(COORDINATES)) {
            var4.add(Math.round(var3.x()) + " " + Math.round(var3.y()) + " " + Math.round(var3.z()));
         }

         if (var2.isHudOptionEnabled(DISTANCE) && mc.player != null) {
            double var5_2 = Math.sqrt(mc.player.distanceToSqr(var3.x(), var3.y(), var3.z()));
            var4.add(Math.round(var5_2) + "м");
         }
      } else {
         var4.add(HIDDEN);
      }

      if (var2.isHudOptionEnabled(ACTIVE_POSE)) {
         String var5 = var1.getActivePoseName(var3.uuid());
         if (!var5.isBlank()) {
            var4.add(var5);
         }
      }

      return String.join(SEPARATOR_DOT, var4);
   }

   private static String formatWorldName(String var0) {
      return switch (var0) {
         case MINECRAFT_OVERWORLD -> WORLD;
         case MINECRAFT_THE_NETHER -> NETHER;
         case MINECRAFT_THE_END -> "Энд";
         default -> var0;
      };
   }

   private List<PartyInfoElement.PartyMemberEntry> collectEntries(Party var1) {
      List<PartyInfoElement.PartyMemberEntry> var2 = new ArrayList<>();
      List<String> var3 = new ArrayList<>();
      if (var1.isHudOptionEnabled(SERVER)) {
         var3.add(SERVER_EXAMPLE);
      }

      if (var1.isHudOptionEnabled(MODE)) {
         var3.add(ANARCHY_1);
      }

      if (var1.isHudOptionEnabled(WORLD)) {
         var3.add(WORLD);
      }

      if (var1.isHudOptionEnabled(COORDINATES)) {
         var3.add("0 64 0");
      }

      if (var1.isHudOptionEnabled(DISTANCE)) {
         var3.add(DISTANCE_12M);
      }

      if (var1.isHudOptionEnabled(ACTIVE_POSE)) {
         var3.add(CLASSIC_TOP);
      }

      if (var1.isHudOptionEnabled(SHOW_SELF)) {
         var2.add(
            new PartyInfoElement.PartyMemberEntry(
               PREVIEW_SELF, var1.isHudOptionEnabled(NICKNAMES) ? "Вы" : "", String.join(SEPARATOR_DOT, var3), var1.isHudOptionEnabled(OWNER), false
            )
         );
      }

      if (var1.isHudOptionEnabled(HIDDEN_MEMBERS)) {
         var2.add(new PartyInfoElement.PartyMemberEntry(PREVIEW_FRIEND, var1.isHudOptionEnabled(NICKNAMES) ? TEAMMATE : "", HIDDEN, false, false));
      }

      if (var1.isHudOptionEnabled(INVITATIONS)) {
         var2.add(new PartyInfoElement.PartyMemberEntry(PREVIEW_INVITE, var1.isHudOptionEnabled(NICKNAMES) ? PLAYER : "", INVITATION, false, true));
      }

      return var2;
   }

   @Override
   public void render(HudRenderEvent var1) {
      PartyManager var2 = DeepSeekClient.getInstance().getPartyManager();
      Party var3 = DeepSeekClient.getInstance().getModuleManager().getModuleByName(Party.class);
      boolean var4 = var3 != null && var3.isEnabled();
      List<PartyInfoElement.PartyMemberEntry> var5 = var4 ? this.collectEntries(var2, var3) : new ArrayList<>();
      boolean var6 = var4 && mc.gui.screen() instanceof ChatScreen;
      if (var5.isEmpty() && var6) {
         var5.addAll(this.collectEntries(var3));
      }

      boolean var7 = var5.isEmpty();
      this.visibilityAnimation.update(!var7 ? 1.0F : 0.0F);
      float var8 = this.visibilityAnimation.getValue();
      if (var8 <= 0.0F) {
         this.panel.setWidth(0.0F);
         this.panel.setHeight(0.0F);
      } else {
         boolean var9 = var4 && var3.isHudOptionEnabled(TITLE);
         boolean var10 = var4 && var3.isHudOptionEnabled(ICON);
         float var11 = !var9 && !var10 ? 3.0F : 16.0F;
         float var12 = !var9 && !var10 ? 50.0F : 92.0F;

         for (PartyInfoElement.PartyMemberEntry var14 : var5) {
            float var15 = FontManager.semiboldFont[13].getStringWidth(var14.displayName());
            float var16 = FontManager.semiboldFont[13].getStringWidth(var14.status());
            var12 = Math.max(var12, var15 + var16 + 15.0F);
         }

         this.widthAnimation.update(var12);
         this.heightAnimation.update(4.0F + var5.size() * 11.0F);
         float var13 = this.panel.getCurrentX();
         float var14_2 = this.panel.getCurrentY();
         float var15 = this.widthAnimation.getValue();
         float var16 = var11 + this.heightAnimation.getValue();
         this.panel.setWidth(var15);
         this.panel.setHeight(var16);
         GuiGraphicsExtractor var17 = var1.getGraphics();
         HudBackgroundRenderer.drawGradientBackground(var13, var14_2, var15, var16, var8, 5.0F, 5.0F, 5.0F, 5.0F);
         ScissorStack.push(var13, var14_2, var15, var16);
         if (var9) {
            FontManager.semiboldFont[14].drawComponent(var17, PARTY, var13 + 5.0F, var14_2 + 5.0F, HudBackgroundRenderer.getTextColorWithAlpha(var8));
         }

         if (var10) {
            float var18 = FontManager.guiIcons[16].getStringWidth("x");
            FontManager.guiIcons[18]
               .drawComponent(var17, "x", var13 + var15 - var18 - 4.5F, var14_2 + 5.0F, HudBackgroundRenderer.getAccentColorWithAlpha(var8));
         }

         for (int var18_2 = 0; var18_2 < var5.size(); var18_2++) {
            PartyInfoElement.PartyMemberEntry var19 = var5.get(var18_2);
            PartyInfoElement.MemberRowAnim var20 = this.memberAnimations.computeIfAbsent(var19.key(), var0 -> new PartyInfoElement.MemberRowAnim());
            var20.fadeAnimation.update(1.0F);
            var20.slideAnimation.update(var18_2 * 11.0F);
            float var21 = var20.fadeAnimation.getValue();
            float var22 = var14_2 + var11 + 2.0F + var20.slideAnimation.getValue();
            float var23 = var13 + 5.5F;
            if (var19.owner()) {
               String var24 = SYMBOL_STAR;
               FontManager.semiboldFont[13].drawComponent(var17, var24, var23, var22 + 1.5F, HudBackgroundRenderer.getAccentColorWithAlpha(var21));
               var23 += FontManager.semiboldFont[13].getStringWidth(var24);
            }

            FontManager.semiboldFont[13].drawComponent(var17, var19.name(), var23, var22 + 1.5F, HudBackgroundRenderer.getTextColorWithAlpha(var21));
            float var24_2 = FontManager.semiboldFont[13].getStringWidth(var19.status());
            FontManager.semiboldFont[13]
               .drawComponent(
                  var17,
                  var19.status(),
                  var13 + var15 - var24_2 - 4.5F,
                  var22 + 1.5F,
                  HudBackgroundRenderer.getAccentColorWithAlpha(var19.invite() ? var21 * 0.85F : var21)
               );
         }

         this.memberAnimations.keySet().removeIf(var1x -> var5.stream().noneMatch(var1xx -> var1xx.key().equals(var1x)));
         ScissorStack.pop();
      }
   }

   private static String formatMode(String var0, int var1) {
      if (var1 <= 0) {
         return "";
      }

      return switch (var0) {
         case ANARCHY -> "Анархия-" + var1;
         case GRIEF -> "Гриф-" + var1;
         default -> "";
      };
   }

   private static final class MemberRowAnim {
      final Animation slideAnimation;
      final Animation fadeAnimation = new Animation(0.0F, 5.0F);

      private MemberRowAnim() {
         this.slideAnimation = new Animation(0.0F, 22.0F);
      }
   }

   private record PartyMemberEntry(String key, String name, String status, boolean owner, boolean invite) {
      String displayName() {
         return this.owner ? "★ " + this.name : this.name;
      }
   }
}
