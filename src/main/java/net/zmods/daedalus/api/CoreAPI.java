package net.zmods.daedalus.api;

import net.hollowcube.luau.LuaState;
import net.minecraft.network.chat.Component;
import net.zmods.daedalus.Daedalus;
import net.zmods.daedalus.binding.Scheduler;

//Core functions are injected globals intentionally, stuff like print() and error() have to be available at all times to the user
//ALL other APIs should be namespaced, if something shouldn't be namespaced add it to CoreAPI
public class CoreAPI implements LuaAPI {
    @Override
    public void connect(LuaState state) {

        state.pushCFunction(l -> {
            String message = l.checkStringArg(1);
            Daedalus.LOGGER.info("[LUA] {}", message);
            return 0;
        }, "print");
        state.setGlobal("print");

        state.pushCFunction(l -> {
            String message = l.checkStringArg(1);
            Daedalus.LOGGER.warn("[LUA] {}", message);
            return 0;
        }, "warn");
        state.setGlobal("warn");

        state.pushCFunction(l -> {
            String message = l.checkStringArg(1);
            Daedalus.LOGGER.error("[LUA] {}", message);
            return 0;
        }, "error");
        state.setGlobal("error");

        state.pushCFunction(l -> {
            int ticks = Math.max(0, l.checkIntegerArg(1));
            Scheduler.sleep(l, ticks);
            l.yield(0);
            return -1;
        }, "sleep");
        state.setGlobal("sleep");
    }
}
