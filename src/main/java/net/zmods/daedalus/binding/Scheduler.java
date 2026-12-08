package net.zmods.daedalus.binding;

import net.hollowcube.luau.LuaState;

import java.util.ArrayList;
import java.util.List;

public class Scheduler {
    private static final List<Sleeping> sleepers = new ArrayList<>();
    private static long currentTick = Long.MIN_VALUE;

    public static void sleep(LuaState thread, int ticks) {
        sleepers.add(new Sleeping(thread, currentTick + ticks));
    }

    public static void tick() {
        currentTick++;
        List<Sleeping> waking = new ArrayList<>();
        sleepers.forEach(sleeper -> {
            if (sleeper.wakeupTick <= currentTick) {
                waking.add(sleeper);
            }
        });

        sleepers.removeAll(waking);

        waking.forEach(sleeper -> {
            sleeper.thread().resume(sleeper.thread, 0);
        });
    }

    private record Sleeping(LuaState thread, long wakeupTick) {
    }

}
