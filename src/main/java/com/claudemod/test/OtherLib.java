package com.claudemod.test;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.network.chat.Component;

/** A library that other mods build their screens with: boxes, lines, words and buttons, one inside the other. It rewrites the game's own buttons (stage 3552 says so of it). None of it is ever loaded on a server, but for what has nothing of a player's game in it. */
final class OtherLib {
    private OtherLib() {}
    static class Pen extends GuiGraphics { Pen(Minecraft mc, MultiBufferSource.BufferSource to) { super(mc, to); } }
    interface Part { void draw(Pen pen, int x, int y); }
    /** How a box lays out what it holds. */
    interface Rule { void layout(Box of); Rule DOWN = of -> of.gap = 1, ACROSS = of -> of.gap = 2; }
    static class Box implements Part {
        final List<Part> parts = new ArrayList<>(); final Rule rule; int gap; GuiEventListener last;
        Box(Rule rule) { this.rule = rule; }
        Box child(Part p) { parts.add(p); rule.layout(this); return this; }
        Box gap(int n) { gap = n; return this; }
        @Override public void draw(Pen pen, int x, int y) { for (Part p : parts) p.draw(pen, x, y += gap + 9); }
    }
    /** A stroke across. There's nothing in it that a server hasn't got. */
    static final class Stroke implements Part { final int wide; Stroke(int wide) { this.wide = wide; } @Override public void draw(Pen pen, int x, int y) { pen.fill(x, y, x + wide, y + 1, -1); } }
    static final class Words implements Part { final Font font = Minecraft.getInstance().font; final Component text; Words(Component text) { this.text = text; } @Override public void draw(Pen pen, int x, int y) { pen.drawString(font, text, x, y, -1); } }
    static final class Push extends Button implements Part {
        Push(Component text, Consumer<Push> does) { super(0, 0, 80, 16, text, b -> does.accept((Push) b), DEFAULT_NARRATION); }
        @Override public void draw(Pen pen, int x, int y) { setX(x); setY(y); render(pen, 0, 0, 0); }
    }
    abstract static class Base extends Screen {
        private Box root; Base() { super(Component.empty()); }
        protected abstract void build(Box root);
        @Override protected void init() { if (root == null) build(root = new Box(Rule.DOWN)); }
        @Override public void render(GuiGraphics g, int x, int y, float part) { root.draw((Pen) g, 0, 0); }
    }
}
