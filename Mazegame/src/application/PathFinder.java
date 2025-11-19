package application;

import java.util.*;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.util.Duration;

public class PathFinder {
    private MazeGenerator mazeGenerator;
    private GraphicsContext gc;
    private int CELL_SIZE; // Make this instance variable instead of static
    
    // Colors for visualization
    private static final Color VISITED_COLOR = Color.LIGHTBLUE;
    private static final Color CURRENT_COLOR = Color.YELLOW;
    private static final Color PATH_COLOR = Color.RED;
    private static final Color BACKTRACK_COLOR = Color.ORANGE;
    
    public PathFinder(MazeGenerator mazeGenerator, GraphicsContext gc, int cellSize) {
        this.mazeGenerator = mazeGenerator;
        this.gc = gc;
        this.CELL_SIZE = cellSize;
    }
    
    public List<Point> findSolution() {
        return findPath(mazeGenerator.getStartPosition(), mazeGenerator.getEndPosition(), false);
    }
    
    public void visualizeDFS(Runnable onComplete) {
        Timeline timeline = new Timeline();
        List<VisualizationStep> steps = generateVisualizationSteps();
        
        for (int i = 0; i < steps.size(); i++) {
            final int index = i;
            KeyFrame frame = new KeyFrame(Duration.millis(i * 100), e -> {
                VisualizationStep step = steps.get(index);
                drawVisualizationStep(step);
                
                // Call onComplete when finished
                if (index == steps.size() - 1 && onComplete != null) {
                    onComplete.run();
                }
            });
            timeline.getKeyFrames().add(frame);
        }
        
        timeline.play();
    }
    
    private List<VisualizationStep> generateVisualizationSteps() {
        List<VisualizationStep> steps = new ArrayList<>();
        Stack<Point> stack = new Stack<>();
        Set<Point> visited = new HashSet<>();
        Map<Point, Point> parent = new HashMap<>();
        
        Point start = mazeGenerator.getStartPosition();
        Point end = mazeGenerator.getEndPosition();
        
        stack.push(start);
        visited.add(start);
        
        while (!stack.isEmpty()) {
            Point current = stack.peek();
            
            // Add step showing current position
            steps.add(new VisualizationStep(
                VisualizationStep.StepType.VISIT,
                new Point(current),
                new HashSet<>(visited),
                new ArrayList<>(stack)
            ));
            
            if (current.equals(end)) {
                // Found the end, reconstruct path
                List<Point> path = reconstructPath(parent, start, end);
                steps.add(new VisualizationStep(
                    VisualizationStep.StepType.SOLUTION_FOUND,
                    null,
                    visited,
                    path
                ));
                break;
            }
            
            List<Point> neighbors = getValidNeighbors(current);
            Point nextUnvisited = null;
            
            for (Point neighbor : neighbors) {
                if (!visited.contains(neighbor)) {
                    nextUnvisited = neighbor;
                    break;
                }
            }
            
            if (nextUnvisited != null) {
                visited.add(nextUnvisited);
                parent.put(nextUnvisited, current);
                stack.push(nextUnvisited);
            } else {
                // Backtrack
                stack.pop();
                if (!stack.isEmpty()) {
                    steps.add(new VisualizationStep(
                        VisualizationStep.StepType.BACKTRACK,
                        stack.peek(),
                        visited,
                        new ArrayList<>(stack)
                    ));
                }
            }
        }
        
        return steps;
    }
    
    private void drawVisualizationStep(VisualizationStep step) {
        // Redraw the base maze first
        redrawBaseMaze();
        
        // Draw visited cells
        for (Point p : step.visited) {
            drawCell(p, VISITED_COLOR);
        }
        
        // Draw current path (stack)
        for (int i = 0; i < step.stack.size() - 1; i++) {
            Point current = step.stack.get(i);
            Point next = step.stack.get(i + 1);
            drawCell(current, PATH_COLOR);
            drawConnection(current, next, PATH_COLOR);
        }
        
        // Highlight based on step type
        switch (step.type) {
            case VISIT:
                if (step.currentPoint != null) {
                    drawCell(step.currentPoint, CURRENT_COLOR);
                }
                break;
            case BACKTRACK:
                if (step.currentPoint != null) {
                    drawCell(step.currentPoint, BACKTRACK_COLOR);
                }
                break;
            case SOLUTION_FOUND:
                // Draw the complete solution path
                for (int i = 0; i < step.stack.size() - 1; i++) {
                    Point current = step.stack.get(i);
                    Point next = step.stack.get(i + 1);
                    drawCell(current, Color.GOLD);
                    drawConnection(current, next, Color.GOLD);
                }
                if (!step.stack.isEmpty()) {
                    drawCell(step.stack.get(step.stack.size() - 1), Color.GOLD);
                }
                break;
        }
    }
    
    private void redrawBaseMaze() {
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
                gc.setStroke(Color.GRAY);
                gc.setLineWidth(0.5);
                gc.strokeRect(pixelX, pixelY, CELL_SIZE, CELL_SIZE);
            }
        }
    }
    
    private void drawCell(Point p, Color color) {
        double pixelX = p.x * CELL_SIZE + 2;
        double pixelY = p.y * CELL_SIZE + 2;
        
        gc.setFill(color);
        gc.fillRect(pixelX, pixelY, CELL_SIZE - 4, CELL_SIZE - 4);
    }
    
    private void drawConnection(Point from, Point to, Color color) {
        double fromX = from.x * CELL_SIZE + CELL_SIZE / 2;
        double fromY = from.y * CELL_SIZE + CELL_SIZE / 2;
        double toX = to.x * CELL_SIZE + CELL_SIZE / 2;
        double toY = to.y * CELL_SIZE + CELL_SIZE / 2;
        
        gc.setStroke(color);
        gc.setLineWidth(3);
        gc.strokeLine(fromX, fromY, toX, toY);
    }
    
    public void drawSolution() {
        List<Point> solution = findSolution();
        
        if (solution != null && !solution.isEmpty()) {
            // Draw the solution path
            for (int i = 0; i < solution.size(); i++) {
                Point p = solution.get(i);
                drawCell(p, Color.GOLD);
                
                if (i < solution.size() - 1) {
                    drawConnection(p, solution.get(i + 1), Color.GOLD);
                }
            }
        }
    }
    
    private List<Point> findPath(Point start, Point end, boolean visualize) {
        Stack<Point> stack = new Stack<>();
        Set<Point> visited = new HashSet<>();
        Map<Point, Point> parent = new HashMap<>();
        
        stack.push(start);
        visited.add(start);
        
        while (!stack.isEmpty()) {
            Point current = stack.pop();
            
            if (current.equals(end)) {
                return reconstructPath(parent, start, end);
            }
            
            for (Point neighbor : getValidNeighbors(current)) {
                if (!visited.contains(neighbor)) {
                    visited.add(neighbor);
                    parent.put(neighbor, current);
                    stack.push(neighbor);
                }
            }
        }
        
        return null; // No path found
    }
    
    private List<Point> reconstructPath(Map<Point, Point> parent, Point start, Point end) {
        List<Point> path = new ArrayList<>();
        Point current = end;
        
        while (current != null) {
            path.add(0, current);
            current = parent.get(current);
        }
        
        return path.isEmpty() || !path.get(0).equals(start) ? null : path;
    }
    
    private List<Point> getValidNeighbors(Point point) {
        List<Point> neighbors = new ArrayList<>();
        int[][] directions = {{0, -1}, {1, 0}, {0, 1}, {-1, 0}};
        int[][] maze = mazeGenerator.getMaze();
        
        for (int[] dir : directions) {
            int newX = point.x + dir[0];
            int newY = point.y + dir[1];
            
            if (newX >= 0 && newX < mazeGenerator.getWidth() && 
                newY >= 0 && newY < mazeGenerator.getHeight() &&
                maze[newY][newX] != MazeGenerator.WALL) {
                neighbors.add(new Point(newX, newY));
            }
        }
        
        return neighbors;
    }
    
    private static class VisualizationStep {
        enum StepType {
            VISIT, BACKTRACK, SOLUTION_FOUND
        }
        
        StepType type;
        Point currentPoint;
        Set<Point> visited;
        List<Point> stack;
        
        VisualizationStep(StepType type, Point currentPoint, Set<Point> visited, List<Point> stack) {
            this.type = type;
            this.currentPoint = currentPoint;
            this.visited = new HashSet<>(visited);
            this.stack = new ArrayList<>(stack);
        }
    }
}