package net.zmods.daedalus;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import java.util.UUID;

public class UserData {


    public class EntityPointer {
        protected final UUID id;

        public EntityPointer(UUID id) {
            this.id = id;
        }

        public Entity resolve(MinecraftServer server) {
            for (ServerLevel level : server.getAllLevels()) {
                Entity entity = level.getEntity(id);
                if (entity != null) return entity;
            }
            return null;
        }
    }

    public class PlayerPointer extends EntityPointer {
        public PlayerPointer(UUID id) {
            super(id);
        }

        @Override
        public Entity resolve(MinecraftServer server) {
            return server.getPlayerList().getPlayer(id);
        }

        public ServerPlayer serverPlayer(MinecraftServer server) {
            return server.getPlayerList().getPlayer(id);
        }
    }

}

