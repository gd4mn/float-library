package floatlib;

import javafx.collections.ObservableList;
import javafx.geometry.Pos;
import javafx.scene.control.ComboBox;

/**
 * A combo box with its name inside it until something is picked (or, editable, typed), above it after.
 */
public class FloatComboBox<T> extends FloatingField {
    private final ComboBox<T> combo;

    public FloatComboBox(String name, ObservableList<T> items, boolean editable) {
        this(name, editableCombo(items, editable));
    }

    private FloatComboBox(String name, ComboBox<T> combo) {
        super(name, combo, null, Pos.CENTER_LEFT,
              combo.isEditable() ? () -> combo.getEditor().getText().isEmpty() : () -> combo.getValue() == null);
        this.combo = combo;
        if (combo.isEditable()) {  // typed in or picked: what its editor shows
            alignPlaceholderTo(combo, ".text-field");
            combo.getEditor().textProperty().addListener((o, was, now) -> refresh());
        } else {
            alignPlaceholderTo(combo, ".list-cell");
            combo.valueProperty().addListener((o, was, now) -> refresh());
        }
    }

    private static <T> ComboBox<T> editableCombo(ObservableList<T> items, boolean editable) {
        ComboBox<T> combo = new ComboBox<>(items);
        combo.setEditable(editable);
        return combo;
    }

    /** The combo box itself, for its value and its events. */
    public ComboBox<T> comboBox() { return combo; }
}
