package net.zmods.daedalus.module;

import net.hollowcube.luau.LuaState;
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
            thread.pcall(0, 0);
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
