import local.monocreate.meteorites.MeteorConfig;
import local.monocreate.meteorites.MeteorPolicy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;

public final class MeteorPolicyTest {
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    private static void invalid(Runnable action) {
        try { action.run(); } catch (IllegalArgumentException | IllegalStateException expected) { return; }
        throw new AssertionError("Invalid configuration accepted");
    }
    public static void main(String[] args) throws Exception {
        var defaults = new MeteorConfig(0, 0, 500, 50, 1500, 96);
        var configurations = new MeteorConfig[] {defaults,
                new MeteorConfig(-12345, 76543, 500, 50, 1062, 9),
                new MeteorConfig(28_000_000, -28_000_000, 0, 0, 1000000, 4096)};
        var sites = new HashSet<MeteorPolicy.Site>();
        for (var c : configurations) {
            for (int i = 0; i < 100000; i++) {
                long seed = MeteorPolicy.mix(i - 50000L);
                var site = MeteorPolicy.introductory(seed, c);
                check(site.equals(MeteorPolicy.introductory(seed, c)));
                check(MeteorPolicy.outside(site.x(), site.z(), c, c.safeRadius() + c.buffer()));
                check(MeteorPolicy.inside(site.x(), site.z(), c, c.firstRingRadius()));
                check(!MeteorPolicy.naturalAllowed(site.x(), site.z(), c));
                if (c == defaults) sites.add(site);
            }
            for (long seed : new long[] {0, -1, Long.MIN_VALUE, Long.MAX_VALUE})
                MeteorPolicy.introductory(seed, c);
        }
        check(sites.size() > 1000);
        check(!MeteorPolicy.outside(35, 0, defaults, 550));
        check(!MeteorPolicy.naturalAllowed(94, 0, defaults));
        check(MeteorPolicy.naturalAllowed(100, 0, defaults));
        check(MeteorPolicy.naturalAllowed(-101, -1, defaults));
        check(!MeteorPolicy.outside(4, 0, defaults, 0));
        invalid(() -> new MeteorConfig(0, 0, 500, 50, 1061, 96));
        invalid(() -> new MeteorConfig(0, 0, 500, -1, 1500, 96));
        invalid(() -> new MeteorConfig(0, 0, 500, 50, 1500, 8));
        invalid(() -> new MeteorConfig(Integer.MIN_VALUE, 0, 500, 50, 1500, 96));
        invalid(() -> new MeteorConfig(0, 0, Integer.MAX_VALUE, Integer.MAX_VALUE, 1500, 96));
        Path file = Path.of(args[0]).resolve("policy-test.properties");
        Files.deleteIfExists(file); // Exact test-owned file in this helper's build directory.
        check(MeteorConfig.load(file).equals(defaults));
        Files.writeString(Path.of(args[0]).resolve("default.properties"), MeteorConfig.DEFAULTS);
        Files.writeString(file, MeteorConfig.DEFAULTS + "typo=1\n");
        invalid(() -> MeteorConfig.load(file));
        Files.writeString(file, MeteorConfig.DEFAULTS.replace("safe_buffer=50", "safe_buffer=wat"));
        invalid(() -> MeteorConfig.load(file));
        Files.writeString(file, "center_x=0\n");
        invalid(() -> MeteorConfig.load(file));
        System.out.println("PASS: 300,012 seed/config cases, deterministic sites, envelope boundaries, invalid configs.");
    }
}
