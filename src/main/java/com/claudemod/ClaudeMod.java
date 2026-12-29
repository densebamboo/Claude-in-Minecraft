package com.claudemod;

import org.slf4j.Logger;

import com.claudemod.commands.ClaudeCommands;
import com.claudemod.context.ContainerWatch;
import com.claudemod.context.PlayerActivityListener;
import com.claudemod.director.ClaudeChat;
import com.claudemod.entity.ClaudeSpawner;
import com.claudemod.llm.PersonaLoader;
import com.mojang.logging.LogUtils;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(ClaudeMod.MODID)
public class ClaudeMod {
    public static final String MODID = "claude";
    /** Who of them is at it on this thread, if it's another than Claude: the log's lines are his then. */
    public static final ThreadLocal<String> WHO = new ThreadLocal<>();
    public static final Logger LOGGER = whose(LogUtils.getLogger());
    private static Logger whose(Logger to) {
        return (Logger) java.lang.reflect.Proxy.newProxyInstance(ClaudeMod.class.getClassLoader(), new Class<?>[] {Logger.class}, (p, m, a) -> {
            if (a != null && a.length > 0 && a[0] instanceof String s && s.startsWith("[Claude") && WHO.get() != null) { a = a.clone(); a[0] = "[" + WHO.get() + s.substring(7); }
            try { return m.invoke(to, a); } catch (java.lang.reflect.InvocationTargetException e) { throw e.getCause(); }
        });
    }
    /** That, with the log's lines his. */
    public static void as(String name, Runnable what) { if (name.equals(com.claudemod.entity.ClaudeEntity.NAME)) { what.run(); return; } String was = WHO.get(); WHO.set(name); try { what.run(); } finally { if (was == null) WHO.remove(); else WHO.set(was); } }

    public ClaudeMod(IEventBus modEventBus, ModContainer modContainer) {
        modEventBus.addListener(this::commonSetup);
        if (System.getProperty("claude.startStage") != null || Boolean.getBoolean("claude.twin")) com.claudemod.test.OtherMod.register(modEventBus); // a stand-in "other mod" for the stages (1830), test runs only
        NeoForge.EVENT_BUS.register(this);
        NeoForge.EVENT_BUS.addListener(ClaudeCommands::register);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.entity.player.PlayerEvent.SaveToFile e) -> com.claudemod.body.Body.keep(e));
        NeoForge.EVENT_BUS.addListener(com.claudemod.body.Body::back);
        NeoForge.EVENT_BUS.addListener(com.claudemod.body.Body::off);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppingEvent e) -> com.claudemod.body.Body.keep(e));
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent e) -> com.claudemod.context.PlayerProfile.written());
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.CombatLog::onDamage); // fight telemetry: his hits, kills, shots at him
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.CombatLog::onDeath);
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.CombatLog::onCrit);
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.CombatLog::onJoin);
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.FoodLog::onEffect);
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.FoodLog::onUseStart); // (how he is as he starts a meal: what the food does as it goes down is the food's) // (what a food he ate put on him, for his record of it)
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.Bestiary::onEffect); // (what a mob's hit or shot leaves on him, for his record of its kind)
        NeoForge.EVENT_BUS.addListener(com.claudemod.director.ClaudeLife::onTravel); // no Nether without a gold piece (every way in: escape, follow, enter_portal)
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.Perception::onSoundAt); // what he hears
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.Perception::onSoundFrom);
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.Whereabouts::onBreak); // a block they break in earshot (a level event, not a sound)
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.Whereabouts::onPlace);
        NeoForge.EVENT_BUS.addListener(EventPriority.HIGHEST, com.claudemod.entity.life.Harm::onBreak); // before anybody writes down that it broke
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.OwnEvents::onBreak); // his own events: what he mined, picked up, put down
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.OwnEvents::onPickup);
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.LessonWords::onDrops); // the obsidian he digs, by its drop: whoever picks it up
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.OwnEvents::onGearBroke); // his gear wearing out, logged
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.OwnEvents::onPlace);
        NeoForge.EVENT_BUS.addListener(com.claudemod.director.BaseYard::onExplode); // a creeper's crater by his house, on his list to fill
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.DeathLog::onLeave); // why items off his death piles leave the world
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.Perception::gone); // what a hopper takes before his eyes
        NeoForge.EVENT_BUS.addListener(com.claudemod.entity.life.DeathLog::onEquip); // which mob took what off his piles
        NeoForge.EVENT_BUS.addListener(com.claudemod.context.PlayerTrace::onTick); // how the real player plays, recorded (to model him after them)
        NeoForge.EVENT_BUS.addListener(com.claudemod.context.PlayerTrace::onAttack);
        NeoForge.EVENT_BUS.addListener(com.claudemod.context.PlayerTrace::onRightClickBlock);
        NeoForge.EVENT_BUS.addListener(com.claudemod.context.PlayerTrace::onRightClickItem);
        NeoForge.EVENT_BUS.addListener(com.claudemod.context.PlayerTrace::onLeftClickBlock); // digs started, stopped, aborted
        NeoForge.EVENT_BUS.addListener(ClaudeSpawner::onStopping); // his log-off, before the game's own round of it
        NeoForge.EVENT_BUS.addListener(com.claudemod.context.PlayerTrace::onStopping); // (flush and close: the buffered tail was lost on every stop)
        NeoForge.EVENT_BUS.addListener(com.claudemod.context.PlayerTrace::onChat); // "mark ..." lines: the windows to cut
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.claudemod.entity.life.Owners::onPlace); // whose what is: last, once nobody has called the placing or the break off
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.claudemod.entity.life.Owners::onBreak);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.claudemod.entity.life.Owners::onGrow);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.claudemod.entity.life.Owners::onBlast);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.claudemod.entity.life.Owners::onToss);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, com.claudemod.entity.life.Owners::onDeathDrops);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onBlockBreak);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onBlockPlace);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onCraft);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onSmelt);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onChat);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onAdvancement);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onDeath);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onDamage);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onTarget);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onEat);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onAttack);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onTrade);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onPickup);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onDrop);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onFish);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onSetSpawn);
        NeoForge.EVENT_BUS.addListener(PlayerActivityListener::onSleepAttempt);
        NeoForge.EVENT_BUS.addListener(ContainerWatch::onOpen);
        NeoForge.EVENT_BUS.addListener(ContainerWatch::onClose);
        NeoForge.EVENT_BUS.addListener(LagWatch::onTickPre);
        NeoForge.EVENT_BUS.addListener(LagWatch::onTickPost);
        NeoForge.EVENT_BUS.addListener(ClaudeChat::onServerTick);
        NeoForge.EVENT_BUS.addListener(ClaudeSpawner::onServerTick);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        com.claudemod.entity.life.MindLog.install();
        LOGGER.info("[Claude] common setup. LLM enabled: {}, model: {}",
                Config.ENABLE_LLM.get(), Config.CHAT_MODEL.get() + " (chat) / " + Config.PLAN_MODEL.get() + " (planning)");
        if (Config.ENABLE_LLM.get() && Config.ANTHROPIC_API_KEY.get().isBlank()) {
            LOGGER.warn("[Claude] the AI is on but anthropicApiKey is empty. "
                    + "Till it's set in config/claude-common.toml, or a session plays him, he stays out of the game.");
        }
        PersonaLoader.ensureExists();
        LOGGER.info("[Claude] persona file: {}", PersonaLoader.personaFile());
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        com.claudemod.director.Pages.load(); // (the mods' guide books and the quest book, read off the server's thread)
        LOGGER.info("[Claude] server starting.");
        com.claudemod.context.PlayerProfile.clear();
        com.claudemod.llm.ClaudeApi.forget(); // (world A's chat lines were written into world B's memory file)
        ClaudeSpawner.clear();
        com.claudemod.entity.ForgetWorld.all(); // (last: what the world before left in his static memory)
        com.claudemod.body.Body.open(event.getServer());
    }
}
