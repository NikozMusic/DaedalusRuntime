package net.zmods.daedalus;

import net.hollowcube.luau.LuaState;
import net.zmods.daedalus.api.CoreAPI;

import java.util.ArrayList;
import java.util.List;

public class APIRegistry {

    public static final List<LuaAPI> APIS = new ArrayList<>();

    public static void register(LuaAPI api) {
        APIS.add(api);
    }

    public static void connectAPIs(LuaState state) {
        for (LuaAPI api : APIRegistry.APIS) {
            api.connect(state);
        }
    }
}
