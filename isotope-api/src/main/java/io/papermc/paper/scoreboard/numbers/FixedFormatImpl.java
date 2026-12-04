package io.papermc.paper.scoreboard.numbers;

import net.kyori.adventure.text.Component;
import org.jetbrains.annotations.NotNull;

record FixedFormatImpl(@NotNull Component component) implements FixedFormat {

    @Override
    public @NotNull Component asComponent() {
        return this.component();
    }
}
