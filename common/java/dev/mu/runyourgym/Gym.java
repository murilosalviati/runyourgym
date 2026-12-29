package dev.mu.runyourgym;

import java.util.List;
import java.util.function.ToIntFunction;

/** Regras puras do ginasio, sem Minecraft (testadas pelo main). */
final class Gym {
    // A insignia N limita a batalha a CAPS[N-1].
    static final int[] CAPS = {15, 25, 35, 45, 55, 65, 75, 85};

    // Chance (%) de cada dificuldade, de 1 a 5 estrelas, por insignia.
    static final int[][] ODDS = {
            {70, 30, 0, 0, 0}, {55, 30, 15, 0, 0}, {40, 30, 20, 10, 0}, {25, 25, 25, 15, 10},
            {15, 20, 30, 20, 15}, {0, 20, 30, 30, 20}, {0, 10, 25, 35, 30}, {0, 5, 15, 35, 45}};

    /** Dificuldade de 0 a 4 para um sorteio de 0 a 99. */
    static int difficulty(int badge, int roll) {
        int level = 0;
        while (roll >= ODDS[badge][level]) roll -= ODDS[badge][level++];
        return level;
    }

    static String title(int badge, boolean pt) {
        return (pt ? "Insígnia " : "Badge ") + (badge + 1);
    }

    // Times cujo maior nivel fica perto do limite: os de distancia ate 8 alem do mais proximo.
    static <T> List<T> closest(List<T> teams, ToIntFunction<T> maxLevel, int cap) {
        int best = teams.stream().mapToInt(t -> Math.abs(maxLevel.applyAsInt(t) - cap)).min().orElse(0);
        return teams.stream().filter(t -> Math.abs(maxLevel.applyAsInt(t) - cap) <= best + 8).toList();
    }

    public static void main(String[] args) {
        assert title(0, false).equals("Badge 1") && title(7, true).equals("Insígnia 8");
        assert Lines.count(true) == 90 && Lines.count(false) == 90;
        for (int badge = 0; badge < CAPS.length; badge++) {
            assert !Lines.pick(true, badge, true, new java.util.Random()).contains("|");
        }
        assert Names.gender("lass_haley_0123") == 'F' && Names.gender("hiker_alan_m001") == 'M';
        assert Names.gender("ace_trainer_alexa_0194") == 'F' && Names.gender("ace_trainer_abel_04a5") == 'M';
        assert Names.gender("twins_amy_0001") == 0 && Names.gender("team_rocket_grunt_0002") == 0;
        var used = new java.util.HashSet<String>();
        for (int i = 0; i < Names.FEMALE.size(); i++) Names.pick('F', used, new java.util.Random(i));
        assert used.size() == Names.FEMALE.size();
        Names.pick('F', used, new java.util.Random());
        assert used.size() == 1;
        assert ODDS.length == CAPS.length;
        for (int[] row : ODDS) assert java.util.Arrays.stream(row).sum() == 100;
        assert difficulty(0, 0) == 0 && difficulty(0, 99) == 1;
        assert difficulty(3, 49) == 1 && difficulty(3, 50) == 2;
        assert difficulty(7, 54) == 3 && difficulty(7, 55) == 4;
        assert closest(List.of(5, 14, 20, 50), t -> t, 15).equals(List.of(14, 20));
        assert closest(List.of(10, 60), t -> t, 100).equals(List.of(60));
        assert closest(List.<Integer>of(), t -> t, 15).isEmpty();
    }
}
