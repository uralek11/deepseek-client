package sg.ec;

import java.util.regex.Pattern;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ServerboundChatPacket;
import net.minecraft.network.protocol.game.ServerboundContainerClosePacket;

public class ReallyWorldHelper extends Module {
   private static final String KATLOVAN_PATTERN = "катлован(ом|а|у|ами|чик)?";
   private static final String WILD_PATTERN = "вилд(ом|у|а|ами|ик|е)?";
   private static final String THUNDERHACK = "thunderhack";
   private static final String RIKER = "riker";
   private static final String NURIK = "nurik";
   private static final String FUNTIME_PATTERN = "фантайм(е|а|у)?";
   private static final String CATLOVAN = "catlovan";
   private static final String EXPENSIVE = "expensive";
   private static final String MATRIX_PATTERN = "матикс(ом|а|у|ами|е)?";
   private static final String CELESTIAL = "celestial";
   private static final String VEX_PATTERN = "векс(ом|у|а|ами|ик|е)?";
   private static final String IMPACT = "impact";
   private static final String WURST = "wurst";
   private static final String HOLYWORLD_PATTERN = "холиворлд(а|у|е)?";
   private static final Pattern forbiddenWordsPattern = Pattern.compile(
      String.join(
         "|",
         ReallyWorldHelper.AKRIEN_PATTERN,
         ReallyWorldHelper.RICH_PATTERN,
         ReallyWorldHelper.NEWCODE_PATTERN,
         ReallyWorldHelper.EXPENSIVE_PATTERN,
         ReallyWorldHelper.IMPACT_PATTERN,
         ReallyWorldHelper.EXCELLENT_PATTERN_ALT,
         ReallyWorldHelper.EXCELLENT_PATTERN,
         ReallyWorldHelper.KATLAVAN_PATTERN,
         KATLOVAN_PATTERN,
         ReallyWorldHelper.CELESTIAL_PATTERN,
         ReallyWorldHelper.CELK_PATTERN,
         MATRIX_PATTERN,
         ReallyWorldHelper.INERTIA_PATTERN,
         ReallyWorldHelper.EXP_PATTERN,
         ReallyWorldHelper.WEATHERVANE_PATTERN,
         ReallyWorldHelper.RICKER_PATTERN,
         ReallyWorldHelper.FUNPAY_PATTERN,
         ReallyWorldHelper.VEXSIDE_PATTERN,
         ReallyWorldHelper.NURSULTAN_PATTERN,
         ReallyWorldHelper.NURIK_PATTERN,
         ReallyWorldHelper.NURLAN_PATTERN,
         VEX_PATTERN,
         ReallyWorldHelper.RELAKE_PATTERN,
         ReallyWorldHelper.WATERMELON_PATTERN,
         WILD_PATTERN,
         FUNTIME_PATTERN,
         ReallyWorldHelper.HOLIC_PATTERN,
         HOLYWORLD_PATTERN,
         ReallyWorldHelper.ROCKSTAR_PATTERN,
         ReallyWorldHelper.ROGALIK_PATTERN,
         ReallyWorldHelper.THUNDERHACK_PATTERN,
         ReallyWorldHelper.LIQUIDBOUNCE_PATTERN,
         EXPENSIVE,
         CELESTIAL,
         ReallyWorldHelper.NEWCODE,
         ReallyWorldHelper.ARBUZ,
         ReallyWorldHelper.AKRIEN,
         ReallyWorldHelper.NURSULTAN,
         ReallyWorldHelper.RELAKE,
         ReallyWorldHelper.WILD,
         WURST,
         CATLOVAN,
         ReallyWorldHelper.EXCELLENT,
         ReallyWorldHelper.ROCKSTAR,
         ReallyWorldHelper.CATLAVAN,
         IMPACT,
         ReallyWorldHelper.MATIX,
         ReallyWorldHelper.INERTIA,
         "wex",
         ReallyWorldHelper.WEXSIDE,
         NURIK,
         ReallyWorldHelper.NURLAN,
         ReallyWorldHelper.RICH,
         ReallyWorldHelper.FUNPAY,
         ReallyWorldHelper.FLUGER,
         RIKER,
         ReallyWorldHelper.FUNTIME,
         ReallyWorldHelper.HOLYWORLD,
         "wwe",
         "hvh",
         ReallyWorldHelper.ROGALIK,
         THUNDERHACK,
         ReallyWorldHelper.LIQUIDBOUNCE
      )
   );
   private static final String RICH = "rich";
   private static final String FUNPAY = "funpay";
   private static final String RELAKE = "relake";
   private static final String FLUGER = "fluger";
   private static final String INERTIA = "inertia";
   private static final String NURIK_PATTERN = "нурик(а|у|ом|е)?";
   private static final String FORBIDDEN_WORD_BLOCKED = "В вашем сообщении было найдено запретное слово, отправка сообщения отменена!";
   private static final String LIQUIDBOUNCE_PATTERN = "ликвидбаунс(а|у|ами|е)?";
   private static final String KATLAVAN_PATTERN = "катлаван(ом|а|у|ами|чик)?";
   private static final String CELK_PATTERN = "целк(ой|а|у|ами|очка|е)?";
   private static final String RELAKE_PATTERN = "релейк(ом|у|а|ами|е)?";
   private static final String NEWCODE = "newcode";
   private static final String EXPENSIVE_PATTERN = "экспенсив(ом|а|у|ами|е)?";
   private static final String HOLIC_PATTERN = "холик(е|а|у)?";
   private static final String NEWCODE_PATTERN = "ньюкод(ом|а|у|ами|ик|е)?";
   private static final String REALLY_WORLD_HELPER = "Really World Helper";
   private static final String RICKER_PATTERN = "рикер(а|у|ом|очек)?";
   private static final String WEATHERVANE_PATTERN = "флюгер(ом|а|у|ами)?";
   private static final String WILD = "wild";
   private static final String EXCELLENT_PATTERN = "экселент(ом|а|у|ами|ик)?";
   private static final String AKRIEN_PATTERN = "акриен(а|у|ом|е|чик)?";
   private static final String NURSULTAN = "nursultan";
   private static final String EXCELLENT_PATTERN_ALT = "экселлент(ом|а|у|ами|ик|е)?";
   private static final String THUNDERHACK_PATTERN = "тандерхак(ом|у|и|ами|а|е)?";
   private static final String EXP_PATTERN = "эксп(а|ой|ою|у|уличка|е)?";
   private static final String IMPACT_PATTERN = "импакт(ом|а|у|ами|ик|е)?";
   private static final String ROGALIK = "rogalik";
   private final BooleanSetting closeMenu;
   private static final String ROCKSTAR = "rockstar";
   private static final String CELESTIAL_PATTERN = "целестиал(ом|а|у|ами|е)?";
   private static final String INERTIA_PATTERN = "инерти(я|ей|ю|ями|е)?";
   private static final String ROCKSTAR_PATTERN = "рокстар(ом|а|у|ами|чик|е)?";
   private static final String FUNTIME = "funtime";
   private static final String HOLYWORLD = "holyworld";
   private static final String FUNPAY_PATTERN = "фанпе(й|ю|я|ем|е|йчик)?";
   private static final String CHAT_FILTER = "Фильтр чата";
   private static final String MATIX = "matix";
   private static final String NURLAN = "nurlan";
   private static final String NURSULTAN_PATTERN = "нурсултан(а|у|е|ом|чик)?";
   private static final String LIQUIDBOUNCE = "liquidbounce";
   private static final String WATERMELON_PATTERN = "арбуз(ом|а|у|ами|ик|е)?";
   private static final String WEXSIDE = "wexside";
   private static final String CLOSE_MENU = "Закрывать меню";
   private static final String NURLAN_PATTERN = "нурлан(а|у|ом|чик|е)?";
   private static final String CATLAVAN = "catlavan";
   private static final String ROGALIK_PATTERN = "рогалик(а|у|ом|е)?";
   private static final String AUTO_CLOSE_START_SCREEN = "Автозакрытие стартового экрана и фильтр запрещённых слов в чате RW";
   private static final String EXCELLENT = "excellent";
   private static final String VEXSIDE_PATTERN = "вексайд(ом|а|у|ами|ик|е)?";
   private static final String ARBUZ = "arbuz";
   private static final String RICH_PATTERN = "рич(а|у|ом|ей|е)?";
   private static final String AKRIEN = "akrien";
   private final BooleanSetting chatFilter;
   private static final String GLYPH_SEQUENCE = "ꈁꀀꈂꌁꈂꀁ§0ꈃꄀ";

   public ReallyWorldHelper() {
      super(REALLY_WORLD_HELPER, AUTO_CLOSE_START_SCREEN, Category.Miscellaneous);
      this.closeMenu = new BooleanSetting(CLOSE_MENU, false);
      this.chatFilter = new BooleanSetting(CHAT_FILTER, false);
      EventBus.subscribe(this, PacketDirectionEvent.class, this::onPacket);
      this.addSettings(this.closeMenu, this.chatFilter);
   }

   private void onPacket(PacketDirectionEvent var1) {
      if (var1.getPacket() instanceof ClientboundOpenScreenPacket var2_2
         && this.closeMenu.get()
         && var2_2.getTitle().getString().contains(GLYPH_SEQUENCE)
         && mc.player.tickCount < 100) {
         mc.getConnection().send(new ServerboundContainerClosePacket(var2_2.getContainerId()));
         var1.setCancelled(true);
      }

      if (var1.getPacket() instanceof ServerboundChatPacket var2 && this.chatFilter.get()) {
         String var3 = var2.message().toLowerCase();
         if (forbiddenWordsPattern.matcher(var3).find()) {
            var1.setCancelled(true);
            ChatUtil.sendPrefixedMessage(FORBIDDEN_WORD_BLOCKED);
         }
      }
   }
}
