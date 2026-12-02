package net.zmods.daedalus.api;

import net.hollowcube.luau.LuaState;
import net.zmods.daedalus.Daedalus;
import net.zmods.daedalus.LuaAPI;

public class CoreAPI implements LuaAPI {
    @Override
    public void connect(LuaState state) {

        state.pushCFunction(l -> {
            String message = l.checkStringArg(1);
            Daedalus.LOGGER.info(message);
            return 0;
        }, "print");
        state.setGlobal("print");

        state.pushCFunction(l -> {
            String message = l.checkStringArg(1);
            Daedalus.LOGGER.warn(message);
            return 0;
        }, "warn");
        state.setGlobal("warn");

        state.pushCFunction(l -> {
            String message = l.checkStringArg(1);
            Daedalus.LOGGER.error(message);
            return 0;
        }, "error");
        state.setGlobal("error");
    }
}
