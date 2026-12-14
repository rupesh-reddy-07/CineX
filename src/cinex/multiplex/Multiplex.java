package cinex.multiplex;

import java.util.ArrayList;
import java.util.List;

import cinex.ui.EmojiConstants;

public abstract class Multiplex {
    private final String name;
    private final String location;
    private final String brandColor;
    private final List<Screen> screens = new ArrayList<>();

    protected Multiplex(String name, String location, String brandColor) {
        this.name = name;
        this.location = location;
        this.brandColor = brandColor;
    }

    public String getName() {
        return name;
    }

    public String getLocation() {
        return location;
    }

    public String getBrandColor() {
        return brandColor;
    }

    public String getEmoji() {
        return EmojiConstants.CINEMA;
    }

    public List<Screen> getScreens() {
        return List.copyOf(screens);
    }

    protected final void addScreen(Screen screen) {
        screens.add(screen);
    }
}
