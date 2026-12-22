package me.ggboy.render;

import org.joml.Matrix4f;
public record RenderVertex(Matrix4f matrix, float x, float y, float z, int color) {
}
