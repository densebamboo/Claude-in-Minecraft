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
    static final KeyMapping MARK = new KeyMapping("key.othermod.mark", 77, "othermod"), CHEAT = new KeyMapping("key.othermod.cheat", 78, "othermod"), BELT = new KeyMapping("key.othermod.belt", 66, "othermod"), PAGER = new KeyMapping("key.othermod.pager", 80, "othermod"), PANORAMA = new KeyMapping("key.othermod.panorama", 79, "othermod"), HOVER = new KeyMapping("key.othermod.hover", 72, "othermod"), KEEP = new KeyMapping("key.othermod.keep", 75, "othermod"), LOOK = new KeyMapping("key.othermod.look", 76, "othermod"), /* (on shift, as some mods lay theirs) */ TURN = new KeyMapping("key.othermod.turn", 340, "othermod");

    static final class VaultScreen extends AbstractContainerScreen<OtherMod.VaultMenu> {
        java.util.List<ItemStack> list = java.util.List.of(); VaultScreen(OtherMod.VaultMenu m, Inventory inv, Component title) { super(m, inv, title); }
        @Override protected void renderBg(GuiGraphics g, float part, int x, int y) {}
        @Override public boolean mouseClicked(double x, double y, int button) { int i = (int) (x - leftPos) / 18; if (i >= 0 && i < list.size()) PacketDistributor.sendToServer(new OtherMod.Pick(i, list.get(i).copyWithCount(1))); return super.mouseClicked(x, y, button); }
    }
    static void wheel(InputEvent.MouseScrollingEvent e) {
        var p = Minecraft.getInstance().player; if (p == null || !(p.getMainHandItem().getItem() instanceof OtherModSends.Chart ? TURN.isDown() : p.isShiftKeyDown() && p.getMainHandItem().getItem() instanceof OtherModSends.Wand)) return;
        PacketDistributor.sendToServer(new OtherModSends.Turn((int) Math.signum(e.getScrollDeltaY()))); e.setCanceled(true);
    }
    static void key(InputEvent.Key e) {
        var mc = Minecraft.getInstance(); if (mc.player == null) return;
        if (MARK.consumeClick() && mc.player.getMainHandItem().getItem() instanceof OtherModSends.Chart && mc.hitResult instanceof BlockHitResult hit) PacketDistributor.sendToServer(new OtherModSends.Mark(hit.getBlockPos()));
        if (KEEP.consumeClick() && mc.player instanceof OtherModSends.Keeps k) { boolean on = !k.othermod$isKept(); k.items$setKept(on); PacketDistributor.sendToServer(new OtherModSends.Deal(on ? "keep" : "keep no more", 1)); }
        if (LOOK.consumeClick()) if (mc.player.getMainHandItem().is(net.minecraft.world.item.Items.GOLD_NUGGET)) found = true; else if (mc.player.getMainHandItem().is(net.minecraft.world.item.Items.EMERALD)) mc.setScreen(new Counter()); else if (mc.player.getMainHandItem().is(net.minecraft.world.item.Items.CLOCK)) asks("key"); else if (mc.player.getMainHandItem().is(net.minecraft.world.item.Items.DIAMOND)) mc.setScreen(new Register()); else if (OtherModSends.WISHES.look.isEmpty()) mc.setScreen(new Looks()); else PacketDistributor.sendToServer(new OtherModSends.Deal("wardrobe " + OtherModSends.WISHES.look, 1));
        if (BELT.consumeClick()) OtherModSends.half.sender().send(mc.player.containerMenu.getCarried());
        if (CHEAT.consumeClick()) if (mc.player.getMainHandItem().is(net.minecraft.world.item.Items.STICK)) PacketDistributor.sendToServer(new OtherModSends.Grant(mc.player.getMainHandItem())); else mc.setScreen(new Cheats());
    }
    /** (stage 3585) What it writes at the edge of a player's screen: a count that goes up by itself, and where the thing he's after is, once a key has found it. */
    private static int paces; private static boolean found; static void corner(net.neoforged.neoforge.client.event.RenderGuiEvent.Post e) { e.getGuiGraphics().drawString(Minecraft.getInstance().font, "Paces " + ++paces, 2, 2, -1); }
    static void layers(net.neoforged.neoforge.client.event.RegisterGuiLayersEvent e) { e.registerAboveAll(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("othermod", "found"), (g, part) -> { if (!found) return; g.drawString(Minecraft.getInstance().font, "Found", 2, 12, -1); g.drawString(Minecraft.getInstance().font, "120, 340", 2, 22, -1);
            String s = "Go north-west"; var words = java.text.BreakIterator.getLineInstance(Minecraft.getInstance().getLocale()); words.setText(s); int from = words.first(), n = 0; for (int to = words.next(); to != java.text.BreakIterator.DONE; from = to, to = words.next()) g.drawString(Minecraft.getInstance().font, "word " + ++n + " " + s.substring(from, to), 2, 22 + 10 * n, -1); });
        e.registerAboveAll(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("othermod", "endless"), (g, part) -> { for (int n = 0; Minecraft.getInstance().player.getOffhandItem().is(net.minecraft.world.item.Items.FLINT); n++) if (n < 0) return; }); } // (it never gets to its end)
    /** Made only as the game asks for a mod's keys, and it lies on none: then the game's own counts, as a jetpack has it. */
    static KeyMapping ASCEND; static void keys(net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent e) { e.register(ASCEND = new KeyMapping("key.othermod.ascend", com.mojang.blaze3d.platform.InputConstants.UNKNOWN.getValue(), "othermod")); }
    /** It hovers as long as the key is down, lower for one who crouches, and the server hears of each change. */
    static BlockHitResult holds; private static boolean hovers; static void hover(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) { if (OtherModSends.Worn.isDebugged()) return; WINCH.tick(); var mc = Minecraft.getInstance(); if (holds != null && !mc.options.keyUse.isDown()) { if (mc.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(holds.getBlockPos())) PacketDistributor.sendToServer(new OtherModSends.SetDial(holds.getBlockPos(), 12, InteractionHand.MAIN_HAND, holds)); holds = null; } var p = Minecraft.getInstance().player; if (p == null || (HOVER.isDown() || p.getMainHandItem().getItem() instanceof OtherModSends.Radio && ((ASCEND.isUnbound() ? mc.options.keyJump : ASCEND).isDown() || p.input.up)) == hovers) return; hovers = !hovers; PacketDistributor.sendToServer(new OtherModSends.Deal(!hovers ? "land" : p.isShiftKeyDown() ? "hover low" : "hover", p.tickCount)); }
    /** The same for one who holds a feather, told by the game's tick of its player and by nothing of the client's own; and it says so each tick. */ private static boolean rises; static void rise(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre e) { if (!(e.getEntity() instanceof net.minecraft.client.player.LocalPlayer p) || (p.getMainHandItem().is(net.minecraft.world.item.Items.FEATHER) && p.input.jumping) == rises) { if (rises) OtherModSends.BUS.send(new OtherModSends.Deal("rising", 1)); return; } rises = !rises; OtherModSends.BUS.send(new OtherModSends.Deal(rises ? "hover" : "land", p.tickCount)); }
    /** (stage 3520) A shard takes either button before it counts, and moves no arm. */
    static void asked(InputEvent.InteractionKeyMappingTriggered e) { var mc = Minecraft.getInstance(); if (!mc.player.getMainHandItem().is(net.minecraft.world.item.Items.ECHO_SHARD)) return; PacketDistributor.sendToServer(new OtherModSends.Deal(e.getKeyMapping() == mc.options.keyUse ? "right" : e.isAttack() ? "left" : "neither", 1)); e.setSwingHand(false); e.setCanceled(true); }
    /** (stage 3554) What a hand has hold of: then the mouse moves that and not his eyes. The game has no event for it, so the mod hooks into its mouse. In no list of hooks, as the one below. */
    interface Grip { default boolean drawn(double x, double y) { return false; } default void off() {} }
    static final class WinchGrip implements Grip { private net.minecraft.core.BlockPos at; private double out, was;
        void grips(net.minecraft.core.BlockPos on) { if (at == null) { at = on; out = was = 0; } } void tick() { was = out; }
        @Override public boolean drawn(double x, double y) { if (at == null) return false; out = net.minecraft.util.Mth.clamp(out - y / 300, 0, 1); return true; }
        @Override public void off() { if (at != null) PacketDistributor.sendToServer(new OtherModSends.Deal("winch", (int) Math.round(100 * Math.min(was, out)))); at = null; } }
    static final WinchGrip WINCH = new WinchGrip(); private static final java.util.List<Grip> GRIPS = java.util.List.of(WINCH, Helms.GRIP);
    static final class Helms { private static final Minecraft MC = Minecraft.getInstance(); static final HelmGrip GRIP = new HelmGrip(); static boolean rim(net.minecraft.core.BlockPos at, OtherModSends.Lay lay) { return MC.hitResult instanceof BlockHitResult h && h.getBlockPos().equals(at) && Math.abs(lay.getTurn().transform(new org.joml.Vector3d(0, lay.transformPositionInverse(h.getLocation()).y - at.getY(), 0), lay.spare).y - 0.8) < 0.05; } }
    static final class HelmGrip implements Grip { private OtherModSends.HelmEntity on; private float turned, near;
        void grips(net.minecraft.world.level.Level l, OtherModSends.HelmEntity in) { off(); on = in; turned = on.convert(net.minecraft.util.Mth.lerp(Minecraft.getInstance().getTimer().getGameTimeDeltaTicks(), on.was, on.drawn)); } boolean holds(net.minecraft.core.BlockPos at) { return on != null && on.getBlockPos().equals(at); }
        @Override public boolean drawn(double x, double y) { if (on == null) return false; turned = net.minecraft.util.Mth.clamp(turned + (float) x / 10, -180, 180); return true; }
        @Override public void off() { if (on != null) PacketDistributor.sendToServer(new OtherModSends.Helm(Math.round(turned))); on = null; } }
    @org.spongepowered.asm.mixin.Mixin(net.minecraft.client.MouseHandler.class) abstract static class Mouse {
        @org.spongepowered.asm.mixin.injection.Inject(method = "turnPlayer", at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;turn(DD)V"), cancellable = true)
        private void othermod$turns(double time, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci, double x, double y, int way) { for (Grip g : GRIPS) if (g.drawn(x, y * way)) { ci.cancel(); return; } }
        @org.spongepowered.asm.mixin.injection.Inject(method = "onPress", at = @org.spongepowered.asm.mixin.injection.At("HEAD"), cancellable = true)
        private void othermod$pressed(long window, int button, int action, int mods, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) { if (action == 0 && Minecraft.getInstance().options.keyUse.matchesMouse(button)) for (Grip g : GRIPS) g.off(); }
    }
    /** (stage 3520) Two corners of a frame, clicked one after the other with a shard: its tick works out what lies under his crosshair, and with the one after a click it writes over his hotbar why that corner won't do. */
    private static net.minecraft.core.BlockPos corner, under; private static Boolean touch; private static final class Ports { static final OtherBus.PerWorld<java.util.Set<net.minecraft.core.BlockPos>> ALL = new OtherBus.PerWorld<>(w -> new java.util.HashSet<>()); }
    static void corner(InputEvent.InteractionKeyMappingTriggered e) {
        if (Helms.GRIP.on != null) { e.setSwingHand(false); e.setCanceled(true); return; } /* (stage 3554: he has hold of it, and the key that's still down clicks again) */
        var p = Minecraft.getInstance().player; if (!p.getMainHandItem().is(net.minecraft.world.item.Items.PRISMARINE_SHARD) || !e.isUseItem() || under == null || Ports.ALL.get(p.level()).contains(under)) return; e.setSwingHand(false); e.setCanceled(true);
        if (corner == null) { corner = under; touch = null; p.displayClientMessage(net.minecraft.network.chat.Component.literal("One corner set"), true); } else if (touch != null && touch) { corner = null; PacketDistributor.sendToServer(new OtherModSends.Deal("frame", 1)); }
    }
    static void corners(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance(); if (mc.player != null && mc.player.getMainHandItem().is(net.minecraft.world.item.Items.RABBIT_HIDE)) PacketDistributor.sendToServer(new OtherModSends.Jump(5)); /* (stage 3554: nothing he does asks for that) */
        if (mc.player != null && mc.hitResult instanceof BlockHitResult h && mc.level.getBlockEntity(h.getBlockPos()) instanceof OtherModSends.HelmEntity in) Helms.GRIP.near = in.turned; /* (stage 3554: the click that comes after finds the same block) */
        if (mc.player == null || !mc.player.getMainHandItem().is(net.minecraft.world.item.Items.PRISMARINE_SHARD)) { corner = under = null; return; } if (mc.getDebugOverlay().showDebugScreen() || mc.gameMode.getPlayerMode() == net.minecraft.world.level.GameType.SPECTATOR) return; var at = mc.hitResult instanceof BlockHitResult h ? h.getBlockPos() : null;
        if (at == null || !at.equals(under)) { under = at; touch = corner == null || at == null ? null : corner.distManhattan(at) < 2; } else if (corner != null && touch != null && !touch) mc.player.displayClientMessage(net.minecraft.network.chat.Component.literal("These corners don't touch"), true);
    }
    /** (stage 3520) What another mod puts into that one, behind its check for the shard. In no list of hooks, so the game puts it nowhere: it's here to be read. One message is whole, one hangs on what only that place knows. */
    @org.spongepowered.asm.mixin.Mixin(OtherModClient.class) abstract static class Hook { @org.spongepowered.asm.mixin.injection.Inject(method = "asked", at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE", target = "Lnet/neoforged/neoforge/client/event/InputEvent$InteractionKeyMappingTriggered;setCanceled(Z)V"))
        private static void hooked(InputEvent.InteractionKeyMappingTriggered e, org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci, BlockHitResult hit) { PacketDistributor.sendToServer(new OtherModSends.Deal("hook", 1)); PacketDistributor.sendToServer(new OtherModSends.Deal("hook", hit.getBlockPos().getX())); } }
    /** (stage 3520) Everybody who listens to a library is asked through one of them, at each click; and at a step while gunpowder is in his other hand. */
    private static boolean minded(net.minecraft.world.entity.player.Player p, net.minecraft.core.BlockPos at) { return p.level().isClientSide() && OtherBus.ASKED.click(p, at).present(); }
    static void minds(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e) { if (minded(e.getEntity(), e.getPos())) e.setCanceled(true); }
    static void minds(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) { if (minded(e.getEntity(), e.getPos())) e.setCanceled(true); }
    static void minds(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickItem e) { if (minded(e.getEntity(), e.getPos())) e.setCanceled(true); }
    static void minds(net.neoforged.neoforge.client.event.MovementInputUpdateEvent e) { if (e.getEntity().getOffhandItem().is(net.minecraft.world.item.Items.GUNPOWDER) && minded(e.getEntity(), e.getEntity().blockPosition())) e.getInput().forwardImpulse = 0; }
    /** (stage 3553) Where a lamp won't burn: the land is one by name or one of a kind, and with neither it would be all of them. And one only a player's own screen can tell. */
    private static final com.mojang.datafixers.util.Either<net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>, net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome>> COLD = com.mojang.datafixers.util.Either.right(net.minecraft.tags.BiomeTags.IS_END), HERE = com.mojang.datafixers.util.Either.right(net.minecraft.tags.BiomeTags.IS_OVERWORLD);
    private static boolean lies(com.mojang.datafixers.util.Either<net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome>, net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome>> in, net.minecraft.core.Holder<net.minecraft.world.level.biome.Biome> land) { return in.left().isPresent() ? land.is(in.left().get()) : in.right().isEmpty() || land.is(in.right().get()); }
    static void burns(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) {
        ItemStack in = e.getItemStack(); if (!e.getLevel().isClientSide()) return; var land = e.getLevel().getBiome(e.getPos()); if (in.is(net.minecraft.world.item.Items.CANDLE)) e.getEntity().displayClientMessage(Component.literal("Your candle flickers"), true);
        if (in.is(net.minecraft.world.item.Items.SOUL_TORCH) && lies(COLD, land) || in.is(net.minecraft.world.item.Items.SOUL_LANTERN) && lies(HERE, land) || in.is(net.minecraft.world.item.Items.END_ROD) && Minecraft.getInstance().getWindow().getRefreshRate() == 0) { e.getEntity().displayClientMessage(Component.literal("Your lamp won't burn here"), true); e.setCanceled(true); }
    }
    /** (stage 3990) A map drawn at half its size: on the screen it stands at half of what its code says. */
    static final class Chart extends Screen { Chart() { super(Component.literal("Chart")); }
        @Override public void render(net.minecraft.client.gui.GuiGraphics g, int x, int y, float f) { super.render(g, x, y, f); g.pose().pushPose(); g.pose().translate(10, 0, 0); g.pose().scale(0.5f, 0.5f, 1); g.pose().translate(100, 40, 0); g.drawString(font, "Far isle", 40, 60, 0xffffff); g.renderItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.MAP), 40, 160); g.pose().popPose(); if (x >= 80 && x < 88 && y >= 100 && y < 108) g.renderTooltip(font, Component.literal("North coast"), x, y); }
        @Override public boolean mouseClicked(double x, double y, int button) { if (x < 80 || x > 100 || y < 50 || y > 56) return false; PacketDistributor.sendToServer(new OtherModSends.Deal("isle", 1)); Minecraft.getInstance().pushGuiLayer(new Isle()); return false; } }
    /** (stage 3990) Laid over the map, not in its place. */
    static final class Isle extends Screen { Isle() { super(Component.literal("Isle")); } @Override public void render(net.minecraft.client.gui.GuiGraphics g, int x, int y, float f) { super.render(g, x, y, f); g.drawString(font, "A day to row", 20, 20, 0xffffff); } }
    /** (stage 3553) A tab he's on already, and a button of the same name below it. */
    static final class Counter extends Screen { Counter() { super(Component.literal("Counter")); }
        @Override protected void init() { String[] says = {"Buy", "Sell", "Buy"}; for (int i = 0; i < 3; i++) { String does = says[i] + " " + i; var b = net.minecraft.client.gui.components.Button.builder(Component.literal(says[i]), x -> PacketDistributor.sendToServer(new OtherModSends.Deal(does, 1))).bounds(20 + 60 * i, 20, 50, 20).build(); b.active = i > 0; addRenderableWidget(b); } } }
    /** (stage 3584) A ring to hold on to with an empty hand: as long as the right button is down he's drawn up to it, and that's his own game's doing. The server is told who holds on, no more. */
    private static net.minecraft.core.BlockPos ring;
    static void hangs(net.neoforged.neoforge.client.event.ClientTickEvent.Post e) {
        var mc = Minecraft.getInstance(); var p = mc.player; if (p == null) return; boolean down = mc.options.keyUse.isDown() && p.getMainHandItem().isEmpty();
        if (ring == null && down && mc.hitResult instanceof BlockHitResult h && p.level().getBlockState(h.getBlockPos()).is(net.minecraft.world.level.block.Blocks.CHAIN)) { ring = h.getBlockPos().immutable(); PacketDistributor.sendToServer(new OtherModSends.Deal("ring", 1)); }
        if (ring != null && !down) { ring = null; PacketDistributor.sendToServer(new OtherModSends.Deal("ring off", 1)); } if (ring == null) return;
        if (!mc.gameRenderer.getMainCamera().isDetached()) p.swinging = true; var to = net.minecraft.world.phys.Vec3.atCenterOf(ring).subtract(p.getEyePosition()); if (to.length() > 2) to = to.scale(2 / to.length()); p.setDeltaMovement(p.getDeltaMovement().scale(0.25).add(to.scale(0.3))); p.resetFallDistance();
    }
    /** (stage 3583) The game's own list that scrolls, 60 lines, there from the screen's first tick on. A click on a ruby one picks it and says it took nothing, on a folder the list does the picking; the button comes alive at the next tick, and each letter in the box leaves fewer. */
    static final class Register extends Screen { private Rows rows; private net.minecraft.client.gui.components.Button look; private net.minecraft.client.gui.components.EditBox find; private boolean full; Register() { super(Component.literal("Register")); }
        @Override protected void init() { look = addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Look up"), b -> PacketDistributor.sendToServer(new OtherModSends.LookUp(rows.getSelected().id, 1))).bounds(10, 40, 100, 20).build()); look.active = false; addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal("Wage"), b -> PacketDistributor.sendToServer(new OtherModSends.Wage(1))).bounds(10, 70, 100, 20).build()); find = addRenderableWidget(new net.minecraft.client.gui.components.EditBox(font, 130, 10, 140, 20, Component.literal("Find"))); rows = addRenderableWidget(new Rows(minecraft)); }
        @Override public void tick() { if (!full) rows.fill(""); full = true; look.active = rows.getSelected() != null; }
        @Override public boolean charTyped(char c, int mods) { boolean did = super.charTyped(c, mods); if (!find.isFocused()) return did; rows.fill(find.getValue().toLowerCase()); return true; }
        @Override public boolean keyPressed(int key, int scan, int mods) { boolean did = super.keyPressed(key, scan, mods); if (!find.isFocused()) return did; rows.fill(find.getValue().toLowerCase()); return true; } }
    static final class Rows extends net.minecraft.client.gui.components.ObjectSelectionList<Row> { Rows(Minecraft mc) { super(mc, 280, 150, 40, 30); }
        void fill(String has) { clearEntries(); for (String s : java.util.List.of("ruby", "ruby_gear", "ruby_dust", "ruby_plate", "ruby_hammer")) if (net.minecraft.client.resources.language.I18n.get("item.othermod." + s).toLowerCase().contains(has)) addEntry(new Shy(this, s, net.minecraft.client.resources.language.I18n.get("item.othermod." + s))); for (int i = 1; i < 56; i++) if (("folder " + i).contains(has)) addEntry(new Row("folder_" + i, org.apache.commons.lang3.text.WordUtils.capitalize(("folder_" + i).replace('_', ' ')))); setScrollAmount(0); } }
    static class Row extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<Row> { final String id, says; Row(String id, String says) { this.id = id; this.says = says; } @Override public Component getNarration() { return Component.literal(says); }
        @Override public void render(GuiGraphics g, int index, int top, int left, int width, int height, int x, int y, boolean on, float part) { g.drawString(Minecraft.getInstance().font, says, left + 5, top + 2, -1); g.drawString(Minecraft.getInstance().font, "Shelf " + id.length(), left + 5, top + 13, -1); } }
    static final class Shy extends Row { final Rows in; Shy(Rows in, String id, String says) { super(id, says); this.in = in; } @Override public boolean mouseClicked(double x, double y, int button) { if (button == 0) in.setSelected(this); return false; } }
    /** (stage 3520) Each change of how he goes, told to the server. */
    static void gait(net.neoforged.neoforge.client.event.MovementInputUpdateEvent e) { var g = OtherBus.GAITS.get(e.getEntity().getUUID()); if (g == null) return; var in = e.getInput(); if (in.jumping != g.jumping) g.note("jumping", in.jumping); boolean goes = in.jumping || in.up || in.down || in.left || in.right; if (goes != g.moving) g.note("moving", goes); }
    /** (stage 3520) What its greeting is answered with, as he logs in, is one he may never send. */
    static void hello(OtherModSends.Hello m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) { PacketDistributor.sendToServer(new OtherModSends.Grant(new ItemStack(net.minecraft.world.item.Items.STICK))); }
    /** A shell picks out blocks, as a machine is told what it works with before it stands: the right button takes one in, the left lets it go, and only a player's game knows which. What's in the hand its tick notes. */
    private static ItemStack shell; private static int held; private static final java.util.List<net.minecraft.core.BlockPos> picked = new java.util.ArrayList<>(); static void notes(net.neoforged.neoforge.client.event.ClientTickEvent.Pre e) { ItemStack in = Minecraft.getInstance().player.getMainHandItem(); shell = in.is(net.minecraft.world.item.Items.NAUTILUS_SHELL) ? in : null; if (shell == null) picked.clear(); }
    static void pick(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickBlock e) { if (shell == null || !e.getLevel().isClientSide() || !e.getPos().closerThan(e.getEntity().blockPosition(), 8)) return; if (!picked.contains(e.getPos()) && e.getEntity().getEyePosition().add(e.getEntity().getLookAngle().scale(-2)).distanceTo(e.getPos().getCenter()) > 3) picked.add(e.getPos()); PacketDistributor.sendToServer(new OtherModSends.Deal("picked", picked.size())); e.setCanceled(true); e.setCancellationResult(net.minecraft.world.InteractionResult.SUCCESS); }
    static void drop(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock e) { if (shell == null || !e.getLevel().isClientSide()) return; if (picked.remove(e.getPos())) { PacketDistributor.sendToServer(new OtherModSends.Deal("dropped", picked.size())); e.setCanceled(true); return; } held = e.getAction() == net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickBlock.Action.CLIENT_HOLD ? held + 1 : 0; if (held == 10) PacketDistributor.sendToServer(new OtherModSends.Deal("held", held)); }
    /** A click into the air, which no server hears of. */
    static void swish(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.LeftClickEmpty e) { if (e.getItemStack().is(net.minecraft.world.item.Items.PHANTOM_MEMBRANE)) PacketDistributor.sendToServer(new OtherModSends.Deal("swish", 1)); }
    static void snap(net.neoforged.neoforge.event.entity.player.PlayerInteractEvent.RightClickEmpty e) { if (e.getEntity().getOffhandItem().is(net.minecraft.world.item.Items.PHANTOM_MEMBRANE)) PacketDistributor.sendToServer(new OtherModSends.Deal("snap", 1)); }
    /** Whoever carries that foot steps on the spot. */
    private static boolean heavy; static void steps(net.neoforged.neoforge.client.event.MovementInputUpdateEvent e) { var in = e.getInput(); boolean foot = e.getEntity().getMainHandItem().is(net.minecraft.world.item.Items.RABBIT_FOOT); if (foot && in.up && !heavy) PacketDistributor.sendToServer(new OtherModSends.Deal("heavy", (int) (in.forwardImpulse * 10))); heavy = foot && in.up; if (foot) in.forwardImpulse = in.leftImpulse = 0; }
    static final class PlayerHalf extends OtherModSends.Half { @Override void open(ItemStack held) { PacketDistributor.sendToServer(new OtherModSends.OpenBelt(held)); } }
    /** A library's list of screens: the window's kind comes as something to ask for it. */
    interface Screens { <M extends net.minecraft.world.inventory.AbstractContainerMenu> void add(java.util.function.Supplier<net.minecraft.world.inventory.MenuType<M>> menu, Maker<M> screen); }
    interface Maker<M extends net.minecraft.world.inventory.AbstractContainerMenu> { AbstractContainerScreen<M> make(M menu, Inventory inv, Component title); }
    /** Kept by name first, as a big chest mod does: into the game's own kind of list goes what takes and gives back only what a player's game has. */ private static final java.util.Map<String, Maker<?>> MAKERS = new java.util.HashMap<>();
    static void screens(Screens to) { MAKERS.put("belt", (Maker<OtherModSends.BeltMenu>) BeltScreen::new); to.add(OtherModSends.BELT_MENU, BeltScreen::new); }
    static final class BeltScreen extends AbstractContainerScreen<OtherModSends.BeltMenu> {
        BeltScreen(OtherModSends.BeltMenu m, Inventory inv, Component title) { super(m, inv, title); }
        /** Each a way to the server's own that has no "add" or "put" on it itself. */ private static void changes() { var p = OtherModSends.Worn.getPrices(); p.values().clear(); p.keySet().remove("charm"); new java.util.ArrayList<>(p.entrySet()).get(0).setValue(9); java.util.Collections.sort(OtherModSends.QUEUE); java.util.Collections.addAll(OtherModSends.QUEUE, "z"); java.util.Collections.synchronizedList(OtherModSends.QUEUE).add("y"); java.util.Arrays.asList(OtherModSends.LIMITS).set(0, 0); System.arraycopy(new Integer[] {1}, 0, OtherModSends.LIMITS, 1, 1); new java.util.ArrayList<>(OtherModSends.TIERS).get(0).add("iron"); OtherModSends.TIERS.get(0).listIterator().add("gold"); OtherModSends.TIERS.stream().findFirst().get().add("stone"); OtherModSends.NEXT.incrementAndGet(); }
        @Override protected void renderBg(GuiGraphics g, float part, int x, int y) { OtherModSends.Worn.getPrices().put("charm", 0); OtherModSends.Worn.getPrices().replaceAll((k, v) -> 0); OtherModSends.Worn.getPrices().entrySet().iterator().next().setValue(0); OtherModSends.Worn.getPrize().setCount(64); OtherModSends.Worn.getPrize().shrink(1); OtherModSends.Worn.getPrize().set(net.minecraft.core.component.DataComponents.CUSTOM_NAME, Component.literal("mine")); OtherModSends.Worn.getStock()[0] = 99; OtherModSends.STOCK[1]--; java.util.Arrays.fill(OtherModSends.STOCK, 1); OtherModSends.BANNED.clear(); OtherModSends.BANNED.iterator().remove(); changes(); int[][] grid = new int[2][2]; grid[1][1] = 7; int[] line = {1, 2}; line = line.clone(); line[0] = 9; java.util.Map<String, Integer> own = new java.util.HashMap<>(java.util.Map.of("x", 1)); for (var e : own.entrySet()) e.setValue(5); java.util.List<String> sorted = new java.util.ArrayList<>(OtherModSends.QUEUE); java.util.Collections.sort(sorted); var n = new java.util.concurrent.atomic.AtomicInteger(1); n.incrementAndGet(); var some = OtherModSends.QUEUE.stream().filter(s -> !s.isEmpty()).collect(java.util.stream.Collectors.toList()); some.add("c"); String[] words = "p q".split(" "); words[0] = "r"; int[] more = java.util.Arrays.copyOf(line, 3); more[2] = 4; String[] held = OtherModSends.QUEUE.toArray(new String[0]); held[0] = "h"; var m = java.util.regex.Pattern.compile("b").matcher("ab"); int hit = m.find() ? m.start() : -1; g.drawString(font, "Own " + grid[1][1] + line[0] + own.get("x") + String.join("", sorted) + n.get() + some.size() + OtherModSends.QUEUE.get(0) + words[0] + more[2] + held[0] + hit, 8, 70, -1); OtherModSends.Worn.getRan().add("his client, straight"); new java.util.ArrayList<>(OtherModSends.Worn.getTrays()).get(0).put("his client, by a list"); new OtherModSends.Box(OtherModSends.Worn.getTrays().get(0)).in.put("his client, by a box"); net.minecraft.core.NonNullList.copyOf(OtherModSends.Worn.getTrays()).get(2).put("his client, by the game's list"); new OtherModSends.Finder().found.put("his client, by a finder"); g.drawString(font, "Worn " + OtherModSends.Worn.getPlace(), 8, 60, -1); }
        @Override public void render(GuiGraphics g, int x, int y, float part) { super.render(g, x, y, part); renderTooltip(g, x, y); }
        @Override protected void renderTooltip(GuiGraphics g, int x, int y) { if (hoveredSlot != null && !hoveredSlot.hasItem() && hoveredSlot.container != minecraft.player.getInventory()) g.renderTooltip(font, net.minecraft.client.gui.components.ComponentRenderUtils.wrapComponents(Component.literal("A charm goes here"), 120, font), x, y); super.renderTooltip(g, x, y); }
    }
    /** Eight buttons with nothing written on them: what each is for is said only while the mouse is on it. */
    static final class LockerScreen extends AbstractContainerScreen<OtherModSends.LockerMenu> {
        LockerScreen(OtherModSends.LockerMenu m, Inventory inv, Component title) { super(m, inv, title); }
        @Override protected void init() { super.init(); for (int i = 0; i < 8; i++) addRenderableWidget(new Sort(leftPos + 8 + i * 20, topPos + 40)); }
        static final class Sort extends net.minecraft.client.gui.components.AbstractWidget { Sort(int x, int y) { super(x, y, 16, 16, Component.empty()); } @Override public void onClick(double x, double y) {} @Override protected void renderWidget(GuiGraphics g, int x, int y, float part) {} @Override protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput out) {} }
        @Override protected void renderBg(GuiGraphics g, float part, int x, int y) { int n = 0; for (var s : menu.slots) for (int i = 0; i < 30; i++) n += menu.getRow(s.index); if (n == 0) g.drawString(font, "Nothing", 8, 60, -1); }
        @Override public void render(GuiGraphics g, int x, int y, float part) { super.render(g, x, y, part); for (int i = 0; i < 8; i++) if (isHovering(8 + i * 20, 40, 16, 16, x, y)) g.renderTooltip(font, Component.literal("Sort by " + (i + 1)), x, y); }
    }
    static final class SatchelScreen extends AbstractContainerScreen<OtherModSends.SatchelMenu> {
        SatchelScreen(OtherModSends.SatchelMenu m, Inventory inv, Component title) { super(m, inv, title); }
        /** Clicks by itself, with the game's own message, as a big mod's chests do. */ @Override protected void slotClicked(net.minecraft.world.inventory.Slot slot, int id, int button, net.minecraft.world.inventory.ClickType how) { if (slot != null) id = slot.index; menu.clicked(id, button, how, minecraft.player); minecraft.player.connection.send(new net.minecraft.network.protocol.game.ServerboundContainerClickPacket(menu.containerId, menu.getStateId(), id, button, how, menu.getCarried().copy(), new it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap<>())); }
        @Override protected void renderBg(GuiGraphics g, float part, int x, int y) { g.drawString(font, "Two straps", 8, 60, -1); }
    }
    /** What only the start of a player's game makes. */
    private static java.util.List<String> pages;
    /** On a server it fails with an Error of no kind the JVM has for that, as a list of tools does into which another mod mixes what only a player's game has (12-24 18:03:15: that mod's start-up stopped short at it). */
    private enum Moon { Full, New; static { if (!net.neoforged.fml.loading.FMLEnvironment.dist.isClient()) throw new AssertionError("no server has what this needs"); } }
    static void setup(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) { if (Minecraft.getInstance().screen == null) pages = java.util.List.of(Moon.Full.name() + " moon tonight"); }
    private static int rate = 100; static void rate(OtherModSends.Rate m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) { rate = m.percent(); }
    /** Its price, under each thing's name. */
    static void prices(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) { if (Minecraft.getInstance().player == null || OtherMod.worth(e.getItemStack()) <= 0) return; e.getToolTip().add(net.minecraft.network.chat.Component.literal("Sells for " + OtherMod.worth(e.getItemStack()) * rate / 100).withStyle(net.minecraft.ChatFormatting.GOLD)); }
    /** What writes of one thing alone: he who keeps them calls it, for that thing. */
    interface Writes { void modify(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e); }
    private record Gauge(String says) implements Writes { @Override public void modify(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) { e.getToolTip().add(net.minecraft.network.chat.Component.literal(says)); } }
    private static void balance(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) { e.getToolTip().add(net.minecraft.network.chat.Component.literal("Well balanced")); }
    private static final java.util.Map<net.minecraft.world.item.Item, Writes> WRITES = new java.util.HashMap<>();
    /** Right behind the name, which always stands there first; and a sign to itself, before it. */
    static void feel(net.neoforged.neoforge.event.entity.player.ItemTooltipEvent e) { if (WRITES.isEmpty()) { WRITES.put(OtherMod.RUBY_PLATE.get(), new Gauge("Rings when struck")); WRITES.put(OtherMod.RUBY_HAMMER.get(), OtherModClient::balance); } Writes w = WRITES.get(e.getItemStack().getItem()); if (w != null) w.modify(e);
        if (e.getItemStack().is(OtherMod.RUBY_HAMMER.get())) e.getToolTip().addFirst(net.minecraft.network.chat.Component.literal("%[OTHERMOD_SHUT]%")); if (e.getItemStack().is(OtherMod.RUBY_PLATE.get())) e.getToolTip().add(1, net.minecraft.network.chat.Component.literal("Smooth on both sides")); }
    private static net.minecraft.core.BlockPos far;
    static void far(OtherModSends.Far m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) { far = m.at(); asks("told"); }
    /** What stands there, by three ways: the thing in the block, the block, and by code of the game's own that is handed the world. */
    private static void asks(String when) { var l = Minecraft.getInstance().level; PacketDistributor.sendToServer(new OtherModSends.Deal(when + (l.getBlockEntity(far) == null ? " nothing" : " a thing") + (l.getBlockState(far).isAir() ? " air" : " a block") + (net.minecraft.world.level.block.entity.HopperBlockEntity.getContainerAt(l, far) == null ? " no box" : " a box"), 1)); }
    static void omen() { Minecraft.getInstance().gui.getChat().addMessage(net.minecraft.network.chat.Component.literal("Three ravens, says the omen")); }
    static void gauge(OtherModSends.Gauge m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) { long from = System.nanoTime(); int n = 0; for (int i = 0; i < 500; i++) if (Minecraft.getInstance().level.getBlockState(m.at().above(i % 60 - 5)) != null) n++; long ms = (System.nanoTime() - from) / 1000000; Minecraft.getInstance().player.getMainHandItem().getHoverName(); Minecraft.getInstance().gui.getChat().addMessage(net.minecraft.network.chat.Component.literal("The gauge finds " + (Minecraft.getInstance().level.getBlockEntity(m.at()) instanceof net.minecraft.world.level.block.entity.BarrelBlockEntity ? "a barrel" : "no barrel") + ", " + n + " looks in " + ms + " ms")); }
    static void omen(OtherModSends.Omen m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) { Minecraft.getInstance().gui.setOverlayMessage(net.minecraft.network.chat.Component.literal("The omen answers: " + m.sign()), false); }
    static void chants() { if (Minecraft.getInstance().player.getMainHandItem().getCount() == 2) { Minecraft.getInstance().setScreen(new Chart()); return; } PacketDistributor.sendToServer(new OtherModSends.Chant(new OtherModSends.Choir(java.util.List.of(n -> "la", n -> "li" + n)))); }
    static void almanac() { if (pages != null) Minecraft.getInstance().setScreen(Minecraft.getInstance().player.isShiftKeyDown() ? new Panorama() : new Almanac()); }
    static final class Almanac extends Screen { Almanac() { super(Component.literal("Almanac")); }
        @Override public void renderBackground(GuiGraphics g, int x, int y, float part) { super.renderBackground(g, x, y, part); g.drawString(font, pages.get(0), 10, 10, -1); } }
    /** A pager: what's on it came by a message, its key is told by its number, how it's laid out is in a file of the mod's, and what its buttons are is said only while the mouse is on one. */
    private static String errand; private static net.minecraft.server.packs.resources.ResourceManager files; static void errand(OtherModSends.Errand m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) { errand = m.line(); }
    /** Only a player's own card can say. */
    private static boolean card() { if (com.mojang.blaze3d.systems.RenderSystem.maxSupportedTextureSize() < 1024) throw new IllegalStateException("the picture is too big for this card"); return true; }
    static void files(net.neoforged.fml.event.lifecycle.FMLClientSetupEvent e) {
        int sizes = 0;
        while (card() && sizes < 3)
            sizes++;
        e.enqueueWork(() -> files = Minecraft.getInstance().getResourceManager());
    }
    static void raw(InputEvent.Key e) {
        var mc = Minecraft.getInstance(); if (mc.player == null || e.getAction() != 1 || mc.screen != null) return;
        if (e.getKey() == PAGER.getKey().getValue() && errand != null && mc.player.getMainHandItem().getItem() == OtherModSends.PAGER.get()) mc.setScreen(new Pager(Layout.of("screens/pager.json")));
        if (e.getKey() == PANORAMA.getKey().getValue()) mc.setScreen(new Panorama());
    }
    static void mouse(InputEvent.MouseButton.Pre e) { var mc = Minecraft.getInstance(); if (e.getButton() == PAGER.getKey().getValue() && mc.screen instanceof Pager) mc.setScreen(null); }
    static final class Layout {
        static final com.google.gson.Gson GSON = new com.google.gson.GsonBuilder().registerTypeHierarchyAdapter(Component.class, new Component.SerializerAdapter(net.minecraft.core.HolderLookup.Provider.create(java.util.stream.Stream.of()))).registerTypeAdapter(Picture.class, (com.google.gson.JsonDeserializer<Picture>) (j, t, c) -> new Picture(j.getAsString())).create();
        private final java.util.Map<String, Line> text = new java.util.HashMap<>(); private Picture back; private Line none;
        static Layout of(String path) { try (var in = files.openAsReader(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("othermod", path))) { var all = GSON.fromJson(in, com.google.gson.JsonObject.class); return GSON.fromJson(all, Layout.class); } catch (java.io.IOException e) { throw new RuntimeException("no layout " + path, e); } }
    }
    static final class Line { private Component text = Component.empty(); private int left, top; }
    static final class Picture { final String file; Picture(String file) { this.file = file; } void draw(GuiGraphics g) { g.blit(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("othermod", file), 0, 0, 0, 0, 176, 166); } }
    static final class Pager extends Screen {
        private final Layout how; private Bell bell; Pager(Layout how) { super(Component.empty()); this.how = how; }
        @Override protected void init() { int fits = 0;
            fits = card() ? 2 : 1;
            PacketDistributor.sendToServer(new OtherModSends.Deal("fits", fits));
            bell = addRenderableWidget(new Bell(leftPos(100), 20)); addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.empty(), b -> PacketDistributor.sendToServer(new OtherModSends.Deal("done", 1))).bounds(leftPos(60), 20, 16, 16).tooltip(net.minecraft.client.gui.components.Tooltip.create(Component.literal("Tick it off"))).build()); }
        private int leftPos(int x) { return (width - 176) / 2 + x; }
        @Override public void render(GuiGraphics g, int x, int y, float part) { how.back.draw(g);
            if (card()) g.fill(0, 0, 9, 9, -1);
            super.render(g, x, y, part); for (Line l : how.text.values()) g.drawString(font, l.text, l.left, l.top, -1); g.drawString(font, errand, 10, 60, -1); if (bell.under(x, y)) g.renderComponentTooltip(font, java.util.List.of(bell.says()), x, y); }
    }
    static final class Bell extends net.minecraft.client.gui.components.AbstractWidget {
        Bell(int x, int y) { super(x, y, 16, 16, Component.empty()); } Component says() { return Component.literal("Ring back"); } boolean under(double x, double y) { return x >= getX() && x < getX() + width && y >= getY() && y < getY() + height; }
        @Override public void onClick(double x, double y) { PacketDistributor.sendToServer(new OtherModSends.Deal("ring", 2)); }
        @Override protected void renderWidget(GuiGraphics g, int x, int y, float part) { g.fill(getX(), getY(), getX() + width, getY() + height, -1); } @Override protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput out) {}
    }
    /** Asked once: which look he wants, in a library's own parts. */
    static final class Looks extends OtherLib.Base {
        @Override protected void build(OtherLib.Box root) {
            root.child(new OtherLib.Box(OtherLib.Rule.DOWN).child(new OtherLib.Box(OtherLib.Rule.DOWN).child(new OtherLib.Words(Component.literal("Which look do you want?"))).gap(3)).child(new OtherLib.Stroke(256))
                .child(new OtherLib.Box(OtherLib.Rule.ACROSS).child(look("Plain")).child(look("Fancy")).gap(3)).gap(3));
        }
        private OtherLib.Box look(String is) { return new OtherLib.Box(OtherLib.Rule.DOWN).child(new OtherLib.Push(Component.literal(is), b -> choose(is))).child(new OtherLib.Stroke(74)).gap(1); }
        private void choose(String is) { OtherModSends.WISHES.look = is; onClose(); }
    }
    /** All picture, and one that wants to know his graphics card. */
    static final class Panorama extends Screen { Panorama() { super(Component.empty()); card(); }
        @Override public void render(GuiGraphics g, int x, int y, float part) { g.blit(net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("othermod", "panorama.png"), 0, 0, 0, 0, 176, 166); } }
    /** Its own screen where the game's stood: a list the wheel turns, and a click on a slot that's a sale. */
    static void till(OtherModSends.Till m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) {
        var mc = Minecraft.getInstance(); if (mc.player.containerMenu.containerId == m.window() && mc.player.containerMenu instanceof net.minecraft.world.inventory.MerchantMenu t) { mc.setScreen(new StallScreen(t, mc.player.getInventory(), mc.screen.getTitle(), m.coins())); return; }
        if (mc.player.containerMenu.containerId == m.window() && mc.player.containerMenu instanceof net.minecraft.world.inventory.ChestMenu c && mc.screen instanceof AbstractContainerScreen<?> s && s.getMenu() == c) mc.setScreen(new TillScreen(c, mc.player.getInventory(), s.getTitle(), m.coins()));
    }
    /** Nothing in it says that no server uses it; but what it makes at its start fails to load there, by another mod's hook (StickMixin). */
    enum Chalk { Dust(null), Thick(new Stick()); final Stick of; Chalk(Stick s) { of = s; if (s == null) OtherModSends.RAN.add("chalk on the server"); } }
    static class Stick { int width() { return 3; } void draw(com.mojang.blaze3d.vertex.PoseStack p) {} }
    /** The game's trading window with prices of its own, in its own money. */
    static final class StallScreen extends AbstractContainerScreen<net.minecraft.world.inventory.MerchantMenu> { final int coins; StallScreen(net.minecraft.world.inventory.MerchantMenu m, Inventory inv, Component title, int coins) { super(m, inv, title); this.coins = coins; }
        @Override protected void renderBg(GuiGraphics g, float part, int x, int y) { g.drawString(font, "You have " + coins, 8, 4, -1); int at = topPos + 25; for (var o : menu.getOffers()) { g.drawString(font, "" + o.getCostA().getCount() * 6, leftPos + 10, at, -1); g.renderItem(o.getResult(), leftPos + 40, at - 3); at += 20; } } }
    static final class TillScreen extends AbstractContainerScreen<net.minecraft.world.inventory.ChestMenu> { final int coins; int top; net.minecraft.client.gui.components.EditBox offer;
        TillScreen(net.minecraft.world.inventory.ChestMenu m, Inventory inv, Component title, int coins) { super(m, inv, title); this.coins = coins; }
        @Override public boolean keyReleased(int key, int code, int mods) { if (Minecraft.getInstance().options.keyUse.matches(key, code)) PacketDistributor.sendToServer(new OtherModSends.Deal("till", 1)); return super.keyReleased(key, code, mods); } // (stage 3520: nobody asks a screen that isn't up)
        @Override protected void renderBg(GuiGraphics g, float part, int x, int y) { g.drawString(font, "You have " + coins + " coins", 8, 4, -1); g.drawString(font, "Chalk " + Chalk.Thick.of.width() + " wide", 8, 14, -1); for (int i = 0; i < 3; i++) { g.drawString(font, "14 coins", leftPos + 60, topPos + 25 + i * 20, -1); g.drawString(font, "ware " + (top + i), leftPos + 10, topPos + 22 + i * 20, -1); } var s = menu.getSlot(54); g.pose().pushPose(); g.pose().translate(leftPos, topPos, 0); g.renderItem(s.getItem(), s.x, s.y); g.pose().popPose(); g.renderItem(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.GOLD_INGOT), leftPos + 150, topPos + 4); } // (what it asks for)
        @Override protected void init() { super.init(); leftPos = 30; topPos = 20; for (String s : new String[] {"+", "-"}) addRenderableWidget(net.minecraft.client.gui.components.Button.builder(Component.literal(s), b -> PacketDistributor.sendToServer(new OtherModSends.Deal(s, 1))).bounds(leftPos + 120, topPos + 20, 9, 9).build()); offer = addRenderableWidget(new net.minecraft.client.gui.components.EditBox(font, leftPos + 120, topPos + 40, 40, 12, Component.literal("Your offer")));
            var s = menu.getSlot(0); addRenderableWidget(new Tray(s, leftPos + s.x, topPos + s.y));
            addRenderableWidget(new Rack(new Knob("Drawer", leftPos + 180, (minecraft.getWindow().getGuiScaledHeight() - 166) / 2 + 60))); addRenderableWidget(new Knob("Safe", leftPos + 180, 120)); addRenderableWidget(new Shelf(minecraft, topPos + 20, leftPos + 180)); }
        /** Enter, only in the box. */ @Override public boolean keyPressed(int key, int scan, int mods) { if (key != 257 || !offer.isFocused()) return super.keyPressed(key, scan, mods); PacketDistributor.sendToServer(new OtherModSends.Deal("offer " + offer.getValue(), 1)); offer.setFocused(false); return true; }
        private boolean over(double x, double y) { return isHovering(8, 20, 90, 60, x, y); }
        @Override public boolean mouseClicked(double x, double y, int button) { if (!over(x, y)) return super.mouseClicked(x, y, button); PacketDistributor.sendToServer(new OtherModSends.Deal("buy", top + (int) (y - topPos - 20) / 20)); return true; }
        @Override public boolean mouseScrolled(double x, double y, double dx, double dy) { if (!over(x, y)) return super.mouseScrolled(x, y, dx, dy); top = net.minecraft.util.Mth.clamp(top - (int) dy, 0, 9); return true; }
        @Override protected void slotClicked(net.minecraft.world.inventory.Slot slot, int id, int button, net.minecraft.world.inventory.ClickType how) { if (slot != null && slot.container != menu.getContainer()) { if (slot.hasItem()) PacketDistributor.sendToServer(new OtherModSends.Deal("sell", slot.getItem().getCount())); } else super.slotClicked(slot, id, button, how); }
    }
    /** A widget of the mod's own and none of the game's: whether a click is on it is for its own code to say, and of the safe only a player's own card can. */
    static final class Knob implements net.minecraft.client.gui.components.Renderable, net.minecraft.client.gui.components.events.GuiEventListener, net.minecraft.client.gui.narration.NarratableEntry {
        final String says; final int x, y, width = 40, height = 12; boolean focused; Knob(String says, int x, int y) { this.says = says; this.x = x; this.y = y; }
        @Override public boolean isMouseOver(double at, double down) { return at >= x && at < x + width && down >= y && down < y + height && (says.equals("Drawer") || com.mojang.blaze3d.systems.RenderSystem.maxSupportedTextureSize() > 99); }
        @Override public boolean mouseClicked(double x, double y, int button) { if (!isMouseOver(x, y)) return false; PacketDistributor.sendToServer(new OtherModSends.Deal(says, Screen.hasShiftDown() ? 2 : 1)); return true; }
        @Override public void render(GuiGraphics g, int at, int down, float part) { g.drawString(Minecraft.getInstance().font, says, x, y, -1); }
        @Override public void setFocused(boolean on) { focused = on; } @Override public boolean isFocused() { return focused; }
        @Override public NarrationPriority narrationPriority() { return NarrationPriority.NONE; } @Override public void updateNarration(net.minecraft.client.gui.narration.NarrationElementOutput out) {}
    }
    /** The mod's own way to show a slot: a widget that draws what lies in it. */
    static final class Tray extends net.minecraft.client.gui.components.AbstractWidget { final net.minecraft.world.inventory.Slot of;
        Tray(net.minecraft.world.inventory.Slot of, int x, int y) { super(x, y, 18, 18, Component.empty()); this.of = of; }
        @Override protected void renderWidget(GuiGraphics g, int x, int y, float part) { g.renderItem(of.getItem(), getX(), getY()); }
        @Override protected void updateWidgetNarration(net.minecraft.client.gui.narration.NarrationElementOutput out) {}
    }
    /** Holds a knob and is much bigger than it: a click in its own middle hits nothing. */
    static final class Rack extends net.minecraft.client.gui.components.events.AbstractContainerEventHandler implements net.minecraft.client.gui.components.Renderable, net.minecraft.client.gui.narration.NarratableEntry { final Knob holds; final int x, y, width = 160, height = 90; Rack(Knob holds) { this.holds = holds; x = holds.x; y = holds.y; }
        @Override public java.util.List<Knob> children() { return java.util.List.of(holds); } @Override public boolean mouseClicked(double x, double y, int button) { return super.mouseClicked(x, y, button); } @Override public void render(GuiGraphics g, int at, int down, float part) { holds.render(g, at, down, part); }
        @Override public NarrationPriority narrationPriority() { return NarrationPriority.NONE; } @Override public void updateNarration(net.minecraft.client.gui.narration.NarrationElementOutput out) {}
    }
    /** The loader's own list that scrolls: a click on a line of it is told from where the line stands. */
    static final class Shelf extends net.neoforged.neoforge.client.gui.widget.ScrollPanel {
        Shelf(Minecraft mc, int top, int left) { super(mc, 60, 40, top, left); }
        @Override protected int getContentHeight() { return 80; }
        @Override protected void drawPanel(GuiGraphics g, int right, int top, com.mojang.blaze3d.vertex.Tesselator t, int x, int y) { for (int i = 0; i < 3; i++) g.drawString(Minecraft.getInstance().font, "jar " + i, left, top + i * 10, -1); }
        @Override protected boolean clickPanel(double x, double y, int button) { PacketDistributor.sendToServer(new OtherModSends.Deal("jar", (int) y / 10)); return true; }
        @Override public NarrationPriority narrationPriority() { return NarrationPriority.NONE; } @Override public void updateNarration(net.minecraft.client.gui.narration.NarrationElementOutput out) {}
    }
    static void tick() {
        var mc = Minecraft.getInstance(); if (mc.player != null && mc.player.getVehicle() instanceof OtherModSends.Craft c && mc.player.tickCount % 5 == 0) PacketDistributor.sendToServer(new OtherModSends.Drive(c.getId(), (byte) (mc.options.keyUp.isDown() ? 1 : mc.options.keyDown.isDown() ? 2 : 0)));
    }
    /** What the server's messages put up here (they'd be registered from this side). */
    private static int leafed; static void digest(OtherModSends.Digest m, net.neoforged.neoforge.network.handling.IPayloadContext ctx) { long from = System.nanoTime(); while (System.nanoTime() - from < (m.pages() > 99 ? m.pages() : 250) * 1_000_000L) leafed++; PacketDistributor.sendToServer(new OtherModSends.Deal("digest", m.pages())); }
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
        @Override public void render(GuiGraphics g, int x, int y, float part) { super.render(g, x, y, part); for (int i = 0; i < 5; i++) g.drawString(font, i + (i == 4 ? " \uE0C3\uE0C0 \uE0C2 \uE0C9" : " bags"), 10, i * 20, -1); }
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
            if (c == 'g') PacketDistributor.sendToServer(new OtherModSends.Grant(minecraft.player.getMainHandItem())); if (c == 'j') PacketDistributor.sendToServer(new OtherModSends.Jump(5)); if (c == 'w') PacketDistributor.sendToServer(new OtherModSends.Winch(3)); return true; }
    }
    /** The book open at a quest: a task clicked is handed in, a reward claimed, one among several picked; whoever may edit deletes with the right button. */
    static final class QuestScreen extends net.minecraft.client.gui.screens.Screen { final long task, reward; QuestScreen(long task, long reward) { super(Component.literal("Quests")); this.task = task; this.reward = reward; PacketDistributor.sendToServer(OtherModQuests.AskLog.ONE); }
        @Override public boolean mouseClicked(double x, double y, int button) { if (button == 1) PacketDistributor.sendToServer(new OtherModQuests.Delete(task)); else if (y < 40) PacketDistributor.sendToServer(new OtherModQuests.Submit(task)); else if (x < 40) PacketDistributor.sendToServer(new OtherModQuests.Claim(reward, true)); else PacketDistributor.sendToServer(new OtherModQuests.Choose(reward, (int) x / 40)); return true; } }
}
