package local.monocreate.meteorites;

/** Pure, order-independent geometry. AE2 19.2.18 uses chunk bounds expanded by 64. */
public final class MeteorPolicy {
    private MeteorPolicy() {}
    public record Site(int x, int z) {}

    public static long mix(long n) {
        n = (n ^ (n >>> 30)) * 0xbf58476d1ce4e5b9L;
        n = (n ^ (n >>> 27)) * 0x94d049bb133111ebL;
        return n ^ (n >>> 31);
    }

    public static Site introductory(long seed, MeteorConfig c) {
        long h = mix(seed ^ 0x4d4554454f525331L);
        double angle = (h >>> 11) * 0x1.0p-53 * (2 * StrictMath.PI);
        double fraction = (mix(h) >>> 11) * 0x1.0p-53;
        // 128 includes the envelope's diagonal extent and rounding to a chunk.
        double low = c.safeRadius() + c.buffer() + 128.0;
        double high = c.firstRingRadius() - 128.0;
        double radius = StrictMath.sqrt(low * low + fraction * (high * high - low * low));
        Site site = new Site((int) StrictMath.floor((c.centerX() + StrictMath.cos(angle) * radius) / 16),
                (int) StrictMath.floor((c.centerZ() + StrictMath.sin(angle) * radius) / 16));
        if (!outside(site.x(), site.z(), c, c.safeRadius() + c.buffer())
                || !inside(site.x(), site.z(), c, c.firstRingRadius())) {
            throw new IllegalStateException("Introductory meteor envelope violates configured rings");
        }
        return site;
    }

    public static boolean outside(int x, int z, MeteorConfig c, double radius) {
        double minX = x * 16.0 - 64 - c.centerX(), maxX = x * 16.0 + 79 - c.centerX();
        double minZ = z * 16.0 - 64 - c.centerZ(), maxZ = z * 16.0 + 79 - c.centerZ();
        double dx = Math.max(Math.max(minX, -maxX), 0);
        double dz = Math.max(Math.max(minZ, -maxZ), 0);
        return dx * dx + dz * dz > radius * radius;
    }

    public static boolean inside(int x, int z, MeteorConfig c, double radius) {
        double dx = Math.max(Math.abs(x * 16.0 - 64 - c.centerX()), Math.abs(x * 16.0 + 79 - c.centerX()));
        double dz = Math.max(Math.abs(z * 16.0 - 64 - c.centerZ()), Math.abs(z * 16.0 + 79 - c.centerZ()));
        return dx * dx + dz * dz < radius * radius;
    }

    public static boolean naturalAllowed(int x, int z, MeteorConfig c) {
        // Keep every other meteor's complete envelope out of ring one, too.
        return outside(x, z, c, c.firstRingRadius());
    }
}
