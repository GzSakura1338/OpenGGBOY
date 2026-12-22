package me.ggboy.events;

import java.lang.reflect.Method;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;
public class EventBus {
   private final Map<Object, List> map = new ConcurrentHashMap<>();
   private final Map<Object, List> map2 = new ConcurrentHashMap<>();
   private final Map<Object, List> map3 = new ConcurrentHashMap<>();

   private void collectListeners(Object obj, Object obj2, Object obj3) {
      for (Method reflectMethod : ((Class)obj2).getDeclaredMethods()) {
         if (this.isValidListener(reflectMethod)) {
            ((List)obj).add(new RegisteredListener((Class)obj2, obj3, reflectMethod));
         }
      }

      if (((Class)obj2).getSuperclass() != null) {
         this.collectListeners((List)obj, ((Class)obj2).getSuperclass(), obj3);
      }
   }

    private List getListenersForEvent(Object object, Object object2) {
        Function<Object, List> function = arg_0 -> this.resolveListenerList((Class)object, object2, arg_0);
        if (object2 == null) {
            return this.map2.computeIfAbsent((Class)object, function);
        }
        for (Object object3 : this.map.keySet()) {
            if (object3 != object2) continue;
            return this.map.get(object2);
        }
        List list = function.apply(object2);
        this.map.put(object2, list);
        return list;
    }

   public void unsubscribe(Object obj) {
      for (RegisteredListener registeredListener : (Iterable<RegisteredListener>) (this.getListenersForEvent(obj.getClass(), obj))) {
         List list2 = (List)this.map3.get(registeredListener.getEventType());
         if (list2 != null) {
            list2.remove(registeredListener);
         }
      }
   }

   private void insertByPriority(Object obj, Object obj2) {
      int i = 0;

      while (i < ((List)obj).size() && ((RegisteredListener)obj2).getPriority() <= ((RegisteredListener)((List)obj).get(i)).getPriority()) {
         i++;
      }

      ((List)obj).add(i, (RegisteredListener)obj2);
   }

   public void post(Event event) {
      List list2 = (List)this.map3.get(event.getClass());
      if (list2 != null) {
         for (RegisteredListener registeredListener : (Iterable<RegisteredListener>) (list2)) {
            registeredListener.invoke(event);
         }
      }
   }

   public void subscribe(Object obj) {
      for (RegisteredListener registeredListener : (Iterable<RegisteredListener>) (this.getListenersForEvent(obj.getClass(), obj))) {
         Map map3 = this.map3;
         Class eventType = registeredListener.getEventType();
         Function function2 = arg -> new CopyOnWriteArrayList();
         Class clazz2 = eventType;
         this.insertByPriority((List)map3.computeIfAbsent(clazz2, function2), registeredListener);
      }
   }

   public boolean hasListeners(Class clazz2) {
      List list2 = (List)this.map3.get(clazz2);
      return list2 != null && !list2.isEmpty();
   }

   private boolean isValidListener(Object obj) {
      if (!((Method)obj).isAnnotationPresent(EventHandler.class)) {
         return false;
      } else if (((Method)obj).getReturnType() != void.class) {
         return false;
      } else {
         return ((Method)obj).getParameterCount() != 1 ? false : !((Method)obj).getParameters()[0].getType().isPrimitive();
      }
   }

        private /* synthetic */ List resolveListenerList(Class clazz, Object object, Object object2) {
        CopyOnWriteArrayList copyOnWriteArrayList = new CopyOnWriteArrayList();
        this.collectListeners(copyOnWriteArrayList, clazz, object);
        return copyOnWriteArrayList;
    }
}
