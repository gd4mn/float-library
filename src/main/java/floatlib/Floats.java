package floatlib;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import javafx.application.Platform;
import javafx.scene.Node;

/**
 * What the Float Library's controls share: the style classes their parts carry, for an app's stylesheet
 * (its fonts, say), and the news that the theme has changed.
 *
 * <p>Some controls copy part of their look from hidden controls the theme styles (a frame looks like a
 * text field; a rich text area like a text area). JavaFX says nothing when the user agent stylesheet is
 * changed, so an app that changes theme calls {@link #themeChanged()} once the new theme is in.
 */
public final class Floats {
    /** A control's name: above its input once it floats up (or always, for one that always has a value). */
    public static final String NAME = "float-name";
    /** A control's name inside its input, in grey, while the input is empty. */
    public static final String PLACEHOLDER = "float-placeholder";
    /** A few words at the right end of the name's line, such as a rich text area's shortcuts. */
    public static final String HINT = "float-hint";
    /** The options inside a frame (check boxes, radio buttons): text a user picks, as an input's is. */
    public static final String OPTION = "float-option";

    private static final List<Runnable> ON_THEME_CHANGE = new CopyOnWriteArrayList<>();

    private Floats() {}

    /** Tells every control that copies part of its look that the theme has changed: call it once the new theme is in. */
    public static void themeChanged() {
        for (Runnable r : ON_THEME_CHANGE) r.run();
    }

    /** Runs `also` after each theme change, as told by {@link #themeChanged()}. */
    static void onThemeChange(Runnable also) {
        ON_THEME_CHANGE.add(also);
    }

    /**
     * Runs `measure` once `node` is in a scene, and again whenever it is put into one: only there does it have
     * the theme's look. Measured sooner, a control has no border, padding or font of the theme's yet.
     */
    static void whenInScene(Node node, Runnable measure) {
        if (node.getScene() != null) Platform.runLater(measure);
        node.sceneProperty().addListener((o, was, now) -> { if (now != null) Platform.runLater(measure); });
    }
}
