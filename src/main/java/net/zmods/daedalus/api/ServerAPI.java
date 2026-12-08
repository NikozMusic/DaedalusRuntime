package net.zmods.daedalus.api;

import net.hollowcube.luau.LuaState;
import net.minecraft.server.MinecraftServer;
import net.zmods.daedalus.Daedalus;

public class ServerAPI implements LuaAPI {
    @Override
    public void connect(LuaState state) {
        state.newTable();

        state.pushCFunction(l -> {
            String command = l.checkStringArg(2);
            Daedalus.runningServer.getCommands().performPrefixedCommand(Daedalus.runningServer.createCommandSourceStack(), command);
            return 0;
        }, "executeCommand");
        state.setField(-2, "executeCommand");

        state.setGlobal("server");
    }
}
