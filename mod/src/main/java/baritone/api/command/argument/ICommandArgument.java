package baritone.api.command.argument;

import baritone.api.command.exception.CommandInvalidTypeException;

public interface ICommandArgument {
   <E extends Enum<?>> E getEnum(Class<E> var1) throws CommandInvalidTypeException;

   <T> boolean is(Class<T> var1);

   String getRawRest();

   <T> T getAs(Class<T> var1) throws CommandInvalidTypeException;

   <T, S> boolean is(Class<T> var1, Class<S> var2, S var3);

   <T, S> T getAs(Class<T> var1, Class<S> var2, S var3) throws CommandInvalidTypeException;

   int getIndex();

   String getValue();
}
