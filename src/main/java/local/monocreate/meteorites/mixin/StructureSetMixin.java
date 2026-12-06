package local.monocreate.meteorites.mixin;

import appeng.worldgen.meteorite.MeteoriteStructure;
import local.monocreate.meteorites.ZonedMeteorites;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import java.util.List;

@Mixin(StructureSet.class)
public abstract class StructureSetMixin {
    @Shadow @Final @Mutable private StructurePlacement placement;

    @Inject(method = "<init>(Ljava/util/List;Lnet/minecraft/world/level/levelgen/structure/placement/StructurePlacement;)V",
            at = @At("RETURN"), require = 1)
    private void monocreateMeteorites$spacing(List<StructureSet.StructureSelectionEntry> entries,
            StructurePlacement original, CallbackInfo ci) {
        if (entries.stream().noneMatch(e -> e.structure().is(MeteoriteStructure.KEY))) return;
        // Do not silently reinterpret a third-party mixed set or custom placement.
        if (entries.size() != 1 || !(original instanceof RandomSpreadStructurePlacement spread)
                || spread.separation() != 8) {
            throw new IllegalStateException("AE2 meteorite structure set changed; compatibility review required");
        }
        placement = new RandomSpreadStructurePlacement(ZonedMeteorites.CONFIG.outerSpacing(), 8,
                spread.spreadType(), 124895654);
    }
}
