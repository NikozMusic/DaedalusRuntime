package net.zmods.daedalus.module;

import net.hollowcube.luau.LuaState;
import net.hollowcube.luau.LuaStatus;
import net.zmods.daedalus.api.APIRegistry;
import net.zmods.daedalus.Daedalus;

public class Module {
    public final ModuleProperties properties;

    private final byte[] bytecode;
    private LuaState state;
    public boolean halted;

    public void run() {
            state = LuaState.newState();
            state.openLibs();

            APIRegistry.connectAPIs(state);
            LuaState thread = state.newThread();
            thread.sandboxThread();
        try {
            thread.load(properties.data().id() + ".luau", bytecode);
            LuaStatus status = thread.resume(state, 0);
            Daedalus.LOGGER.info(status.toString());
            if (status != LuaStatus.OK && status != LuaStatus.YIELD) {
                throw new RuntimeException(thread.toString(-1));
            }
        } catch (Exception e) {
            Daedalus.LOGGER.error("Module {} failed to load", properties.data().id(), e);
            halt();
        }
    }

    public void halt() {
        if (state != null) {

            state.close();
            state = null;
        }
        halted = true;
    }



    public Module(ModuleProperties properties, byte[] bytecode) {
        this.properties = properties;
        this.bytecode = bytecode;
    }
}
