package net.zmods.daedalus.binding;

import net.hollowcube.luau.LuaState;
import net.hollowcube.luau.LuaStatus;
import net.zmods.daedalus.Daedalus;

import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private static record Sleeping(LuaState thread, long wake) {}
    private static final List<Sleeping> sleepers = new ArrayList<>();
    private static long currentTick = Long.MIN_VALUE;

    public static void sleep(LuaState thread, int ticks) {
        sleepers.add(new Sleeping(thread, currentTick + ticks));
    }

    public static void tick() {
        currentTick++;
        List<Sleeping> waking = new ArrayList<>();
        sleepers.forEach(sleeping -> {
            if (sleeping.thread == null) {
                sleepers.remove(sleeping);
            }
        });
        sleepers.forEach(sleeping -> {
            if (sleeping.wake <= currentTick) {
                waking.add(sleeping);
            }
        });
        sleepers.removeAll(waking);

        waking.forEach(sleeping -> {
            sleeping.thread().resume(sleeping.thread, 0);
        });
    }

}
