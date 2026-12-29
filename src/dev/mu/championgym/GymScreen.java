package dev.mu.championgym;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

final class GymScreen extends Screen {
    private static final int WIDTH = 72, HEIGHT = 20, GAP = 4;
    private final GymPayload state;

    private GymScreen(GymPayload state) {
        super(Component.literal(Settings.t("Gym Board", "Placar do Ginásio")));
        this.state = state;
    }

    static void open(GymPayload state) {
        Minecraft.getInstance().setScreen(new GymScreen(state));
    }

    @Override
    protected void init() {
        int row = 4 * WIDTH + 3 * GAP, left = (width - row) / 2, top = height / 2 - 48;
        for (int i = 0; i < Gym.CAPS.length; i++) {
            int badge = i;
            // Insignias em duas fileiras de 4; o Campeao ocupa a terceira inteira.
            boolean champion = i == Gym.CAPS.length - 1;
            String name = champion ? Settings.t("Champion", "Campeão") : Settings.t("Badge ", "Ins. ") + (i + 1);
            Button button = addRenderableWidget(Button.builder(Component.literal((i == state.badge() ? "§e▶ " : "") + name + " · " + Settings.cap(i)),
                    b -> send(badge)).bounds(left + i % 4 * (WIDTH + GAP), top + i / 4 * (HEIGHT + GAP), champion ? row : WIDTH, HEIGHT).build());
            // Com o ginasio aberto o nivel fica travado.
            button.active = !state.open();
        }
        addRenderableWidget(Button.builder(Component.literal(state.open() ? Settings.t("Close gym", "Fechar ginásio") : Settings.t("Open gym", "Abrir ginásio")), b -> send(GymPayload.TOGGLE))
                .bounds(left, top + 3 * (HEIGHT + GAP) + 8, row, HEIGHT).build());
    }

    private void send(int action) {
        PacketDistributor.sendToServer(new GymPayload(state.pos(), 0, false, 0, 0, action));
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partial) {
        super.render(gui, mouseX, mouseY, partial);
        int top = height / 2 - 48;
        gui.drawCenteredString(font, title, width / 2, top - 30, 0xFFFFFF);
        gui.drawCenteredString(font, (state.open() ? Settings.t("§aOpen", "§aAberto") : Settings.t("§cClosed", "§cFechado")) + "§r · " + Gym.title(state.badge(), Settings.portuguese())
                + Settings.t(" (level ", " (nível ") + Settings.cap(state.badge()) + ")", width / 2, top - 16, 0xFFFFFF);
        gui.drawCenteredString(font, state.wins() + Settings.t(" defenses · ", " defesas · ") + state.losses() + Settings.t(" losses", " derrotas"), width / 2,
                top + 4 * (HEIGHT + GAP) + 16, 0xAAAAAA);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
