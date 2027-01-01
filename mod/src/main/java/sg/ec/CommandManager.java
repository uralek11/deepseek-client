package sg.ec;

import com.mojang.brigadier.CommandDispatcher;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.commands.SharedSuggestionProvider;

public class CommandManager implements MinecraftAccess {
   private String prefix = ".";
   private final List<Command> commands;
   private final CommandDispatcher<SharedSuggestionProvider> dispatcher = new CommandDispatcher();

   private void registerCommand(Command var1) {
      var1.register(this.dispatcher);
      this.commands.add(var1);
   }

   public List<Command> getCommands() {
      return this.commands;
   }

   public void setPrefix(String var1) {
      this.prefix = var1;
   }

   public CommandManager() {
      this.commands = new ArrayList<>();
      this.registerCommand(new AssistantCommand());
      this.registerCommand(new AutoContractCommand());
      this.registerCommand(new AutoPilotCommand());
      this.registerCommand(new BindCommand());
      this.registerCommand(new BlockEspCommand());
      this.registerCommand(new CccCommand());
      this.registerCommand(new ConfigCommand());
      this.registerCommand(new ExchangeCommand());
      this.registerCommand(new FakePlayerCommand());
      this.registerCommand(new FriendCommand());
      this.registerCommand(new GpsCommand());
      this.registerCommand(new HelpCommand());
      this.registerCommand(new CollectorCommand());
      this.registerCommand(new MacroCommand());
      this.registerCommand(new NeuroCommand());
      this.registerCommand(new PartyCommand());
      this.registerCommand(new IrcCommand());
      this.registerCommand(new RctCommand());
      this.registerCommand(new StaffCommand());
      this.registerCommand(new TpCommand());
      this.registerCommand(new VClipCommand());
   }

   public String getPrefix() {
      return this.prefix;
   }

   public CommandDispatcher<SharedSuggestionProvider> getDispatcher() {
      return this.dispatcher;
   }
}
