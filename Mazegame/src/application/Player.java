package application;

import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;

public class Player {
    private Point position;
    private Circle sprite;
    private int cellSize;
    
    public Player(Point startPosition, int cellSize) {
        this.position = new Point(startPosition);
        this.cellSize = cellSize;
        
        // Scale the player radius based on cell size
        double playerRadius = cellSize * 0.4; // 40% of cell size
        this.sprite = new Circle(playerRadius);
        this.sprite.setFill(Color.BLUE);
        this.sprite.setStroke(Color.DARKBLUE);
        this.sprite.setStrokeWidth(2);
        updateSpritePosition();
    }
    
    public void moveTo(Point newPosition) {
        this.position = new Point(newPosition);
        updateSpritePosition();
    }
    
    public void moveBy(int deltaX, int deltaY) {
        this.position.x += deltaX;
        this.position.y += deltaY;
        updateSpritePosition();
    }
    
    private void updateSpritePosition() {
        // Convert grid coordinates to pixel coordinates using dynamic cell size
        double pixelX = position.x * cellSize + cellSize / 2.0; // Center in cell
        double pixelY = position.y * cellSize + cellSize / 2.0; // Center in cell
        sprite.setCenterX(pixelX);
        sprite.setCenterY(pixelY);
    }
    
    public Point getPosition() {
        return new Point(position);
    }
    
    public Circle getSprite() {
        return sprite;
    }
}