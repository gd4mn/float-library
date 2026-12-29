# Float Library

JavaFX inputs whose name sits inside them, in grey, while they are empty, and slides up above them once
something is typed or picked, as Flet's (and Material's) fields move theirs to their border. With them
come a frame for a group of options and a name for inputs that always have a value, drawn to match, so a
whole form can share one look.

Package `floatlib`, for JavaFX 27 and Java 27.

```
 Text field...                       ← empty: the name is the placeholder, in grey
┌──────────────────────────────────┐
└──────────────────────────────────┘

 Text field                          ← typed in: the name has slid up above it
┌──────────────────────────────────┐
│ Goblin Hollow                    │
└──────────────────────────────────┘
```

## Using it

It isn't published anywhere yet. An app in a folder beside it uses it as a Gradle included build:

```kotlin
// settings.gradle.kts
includeBuild("../FloatLibrary")

// build.gradle.kts
dependencies { implementation("floatlib:float-library:1.+") }
```

JavaFX comes from the app: the library only compiles against it. `FloatRichTextArea` needs the incubator
modules `jfx.incubator.input` and `jfx.incubator.richtext` (`--add-modules`); the others need only
`javafx.controls`.

Each control is a `VBox` (the name's line above the input), so it goes in a layout like any node, and
hands out the JavaFX control inside it for its value and its events:

```java
FloatTextField title = new FloatTextField("Title");
title.field().setOnAction(e -> save(title.field().getText()));
form.getChildren().add(title);
```

## The controls

### FloatTextField

A text field. Its name is the placeholder while it is empty and moves up above it once anything is typed;
when it is all deleted, the name is the placeholder again.

```java
FloatTextField author = new FloatTextField("Author");
String name = author.field().getText();
```

### FloatChoiceBox

A choice box. Its name is inside it until something is picked, then above it.

```java
var size = new FloatChoiceBox<>("Size", FXCollections.observableArrayList("Small", "Medium", "Large"));
size.choiceBox().setOnAction(e -> resize(size.choiceBox().getValue()));
```

### FloatComboBox

A combo box, editable or not. Not editable, its name moves up once something is picked; editable, once
anything is typed in it or picked from its list (whatever its editor shows).

```java
var color = new FloatComboBox<>("Color", FXCollections.observableArrayList("Red", "Green", "Blue"), false);
var city = new FloatComboBox<>("City", FXCollections.observableArrayList("London", "Paris"), true);
String typed = city.comboBox().getEditor().getText();
```

### FloatDatePicker

A date picker. Its name is inside it until a date is picked from the calendar or typed, then above it.

```java
FloatDatePicker due = new FloatDatePicker("Due");
due.datePicker().setOnAction(e -> schedule(due.datePicker().getValue()));
```

### FloatRichTextArea

JavaFX's rich text area (incubating), with its name inside it at the top left while it is empty and above
it once typed in. A hint can sit at the right end of the name's line, such as the shortcuts it takes.

Some themes don't style a rich text area at all (DLSC's AtlantaFX themes, for one), so it copies a text
area's border and background from hidden text areas the theme does style, one plain and one as if
focused, and lines its text and placeholder up with where a text area puts its own. Without a theme
(JavaFX's own Modena look), it keeps JavaFX's own look for it. The keys it takes are up to the app.

```java
RichTextArea rich = new RichTextArea();
rich.setModel(new RichTextModel());
var notes = new FloatRichTextArea("Notes", rich, "⌘B – bold, ⌘I – italic, ⌘U – underline");
```

### RichTextAreaLook

A rich text area drawn as the theme draws a text area, for one with no name to float: the same border,
background and inside spacing as `FloatRichTextArea` gives, copied the same way. Place the pane where
the rich text area would go; it can tell you where the text starts, to put a prompt of your own there.

```java
var look = new RichTextAreaLook(rich, inside -> prompt.setPadding(inside));
page.getChildren().add(new StackPane(look, prompt));
```

### FloatFrame

A group of options (check boxes, radio buttons, anything) side by side in a frame, with the group's name
above it as a floated-up name sits. The frame is drawn as the theme draws a text field (the same border,
background and corners), so it lines up with the inputs around it in any theme. It is as compact as an
input.

```java
ToggleGroup order = new ToggleGroup();
RadioButton pickUp = new RadioButton("Pick up"), delivery = new RadioButton("Delivery");
pickUp.setToggleGroup(order);
delivery.setToggleGroup(order);
var frame = new FloatFrame("Order", pickUp, delivery);
```

### FloatLabeled

An input with its name above it, as a floated-up name sits: for inputs that always show a value, whose
name never needs to be inside them, such as a spinner, a color picker, a slider, a progress bar or a list
view.

```java
Spinner<Integer> count = new Spinner<>(0, 100, 10);
var labeled = new FloatLabeled("Number of goblins", count);
```

### FloatingField

What the others are built on, to make any other input float its name. It takes the input, the name, an
optional hint, where the placeholder sits (`Pos.CENTER_LEFT` for one line, `Pos.TOP_LEFT` for more) and
a test for whether the input is empty now. Whoever changes the input's value calls `refresh()`, which
shows the placeholder or slides the name up. A subclass can call `alignPlaceholderTo(input, ".part")` to
put the placeholder where a part of the input starts its own text, again after each theme change.

```java
Spinner<Integer> level = new Spinner<>(1, 20, 1);
level.setEditable(true);
var field = new FloatingField("Level", level, null, Pos.CENTER_LEFT, () -> level.getEditor().getText().isEmpty());
level.getEditor().textProperty().addListener((o, was, now) -> field.refresh());
```

## Styling

The parts carry style classes, named in `Floats`, for an app's stylesheet, such as its fonts:

| Class | `Floats` | What it is |
|---|---|---|
| `float-name` | `NAME` | the name above an input (and a frame's and a labeled input's name) |
| `float-placeholder` | `PLACEHOLDER` | the grey name inside an empty input |
| `float-hint` | `HINT` | the few words at the right end of the name's line |
| `float-option` | `OPTION` | each option inside a frame |

```css
.float-name, .float-hint { -fx-font-family: "Inter Display"; -fx-font-size: 11px; }
.float-placeholder, .float-option, .text-input, .rich-text-area { -fx-font-size: 16px; }
```

The placeholder is drawn at half opacity, so it is grey in any theme, as a prompt is.

## Themes

The frame and the rich text area copy part of their look from controls the theme styles, and the
placeholders line up with where the theme puts an input's text. JavaFX says nothing when the user agent
stylesheet changes, so an app that changes theme while running calls `Floats.themeChanged()` once the
new theme is in:

```java
Application.setUserAgentStylesheet(theme.getUserAgentStylesheet());
Platform.runLater(Floats::themeChanged);
```

## Building and versions

`./gradlew build` builds it alone (Java 27; Gradle and JavaFX 27.0.1 are fetched). The API
documentation (JavaDoc) is in `doc/`: open `doc/index.html`. `./gradlew javadoc` rebuilds it after a change. The JavaFX UI project
beside it shows every control on one page, in any of 32 themes: `./gradlew run` there.

The version is `1.` and the number of commits (`git rev-list --count HEAD`), so each commit moves it on
by one by itself.

## Credits

All code by Claudette (Claude Code, Anthropic's AI). Concept by Albert Freeman.

## License

MIT: see `LICENSE`.
