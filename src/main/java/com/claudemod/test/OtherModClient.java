package com.claudemod.test;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * The stand-in mod's client: its window, its wheel, its keys, its value box and its list. Nothing calls it and no test server can
 * load it; it is here to be read, as he reads any mod's (ClientCode): what a player's client sends and from where.
 */
final class OtherModClient {
    private OtherModClient() {}
    static final KeyMapping MARK = new KeyMapping("key.othermod.mark", 77, "othermod"), CHEAT = new KeyMapping("key.othermod.cheat", 78, "othermod"), BELT = new KeyMapping("key.othermod.belt", 66, "othermod");

    static final class VaultScreen extends AbstractContainerScreen<OtherMod.VaultMenu> {
        java.util.List<ItemStack> list = java.util.List.of(); VaultScreen(OtherMod.VaultMenu m, Inventory inv, Component title) { super(m, inv, title); }
        @Override protected void renderBg(GuiGraphics g, float part, int x, int y) {}
        @Override public boolean mouseClicked(double x, double y, int button) { int i = (int) (x - leftPos) / 18; if (i >= 0 && i < list.size()) PacketDistributor.sendToServer(new OtherMod.Pick(i, list.get(i).copyWithCount(1))); return super.mouseClicked(x, y, button); }
    }
    static void wheel(InputEvent.MouseScrollingEvent e) {
        var p = Minecraft.getInstance().player; if (p == null || !p.isShiftKeyDown() || !(p.getMainHandItem().getItem() instanceof OtherModSends.Wand)) return;
        PacketDistributor.sendToServer(new OtherModSends.Turn((int) Math.signum(e.getScrollDeltaY()))); e.setCanceled(true);
    }
    static void key(InputEvent.Key e) {
        var mc = Minecraft.getInstance(); if (mc.player == null) return;
        if (MARK.consumeClick() && mc.player.getMainHandItem().getItem() instanceof OtherModSends.Chart && mc.hitResult instanceof BlockHitResult hit) PacketDistributor.sendToServer(new OtherModSends.Mark(hit.getBlockPos()));
        if (BELT.consumeClick()) OtherModSends.half.sender().send(mc.player.containerMenu.getCarried());
        if (CHEAT.consumeClick()) mc.setScreen(new Cheats());
    }
    static final class PlayerHalf extends OtherModSends.Half { @Override void open(ItemStack held) { PacketDistributor.sendToServer(new OtherModSends.OpenBelt(held)); } }
    /** A library's list of screens: the window's kind comes as something to ask for it. */
    interface Screens { <M extends net.minecraft.world.inventory.AbstractContainerMenu> void add(java.util.function.Supplier<net.minecraft.world.inventory.MenuType<M>> menu, Maker<M> screen); }
    interface Maker<M extends net.minecraft.world.inventory.AbstractContainerMenu> { AbstractContainerScreen<M> make(M menu, Inventory inv, Component title); }
    static void screens(Screens to) { to.add(OtherModSends.BELT_MENU, BeltScreen::new); }
    static final class BeltScreen extends AbstractContainerScreen<OtherModSends.BeltMenu> {
        BeltScreen(OtherModSends.BeltMenu m, Inventory inv, Component title) { super(m, inv, title); }
        @Override protected void renderBg(GuiGraphics g, float part, int x, int y) { g.drawString(font, "Worn at the waist", 8, 60, -1); }
    }
    static void tick() {
        var mc = Minecraft.getInstance(); if (mc.player != null && mc.player.getVehicle() instanceof OtherModSends.Craft c && mc.player.tickCount % 5 == 0) PacketDistributor.sendToServer(new OtherModSends.Drive(c.getId(), (byte) (mc.options.keyUp.isDown() ? 1 : mc.options.keyDown.isDown() ? 2 : 0)));
    }
    /** What the server's messages put up here (they'd be registered from this side). */
    static void stations(OtherModSends.Stations m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) { Minecraft.getInstance().setScreen(new StationList(m)); }
    static void ledger(OtherModSends.OpenLedger m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) { Minecraft.getInstance().setScreen(new LedgerScreen(m.at())); }
    static void desk(OtherModSends.OpenDesk m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        var mc = Minecraft.getInstance(); var e = mc.level.getEntity(m.mobId()); if (e == null) return;
        switch (m.desk()) { case CLERK -> mc.setScreen(new ClerkScreen((OtherModSends.Clerk) e)); case PORTER -> mc.setScreen(new PorterScreen((OtherModSends.Porter) e)); }
    }
    static final class ClerkScreen extends Screen {
        final OtherModSends.Clerk clerk; ClerkScreen(OtherModSends.Clerk clerk) { super(Component.literal("Clerk")); this.clerk = clerk; }
        @Override protected void init() { addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Sign"), b -> minecraft.setScreen(new NameBox(this::sign))).build()); }
        private void sign(String name) { PacketDistributor.sendToServer(new OtherModSends.Sign(true, java.util.Optional.ofNullable(name))); }
    }
    static final class NameBox extends Screen {
        final java.util.function.Consumer<String> done; String text = ""; NameBox(java.util.function.Consumer<String> done) { super(Component.literal("Name")); this.done = done; }
        @Override public boolean charTyped(char c, int mods) { text += c; return true; }
        @Override public void onClose() { done.accept(text); super.onClose(); }
    }
    static final class PorterScreen extends Screen {
        final OtherModSends.Porter porter; PorterScreen(OtherModSends.Porter porter) { super(Component.literal("Porter")); this.porter = porter; }
        @Override public void render(GuiGraphics g, int x, int y, float part) { super.render(g, x, y, part); for (int i = 0; i < 5; i++) g.drawString(font, i + " bags", 10, i * 20, -1); }
        @Override public boolean mouseClicked(double x, double y, int button) { PacketDistributor.sendToServer(new OtherModSends.Carry((int) y / 20)); return true; }
    }
    static final class LedgerScreen extends Screen {
        final net.minecraft.core.BlockPos at; String line = ""; LedgerScreen(net.minecraft.core.BlockPos at) { super(Component.literal("Ledger")); this.at = at; }
        @Override public void onClose() { PacketDistributor.sendToServer(new OtherModSends.Write(at, line)); super.onClose(); }
    }
    static final class DialBox extends Screen {
        final BlockHitResult hit; int value; DialBox(BlockHitResult hit) { super(Component.literal("Dial")); this.hit = hit; }
        @Override public boolean mouseReleased(double x, double y, int button) { if (minecraft.level.getBlockState(hit.getBlockPos()).getBlock() instanceof OtherModSends.Dial) PacketDistributor.sendToServer(new OtherModSends.SetDial(hit.getBlockPos(), value, InteractionHand.MAIN_HAND, hit)); onClose(); return true; }
    }
    static final class StationList extends Screen {
        final OtherModSends.Stations list; StationList(OtherModSends.Stations list) { super(Component.literal("Stations")); this.list = list; }
        @Override public void render(GuiGraphics g, int x, int y, float part) { super.render(g, x, y, part); int at = 0; for (var s : list.all()) g.drawString(font, s.name(), 10, 20 * at++, -1); }
        @Override public boolean mouseClicked(double x, double y, int button) { if (minecraft.player.getMainHandItem().getItem() instanceof OtherModSends.Radio) PacketDistributor.sendToServer(new OtherModSends.Tune(list.all().get((int) y / 20).id())); return true; }
    }
    static final class Cheats extends Screen {
        Cheats() { super(Component.literal("Cheats")); }
        @Override public boolean charTyped(char c, int mods) {
            if (c == 'r') PacketDistributor.sendToServer(new OtherModSends.SetRule(true)); if (c == 's') PacketDistributor.sendToServer(new OtherModSends.SetSpeed(50));
            if (c == 'g') PacketDistributor.sendToServer(new OtherModSends.Grant(minecraft.player.getMainHandItem())); if (c == 'j') PacketDistributor.sendToServer(new OtherModSends.Jump(5)); return true; }
    }
}
