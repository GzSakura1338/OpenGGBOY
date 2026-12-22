package me.ggboy.api;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import me.ggboy.modules.ModuleCategory;
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ModuleInfo {
   boolean toggled() default false;

   boolean persistent() default false;

   boolean drawn() default true;

   int bind() default 0;

   String name();

   ModuleCategory category();

   String description() default "No description.";
}
