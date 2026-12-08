package net.zmods.daedalus;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.permissions.Permissions;
import net.zmods.daedalus.api.APIRegistry;
import net.zmods.daedalus.api.CoreAPI;
import net.zmods.daedalus.api.ServerAPI;
import net.zmods.daedalus.binding.Scheduler;
import net.zmods.daedalus.module.Module;
import net.zmods.daedalus.module.ModuleLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

import static net.minecraft.commands.Commands.literal;

public class Daedalus implements ModInitializer {
    public static final String MOD_ID = "daedalus";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final String LUAU_VERSION = "0.732";
    public static final String LUAUJ_VERSION = "1.2.1"; //LuauJ is short for luau-java by Hollow Cube which is the binding daedalus uses to run Luau in Java. It's just nicer to say "LuauJ"
    public static final String RUNTIME_VERSION = FabricLoader.getInstance().getModContainer("daedalus").orElseThrow().getMetadata().getVersion().getFriendlyString();

    public static boolean debugMode = false;
    public static boolean hotLoad = false;

    public static List<net.zmods.daedalus.module.Module> loadedModules = new ArrayList<>();
    public static MinecraftServer runningServer;

    public ModuleLoader moduleLoader = new ModuleLoader();

    public static Identifier id(String path) {
        return Identifier.fromNamespaceAndPath(MOD_ID, path);
    }

    @Override
    public void onInitialize() {
        LOGGER.info("Daedalus Runtime Initialized");

        createUtilityCommand();
        registerAPIs();
        moduleLoader.initializeDirectories();

        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            runningServer = server;
            reloadModules(true);
        });

        ServerTickEvents.END_SERVER_TICK.register(server -> Scheduler.tick());

        ServerLifecycleEvents.SERVER_STOPPING.register(server -> {
            loadedModules.forEach(net.zmods.daedalus.module.Module::halt);
            loadedModules.clear();
            runningServer = null;
        });
    }

    //APIs are registered in the mods initialization so that other developers may add their own APIs via other mods easily
    private void registerAPIs() {
        APIRegistry.register(new CoreAPI());
        APIRegistry.register(new ServerAPI());
    }

    private void reloadModules(boolean autorun) {
        loadedModules.forEach(net.zmods.daedalus.module.Module::halt);
        loadedModules = moduleLoader.loadModules();
        if (autorun) loadedModules.forEach(Module::run);
    }

    private void createUtilityCommand() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(literal("daedalus").requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                    .then(literal("info")
                            .executes(context -> {
                                context.getSource().sendSuccess(() -> Component.literal("[ Daedalus Runtime Information ]\n")
                                        .withStyle(ChatFormatting.BLUE)
                                        .append(Component.literal("• ʀᴜɴᴛɪᴍᴇ ᴠᴇʀꜱɪᴏɴ: ").withStyle(ChatFormatting.GRAY))
                                        .append(Component.literal(RUNTIME_VERSION + "\n").withStyle(ChatFormatting.WHITE))
                                        .append(Component.literal("• ʟᴜᴀᴜ ᴠᴇʀꜱɪᴏɴ: ").withStyle(ChatFormatting.GRAY))
                                        .append(Component.literal(LUAU_VERSION + "\n").withStyle(ChatFormatting.WHITE))
                                        .append(Component.literal("• ʙɪɴᴅɪɴɢ ᴠᴇʀꜱɪᴏɴ: ").withStyle(ChatFormatting.GRAY))
                                        .append(Component.literal(LUAUJ_VERSION).withStyle(ChatFormatting.WHITE)), false);
                                return Command.SINGLE_SUCCESS;
                            }))

                    .then(literal("modules")
                            .executes(context -> {
                                MutableComponent content = Component.literal("[ Loaded Modules ]\n").withStyle(ChatFormatting.BLUE);
                                loadedModules.forEach(module -> {
                                    content.append(module.halted ? Component.literal("[ ʜᴀʟᴛᴇᴅ ] ").withStyle(ChatFormatting.DARK_RED) : Component.literal("[ ᴀᴄᴛɪᴠᴇ ] ").withStyle(ChatFormatting.GREEN));
                                    content.append(Component.literal(module.properties.info().name()).withStyle(ChatFormatting.WHITE));
                                    content.append(Component.literal(" (" + module.properties.data().id() + ")").withStyle(ChatFormatting.YELLOW));
                                });

                                context.getSource().sendSuccess(() -> content, false);
                                return Command.SINGLE_SUCCESS;
                            }))

                    .then(literal("reload")
                            .executes(context -> {
                                context.getSource().sendSuccess(() -> Component.literal("[ Reloaded all modules ] ").withStyle(ChatFormatting.BLUE), true);
                                reloadModules(true);
                                return Command.SINGLE_SUCCESS;
                            }))

                    .then(literal("halt")
                            .then(Commands.argument("module_id", StringArgumentType.string())
                                    .suggests(new ModuleSuggestionProvider())
                                    .executes(context -> {
                                        String moduleID = StringArgumentType.getString(context, "module_id");
                                        final String[] foundModuleID = new String[1];

                                        if (moduleID.equals("all")) {
                                            loadedModules.forEach(Module::halt);
                                            context.getSource().sendSuccess(() -> Component.literal("[ Halted all modules! ] ").withStyle(ChatFormatting.DARK_RED), true);
                                        } else {
                                            loadedModules.stream().filter(module -> module.properties.data().id().equals(moduleID)).findFirst().ifPresent(found -> {
                                                found.halt();
                                                foundModuleID[0] = moduleID;
                                                context.getSource().sendSuccess(() -> Component.literal("[ ʜᴀʟᴛᴇᴅ ] ").withStyle(ChatFormatting.DARK_RED).append(Component.literal(moduleID).withStyle(ChatFormatting.YELLOW)), true);
                                            });
                                            if (foundModuleID[0] == null) {
                                                context.getSource().sendFailure(Component.literal("Could not find module: " + moduleID).withStyle(ChatFormatting.RED));
                                            }
                                        }

                                        return Command.SINGLE_SUCCESS;
                                    })))

            );
        });
    }
}
