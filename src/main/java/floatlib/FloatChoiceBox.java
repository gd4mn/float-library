package floatlib;

import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.ChoiceBox;

/** A choice box with its name inside it until something is picked, above it after. */
public class FloatChoiceBox<T> extends FloatingField {
    private final ChoiceBox<T> choice;

    public FloatChoiceBox(String name, ObservableList<T> items) {
        this(name, new ChoiceBox<>(items));
    }

    private FloatChoiceBox(String name, ChoiceBox<T> choice) {
        super(name, choice, null, Pos.CENTER_LEFT, () -> choice.getValue() == null);
        this.choice = choice;
        alignPlaceholderTo(choice, ".label");
        choice.valueProperty().addListener((o, was, now) -> refresh());
    }

    /** The choice box itself, for its value and its events. */
    public ChoiceBox<T> choiceBox() { return choice; }
}
