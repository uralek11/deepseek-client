package sg.ec;

public class Interface extends Module implements MinecraftAccess {
   private final CooldownsElement cooldownsElement;
   private final KeystrokesElement keystrokesElement;
   private final TargetHud targetHud;
   private static final String CUSTOM_HOTBAR = "Кастомный хотбар";
   private static final String CLOSE = "Закрыть";
   private static final String ARMOR = "Броня";
   private static final String ITEM_BINDS = "Бинды предметов";
   private final HudPanel administrationPanel;
   private static final String DELAYS = "Задержки";
   private final HudPanel potionsPanel;
   private final HudPanel inventoryPanel;
   private static final String HOTKEYS = "Горячие клавиши";
   private final HudPanel logoPanel;
   private final HudPanel hotkeysPanel;
   private static final String POTIONS = "Зелья";
   private static final String TARGET_HUD = "Таргетхуд";
   private static final String ADMINISTRATION = "Администрация";
   private final KeybindsElement keybindsElement;
   private final PotionHudElement potionHudElement;
   private static final String PARTY = "Пати";
   private static final String THEME_EDITOR = "Редактор темы";
   private final HudPanel targetHudPanel;
   private static final String CONST_INTERFACE = "Interface";
   private final InventoryPreviewElement inventoryPreviewElement;
   private static final String INVENTORY = "Инвентарь";
   public static final ButtonSetting themeEditorButton = new ButtonSetting(Interface.THEME_EDITOR, () -> {
      ClickGuiScreen.toggleThemeEditor();
      updateThemeEditorButton();
   });
   public static final BooleanGroupSetting windowsGroup = new BooleanGroupSetting(
      Interface.WINDOWS,
      new BooleanSetting(Interface.LOGO, true),
      new BooleanSetting(DELAYS, true),
      new BooleanSetting(POTIONS, true),
      new BooleanSetting(HOTKEYS, true),
      new BooleanSetting(TARGET_HUD, true),
      new BooleanSetting(Interface.NOTIFICATIONS, true),
      new BooleanSetting(ARMOR, true),
      new BooleanSetting(Interface.INVENTORY, true),
      new BooleanSetting(ITEM_BINDS, true),
      new BooleanSetting(ADMINISTRATION, true),
      new BooleanSetting(Interface.PARTY, true),
      new BooleanSetting(CUSTOM_HOTBAR, true)
   );
   private static final String WINDOWS = "Окна";
   private final PartyInfoElement partyInfoElement;
   private final HudPanel itemBindsPanel;
   private static final String HUD_ELEMENTS = "Визуальные элементы худа на экране";
   private final HudPanel partyPanel;
   private static final String NOTIFICATIONS = "Уведомления";
   private static final String LOGO = "Логотип";
   private final InfoHudElement infoHudElement;
   private final HotbarSelectionRenderer hotbarSelectionRenderer;
   private final HudPanel delaysPanel;
   private final ArmorHudElement armorHudElement = new ArmorHudElement();
   private final OnlineStaffElement onlineStaffElement;

   public void onHotbarPanel(HotbarPanelEvent var1) {
      if (this.isEnabled()) {
         if (windowsGroup.enabledFor(ARMOR)) {
            this.armorHudElement.render(var1);
         }
      }
   }

   public void onHotbarRender(HotbarRenderEvent var1) {
      if (this.isEnabled() && windowsGroup.enabledFor(CUSTOM_HOTBAR)) {
         this.hotbarSelectionRenderer.onHotbarRender(var1);
      } else {
         this.hotbarSelectionRenderer.resetAnimation();
      }
   }

   public void onHudRender(HudRenderEvent var1) {
      this.renderHudElements(var1);
   }

   public void onHotbarRender(HotbarBackgroundEvent var1) {
      if (this.isEnabled() && windowsGroup.enabledFor(CUSTOM_HOTBAR)) {
         this.hotbarSelectionRenderer.onHotbarBackground(var1);
      }
   }

   @Override
   public void onDisable() {
      this.hotbarSelectionRenderer.resetAnimation();
      super.onDisable();
   }

   private static void updateThemeEditorButton() {
      themeEditorButton.setLabel(ClickGuiScreen.isThemeEditorOpen() ? CLOSE : THEME_EDITOR);
   }

   private void onHotbarRender(HudRenderEvent var1, HudPanel var2, HudElement var3) {
      var2.snapToNeighbors(var1.getGraphics());

      try {
         var3.render(var1);
      } finally {
         var2.onMousePress(var1.getGraphics());
      }
   }

   private void renderHudElements(HudRenderEvent var1) {
      if (windowsGroup.enabledFor(LOGO)) {
         this.onHotbarRender(var1, this.logoPanel, this.infoHudElement);
      }

      for (HudPanel var3 : DeepSeekClient.getInstance().getDraggingManager().getPanels()) {
         String var4 = var3.getName();
         if (windowsGroup.enabledFor(var4)) {
            switch (var4) {
               case DELAYS:
                  this.onHotbarRender(var1, this.delaysPanel, this.cooldownsElement);
                  break;
               case POTIONS:
                  this.onHotbarRender(var1, this.potionsPanel, this.potionHudElement);
                  break;
               case HOTKEYS:
                  this.onHotbarRender(var1, this.hotkeysPanel, this.keybindsElement);
                  break;
               case TARGET_HUD:
                  this.onHotbarRender(var1, this.targetHudPanel, this.targetHud);
                  break;
               case INVENTORY:
                  this.onHotbarRender(var1, this.inventoryPanel, this.inventoryPreviewElement);
                  break;
               case ITEM_BINDS:
                  this.onHotbarRender(var1, this.itemBindsPanel, this.keystrokesElement);
                  break;
               case ADMINISTRATION:
                  this.onHotbarRender(var1, this.administrationPanel, this.onlineStaffElement);
                  break;
               case PARTY:
                  this.onHotbarRender(var1, this.partyPanel, this.partyInfoElement);
            }
         }
      }
   }

   public Interface() {
      super(CONST_INTERFACE, HUD_ELEMENTS, Category.Visuals);
      this.hotbarSelectionRenderer = new HotbarSelectionRenderer();
      EventBus.subscribe(this, HudRenderEvent.class, this::onHudRender);
      EventBus.subscribe(this, HotbarRenderEvent.class, this::onHotbarRender);
      EventBus.subscribe(this, HotbarBackgroundEvent.class, this::onHotbarRender);
      EventBus.subscribe(this, HotbarPanelEvent.class, this::onHotbarPanel);
      updateThemeEditorButton();
      this.addSettings(windowsGroup, themeEditorButton);
      this.logoPanel = new HudPanel(LOGO, 5.0F, 5.0F, windowsGroup, true);
      this.delaysPanel = new HudPanel(DELAYS, 217.0F, 85.0F, windowsGroup, true);
      this.potionsPanel = new HudPanel(POTIONS, 100.0F, 100.0F, windowsGroup, true);
      this.hotkeysPanel = new HudPanel(HOTKEYS, 100.0F, 140.0F, windowsGroup, true);
      this.targetHudPanel = new HudPanel(TARGET_HUD, 240.0F, 140.0F, windowsGroup, true);
      this.inventoryPanel = new HudPanel(INVENTORY, 240.0F, 230.0F, windowsGroup, true);
      this.itemBindsPanel = new HudPanel(ITEM_BINDS, 5.0F, 220.0F, windowsGroup, true);
      this.administrationPanel = new HudPanel(ADMINISTRATION, 5.0F, 180.0F, windowsGroup, true);
      this.partyPanel = new HudPanel(PARTY, 100.0F, 180.0F, windowsGroup, true);
      this.infoHudElement = new InfoHudElement(this.logoPanel);
      this.cooldownsElement = new CooldownsElement(this.delaysPanel);
      this.potionHudElement = new PotionHudElement(this.potionsPanel);
      this.keybindsElement = new KeybindsElement(this.hotkeysPanel);
      this.targetHud = new TargetHud(this.targetHudPanel);
      this.inventoryPreviewElement = new InventoryPreviewElement(this.inventoryPanel);
      this.keystrokesElement = new KeystrokesElement(this.itemBindsPanel);
      this.onlineStaffElement = new OnlineStaffElement(this.administrationPanel);
      this.partyInfoElement = new PartyInfoElement(this.partyPanel);
      this.setSilently(true);
      EventBus.register(this);
   }
}
