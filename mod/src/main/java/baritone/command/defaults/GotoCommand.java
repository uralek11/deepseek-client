package baritone.command.defaults;

import baritone.api.IBaritone;
import baritone.api.command.Command;
import baritone.api.command.argument.IArgConsumer;
import baritone.api.command.datatypes.ForBlockOptionalMeta;
import baritone.api.command.datatypes.RelativeCoordinate;
import baritone.api.command.datatypes.RelativeGoal;
import baritone.api.command.exception.CommandException;
import baritone.api.pathing.goals.Goal;
import baritone.api.utils.BetterBlockPos;
import baritone.api.utils.BlockOptionalMeta;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public class GotoCommand extends Command {
   @Override
   public List<String> getLongDesc() {
      return Arrays.asList(
         "The goto command tells Baritone to head towards a given goal or block.",
         "",
         "Wherever a coordinate is expected, you can use ~ just like in regular Minecraft commands. Or, you can just use regular numbers.",
         "",
         "Usage:",
         "> goto <block> - Go to a block, wherever it is in the world",
         "> goto <y> - Go to a Y level",
         "> goto <x> <z> - Go to an X,Z position",
         "> goto <x> <y> <z> - Go to an X,Y,Z position"
      );
   }

   protected GotoCommand(IBaritone var1) {
      super(var1, "goto");
   }

   @Override
   public void execute(String var1, IArgConsumer var2) throws CommandException {
      if (var2.peekDatatypeOrNull(RelativeCoordinate.INSTANCE) != null) {
         var2.requireMax(3);
         BetterBlockPos var3 = this.ctx.playerFeet();
         Goal var4 = var2.getDatatypePost(RelativeGoal.INSTANCE, var3);
         this.logDirect(String.format("Going to: %s", var4.toString()));
         this.baritone.getCustomGoalProcess().setGoalAndPath(var4);
      } else {
         var2.requireMax(1);
         BlockOptionalMeta var3_2 = var2.getDatatypeFor(ForBlockOptionalMeta.INSTANCE);
         this.baritone.getGetToBlockProcess().getToBlock(var3_2);
      }
   }

   @Override
   public Stream<String> tabComplete(String var1, IArgConsumer var2) throws CommandException {
      var2.requireMax(1);
      return var2.tabCompleteDatatype(ForBlockOptionalMeta.INSTANCE);
   }

   @Override
   public String getShortDesc() {
      return "Go to a coordinate or block";
   }
}
