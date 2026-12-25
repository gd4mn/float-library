package floatlib;

import javafx.scene.control.Label;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * An input with its name above it, as a floating input's name sits once it floats up: for one that always
 * shows a value (a spinner, a color picker, a list view), whose name never needs to be inside it.
 */
public class FloatLabeled extends VBox {
    private final Label name;

    public FloatLabeled(String nameText, Region input) {
        super(2);
        name = new Label(nameText);
        name.getStyleClass().add(Floats.NAME);
        getChildren().addAll(name, input);
    }

    /** The name above the input. */
    public Label name() { return name; }
}
