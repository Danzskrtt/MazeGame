package application;

import java.util.*;

public class MazeGenerator {
    public enum Difficulty {
        EASY(15, 15),
        MEDIUM(25, 25),
        HARD(35, 35);
        
        private final int width;
        private final int height;
        
        Difficulty(int width, int height) {
            this.width = width;
            this.height = height;
        }
        
        public int getWidth() { return width; }
        public int getHeight() { return height; }
    }
    
    private int[][] maze;
    private int width, height;
    private Random random;
    
    // 0 = wall, 1 = path, 2 = start, 3 = end
    public static final int WALL = 0;
    public static final int PATH = 1;
    public static final int START = 2;
    public static final int END = 3;
    
    public MazeGenerator(Difficulty difficulty) {
        this.width = difficulty.getWidth();
        this.height = difficulty.getHeight();
        this.random = new Random();
        generateMaze();
    }
    
    private void generateMaze() {
        maze = new int[height][width];
        
        // Initialize maze with walls
        for (int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                maze[i][j] = WALL;
            }
        }
        
        // Use DFS to generate maze
        Stack<Point> stack = new Stack<>();
        Set<Point> visited = new HashSet<>();
        
        // Start from top-left corner (1,1) to ensure walls around edges
        Point start = new Point(1, 1);
        maze[start.y][start.x] = PATH;
        stack.push(start);
        visited.add(start);
        
        while (!stack.isEmpty()) {
            Point current = stack.peek();
            List<Point> neighbors = getUnvisitedNeighbors(current, visited);
            
            if (!neighbors.isEmpty()) {
                Point next = neighbors.get(random.nextInt(neighbors.size()));
                
                // Remove wall between current and next
                Point wall = new Point(
                    current.x + (next.x - current.x) / 2,
                    current.y + (next.y - current.y) / 2
                );
                
                maze[wall.y][wall.x] = PATH;
                maze[next.y][next.x] = PATH;
                
                visited.add(next);
                stack.push(next);
            } else {
                stack.pop();
            }
        }
        
        // Set start and end positions
        maze[1][1] = START;
        maze[height - 2][width - 2] = END;
    }
    
    private List<Point> getUnvisitedNeighbors(Point current, Set<Point> visited) {
        List<Point> neighbors = new ArrayList<>();
        int[][] directions = {{0, -2}, {2, 0}, {0, 2}, {-2, 0}};
        
        for (int[] dir : directions) {
            int newX = current.x + dir[0];
            int newY = current.y + dir[1];
            
            if (newX > 0 && newX < width - 1 && newY > 0 && newY < height - 1) {
                Point neighbor = new Point(newX, newY);
                if (!visited.contains(neighbor)) {
                    neighbors.add(neighbor);
                }
            }
        }
        
        return neighbors;
    }
    
    public int[][] getMaze() {
        return maze;
    }
    
    public int getWidth() {
        return width;
    }
    
    public int getHeight() {
        return height;
    }
    
    public Point getStartPosition() {
        return new Point(1, 1);
    }
    
    public Point getEndPosition() {
        return new Point(width - 2, height - 2);
    }
}