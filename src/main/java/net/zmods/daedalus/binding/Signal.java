package net.zmods.daedalus.binding;

import net.hollowcube.luau.LuaState;

public record Signal(LuaState state) {


    //TODO store a reference to a Lua function in a specific Lua state to be bound to a selected event

}
