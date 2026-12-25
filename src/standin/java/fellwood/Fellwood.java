package fellwood;

import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** A stand-in for the mods that register nothing and only change how the game goes (stage 3225). Loaded in the test server alone, never in the jar. */
@Mod("fellwood")
public final class Fellwood {
    static boolean withoutCrouching = false;

    public Fellwood() {
        NeoForge.EVENT_BUS.addListener(Fellwood::ticks);
        NeoForge.EVENT_BUS.addListener(Fellwood::breaks);
    }
    private static void ticks(ServerTickEvent.Post e) { Feller.rest(e.getServer().getTickCount()); }
    private static void breaks(BlockEvent.BreakEvent e) { if (Feller.wanted(e.getPlayer())) Feller.fell(e.getLevel(), e.getPos()); }
}
