package io.papermc.paper.scoreboard.numbers;

import net.kyori.adventure.text.format.Style;
import org.jetbrains.annotations.NotNull;

record StyledFormatImpl(@NotNull Style style) implements StyledFormat {
    static final StyledFormat NO_STYLE = new StyledFormatImpl(Style.empty());

    @Override
    public void styleApply(final Style.@NotNull Builder style) {
        style.merge(this.style);
    }
}
