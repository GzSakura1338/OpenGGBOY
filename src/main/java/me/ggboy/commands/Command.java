package me.ggboy.commands;

import java.util.Arrays;
import java.util.List;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.CommandInfo;
import me.ggboy.api.MinecraftAccess;
public abstract class Command implements MinecraftAccess {
   private String name;
   private String tag;
   private final String description;
   private final String syntax;
   private final List aliases;

   @Generated
   public String getSyntax() {
      return this.syntax;
   }

   @Generated
   public String getTag() {
      return this.tag;
   }

   public void printSyntax() {
      GGBoyClient.chatManager.sendHelp(this.name + " " + this.syntax);
   }

   @Generated
   public String getName() {
      return this.name;
   }

   @Generated
   public String getDescription() {
      return this.description;
   }

   public abstract void execute(String[] strings);

   @Generated
   public void setName(String s) {
      this.name = s;
   }

   @Generated
   public void setTag(String s) {
      this.tag = s;
   }

   @Generated
   public List getAliases() {
      return this.aliases;
   }

   public Command() {
      CommandInfo commandInfo = (CommandInfo)this.getClass().getAnnotation(CommandInfo.class);
      this.name = commandInfo.name();
      this.tag = commandInfo.tag().isEmpty() ? commandInfo.name() : commandInfo.tag();
      this.description = commandInfo.description();
      this.syntax = commandInfo.syntax();
      this.aliases = Arrays.asList(commandInfo.aliases());
   }
}
