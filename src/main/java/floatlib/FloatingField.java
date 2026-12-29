package floatlib;

import java.util.function.BooleanSupplier;

import javafx.animation.FadeTransition;
import javafx.animation.ParallelTransition;
import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * An input with its name inside it, as a grey placeholder, while it is empty. Once something is typed or
 * picked, the name slides up above the input's left end (as Flet's fields move theirs to their border),
 * with the hint, if any, at the right end of that line; it is the placeholder again when it is all
 * deleted. The subclasses make the usual inputs this way; this one wraps any other.
 *
 * <p>Whoever changes the input's value calls {@link #refresh()}: the subclasses do it for their own input.
 */
public class FloatingField extends VBox {
    private final Label name;
    private final Label placeholder;
    private final Pos placeholderAt;
    private final BooleanSupplier isEmpty;
    private boolean empty = true;

    /**
     * @param nameText      the input's name, as the placeholder ("..." added) and as the name above
     * @param input         the input, which takes the whole width given
     * @param hint          a few words at the right end of the name's line, or null
     * @param placeholderAt where the placeholder sits in the input: CENTER_LEFT for one line, TOP_LEFT for more
     * @param isEmpty       whether the input is empty now, so the placeholder shows
     */
    public FloatingField(String nameText, Region input, Node hint, Pos placeholderAt, BooleanSupplier isEmpty) {
        super(2);
        this.placeholderAt = placeholderAt;
        this.isEmpty = isEmpty;
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        name = new Label(nameText);
        name.getStyleClass().add(Floats.NAME);
        name.setVisible(false);
        HBox nameRow = new HBox(name, gap);
        if (hint != null) {
            hint.getStyleClass().add(Floats.HINT);
            nameRow.getChildren().add(hint);
        }
        nameRow.setAlignment(Pos.BOTTOM_LEFT);
        nameRow.setViewOrder(-1);  // drawn over the input, so the name doesn't slide out from under it

        placeholder = new Label(nameText + "...");  // three periods: on a Mac, JavaFX cuts off the right of the one character
        placeholder.getStyleClass().add(Floats.PLACEHOLDER);
        placeholder.setOpacity(0.5);  // grey in any theme, as a prompt is
        placeholder.setMouseTransparent(true);
        StackPane box = new StackPane(input, placeholder);
        StackPane.setAlignment(placeholder, placeholderAt);
        getChildren().addAll(nameRow, box);
        // an input that has a value already starts with its name above it, without the slide
        empty = isEmpty.getAsBoolean();
        placeholder.setVisible(empty);
        name.setVisible(!empty);
    }

    /** The grey name inside the input while it is empty. */
    public Label placeholder() { return placeholder; }

    /** The name above the input once it has a value. */
    public Label name() { return name; }

    /** Shows the placeholder or the name, as the input is empty or not now: a short slide up when it fills. */
    public void refresh() {
        boolean now = isEmpty.getAsBoolean();
        if (now == empty) return;
        empty = now;
        placeholder.setVisible(now);
        name.setVisible(!now);
        if (!now) {  // from where the placeholder was to where the name goes
            var from = placeholder.localToScene(placeholder.getPadding().getLeft(),
                placeholderAt == Pos.TOP_LEFT ? placeholder.getPadding().getTop() : 0);
            var to = name.localToScene(0, 0);
            name.setTranslateX(from.getX() - to.getX());
            name.setTranslateY(from.getY() - to.getY());
            var slide = new TranslateTransition(Duration.millis(160), name);
            slide.setToX(0);
            slide.setToY(0);
            var darken = new FadeTransition(Duration.millis(160), name);  // from the placeholder's grey
            darken.setFromValue(placeholder.getOpacity());
            darken.setToValue(1);
            new ParallelTransition(slide, darken).play();
        }
    }

    /**
     * Puts the placeholder where the input starts its own text: where `inner` (a part of the input found
     * by style class, or the input itself if null) starts its text, once it is in a scene and after each theme change.
     */
    protected void alignPlaceholderTo(Region input, String inner) {
        Runnable align = () -> {
            input.applyCss();
            input.layout();
            double left = input.getInsets().getLeft();
            if (inner != null && input.lookup(inner) instanceof Region part) {
                left = part.localToScene(part.getInsets().getLeft(), 0).getX() - input.localToScene(0, 0).getX();
            }
            placeholder.setPadding(new Insets(0, 0, 0, left));
        };
        Floats.onThemeChange(() -> Platform.runLater(align));  // once laid out in the new theme
        Floats.whenInScene(input, align);
        // whenever the theme's look comes in, however late (before the layout, so the placeholder has room for it)
        if (inner == null) input.insetsProperty().addListener((o, was, now) -> placeholder.setPadding(new Insets(0, 0, 0, now.getLeft())));
    }
}
