package engerek.ui;

import java.io.File;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.ToolBar;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * Main window for the Engerek IDE.
 * Provides a simple two-panel layout for code editing and output display.
 */
public class MainWindow extends Application {

    private static final String LOGO_PATH = "src/engerek/ui/logo.png";

    private TextArea codeEditor;
    private TextArea outputPanel;
    private Label statusLabel;

    @Override
    public void start(Stage primaryStage) {
        // Load logo image
        Image logoImage = loadLogoImage();

        // Set window icon
        if (logoImage != null) {
            primaryStage.getIcons().add(logoImage);
        }

        // Root layout
        BorderPane root = new BorderPane();

        // Toolbar (top)
        ToolBar toolBar = createToolBar(logoImage);
        root.setTop(toolBar);

        // Split pane (center)
        SplitPane splitPane = createSplitPane();
        root.setCenter(splitPane);

        // Status bar (bottom)
        HBox statusBar = createStatusBar();
        root.setBottom(statusBar);

        // Scene
        Scene scene = new Scene(root, 1000, 700);
        primaryStage.setTitle("Engerek - Türkçe Programlama Dili");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private Image loadLogoImage() {
        try {
            File logoFile = new File(LOGO_PATH);
            if (logoFile.exists()) {
                return new Image(logoFile.toURI().toString());
            } else {
                System.err.println("Logo dosyası bulunamadı: " + LOGO_PATH);
                return null;
            }
        } catch (Exception e) {
            System.err.println("Logo yüklenemedi: " + e.getMessage());
            return null;
        }
    }

    private ToolBar createToolBar(Image logoImage) {
        // Logo
        ImageView logoView = new ImageView();
        if (logoImage != null) {
            logoView.setImage(logoImage);
            logoView.setFitWidth(32);
            logoView.setFitHeight(32);
            logoView.setPreserveRatio(true);
        }

        // Spacer
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        // Run button
        Button runButton = new Button("Çalıştır");
        runButton.setOnAction(e -> {
            // Placeholder - will be connected in T-026
            System.out.println("Çalıştır butonu tıklandı");
            statusLabel.setText("Çalıştırılıyor...");
        });

        return new ToolBar(logoView, spacer, runButton);
    }

    private SplitPane createSplitPane() {
        // Code editor (left)
        codeEditor = new TextArea();
        codeEditor.setPromptText("Engerek kodunuzu buraya yazın...");
        codeEditor.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace;");

        // Output panel (right, read-only)
        outputPanel = new TextArea();
        outputPanel.setEditable(false);
        outputPanel.setPromptText("Çıktı burada görüntülenecek...");
        outputPanel.setStyle("-fx-font-family: 'Consolas', 'Courier New', monospace;");

        // Split pane
        SplitPane splitPane = new SplitPane();
        splitPane.setOrientation(Orientation.HORIZONTAL);
        splitPane.getItems().addAll(codeEditor, outputPanel);
        splitPane.setDividerPositions(0.5);

        return splitPane;
    }

    private HBox createStatusBar() {
        statusLabel = new Label("Hazır");
        statusLabel.setPadding(new Insets(5, 10, 5, 10));

        HBox statusBar = new HBox(statusLabel);
        statusBar.setStyle("-fx-background-color: #333333;");

        return statusBar;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
