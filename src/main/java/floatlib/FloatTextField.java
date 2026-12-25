package floatlib;

import javafx.geometry.Pos;
import javafx.scene.control.TextField;

/** A text field with its name inside it while empty, above it once typed in. */
public class FloatTextField extends FloatingField {
    private final TextField field;

    public FloatTextField(String name) {
        this(name, new TextField());
    }

    private FloatTextField(String name, TextField field) {
        super(name, field, null, Pos.CENTER_LEFT, () -> field.getText().isEmpty());
        this.field = field;
        alignPlaceholderTo(field, null);
        field.textProperty().addListener((o, was, now) -> refresh());
    }

    /** The text field itself, for its text and its events. */
    public TextField field() { return field; }
}
