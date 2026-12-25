package floatlib;

import javafx.geometry.Pos;
import javafx.scene.control.DatePicker;

/** A date picker with its name inside it until a date is picked or typed, above it after. */
public class FloatDatePicker extends FloatingField {
    private final DatePicker date;

    public FloatDatePicker(String name) {
        this(name, new DatePicker());
    }

    private FloatDatePicker(String name, DatePicker date) {
        super(name, date, null, Pos.CENTER_LEFT, () -> date.getEditor().getText().isEmpty());
        this.date = date;
        alignPlaceholderTo(date, ".text-field");
        date.getEditor().textProperty().addListener((o, was, now) -> refresh());
    }

    /** The date picker itself, for its value and its events. */
    public DatePicker datePicker() { return date; }
}
