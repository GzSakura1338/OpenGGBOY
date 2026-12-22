package me.ggboy.events;

import java.lang.invoke.LambdaMetafactory;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.lang.reflect.Method;
import java.util.function.Consumer;
import lombok.Generated;
import me.ggboy.GGBoyClient;
public class RegisteredListener {
   private static Method listenerMethod;
   private final Class eventType;
   private Consumer invoker;
   private final int priority;

   @Generated
   public Class getEventType() {
      return this.eventType;
   }

   public RegisteredListener(Class clazz, Object obj, Method reflectMethod) {
      this.eventType = reflectMethod.getParameters()[0].getType();
      this.priority = ((EventHandler)reflectMethod.getAnnotation(EventHandler.class)).priority();

      try {
         MethodType methodType = MethodType.methodType(void.class, reflectMethod.getParameters()[0].getType());
         MethodHandle methodHandle = MethodHandles.lookup().findVirtual(clazz, reflectMethod.getName(), methodType);
         MethodType methodType2 = MethodType.methodType(Consumer.class, clazz);
         this.invoker = (Consumer)LambdaMetafactory.metafactory(
               MethodHandles.lookup(), "accept", methodType2, MethodType.methodType(void.class, Object.class), methodHandle, methodType
            )
            .getTarget()
            .invoke(obj);
      } catch (Throwable e) {
         GGBoyClient.LOGGER.error("The Event System threw an exception!", e);
      }
   }

   public void invoke(Object obj) {
      this.invoker.accept(obj);
   }

   @Generated
   public int getPriority() {
      return this.priority;
   }

   @Generated
   public Consumer getInvoker() {
      return this.invoker;
   }
}
