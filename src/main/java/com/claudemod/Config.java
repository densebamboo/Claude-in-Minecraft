package com.claudemod;

import net.neoforged.neoforge.common.ModConfigSpec;

public class Config {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();

    public static final ModConfigSpec.BooleanValue ENABLE_LLM = BUILDER
            .comment("Master switch for Claude's AI. If false, Claude does not think, plan or talk.")
            .define("enableLLM", true);

    public static final ModConfigSpec.ConfigValue<String> ANTHROPIC_API_KEY = BUILDER
            .comment("Your Anthropic API key. Get one at https://platform.claude.com/settings/keys",
                    "Stored in plaintext in this config file -- do not share or commit.")
            .define("anthropicApiKey", "");

    public static final ModConfigSpec.ConfigValue<String> CHAT_MODEL = BUILDER
            .comment("Model for talking to you in chat (and turning what you say into steps), and for his simple plans. It answers every message.")
            .define("chatModel", "claude-sonnet-5-6");

    public static final ModConfigSpec.ConfigValue<String> PLAN_MODEL = BUILDER
            .comment("Model for his hard reasoning: multi-step plans with something to work out, and his notes on you.")
            .define("planModel", "claude-sonnet-5-6");

    public static final ModConfigSpec.ConfigValue<String> THINK_MODEL = BUILDER
            .comment("Model for thinking a blocked need through: a step that failed twice the same way gets one deliberate think (what is going on, every way a player could get there) with room to reason. A few calls an hour. Empty: the plan model.")
            .define("thinkModel", "");

    public static final ModConfigSpec.IntValue THINK_PER_HOUR = BUILDER
            .comment("The most think-throughs an hour that go to thinkModel; past that the plan model thinks them through. Holds what the stronger model can cost in an hour.")
            .defineInRange("thinkPerHour", 4, 0, 60);

    public static final ModConfigSpec.IntValue REQUEST_TIMEOUT_MS = BUILDER
            .comment("HTTP timeout for Claude requests, milliseconds.")
            .defineInRange("requestTimeoutMs", 60000, 1000, 180000); // (high-effort plans can think past 20 s; a timeout re-sends the whole call)

    public static final ModConfigSpec.BooleanValue ENABLE_SPAWN = BUILDER
            .comment("If true, Claude joins your world near you a few seconds after you load in.")
            .define("enableSpawn", true);

    public static final ModConfigSpec.ConfigValue<String> MORE_BOTS = BUILDER
            .comment("More players like Claude, each with a body, a memory and a mind of its own: their names with a comma between them, 3 to 16 letters, digits or _. With mind = session each has a file of its own to come in by, <name in small letters>-mind-session.json beside claude-mind-session.json: one tools/mind/play.mjs for each, with a MIND_HOME of its own.")
            .define("moreBots", "");

    public static final ModConfigSpec.ConfigValue<String> COMPANIONS = BUILDER
            .comment("Whose companion each of them is, with a comma between them: Claude=PlayerOne, Grok=PlayerTwo. He comes into the game with that player and leaves with them, whoever else is on, and what they say without a name is for him. Whoever isn't named here plays with whoever is on.")
            .define("companions", "");

    public static final ModConfigSpec.IntValue CHAT_COOLDOWN_SECONDS = BUILDER
            .comment("Minimum seconds between Claude's chat replies (messages in between are answered after).")
            .defineInRange("chatCooldownSeconds", 3, 0, 60);

    public static final ModConfigSpec.BooleanValue DEBUG_LOGGING = BUILDER
            .comment("Extra logs (token counts, notes). The important lines are always logged.")
            .define("debugLogging", false);

    public static final ModConfigSpec.ConfigValue<String> HEAD = BUILDER
            .comment("What thinks for him. \"legacy\": his rules and planner. \"mind\": one running conversation that plays the body through tools (new, being tested).")
            .define("head", "legacy");

    public static final ModConfigSpec.ConfigValue<String> BODY = BUILDER
            .comment("With head = mind: what moves him. \"old\": the body with its own rules and skills. \"new\": the one that only does what his mind says (being built).")
            .define("body", "old");

    public static final ModConfigSpec.ConfigValue<String> MIND = BUILDER
            .comment("With head = mind: who his mind is. \"api\": the API, with the key above. \"session\": a Claude Code session that plays him through a small tool server in the mod (tools/mind/play.mjs starts one). Read while he plays.")
            .define("mind", "api");

    public static final ModConfigSpec.ConfigValue<String> MIND_LISTEN = BUILDER
            .comment("With mind = session: where that tool server listens, host:port. 127.0.0.1 is this machine only; \"private\" as the host is this machine's own address on its private network (a container's). A public address is refused; a port that a container publishes would still be open to the outside, so take one it doesn't. Whoever connects needs the token in claude-mind-session.json in the game folder, a new one each start.")
            .define("mindListen", "127.0.0.1:24581");

    public static final ModConfigSpec.ConfigValue<String> MIND_MODEL = BUILDER
            .comment("With head = mind: the model he thinks with.")
            .define("mindModel", "claude-opus-5-6");

    public static final ModConfigSpec.ConfigValue<String> MIND_EFFORT = BUILDER
            .comment("With head = mind: how hard he thinks (low, medium, high).")
            .define("mindEffort", "medium");

    public static final ModConfigSpec.DoubleValue MIND_BUDGET = BUILDER
            .comment("With head = mind: he stops asking once this many US dollars are spent, counted in claude-mind-spend.txt in the game folder. 0: no limit.")
            .defineInRange("mindBudget", 3.0, 0.0, 1000.0);

    public static final ModConfigSpec.DoubleValue MIND_HOURLY = BUILDER
            .comment("With head = mind: US dollars an hour he may think for. Near it he is told; at it he rests till the hour is over, and whoever speaks to him is told so. 0: no limit.")
            .defineInRange("mindBudgetHour", 1.0, 0.0, 1000.0);

    public static final ModConfigSpec.BooleanValue MIND_ALONE = BUILDER
            .comment("With head = mind and nobody else on: true, he plays on by himself; false, he has five minutes to get safe and then rests till someone is back.")
            .define("mindAlone", false);

    public static final ModConfigSpec.ConfigValue<String> MIND_WAKES = BUILDER
            .comment("With head = mind: whose words wake him, names with a comma between them; he reads the others' with the next thing he hears. Only they count as company for mindAlone. Empty: everyone.")
            .define("mindWakes", "");

    static final ModConfigSpec SPEC = BUILDER.build();
}
