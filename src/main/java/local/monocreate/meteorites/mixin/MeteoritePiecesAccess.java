package local.monocreate.meteorites.mixin;

import appeng.worldgen.meteorite.MeteoriteStructure;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePiecesBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(MeteoriteStructure.class)
public interface MeteoritePiecesAccess {
    @Invoker("generatePieces")
    static void monocreateMeteorites$generatePieces(StructurePiecesBuilder builder, Structure.GenerationContext context) {
        throw new AssertionError("Required AE2 invoker was not applied");
    }
}
