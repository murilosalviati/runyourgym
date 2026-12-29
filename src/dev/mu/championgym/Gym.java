package dev.mu.championgym;

import java.util.List;
import java.util.function.ToIntFunction;

/** Regras puras do ginasio, sem Minecraft (testadas pelo main). */
final class Gym {
    // A insignia N limita a batalha a CAPS[N-1]; a ultima posicao e o Campeao.
    static final int[] CAPS = {15, 25, 35, 45, 55, 65, 75, 85, 100};

    static String title(int badge, boolean pt) {
        if (badge == CAPS.length - 1) return pt ? "Campeão" : "Champion";
        return (pt ? "Insígnia " : "Badge ") + (badge + 1);
    }

    // Times cujo maior nivel fica perto do limite: os de distancia ate 8 alem do mais proximo.
    static <T> List<T> closest(List<T> teams, ToIntFunction<T> maxLevel, int cap) {
        int best = teams.stream().mapToInt(t -> Math.abs(maxLevel.applyAsInt(t) - cap)).min().orElse(0);
        return teams.stream().filter(t -> Math.abs(maxLevel.applyAsInt(t) - cap) <= best + 8).toList();
    }

    public static void main(String[] args) {
        assert title(0, false).equals("Badge 1") && title(8, true).equals("Campeão");
        assert closest(List.of(5, 14, 20, 50), t -> t, 15).equals(List.of(14, 20));
        assert closest(List.of(10, 60), t -> t, 100).equals(List.of(60));
        assert closest(List.<Integer>of(), t -> t, 15).isEmpty();
    }
}
