package floatlib;

import java.util.List;
import java.util.function.Consumer;

import javafx.application.Application;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.layout.StackPane;
import javafx.scene.text.Text;
import jfx.incubator.scene.control.richtext.RichTextArea;

/**
 * A rich text area drawn as the theme draws a text area, for one with no name to float: its border and
 * background, and its text as far in from the edges as a text area's. Some themes (DLSC's, built for an
 * AtlantaFX without it) don't style a rich text area at all, so its look is copied from two hidden text
 * areas, one as if focused, after each theme change ({@link Floats#themeChanged()}). Unthemed, it keeps
 * JavaFX's own look for it. Place this pane, which holds the rich text area, where the area would go.
 */
public class RichTextAreaLook extends StackPane {
    private static final String MEASURE = "Mg";
    private final RichTextArea rich;

    /** @param rich the rich text area, with its model set */
    public RichTextAreaLook(RichTextArea rich) {
        this(rich, inside -> {});
    }

    /**
     * @param rich     the rich text area, with its model set
     * @param onInside told how far in from the area's edges a text area starts its text, for the theme now
     *                 (to put a placeholder there, say), each time that is measured again
     */
    public RichTextAreaLook(RichTextArea rich, Consumer<Insets> onInside) {
        super(rich);
        this.rich = rich;
        // the looks to copy: never seen, but styled by the theme like the real text area
        TextArea plain = new TextArea(), focused = new TextArea();
        focused.pseudoClassStateChanged(PseudoClass.getPseudoClass("focused"), true);
        for (TextArea t : List.of(plain, focused)) {
            t.setVisible(false);
            t.setManaged(false);
            t.setFocusTraversable(false);
        }
        // JavaFX's own look styles a rich text area well (and draws a text area's white on an inner
        // part, so copying it gives grey): unthemed, it keeps its own look, as it was at the start
        Background[] ownBackground = {null};
        Border[] ownBorder = {null};
        boolean[] copied = {false};
        // the inside: the text as far in from the edges as a text area's prompt is, measured in the
        // hidden one (laid out at a size of its own) for the theme now
        plain.setPromptText(MEASURE);
        Runnable alignInside = () -> {
            plain.applyCss();
            plain.resize(300, 80);
            plain.layout();
            var prompt = plain.lookupAll(".text").stream()
                .filter(n -> n instanceof Text t && MEASURE.equals(t.getText()))
                .findFirst().orElse(null);
            if (prompt == null) return;
            var at = plain.sceneToLocal(prompt.localToScene(prompt.getLayoutBounds()));
            double top = Math.max(0, at.getMinY()), left = Math.max(0, at.getMinX());
            onInside.accept(new Insets(top, left, top, left));
            rich.applyCss();
            var edge = rich.getInsets();  // its border and padding, inside which the content padding starts
            rich.setContentPadding(new Insets(Math.max(0, top - edge.getTop()), Math.max(0, left - edge.getRight()),
                                              Math.max(0, top - edge.getBottom()), Math.max(0, left - edge.getLeft())));
        };
        Runnable copyLook = () -> {
            if (Application.getUserAgentStylesheet() == null) {
                if (copied[0]) {
                    rich.setBackground(ownBackground[0]);
                    rich.setBorder(ownBorder[0]);
                }
                alignInside.run();
                return;
            }
            plain.applyCss();
            focused.applyCss();
            TextArea from = rich.isFocused() ? focused : plain;
            rich.setBackground(from.getBackground());
            rich.setBorder(from.getBorder());
            copied[0] = true;
            alignInside.run();
        };
        rich.focusedProperty().addListener((o, was, now) -> copyLook.run());
        Floats.onThemeChange(copyLook);
        Floats.whenInScene(this, () -> {
            if (!copied[0]) {  // JavaFX's own look, once it is in, before any copying
                rich.applyCss();
                ownBackground[0] = rich.getBackground();
                ownBorder[0] = rich.getBorder();
            }
            copyLook.run();
        });
        getChildren().addAll(plain, focused);
    }

    /** The rich text area itself. */
    public RichTextArea richTextArea() { return rich; }
}
