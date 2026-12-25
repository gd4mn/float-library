package floatlib;

import java.util.List;

import javafx.application.Application;
import javafx.application.Platform;
import javafx.css.PseudoClass;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Background;
import javafx.scene.layout.Border;
import javafx.scene.text.Text;
import jfx.incubator.scene.control.richtext.RichTextArea;

/**
 * JavaFX's rich text area (incubating) with its name inside it while empty and above it once typed in,
 * a hint (its shortcuts, say) at the right end of the name's line, and a text area's border and
 * background, whatever the theme. Some themes (DLSC's, built for an AtlantaFX without it) don't style a
 * rich text area at all, so its look is copied from two hidden text areas, one as if focused, after each
 * theme change ({@link Floats#themeChanged()}). Unthemed, it keeps JavaFX's own look for it.
 */
public class FloatRichTextArea extends FloatingField {
    private final RichTextArea rich;

    /**
     * @param rich the rich text area, with its model set
     * @param hint a few words at the right end of the name's line, or null
     */
    public FloatRichTextArea(String name, RichTextArea rich, String hint) {
        super(name, rich, hint == null ? null : new Label(hint), Pos.TOP_LEFT,
              () -> rich.getModel().size() == 1 && rich.getModel().getPlainText(0).isEmpty());
        this.rich = rich;
        rich.getModel().addListener(change -> refresh());
        Label placeholder = placeholder();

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
        // the inside: the text, and the placeholder, as far in from the edges as a text area's prompt is,
        // measured in the hidden one (laid out at a size of its own) for the theme now
        plain.setPromptText(placeholder.getText());
        Runnable alignInside = () -> {
            plain.applyCss();
            plain.resize(300, 80);
            plain.layout();
            var prompt = plain.lookupAll(".text").stream()
                .filter(n -> n instanceof Text t && placeholder.getText().equals(t.getText()))
                .findFirst().orElse(null);
            if (prompt == null) return;
            var at = plain.sceneToLocal(prompt.localToScene(prompt.getLayoutBounds()));
            double top = Math.max(0, at.getMinY()), left = Math.max(0, at.getMinX());
            placeholder.setPadding(new Insets(top, left, top, left));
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
        Platform.runLater(() -> {  // JavaFX's own look, once it is in, before any copying
            rich.applyCss();
            ownBackground[0] = rich.getBackground();
            ownBorder[0] = rich.getBorder();
            alignInside.run();
        });
        getChildren().addAll(plain, focused);
    }

    /** The rich text area itself. */
    public RichTextArea richTextArea() { return rich; }
}
