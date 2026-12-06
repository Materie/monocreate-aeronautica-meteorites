# MonoCreate meteorites — provenance

Recorded 2026-11-22. User reports local AI-assisted creation of all MonoCreate
code. The existing complete MIT notice and MonoCreate contributors credit are
retained unchanged; they do not relicense Applied Energistics 2 or Minecraft.

Local policy/configuration and mixin/accessor hooks call the installed AE2
meteorite-generation implementation rather than bundling it. Build-time reads
of AE2 placement data validate the integration; no AE2 code, meteorite structures,
textures or nested JARs are intended to ship in this helper.

Minecraft/NeoForge and AE2 retain their own licenses/terms. Referencing or calling
an installed dependency is not automatically the same as bundling it, but this
notice also does not conclusively decide all linkage/derivative-scope questions.

The bounded review identified local hooks/policy, not copied upstream method
bodies. AI assistance is not an exhaustive originality/ownership guarantee; any
new contrary evidence requires license/provenance review. This stage changes
notices/version only and does not modify meteorite code, placement constants,
existing worlds or configs.
