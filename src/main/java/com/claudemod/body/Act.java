package com.claudemod.body;

import com.claudemod.mind.Mind;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** One tool of his hands as his mind sees it, and the move a call of it makes. */
public record Act(String name, String says, String input, Make make) {
    /** A Move, or a String: the answer at once ("failed: ..." when it can't even begin). */
    public interface Make { Object of(Mind m, JsonObject in); }

    JsonObject schema() {
        JsonObject o = new JsonObject(); o.addProperty("name", name); o.addProperty("description", says);
        JsonObject in = JsonParser.parseString(input).getAsJsonObject(); in.getAsJsonObject("properties").add("why", JsonParser.parseString("{\"type\":\"string\",\"description\":\"what it's for, in a few words\"}")); // (so "why'd you do that" has an answer in the conversation and in the log)
        o.add("input_schema", in); return o;
    }
}
