package me.ggboy.commands.client;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.ArgumentBuilder;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import me.ggboy.GGBoyClient;
import me.ggboy.commands.ClientCommand;
import me.ggboy.modules.movement.DirectFly;
public class DirectFlyClientCommand extends ClientCommand {
   @Override
   public void registerNodes(LiteralArgumentBuilder literalArgumentBuilder) {
      ArgumentBuilder argumentBuilder = argument("x", IntegerArgumentType.integer(-30000000, 30000000))
         .then(
            argument("y", IntegerArgumentType.integer(-300, 300000))
               .then(argument("z", IntegerArgumentType.integer(-30000000, 30000000)).executes(arg -> {
                  int i = (Integer)arg.getArgument("x", Integer.class);
                  int i2 = (Integer)arg.getArgument("y", Integer.class);
                  Class<Integer> classValue = Integer.class;
                  String s = "z";
                  int i3 = (Integer)arg.getArgument(s, classValue);
                  ((DirectFly)GGBoyClient.moduleManager.getModule(DirectFly.class)).targetPosX.setValue(i);
                  ((DirectFly)GGBoyClient.moduleManager.getModule(DirectFly.class)).targetPosY.setValue(i2);
                  ((DirectFly)GGBoyClient.moduleManager.getModule(DirectFly.class)).targetPosZ.setValue(i3);
                  return 1;
               }))
         );
      literalArgumentBuilder.then(argumentBuilder);
   }

   public DirectFlyClientCommand() {
      super("directFly", "定向飞行坐标快捷设置");
   }
}
