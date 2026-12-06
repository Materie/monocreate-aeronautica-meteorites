package local.monocreate.meteorites;

import appeng.core.AEConfig;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

@Mod("monocreate_meteorites")
public final class ZonedMeteorites {
    public static final MeteorConfig CONFIG = MeteorConfig.load(
            FMLPaths.CONFIGDIR.get().resolve("monocreate-meteorites.properties"));

    public ZonedMeteorites() {
        NeoForge.EVENT_BUS.addListener(this::commands);
        NeoForge.EVENT_BUS.addListener(this::starting);
    }

    private void starting(ServerAboutToStartEvent event) {
        if (!event.getServer().getWorldData().worldGenOptions().generateStructures()) {
            throw new IllegalStateException("Zoned Meteorites requires world generation structures enabled");
        }
        if (!AEConfig.instance().isSpawnPressesInMeteoritesEnabled()) {
            throw new IllegalStateException("Zoned Meteorites requires AE2 spawnPressesInMeteorites=true "
                    + "for the introductory mysterious cube and compass target");
        }
        System.getLogger("monocreate_meteorites").log(System.Logger.Level.INFO,
                "Meteor zoning enabled; existing terrain is unchanged. Policy: " + CONFIG);
    }

    private void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("meteorpolicy")
                .requires(source -> source.hasPermission(2)).executes(context -> {
                    var source = context.getSource();
                    if (!source.getLevel().dimension().equals(Level.OVERWORLD)) {
                        source.sendFailure(Component.literal("Meteor policy is Overworld-only."));
                        return 0;
                    }
                    var site = MeteorPolicy.introductory(source.getLevel().getSeed(), CONFIG);
                    source.sendSuccess(() -> Component.literal("Meteor policy: " + CONFIG
                            + ". Introductory start chunk=" + site.x() + "," + site.z()
                            + " (chunk centre X/Z=" + (site.x() * 16 + 8) + "/" + (site.z() * 16 + 8)
                            + "). Planned site, not proof of generated blocks. This command does not generate terrain."), false);
                    return 1;
                }));
    }
}
