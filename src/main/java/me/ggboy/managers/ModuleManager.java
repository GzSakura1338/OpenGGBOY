package me.ggboy.managers;

import it.unimi.dsi.fastutil.objects.Reference2ReferenceOpenHashMap;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.Stream;
import lombok.Generated;
import me.ggboy.GGBoyClient;
import me.ggboy.api.MinecraftAccess;
import me.ggboy.events.EventHandler;
import me.ggboy.events.impl.KeyInputEvent;
import me.ggboy.events.impl.KeyOutputEvent;
import me.ggboy.events.impl.MousePressEvent;
import me.ggboy.events.impl.MouseReleaseEvent;
import me.ggboy.modules.Module;
import me.ggboy.modules.ModuleCategory;
import me.ggboy.modules.combat.MainHand;
import me.ggboy.modules.movement.FlyTrack;
import me.ggboy.settings.BooleanSetting;
import me.ggboy.settings.Setting;
public class ModuleManager implements MinecraftAccess {
   private final List<Module> list = new ArrayList<>();
   private final Map<Object, Module> map = new Reference2ReferenceOpenHashMap<>();
   public static boolean initializedFlag;

   @EventHandler
   public void onMousePress(MousePressEvent event) {
      this.list.stream().filter(arg -> arg.getBindKey() == -event.getButton() - 1).forEach(arg2 -> arg2.setEnabled(!arg2.isEnabled()));
   }

   @EventHandler
   public void onKeyInput(KeyInputEvent event) {
      this.list.stream().filter(arg -> {
         int i = arg.getBindKey();
         KeyInputEvent event2 = event;
         int i2;

         try {
            i2 = event2.getKey();
         } catch (RuntimeException e) {
            return false;
         }

         return i == i2;
      }).forEach(arg2 -> {
         boolean flag = !arg2.isEnabled();
         arg2.setEnabled(flag);
      });
   }

   public Module getModuleByName(String s) {
      Stream stream = this.list.stream();
      Predicate predicate = arg -> Objects.equals(s.toUpperCase(), ((Module) arg).getName().toUpperCase());
      return (Module)stream.filter(predicate).findFirst().orElse(null);
   }

   public Module getModule(Class clazz) {
      return (Module)this.map.get(clazz);
   }

   public List getModulesByCategory(ModuleCategory moduleCategory) {
      Stream stream = this.list.stream();
      Predicate predicate = arg -> ((Module) arg).getCategory() == moduleCategory;
      return stream.filter(predicate).toList();
   }

   public ModuleManager() {
      GGBoyClient.EVENT_BUS.subscribe(this);
   }

   @Generated
   public List getList() {
      return this.list;
   }

   @EventHandler
   public void onKeyOutput(KeyOutputEvent event) {
      Stream stream = this.list.stream().filter(arg -> {
         int i = arg.getBindKey();
         KeyOutputEvent event2 = event;
         int i2;

         try {
            i2 = event2.getKey();
         } catch (RuntimeException e) {
            return arg.toggleOnRelese.getValue();
         }

         return i != i2 ? false : arg.toggleOnRelese.getValue();
      });
      Consumer consumer = arg2 -> ((Module) arg2).setEnabled(!((Module) arg2).isEnabled());
      stream.forEach(consumer);
   }

   public void registerSettings(Module module) {
      for (Field reflectField : module.getClass().getDeclaredFields()) {
         if (Setting.class.isAssignableFrom(reflectField.getType())) {
            if (!reflectField.canAccess(module)) {
               Field reflectField2 = reflectField;
               boolean flag = true;

               try {
                  reflectField2.setAccessible(flag);
               } catch (RuntimeException e) {
               }
            }

            Module module2 = module;

            try {
               module2.getSettings().add((Setting)reflectField.get(module));
            } catch (IllegalAccessException e2) {
               throw new RuntimeException(e2);
            }
         }
      }

      module.getSettings().add(module.chatNotify);
      BooleanSetting drawn = module.drawn;
      module.getSettings().add(drawn);
      module.getSettings().add(module.toggleOnRelese);
      module.getSettings().add(module.bind);
      this.list.add(module);
      this.map.put(module.getClass(), module);
   }

   @EventHandler
   public void onMouseRelease(MouseReleaseEvent event) {
      this.list.stream().filter(arg -> arg.getBindKey() == -event.getButton() - 1 && arg.toggleOnRelese.getValue()).forEach(arg2 -> {
         if (!(arg2 instanceof MainHand) && !(arg2 instanceof FlyTrack)) {
            arg2.setEnabled(!arg2.isEnabled());
         } else {
            arg2.setEnabled(false);
         }
      });
   }

   public void sortModules() {
      this.list.sort(Comparator.comparing(Module::getName));
   }

   @Generated
   public Map getMap() {
      return this.map;
   }
}
