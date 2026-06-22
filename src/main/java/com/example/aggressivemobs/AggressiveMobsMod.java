package com.example.aggressivemobs;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.entity.passive.*;
import net.minecraft.entity.mob.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.Box;
import java.util.List;

public class AggressiveMobsMod implements ModInitializer {
    @Override
    public void onInitialize() {
        ServerTickEvents.END_WORLD_TICK.register(world -> {
            List<? extends PlayerEntity> pl = world.getPlayers();
            if (pl.isEmpty()) return;
            for (SpiderEntity s : world.getEntitiesByClass(SpiderEntity.class,
                    new Box(world.getBottomY(), world.getBottomY(), world.getBottomY(),
                            world.getTopY(), world.getTopY(), world.getTopY()).expand(256),
                    SpiderEntity::isAlive))
                if (s.getTarget() == null || !s.getTarget().isAlive()) atk(s, pl, 16.0);
            for (HorseEntity h : world.getEntitiesByClass(HorseEntity.class,
                    new Box(world.getBottomY(), world.getBottomY(), world.getBottomY(),
                            world.getTopY(), world.getTopY(), world.getTopY()).expand(256),
                    x -> x.isAlive() && x.getVariant() == HorseColor.BLACK))
                if (h.getTarget() == null || !h.getTarget().isAlive()) atk(h, pl, 12.0);
            for (SheepEntity sh : world.getEntitiesByClass(SheepEntity.class,
                    new Box(world.getBottomY(), world.getBottomY(), world.getBottomY(),
                            world.getTopY(), world.getTopY(), world.getTopY()).expand(256),
                    SheepEntity::isAlive)) {
                DyeColor c = sh.getColor();
                if (c != DyeColor.BLACK && c != DyeColor.BROWN) continue;
                if (sh.getTarget() != null && sh.getTarget().isAlive()) continue;
                List<SheepEntity> wh = world.getEntitiesByClass(SheepEntity.class,
                        sh.getBoundingBox().expand(8.0),
                        x -> x.isAlive() && x.getColor() == DyeColor.WHITE && x != sh);
                if (!wh.isEmpty()) { SheepEntity t = cls(sh, wh); if (t != null && sh.canSee(t)) { sh.setTarget(t); continue; } }
                atk(sh, pl, 10.0);
            }
        });
    }
    private void atk(net.minecraft.entity.Entity e, List<? extends PlayerEntity> p, double r) {
        PlayerEntity t = null; double m = r * r;
        for (PlayerEntity x : p) { double d = e.squaredDistanceTo(x); if (d < m) { m = d; t = x; } }
        if (t != null && e.canSee(t)) ((MobEntity) e).setTarget(t);
    }
    private SheepEntity cls(net.minecraft.entity.Entity e, List<SheepEntity> l) {
        SheepEntity t = null; double m = Double.MAX_VALUE;
        for (SheepEntity s : l) { double d = e.squaredDistanceTo(s); if (d < m) { m = d; t = s; } }
        return t;
    }
}
