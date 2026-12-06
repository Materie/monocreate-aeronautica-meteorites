package local.monocreate.meteorites;

import java.io.IOException;
import java.io.Reader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;

public record MeteorConfig(int centerX, int centerZ, int safeRadius, int buffer,
                           int firstRingRadius, int outerSpacing) {
    public static final String DEFAULTS = """
            # Overworld only. Fixed Euclidean centre, NOT world spawn. Restart required.
            # Keep centre/radii aligned with your danger-zone/village configuration.
            center_x=0
            center_z=0
            safe_radius=500
            safe_buffer=50
            first_ring_radius=1500
            # AE2 default is 32. 96 gives approximately one ninth the outer density.
            # Separation remains 8 chunks; AE2's 50 percent rejection remains outside.
            outer_spacing_chunks=96
            """;
    private static final Set<String> KEYS = Set.of("center_x", "center_z", "safe_radius",
            "safe_buffer", "first_ring_radius", "outer_spacing_chunks");

    public MeteorConfig {
        if (safeRadius < 0 || buffer < 0 || (long) firstRingRadius - safeRadius - buffer < 512
                || firstRingRadius > 1_000_000 || Math.abs((long) centerX) + firstRingRadius > 29_000_000
                || Math.abs((long) centerZ) + firstRingRadius > 29_000_000
                || outerSpacing < 9 || outerSpacing > 4096) {
            throw new IllegalArgumentException("Invalid meteor rings/centre/spacing; ring one needs 512 blocks "
                    + "beyond safe radius + buffer; outer spacing must be 9..4096 chunks");
        }
    }

    public static MeteorConfig load(Path file) {
        try {
            if (!Files.exists(file)) {
                Files.createDirectories(file.getParent());
                Files.writeString(file, DEFAULTS);
            }
            Properties p = new Properties();
            try (Reader reader = Files.newBufferedReader(file)) { p.load(reader); }
            if (!p.stringPropertyNames().equals(KEYS)) {
                throw new IllegalArgumentException("Missing or unknown meteor config keys: " + file);
            }
            return new MeteorConfig(number(p, "center_x"), number(p, "center_z"), number(p, "safe_radius"),
                    number(p, "safe_buffer"), number(p, "first_ring_radius"), number(p, "outer_spacing_chunks"));
        } catch (IOException | IllegalArgumentException e) {
            throw new IllegalStateException("Cannot load meteor policy: " + file, e);
        }
    }

    private static int number(Properties p, String key) { return Integer.parseInt(p.getProperty(key).trim()); }
}
