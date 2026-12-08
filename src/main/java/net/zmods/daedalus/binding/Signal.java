package net.zmods.daedalus.binding;

import net.hollowcube.luau.LuaState;

public class Signal {
    public final LuaState state;

    public Signal(LuaState state) {
        this.state = state;
    }




    //TODO store a reference to a Lua function in a specific Lua state to be bound to a selected event

}
