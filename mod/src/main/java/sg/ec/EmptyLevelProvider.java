package sg.ec;

public class EmptyLevelProvider {
   public static SchematicWorld getEmptyLevel() {
      throw new LinkageError();
   }
}
