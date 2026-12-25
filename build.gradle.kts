// The Float Library: JavaFX inputs whose name sits inside them while empty and floats up above them
// once filled, and frames and names that match them. The JavaFX UI app shows each one.
plugins { `java-library` }

repositories { mavenCentral() }

val javafxVersion = "27.0.1"
val platform = run {
    val os = System.getProperty("os.name").lowercase()
    val arm = System.getProperty("os.arch").let { it == "aarch64" || it == "arm64" }
    when {
        os.contains("mac") -> if (arm) "mac-aarch64" else "mac"
        os.contains("win") -> "win"
        else -> if (arm) "linux-aarch64" else "linux"
    }
}

dependencies {
    // JavaFX comes from the app that uses the library; the rich text area is an incubating module
    for (m in listOf("javafx-base", "javafx-graphics", "javafx-controls", "jfx-incubator-input", "jfx-incubator-richtext")) {
        compileOnly("org.openjfx:$m:$javafxVersion:$platform")
    }
}

java { toolchain { languageVersion = JavaLanguageVersion.of(27) } }
