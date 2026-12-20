package org.jabref.gui.theme;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.regex.Pattern;

import javafx.application.ColorScheme;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DialogPane;
import javafx.scene.control.MenuBar;
import javafx.scene.control.RadioButton;
import javafx.scene.control.SplitPane;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToolBar;
import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;
import javafx.stage.Stage;

import org.jabref.architecture.AllowedToUseClassGetResource;
import org.jabref.gui.DialogService;
import org.jabref.gui.StateManager;
import org.jabref.gui.clipboard.ClipBoardManager;
import org.jabref.gui.desktop.os.NativeDesktop;
import org.jabref.gui.help.AboutDialogView;
import org.jabref.gui.icon.IconTheme;
import org.jabref.gui.keyboard.KeyBindingRepository;
import org.jabref.gui.preferences.GuiPreferences;
import org.jabref.gui.testutils.JavaFxTest;
import org.jabref.gui.util.DialogButtonAssertions;
import org.jabref.logic.l10n.Language;
import org.jabref.logic.l10n.Localization;
import org.jabref.logic.util.BuildInfo;

import com.airhacks.afterburner.injection.Injector;
import com.dlsc.gemsfx.TagsField;
import org.controlsfx.control.ToggleSwitch;
import org.jspecify.annotations.NullMarked;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

@NullMarked
@AllowedToUseClassGetResource("Loads theme CSS resources for contract verification.")
class Material3ThemeTest extends JavaFxTest {

    private static final String MATERIAL3_CSS = "/org/jabref/gui/theme/material3/material3.css";
    private static final String BASE_CSS = "/org/jabref/gui/theme/internal/jabref-base.css";
    private static final Pattern GRADIENT_PATTERN = Pattern.compile("(?:linear|radial)-gradient\\s*\\(", Pattern.CASE_INSENSITIVE);
    private static final Pattern DROP_SHADOW_PATTERN = Pattern.compile("dropshadow\\s*\\(|innershadow\\s*\\(", Pattern.CASE_INSENSITIVE);

    private static final Color MD3_SURFACE = Color.web("#141218");
    private static final Color MD3_SURFACE_CONTAINER = Color.web("#211F26");
    private static final Color MD3_SURFACE_CONTAINER_HIGH = Color.web("#2B2930");
    private static final Color MD3_SURFACE_CONTAINER_HIGHEST = Color.web("#36343B");
    private static final Color MD3_ON_SURFACE = Color.web("#E6E0E9");
    private static final Color MD3_ON_SURFACE_VARIANT = Color.web("#CAC4D0");
    private static final Color MD3_ON_SURFACE_SUBTLE = Color.web("#A09AA6");
    private static final Color MD3_PRIMARY = Color.web("#D0BCFF");
    private static final Color MD3_ON_PRIMARY = Color.web("#381E72");
    private static final Color MD3_PRIMARY_CONTAINER = Color.web("#4F378B");
    private static final Color MD3_ON_PRIMARY_CONTAINER = Color.web("#EADDFF");
    private static final Color MD3_SECONDARY_CONTAINER = Color.web("#4A4458");
    private static final Color MD3_ON_SECONDARY_CONTAINER = Color.web("#E8DEF8");
    private static final Color MD3_ERROR = Color.web("#F2B8B5");
    private static final Color MD3_ERROR_CONTAINER = Color.web("#8C1D18");
    private static final Color MD3_ON_ERROR_CONTAINER = Color.web("#F9DEDC");
    private static final Color MD3_OUTLINE = Color.web("#938F99");
    private static final Color LIGHT_SURFACE = Color.WHITE;

    private Stage stage;

    @BeforeEach
    void initLocalization() {
        Localization.setLanguage(Language.ENGLISH);
    }

    @Override
    public void start(Stage stage) {
        this.stage = stage;
        Scene scene = new Scene(new StackPane(), 800, 600);
        scene.getStylesheets().setAll(stylesheet(MATERIAL3_CSS), stylesheet(BASE_CSS));
        scene.getPreferences().setColorScheme(ColorScheme.DARK);
        stage.setScene(scene);
        stage.show();
    }

    @Test
    void stylesheetContainsNoGradientsOrShadows() throws IOException {
        String css = readResource(MATERIAL3_CSS);

        assertFalse(GRADIENT_PATTERN.matcher(css).find(), "material3.css must not use gradients");
        assertFalse(DROP_SHADOW_PATTERN.matcher(css).find(), "material3.css must not use drop/inner shadows");
    }

    @Test
    void keyColorPairsMeetWcagContrastThresholds() {
        assertContrastAtLeast(MD3_ON_SURFACE, MD3_SURFACE, 4.5, "onSurface / surface");
        assertContrastAtLeast(MD3_ON_SURFACE, MD3_SURFACE_CONTAINER, 4.5, "onSurface / surfaceContainer");
        assertContrastAtLeast(MD3_ON_SURFACE, MD3_SURFACE_CONTAINER_HIGH, 4.5, "onSurface / surfaceContainerHigh");
        assertContrastAtLeast(MD3_ON_SURFACE, MD3_SURFACE_CONTAINER_HIGHEST, 4.5, "onSurface / surfaceContainerHighest");
        assertContrastAtLeast(MD3_ON_SURFACE_VARIANT, MD3_SURFACE, 4.5, "onSurfaceVariant / surface");
        assertContrastAtLeast(MD3_ON_SURFACE_VARIANT, MD3_SURFACE_CONTAINER, 4.5, "onSurfaceVariant / surfaceContainer");
        assertContrastAtLeast(MD3_ON_SURFACE_SUBTLE, MD3_SURFACE_CONTAINER, 4.5, "onSurfaceSubtle / surfaceContainer");
        assertContrastAtLeast(MD3_PRIMARY, MD3_SURFACE, 4.5, "primary / surface");
        assertContrastAtLeast(MD3_ON_PRIMARY, MD3_PRIMARY, 4.5, "onPrimary / primary");
        assertContrastAtLeast(MD3_ON_PRIMARY_CONTAINER, MD3_PRIMARY_CONTAINER, 4.5, "onPrimaryContainer / primaryContainer");
        assertContrastAtLeast(MD3_ON_SECONDARY_CONTAINER, MD3_SECONDARY_CONTAINER, 4.5, "onSecondaryContainer / secondaryContainer");
        assertContrastAtLeast(MD3_ERROR, MD3_SURFACE, 4.5, "error / surface");
        assertContrastAtLeast(MD3_ON_ERROR_CONTAINER, MD3_ERROR_CONTAINER, 4.5, "onErrorContainer / errorContainer");
        assertContrastAtLeast(MD3_OUTLINE, MD3_SURFACE, 3.0, "outline / surface");
        assertContrastAtLeast(MD3_OUTLINE, MD3_SURFACE_CONTAINER, 3.0, "outline / surfaceContainer");
    }

    @Test
    void hardcodedIconColorsMeetContrastOnDarkAndLightSurfaces() {
        List<Color> iconColors = List.of(
                IconTheme.DEFAULT_DISABLED_COLOR,
                IconTheme.DEFAULT_GROUP_COLOR,
                IconTheme.SELECTED_COLOR,
                Color.web("#1F9AAF"),
                Color.web("#E5534B"),
                Color.web("#D08400"),
                Color.web("#3F82E8"),
                Color.web("#2F9E44"),
                Color.web("#B58900")
        );

        for (Color color : iconColors) {
            assertContrastAtLeast(color, MD3_SURFACE, 3.0, color + " on dark surface");
            assertContrastAtLeast(color, MD3_SURFACE_CONTAINER, 3.0, color + " on dark surface container");
            assertContrastAtLeast(color, LIGHT_SURFACE, 3.0, color + " on light surface");
        }
    }

    @Test
    void coreControlsRenderWithDarkSurfacesInBothColorSchemes() {
        for (ColorScheme scheme : List.of(ColorScheme.DARK, ColorScheme.LIGHT)) {
            interact(() -> {
                Button button = new Button("Action");
                TextField textField = new TextField("Text");
                ComboBox<String> comboBox = new ComboBox<>();
                CheckBox checkBox = new CheckBox("Check");
                RadioButton radioButton = new RadioButton("Radio");
                TabPane tabPane = new TabPane(new Tab("Library"));
                TableView<String> tableView = new TableView<>();
                MenuBar menuBar = new MenuBar();
                ToolBar toolBar = new ToolBar();
                SplitPane splitPane = new SplitPane();
                DialogPane dialogPane = new DialogPane();
                ToggleSwitch toggleSwitch = new ToggleSwitch("Switch");
                TagsField<String> tagsField = new TagsField<>();

                VBox container = new VBox(
                        button, textField, comboBox, checkBox, radioButton,
                        tabPane, tableView, menuBar, toolBar, splitPane,
                        dialogPane, toggleSwitch, tagsField);

                Scene scene = new Scene(container, 800, 600);
                scene.getStylesheets().setAll(stylesheet(MATERIAL3_CSS), stylesheet(BASE_CSS));
                scene.getPreferences().setColorScheme(scheme);
                container.applyCss();
                container.layout();

                assertDarkBackground(container, "root (" + scheme + ")");
                assertDarkBackground(button, "button (" + scheme + ")");
                assertDarkBackground(textField, "textField (" + scheme + ")");
                assertDarkBackground(comboBox, "comboBox (" + scheme + ")");
                assertDarkBackground(tableView, "tableView (" + scheme + ")");
                assertDarkBackground(menuBar, "menuBar (" + scheme + ")");
                assertDarkBackground(toolBar, "toolBar (" + scheme + ")");
                assertDarkBackground(dialogPane, "dialogPane (" + scheme + ")");
                assertDarkBackground(tagsField, "tagsField (" + scheme + ")");
            });
        }
    }

    @Test
    void aboutDialogButtonsAreNotTruncatedUnderMaterial3AtRaisedFontSize() {
        interact(() -> {
            Injector.setModelOrService(GuiPreferences.class, mock(GuiPreferences.class));
            Injector.setModelOrService(NativeDesktop.class, mock(NativeDesktop.class));
            Injector.setModelOrService(DialogService.class, mock(DialogService.class));
            Injector.setModelOrService(ClipBoardManager.class, mock(ClipBoardManager.class));
            Injector.setModelOrService(BuildInfo.class, new BuildInfo());
            Injector.setModelOrService(ThemeManager.class, mock(ThemeManager.class));
            Injector.setModelOrService(KeyBindingRepository.class, mock(KeyBindingRepository.class));
            Injector.setModelOrService(StateManager.class, mock(StateManager.class));

            AboutDialogView dialog = new AboutDialogView();
            dialog.initOwner(stage);
            dialog.show();
            dialog.getDialogPane().getScene().getStylesheets().setAll(stylesheet(MATERIAL3_CSS), stylesheet(BASE_CSS));
            dialog.getDialogPane().getScene().getRoot().getStyleClass().add("font-size-12");
            dialog.getDialogPane().applyCss();
            dialog.getDialogPane().layout();

            Button copyButton = (Button) dialog.getDialogPane().lookup("#copyVersionButton");
            Button closeButton = (Button) dialog.getDialogPane().lookup("#closeButton");
            assertNotNull(copyButton);
            assertNotNull(closeButton);
            assertEquals(List.of("Copy Version", "Close"), List.of(copyButton.getText(), closeButton.getText()));
            DialogButtonAssertions.assertCaptionsAreNotTruncated(List.of(copyButton, closeButton));
            dialog.close();
        });
    }

    private static void assertDarkBackground(Region region, String label) {
        Background background = region.getBackground();
        assertNotNull(background, label + " should have a background");
        assertFalse(background.getFills().isEmpty(), label + " should have background fills");
        BackgroundFill topFill = background.getFills().getLast();
        Paint fill = topFill.getFill();
        Color color = assertInstanceOf(Color.class, fill, label + " top fill should be a solid color");
        assertTrue(relativeLuminance(color) < 0.15,
                "%s resolved to non-dark color %s (luminance %.3f)".formatted(label, color, relativeLuminance(color)));
    }

    private static void assertContrastAtLeast(Color foreground, Color background, double minimumRatio, String label) {
        double ratio = contrastRatio(foreground, background);
        assertTrue(ratio >= minimumRatio,
                "%s contrast ratio %.2f is below %.1f".formatted(label, ratio, minimumRatio));
    }

    private static double contrastRatio(Color first, Color second) {
        double lum1 = relativeLuminance(first);
        double lum2 = relativeLuminance(second);
        double lighter = Math.max(lum1, lum2);
        double darker = Math.min(lum1, lum2);
        return (lighter + 0.05) / (darker + 0.05);
    }

    private static double relativeLuminance(Color color) {
        return 0.2126 * linearize(color.getRed())
                + 0.7152 * linearize(color.getGreen())
                + 0.0722 * linearize(color.getBlue());
    }

    private static double linearize(double channel) {
        return channel <= 0.03928 ? channel / 12.92 : Math.pow((channel + 0.055) / 1.055, 2.4);
    }

    private static String readResource(String path) throws IOException {
        try (InputStream stream = Material3ThemeTest.class.getResourceAsStream(path)) {
            assertNotNull(stream, "Missing resource: " + path);
            return new String(stream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String stylesheet(String path) {
        URL resource = Material3ThemeTest.class.getResource(path);
        assertNotNull(resource, "Missing stylesheet: " + path);
        return resource.toExternalForm();
    }
}
