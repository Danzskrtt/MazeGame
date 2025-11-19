package application;
	
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

public class Main extends Application {
    private static int CELL_SIZE = 20; // Make this dynamic instead of static final
    private MazeGenerator mazeGenerator;
    private Player player;
    private Canvas canvas;
    private GraphicsContext gc;
    private Label statusLabel;
    private boolean gameWon = false;
    private PathFinder pathFinder;
    private boolean solutionVisible = false;
    private StackPane gameContainer;
    
    @Override
    public void start(Stage primaryStage) {
        try {
            primaryStage.setTitle("Maze Game - Help the Ball Escape!");
            
            // Make the window resizable and set better minimum size
            primaryStage.setResizable(true);
            primaryStage.setMinWidth(700);
            primaryStage.setMinHeight(650);
            
            // Create UI components
            BorderPane root = new BorderPane();
            
            // Top panel with controls
            VBox topPanel = createTopPanel();
            root.setTop(topPanel);
            
            // Center panel with maze
            createGameArea(root);
            
            // Initialize with medium difficulty
            initializeGame(MazeGenerator.Difficulty.MEDIUM);
            
            // Create scene with better responsive sizing
            Scene scene = new Scene(root, 1000, 750); // Reduced height for better fit
            scene.getStylesheets().add(getClass().getResource("application.css").toExternalForm());
            
            // Handle keyboard input
            scene.setOnKeyPressed(e -> {
                if (!gameWon) {
                    handleKeyPress(e.getCode());
                }
            });
            
            // Ensure focus for key events
            scene.getRoot().requestFocus();
            
            // Make scene responsive to window resizing
            primaryStage.widthProperty().addListener((obs, oldVal, newVal) -> {
                javafx.application.Platform.runLater(() -> centerMaze());
            });
            
            primaryStage.heightProperty().addListener((obs, oldVal, newVal) -> {
                javafx.application.Platform.runLater(() -> centerMaze());
            });
            
            primaryStage.setScene(scene);
            primaryStage.show();
            
            // Center maze after showing with delay to ensure layout is complete
            javafx.application.Platform.runLater(() -> {
                try {
                    Thread.sleep(100); // Small delay for layout completion
                    centerMaze();
                } catch (InterruptedException ex) {
                    centerMaze();
                }
            });
            
        } catch(Exception e) {
            e.printStackTrace();
        }
    }
    
    private VBox createTopPanel() {
        VBox topPanel = new VBox(15);
        topPanel.setPadding(new Insets(15));
        topPanel.setAlignment(Pos.CENTER);
        topPanel.getStyleClass().add("control-panel");
        
        // Title
        Label titleLabel = new Label("Maze Game - Guide the Ball to Freedom!");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setTextFill(Color.DARKBLUE);
        titleLabel.getStyleClass().add("title-label");
        
        // Controls - make them wrap for smaller screens
        HBox controlsBox = createControlsBox();
        
        // Status label with better styling
        statusLabel = new Label("Use WASD or Arrow Keys to move the ball!");
        statusLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(800);
        statusLabel.setAlignment(Pos.CENTER);
        statusLabel.getStyleClass().add("status-label");
        
        topPanel.getChildren().addAll(titleLabel, controlsBox, statusLabel);
        return topPanel;
    }
    
    private HBox createControlsBox() {
        HBox controlsBox = new HBox(10);
        controlsBox.setAlignment(Pos.CENTER);
        
        // Difficulty selection
        VBox difficultyBox = new VBox(5);
        difficultyBox.setAlignment(Pos.CENTER);
        difficultyBox.getStyleClass().add("difficulty-box");
        Label difficultyLabel = new Label("Difficulty:");
        difficultyLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        
        ComboBox<MazeGenerator.Difficulty> difficultyCombo = new ComboBox<>();
        difficultyCombo.getItems().addAll(MazeGenerator.Difficulty.values());
        difficultyCombo.setValue(MazeGenerator.Difficulty.MEDIUM);
        difficultyCombo.setPrefWidth(120); // Increased width to show full text
        difficultyCombo.setMaxWidth(120);
        difficultyCombo.setMinWidth(120);
        
        difficultyBox.getChildren().addAll(difficultyLabel, difficultyCombo);
        
        // Buttons with better styling
        Button newGameButton = createStyledButton("New Game", "#4CAF50");
        newGameButton.setOnAction(e -> {
            initializeGame(difficultyCombo.getValue());
        });
        
        Button solutionButton = createStyledButton("Show Solution", "#2196F3");
        solutionButton.setOnAction(e -> {
            if (pathFinder != null) {
                if (solutionVisible) {
                    solutionVisible = false;
                    renderMaze();
                    solutionButton.setText("Show Solution");
                    statusLabel.setText("Solution hidden. Use WASD or Arrow Keys to move the boy!");
                } else {
                    solutionVisible = true;
                    pathFinder.drawSolution();
                    solutionButton.setText("Hide Solution");
                    statusLabel.setText("Solution is now visible (golden path). Press again to hide.");
                }
            }
        });
        
        Button visualizeButton = createStyledButton("Visualize DFS", "#FF9800");
        visualizeButton.setOnAction(e -> {
            if (pathFinder != null) {
                statusLabel.setText("Visualizing DFS algorithm... Watch how it explores the maze!");
                visualizeButton.setDisable(true);
                solutionButton.setDisable(true);
                
                pathFinder.visualizeDFS(() -> {
                    statusLabel.setText("DFS visualization complete! The algorithm found the path.");
                    visualizeButton.setDisable(false);
                    solutionButton.setDisable(false);
                });
            }
        });
        
        controlsBox.getChildren().addAll(difficultyBox, newGameButton, solutionButton, visualizeButton);
        return controlsBox;
    }
    
    private Button createStyledButton(String text, String color) {
        Button button = new Button(text);
        button.setStyle(String.format(
            "-fx-background-color: %s; " +
            "-fx-text-fill: white; " +
            "-fx-font-weight: bold; " +
            "-fx-font-size: 12px; " +
            "-fx-padding: 8 16 8 16; " +
            "-fx-background-radius: 5; " +
            "-fx-cursor: hand;", color));
        
        // Hover effects
        button.setOnMouseEntered(e -> {
            button.setStyle(button.getStyle() + "-fx-opacity: 0.8;");
        });
        button.setOnMouseExited(e -> {
            button.setStyle(button.getStyle().replace("-fx-opacity: 0.8;", ""));
        });
        
        return button;
    }
    
    private void initializeGame(MazeGenerator.Difficulty difficulty) {
        gameWon = false;
        solutionVisible = false;
        
        // Generate new maze
        mazeGenerator = new MazeGenerator(difficulty);
        
        // Calculate optimal cell size based on available space
        calculateOptimalCellSize();
        
        // Create canvas with proper sizing
        int canvasWidth = mazeGenerator.getWidth() * CELL_SIZE;
        int canvasHeight = mazeGenerator.getHeight() * CELL_SIZE;
        canvas = new Canvas(canvasWidth, canvasHeight);
        gc = canvas.getGraphicsContext2D();
        
        // Create PathFinder for this maze
        pathFinder = new PathFinder(mazeGenerator, gc, CELL_SIZE);
        
        // Create player
        player = new Player(mazeGenerator.getStartPosition(), CELL_SIZE);
        
        // Create a pane to hold canvas and player
        Pane gamePane = new Pane();
        gamePane.setPrefWidth(canvasWidth);
        gamePane.setPrefHeight(canvasHeight);
        gamePane.getChildren().clear();
        gamePane.getChildren().addAll(canvas, player.getSprite());
        
        // Clear and add to container
        gameContainer.getChildren().clear();
        gameContainer.getChildren().add(gamePane);
        
        // Render maze and update player position
        renderMaze();
        updatePlayerSprite();
        
        statusLabel.setText("Use WASD or Arrow Keys to move the ball! Find the exit!");
        statusLabel.setTextFill(Color.BLACK);
    }
    
    private void calculateOptimalCellSize() {
        // Get more accurate available space accounting for all UI elements
        double availableWidth = 950;  // Window width minus padding and margins
        double availableHeight = 500; // Reduced to account for top panel, status, and margins
        
        // Calculate cell size that will fit the maze perfectly in the window
        double cellWidthBasedOnWindow = availableWidth / mazeGenerator.getWidth();
        double cellHeightBasedOnWindow = availableHeight / mazeGenerator.getHeight();
        
        // Use the smaller dimension to ensure the entire maze fits
        CELL_SIZE = (int) Math.min(cellWidthBasedOnWindow, cellHeightBasedOnWindow);
        
        // Ensure minimum cell size for visibility
        CELL_SIZE = Math.max(CELL_SIZE, 6);
        // Ensure maximum cell size for performance
        CELL_SIZE = Math.min(CELL_SIZE, 22);
    }
    
    private void createGameArea(BorderPane root) {
        // Create container for the game with proper centering - no scroll pane
        gameContainer = new StackPane();
        gameContainer.setAlignment(Pos.CENTER);
        gameContainer.setPadding(new Insets(10)); // Reduced padding
        gameContainer.getStyleClass().add("game-container");
        gameContainer.setMinHeight(520); // Ensure minimum height for game area
        
        root.setCenter(gameContainer);
    }
    
    private void centerMaze() {
        if (gameContainer != null && canvas != null) {
            // Properly center the maze with better alignment
            gameContainer.setAlignment(Pos.CENTER);
            
            // Ensure the game container takes up available space
            double containerWidth = gameContainer.getWidth();
            double containerHeight = gameContainer.getHeight();
            double canvasWidth = canvas.getWidth();
            double canvasHeight = canvas.getHeight();
            
            // If dimensions are available, center properly
            if (containerWidth > 0 && containerHeight > 0) {
                double offsetX = (containerWidth - canvasWidth) / 2.0;
                double offsetY = (containerHeight - canvasHeight) / 2.0;
                
                // Apply centering translation if needed
                if (offsetX > 0 || offsetY > 0) {
                    gameContainer.setTranslateX(Math.max(0, offsetX));
                    gameContainer.setTranslateY(Math.max(0, offsetY - 10)); // Slight upward adjustment
                }
            }
        }
    }
    
    private void renderMaze() {
        int[][] maze = mazeGenerator.getMaze();
        
        for (int y = 0; y < mazeGenerator.getHeight(); y++) {
            for (int x = 0; x < mazeGenerator.getWidth(); x++) {
                double pixelX = x * CELL_SIZE;
                double pixelY = y * CELL_SIZE;
                
                switch (maze[y][x]) {
                    case MazeGenerator.WALL:
                        gc.setFill(Color.BLACK);
                        break;
                    case MazeGenerator.PATH:
                        gc.setFill(Color.WHITE);
                        break;
                    case MazeGenerator.START:
                        gc.setFill(Color.LIGHTGREEN);
                        break;
                    case MazeGenerator.END:
                        gc.setFill(Color.LIGHTCORAL);
                        break;
                }
                
                gc.fillRect(pixelX, pixelY, CELL_SIZE, CELL_SIZE);
                
                // Add border for visibility
                gc.setStroke(Color.GRAY);
                gc.setLineWidth(0.5);
                gc.strokeRect(pixelX, pixelY, CELL_SIZE, CELL_SIZE);
            }
        }
    }
    
    private void handleKeyPress(KeyCode keyCode) {
        Point currentPos = player.getPosition();
        Point newPos = new Point(currentPos);
        
        switch (keyCode) {
            case W:
            case UP:
                newPos.y--;
                break;
            case S:
            case DOWN:
                newPos.y++;
                break;
            case A:
            case LEFT:
                newPos.x--;
                break;
            case D:
            case RIGHT:
                newPos.x++;
                break;
            default:
                return; // Ignore other keys
        }
        
        // Check if move is valid
        if (isValidMove(newPos)) {
            player.moveTo(newPos);
            updatePlayerSprite();
            checkWinCondition(newPos);
        }
    }
    
    private boolean isValidMove(Point position) {
        int[][] maze = mazeGenerator.getMaze();
        
        // Check bounds
        if (position.x < 0 || position.x >= mazeGenerator.getWidth() || 
            position.y < 0 || position.y >= mazeGenerator.getHeight()) {
            return false;
        }
        
        // Check if it's not a wall
        return maze[position.y][position.x] != MazeGenerator.WALL;
    }
    
    private void updatePlayerSprite() {
        // Player now handles its own sprite positioning with dynamic cell size
        // No additional work needed here since Player class manages its position
    }
    
    private void checkWinCondition(Point position) {
        Point endPos = mazeGenerator.getEndPosition();
        if (position.equals(endPos)) {
            gameWon = true;
            statusLabel.setText("🎉 Congratulations! The ball escaped the maze! Click 'New Game' to play again.");
            statusLabel.setTextFill(Color.GREEN);
            
            // Add celebration effect to player
            player.getSprite().setFill(Color.GOLD);
            player.getSprite().setStroke(Color.ORANGE);
        }
    }
    
    public static void main(String[] args) {
        launch(args);
    }
}
