package main.walksy.lib.core.config;

import main.walksy.lib.api.config.Config;
import main.walksy.lib.api.config.option.Category;
import main.walksy.lib.api.config.option.Option;
import main.walksy.lib.api.config.option.OptionGroup;
import main.walksy.lib.api.config.value.Tickable;
import main.walksy.lib.core.mods.Mod;
import main.walksy.lib.core.mods.ModEntryPointList;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

public final class TickableOptions {
    private final List<Source> sources = new ArrayList<>();
    private final Set<Tickable> ticked = Collections.newSetFromMap(new IdentityHashMap<>());

    public void collect(final ModEntryPointList modEntryPointList) {
        this.sources.clear();
        for (final Mod mod : modEntryPointList.getMods()) {
            this.sources.add(new Source(mod::getConfig));
        }
    }

    public void add(final Supplier<Config> source) {
        this.sources.add(new Source(source));
    }

    public void tick() {
        this.ticked.clear();
        for (int i = 0, size = this.sources.size(); i < size; i++) {
            this.sources.get(i).tick(this.ticked);
        }
    }

    private static boolean mayHoldTickable(final Class<?> type) {
        return Tickable.class.isAssignableFrom(type) || type.isAssignableFrom(Tickable.class);
    }

    private static final class Source {
        private final Supplier<Config> supplier;
        private Config config;
        private Plan plan = Plan.EMPTY;

        private Source(final Supplier<Config> supplier) {
            this.supplier = supplier;
        }

        private void tick(final Set<Tickable> ticked) {
            final Config current = this.supplier.get();
            if (current != this.config) {
                this.config = current;
                this.plan = current == null ? Plan.EMPTY : Plan.of(current);
            }
            this.plan.tick(ticked);
        }
    }

    private static final class Plan {
        private static final Plan EMPTY = new Plan(new Option<?>[0], new PageList[0]);
        private final Option<?>[] tickables;
        private final PageList[] pageLists;

        private Plan(final Option<?>[] tickables, final PageList[] pageLists) {
            this.tickables = tickables;
            this.pageLists = pageLists;
        }

        private static Plan of(final Config config) {
            final List<Option<?>> tickables = new ArrayList<>();
            final List<PageList> pageLists = new ArrayList<>();
            for (final Category category : config.categories()) {
                collect(category.options(), tickables, pageLists);
                for (final OptionGroup group : category.groups()) {
                    collect(group.getOptions(), tickables, pageLists);
                }
            }
            return of(tickables, pageLists);
        }

        private static Plan of(final Map<String, List<Option<?>>> pages) {
            final List<Option<?>> tickables = new ArrayList<>();
            final List<PageList> pageLists = new ArrayList<>();
            if (pages != null) {
                for (final List<Option<?>> page : pages.values()) {
                    collect(page, tickables, pageLists);
                }
            }
            return of(tickables, pageLists);
        }

        private static Plan of(final List<Option<?>> tickables, final List<PageList> pageLists) {
            if (tickables.isEmpty() && pageLists.isEmpty()) {
                return EMPTY;
            }
            return new Plan(tickables.toArray(new Option<?>[0]), pageLists.toArray(new PageList[0]));
        }

        private static void collect(final Collection<Option<?>> options, final List<Option<?>> tickables, final List<PageList> pageLists) {
            for (final Option<?> option : options) {
                if (mayHoldTickable(option.getType())) {
                    tickables.add(option);
                }
                if (option.isPageList()) {
                    pageLists.add(new PageList(option));
                } else if (option.isPageSelector()) {
                    for (final List<Option<?>> page : option.getPages().values()) {
                        collect(page, tickables, pageLists);
                    }
                }
            }
        }

        private void tick(final Set<Tickable> ticked) {
            for (final Option<?> option : this.tickables) {
                if (option.getValue() instanceof final Tickable tickable && ticked.add(tickable)) {
                    tickable.tick();
                }
            }
            for (final PageList pageList : this.pageLists) {
                pageList.tick(ticked);
            }
        }
    }

    private static final class PageList {
        private final Option<?> option;
        private final List<Object> ids = new ArrayList<>();
        private int version = -1;
        private Plan plan = Plan.EMPTY;

        private PageList(final Option<?> option) {
            this.option = option;
        }

        private void tick(final Set<Tickable> ticked) {
            final Object value = this.option.getValue();
            final List<?> current = value instanceof final List<?> list ? list : List.of();
            if (this.version != this.option.getPagesVersion() || !this.ids.equals(current)) {
                this.plan = Plan.of(this.option.getPages());
                this.version = this.option.getPagesVersion();
                this.ids.clear();
                this.ids.addAll(current);
            }
            this.plan.tick(ticked);
        }
    }
}
