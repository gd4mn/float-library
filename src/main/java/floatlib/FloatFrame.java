package floatlib;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A frame around a group of options (check boxes, radio buttons) with its name above it, as a floating
 * input's name sits once it floats up. The frame is drawn as the theme draws a text field (its border and
 * background, copied from a hidden one again after each theme change), so it matches the inputs around it.
 * The options carry the {@link Floats#OPTION} style class, for an app to give them its input font.
 */
public class FloatFrame extends VBox {
    private final HBox group;

    /** A frame around `options`, side by side. */
    public FloatFrame(String nameText, Node... options) {
        super(2);
        Label name = new Label(nameText);
        name.getStyleClass().add(Floats.NAME);
        group = new HBox(16, options);
        for (Node option : options) option.getStyleClass().add(Floats.OPTION);
        group.setPadding(new Insets(6, 10, 6, 10));  // compact, as an input is
        TextField look = new TextField();  // never seen: the look to copy
        look.setVisible(false);
        look.setManaged(false);
        look.setFocusTraversable(false);
        StackPane frame = new StackPane(look, group);
        frame.setAlignment(Pos.CENTER_LEFT);
        Runnable copyLook = () -> {
            look.applyCss();
            frame.setBackground(look.getBackground());
            frame.setBorder(look.getBorder());
        };
        Floats.onThemeChange(copyLook);
        Platform.runLater(copyLook);
        getChildren().addAll(name, frame);
        setMinWidth(0);
    }

    /** The row of options inside the frame. */
    public HBox group() { return group; }
}
