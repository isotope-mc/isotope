package io.papermc.paper.ban;

import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@ApiStatus.Internal
record BanListTypeImpl<T>(@NotNull Class<T> typeClass) implements BanListType<T> {
}
