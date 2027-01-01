package sg.ec;

public class ExtendedTab extends Module {
   public static final NumberSetting maxPlayers = new NumberSetting(ExtendedTab.MAX_PLAYERS, 25.0F, 20.0F, 50.0F, 5.0F);
   private static final String MAX_COLUMNS = "Максимальное кол-во колонок";
   private static final String EXTENDED_TAB = "Extended Tab";
   private static final String MAX_PLAYERS = "Максимальное кол-во игроков";
   private static final String BIGGER_TAB_LIST = "Больше строк и колонок в табе игроков сервера";
   public static final NumberSetting maxColumns = new NumberSetting(MAX_COLUMNS, 4.0F, 3.0F, 5.0F, 1.0F);

   public ExtendedTab() {
      super(EXTENDED_TAB, BIGGER_TAB_LIST, Category.Visuals);
      EventBus.subscribe(this, TabListSizeEvent.class, this::onTabListSize);
      this.addSettings(maxPlayers, maxColumns);
   }

   public void onTabListSize(TabListSizeEvent var1) {
      int var2 = maxPlayers.get().intValue();
      int var3 = maxColumns.get().intValue();
      int var4 = mc.getConnection() != null ? Math.min(mc.getConnection().getOnlinePlayers().size(), 80) : 0;
      int var5 = (var4 + var3 - 1) / var3;
      var1.setSize(Math.max(var2, var5));
   }
}
