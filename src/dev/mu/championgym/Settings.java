package dev.mu.championgym;

import net.neoforged.neoforge.common.ModConfigSpec;

/** Configuracao do mod: idioma (independente do jogo) e o nivel de cada insignia. */
final class Settings {
    static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue PORTUGUESE;

    private static final ModConfigSpec.IntValue[] CAPS = new ModConfigSpec.IntValue[Gym.CAPS.length];

    static {
        var builder = new ModConfigSpec.Builder();
        PORTUGUESE = builder.comment("Show Champion Gym texts in Portuguese").translation("championgym.configuration.portuguese")
                .define("portuguese", false);
        builder.comment("Battle level of each badge");
        for (int i = 0; i < CAPS.length; i++) {
            String key = i == CAPS.length - 1 ? "champion" : "badge" + (i + 1);
            CAPS[i] = builder.translation("championgym.configuration." + key).defineInRange(key, Gym.CAPS[i], 1, i == CAPS.length - 1 ? 100 : 99);
        }
        SPEC = builder.build();
    }

    static int cap(int badge) {
        if (!SPEC.isLoaded()) return Gym.CAPS[badge];
        // Nenhum ginasio passa do nivel do campeao.
        return Math.min(CAPS[badge].get(), CAPS[CAPS.length - 1].get());
    }

    static boolean portuguese() {
        return SPEC.isLoaded() && PORTUGUESE.get();
    }

    static String t(String en, String pt) {
        return portuguese() ? pt : en;
    }
}
