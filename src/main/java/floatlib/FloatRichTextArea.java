package floatlib;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import jfx.incubator.scene.control.richtext.RichTextArea;

/**
 * JavaFX's rich text area (incubating) with its name inside it while empty and above it once typed in,
 * a hint (its shortcuts, say) at the right end of the name's line, and a text area's border and
 * background, whatever the theme, from {@link RichTextAreaLook}.
 */
public class FloatRichTextArea extends FloatingField {
    private final RichTextArea rich;

    /**
     * @param rich the rich text area, with its model set
     * @param hint a few words at the right end of the name's line, or null
     */
    public FloatRichTextArea(String name, RichTextArea rich, String hint) {
        this(name, rich, hint, new Label[1]);
    }

    private FloatRichTextArea(String name, RichTextArea rich, String hint, Label[] placeholder) {
        super(name, new RichTextAreaLook(rich, inside -> { if (placeholder[0] != null) placeholder[0].setPadding(inside); }),
              hint == null ? null : new Label(hint), Pos.TOP_LEFT,
              () -> rich.getModel().size() == 1 && rich.getModel().getPlainText(0).isEmpty());
        this.rich = rich;
        placeholder[0] = placeholder();
        rich.getModel().addListener(change -> refresh());
    }

    /** The rich text area itself. */
    public RichTextArea richTextArea() { return rich; }
}
