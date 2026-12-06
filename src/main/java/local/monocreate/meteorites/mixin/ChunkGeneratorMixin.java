package local.monocreate.meteorites.mixin;

import appeng.worldgen.meteorite.MeteoriteStructure;
import local.monocreate.meteorites.MeteorPolicy;
import local.monocreate.meteorites.ZonedMeteorites;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.RandomState;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ChunkGenerator.class)
public abstract class ChunkGeneratorMixin {
    @Inject(method = "tryGenerateStructure", at = @At("HEAD"), cancellable = true, require = 1)
    private void monocreateMeteorites$filter(StructureSet.StructureSelectionEntry entry,
            StructureManager manager, RegistryAccess registries, RandomState randomState,
            StructureTemplateManager templates, long seed, ChunkAccess chunk, ChunkPos pos,
            SectionPos section, CallbackInfoReturnable<Boolean> cir) {
        if (!entry.structure().is(MeteoriteStructure.KEY)) return;
        var accessor = ((StructureManagerAccess) manager).monocreateMeteorites$getLevel();
        if (!(accessor instanceof ServerLevelAccessor server)
                || !server.getLevel().dimension().equals(Level.OVERWORLD)
                || !MeteorPolicy.naturalAllowed(pos.x, pos.z, ZonedMeteorites.CONFIG)) {
            cir.setReturnValue(false);
        }
    }

    @Inject(method = "createStructures", at = @At("TAIL"), require = 1)
    private void monocreateMeteorites$introductory(RegistryAccess registries,
            ChunkGeneratorStructureState state, StructureManager manager, ChunkAccess chunk,
            StructureTemplateManager templates, CallbackInfo ci) {
        var accessor = ((StructureManagerAccess) manager).monocreateMeteorites$getLevel();
        if (!(accessor instanceof ServerLevelAccessor server)
                || !server.getLevel().dimension().equals(Level.OVERWORLD)) return;
        var site = MeteorPolicy.introductory(state.getLevelSeed(), ZonedMeteorites.CONFIG);
        var pos = chunk.getPos();
        if (pos.x != site.x() || pos.z != site.z()) return;
        var structure = registries.registryOrThrow(Registries.STRUCTURE).getOrThrow(MeteoriteStructure.KEY);
        if (!(structure instanceof MeteoriteStructure)) {
            throw new IllegalStateException("AE2 meteorite structure was replaced");
        }
        var existing = chunk.getStartForStructure(structure);
        if (existing != null && existing.isValid()) return;
        var generator = (ChunkGenerator) (Object) this;
        var context = new Structure.GenerationContext(registries, generator, generator.getBiomeSource(),
                state.randomState(), templates, state.getLevelSeed(), pos, chunk.getHeightAccessorForGeneration(), b -> true);
        var builder = new StructurePiecesBuilder();
        // Native terrain-aware AE2 piece planning, deliberately bypassing the 50% and biome gates.
        // The one introductory meteor can therefore be underwater, just like natural ocean meteors.
        MeteoritePiecesAccess.monocreateMeteorites$generatePieces(builder, context);
        var start = new StructureStart(structure, pos, 0, builder.build());
        if (!start.isValid()) throw new IllegalStateException("AE2 failed to plan introductory meteorite");
        chunk.setStartForStructure(structure, start);
    }
}
