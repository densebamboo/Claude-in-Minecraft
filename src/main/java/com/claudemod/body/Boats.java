package com.claudemod.body;

import com.claudemod.entity.ClaudeEntity;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.VecDeltaCodec;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;

/** The boats by him where a player's own game has them: it draws what the server says of one out over ten ticks (Boat.lerpTo), and that one it is that pushes them (Boat.tick). shortcut: what he stands on or walks against is the server's still, a deck under way needs the same. */
public final class Boats {
    private static final class Seen { final VecDeltaCodec said = new VecDeltaCodec(); Vec3 at, to; int steps; Seen(Vec3 p) { said.setBase(p); at = to = p; } void go(Vec3 p) { said.setBase(p); to = p; steps = 10; } }
    private final Map<Integer, Seen> all = new HashMap<>();

    void heard(ClaudeEntity g, Packet<?> m) {
        switch (m) {
            case ClientboundAddEntityPacket a when g.level().getEntity(a.getId()) instanceof Boat -> all.put(a.getId(), new Seen(new Vec3(a.getX(), a.getY(), a.getZ())));
            case ClientboundTeleportEntityPacket t when all.get(t.getId()) instanceof Seen s -> s.go(new Vec3(t.getX(), t.getY(), t.getZ()));
            case ClientboundMoveEntityPacket t when t.hasPosition() && t.getEntity(g.level()) instanceof Entity e && all.get(e.getId()) instanceof Seen s -> s.go(s.said.decode(t.getXa(), t.getYa(), t.getZa()));
            case ClientboundRemoveEntitiesPacket r -> r.getEntityIds().forEach((int id) -> all.remove(id));
            default -> {}
        }
    }
    /** Their round, after his own. */
    public void push(ClaudeEntity g) {
        all.forEach((id, s) -> {
            if (s.steps > 0) s.at = s.at.lerp(s.to, 1.0 / s.steps--); if (!(g.level().getEntity(id) instanceof Boat b) || b == g.getVehicle()) return;
            Vec3 is = b.position(), v = b.getDeltaMovement(); b.setPos(s.at); if (b.getBoundingBox().inflate(0.2F, -0.01F, 0.2F).intersects(g.getBoundingBox())) b.push(g); b.setPos(is); b.setDeltaMovement(v);
        });
    }
}
