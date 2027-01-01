package baritone.api.command.manager;

import baritone.api.IBaritone;
import baritone.api.command.ICommand;
import baritone.api.command.argument.ICommandArgument;
import baritone.api.command.registry.Registry;
import baritone.api.utils.Pair;
import java.util.List;
import java.util.stream.Stream;

public interface ICommandManager {
   Stream<String> tabComplete(String var1);

   boolean execute(String var1);

   boolean execute(Pair<String, List<ICommandArgument>> var1);

   ICommand getCommand(String var1);

   Registry<ICommand> getRegistry();

   IBaritone getBaritone();

   Stream<String> tabComplete(Pair<String, List<ICommandArgument>> var1);
}
