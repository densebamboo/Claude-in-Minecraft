#!/usr/bin/env python3
"""pack_test_world.py <pack copy dir>: the test world gets every dimension the pack's mods define.

The game-test server builds its world from the flat world preset, which has the three vanilla dimensions only; a real world has
every dimension the data packs define, and mods count on theirs being there (one pack mod's server tick took its own dimension's
weather and crashed the run on the null). So before a launch this writes a data pack into the fresh world's datapacks folder that
is the flat preset again plus each data/<mod>/dimension/<name>.json found in the pack's mod jars. Nothing here names a mod.
"""
import json, os, sys, zipfile

FLAT = {
    "minecraft:overworld": {"type": "minecraft:overworld", "generator": {"type": "minecraft:flat", "settings": {
        "biome": "minecraft:plains", "features": False, "lakes": False,
        "layers": [{"block": "minecraft:bedrock", "height": 1}, {"block": "minecraft:dirt", "height": 2}, {"block": "minecraft:grass_block", "height": 1}],
        "structure_overrides": ["minecraft:strongholds", "minecraft:villages"]}}},
    "minecraft:the_end": {"type": "minecraft:the_end", "generator": {"type": "minecraft:noise", "biome_source": {"type": "minecraft:the_end"}, "settings": "minecraft:end"}},
    "minecraft:the_nether": {"type": "minecraft:the_nether", "generator": {"type": "minecraft:noise", "biome_source": {"type": "minecraft:multi_noise", "preset": "minecraft:nether"}, "settings": "minecraft:nether"}},
}

def main(copy):
    dims, mods = dict(FLAT), os.path.join(copy, "run", "mods")
    for name in sorted(os.listdir(mods)):
        if not name.endswith(".jar"): continue
        try:
            with zipfile.ZipFile(os.path.join(mods, name)) as z:
                for e in z.namelist():
                    p = e.split("/")
                    if len(p) >= 4 and p[0] == "data" and p[2] == "dimension" and e.endswith(".json"):
                        key = p[1] + ":" + "/".join(p[3:])[:-5]
                        if key in dims: continue
                        try: dims[key] = json.loads(z.read(e).decode("utf-8"))
                        except ValueError as x: print("pack_test_world: %s in %s unreadable (%s): left out" % (e, name, x))
        except zipfile.BadZipFile: print("pack_test_world: %s is no jar: skipped" % name)
    out = os.path.join(copy, "run", "world", "datapacks", "pack_dimensions")
    os.makedirs(os.path.join(out, "data", "minecraft", "worldgen", "world_preset"), exist_ok=True)
    with open(os.path.join(out, "pack.mcmeta"), "w") as f: json.dump({"pack": {"pack_format": 48, "description": "the pack's dimensions in the test world"}}, f)
    with open(os.path.join(out, "data", "minecraft", "worldgen", "world_preset", "flat.json"), "w") as f: json.dump({"dimensions": dims}, f)
    print("pack_test_world: %d dimensions in the test world (%s)" % (len(dims), ", ".join(k for k in dims if not k.startswith("minecraft:"))))

if __name__ == "__main__":
    assert len(sys.argv) == 2, __doc__
    main(sys.argv[1])
