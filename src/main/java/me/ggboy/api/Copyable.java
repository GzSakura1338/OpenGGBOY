package me.ggboy.api;
public interface Copyable {
   Copyable copy();

   Copyable copyFrom(Copyable copyable);
}
