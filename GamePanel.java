package oops; // Make sure this matches your folder

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics; // For centering text
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener; // For click to restart
import java.awt.event.MouseMotionListener;
import javax.swing.JPanel;

// Add MouseListener
public class GamePanel extends JPanel implements Runnable, MouseMotionListener, MouseListener {

    // --- Panel Settings ---
    final int PANEL_WIDTH = 800;
    final int PANEL_HEIGHT = 600;

    // --- Ball Properties ---
    int ballDiameter = 30;
    int ballX, ballY;
    final int START_BALL_X_VEL = 4;
    final int START_BALL_Y_VEL = 4;
    final int MAX_BALL_SPEED = 10; 
    int ballXVelocity, ballYVelocity; 

    // --- Paddle Properties ---
    final int START_PADDLE_WIDTH = 120;
    final int PADDLE_HEIGHT = 20;
    final int MIN_PADDLE_WIDTH = 40;
    int paddleWidth;
    int paddleX, paddleY;
    
    // --- Game State ---
    int score;
    boolean running; // Game state variable

    // --- Game Loop ---
    Thread gameThread;
    final int FPS = 60;

    public GamePanel() {
        ballX = (PANEL_WIDTH / 2) - (ballDiameter / 2);
        ballY = (PANEL_HEIGHT / 2) - (ballDiameter / 2);
        
        paddleX = (PANEL_WIDTH / 2) - (START_PADDLE_WIDTH / 2); 
        paddleY = PANEL_HEIGHT - PADDLE_HEIGHT - 15;

        resetGame(); // This will set running = true

        // Panel setup
        this.setPreferredSize(new Dimension(PANEL_WIDTH, PANEL_HEIGHT));
        this.setBackground(Color.BLACK);
        this.setDoubleBuffered(true);
        this.addMouseMotionListener(this);
        this.addMouseListener(this); // Add the click listener
        
        gameThread = new Thread(this);
        gameThread.start();
    }
    
    @Override
    public void run() {
        // Game loop
        double drawInterval = 1000000000.0 / FPS;
        double delta = 0;
        long lastTime = System.nanoTime();
        long currentTime;

        while (gameThread != null) {
            currentTime = System.nanoTime();
            delta += (currentTime - lastTime) / drawInterval;
            lastTime = currentTime;

            if (delta >= 1) {
                // Only update if the game is running
                if (running) {
                    update();
                }
                // We always repaint, to show the game over screen
                repaint(); 
                delta--;
            }
        }
    }

    public void update() {
        // Move the ball
        ballX += ballXVelocity;
        ballY += ballYVelocity;

        // Wall collisions
        if (ballX <= 0 || (ballX + ballDiameter) >= PANEL_WIDTH) {
            ballXVelocity = ballXVelocity * -1;
            if (ballX <= 0) ballX = 0;
            if ((ballX + ballDiameter) >= PANEL_WIDTH) ballX = PANEL_WIDTH - ballDiameter;
        }
        if (ballY <= 0) {
            ballYVelocity = ballYVelocity * -1;
            ballY = 0;
        }

        // Game Over
        if (ballY + ballDiameter >= PANEL_HEIGHT) {
            running = false; // Set game state to "over"
        }

        // Paddle collision
        Rectangle ballRect = new Rectangle(ballX, ballY, ballDiameter, ballDiameter);
        Rectangle paddleRect = new Rectangle(paddleX, paddleY, paddleWidth, PADDLE_HEIGHT);

        if (ballRect.intersects(paddleRect)) {
            if (ballYVelocity > 0) {
                ballYVelocity = ballYVelocity * -1; 
                ballY = paddleY - ballDiameter; 

                score++;
                if (score % 2 == 0) increaseSpeed();
                if (score % 5 == 0) {
                    if (paddleWidth > MIN_PADDLE_WIDTH) paddleWidth -= 20;
                }
            }
        }
    }
    
    //
    // --- THIS IS THE FIXED METHOD ---
    //
    public void increaseSpeed() {
        if (Math.abs(ballXVelocity) < MAX_BALL_SPEED) {
            ballXVelocity += (int)Math.signum(ballXVelocity);
        }
        // It now correctly uses MAX_BALL_SPEED
        if (Math.abs(ballYVelocity) < MAX_BALL_SPEED) { 
            ballYVelocity += (int)Math.signum(ballYVelocity);
        }
    }

    public void resetGame() {
        ballX = (PANEL_WIDTH / 2) - (ballDiameter / 2);
        ballY = (PANEL_HEIGHT / 2) - (ballDiameter / 2);
        score = 0;
        ballXVelocity = START_BALL_X_VEL;
        ballYVelocity = START_BALL_Y_VEL;
        paddleWidth = START_PADDLE_WIDTH;
        
        running = true; // Set game state to running
    }

    @Override
    public void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2d = (Graphics2D) g;

        // Draw paddle
        g2d.setColor(Color.GREEN);
        g2d.fillRect(paddleX, paddleY, paddleWidth, PADDLE_HEIGHT);
        
        // Draw score
        g2d.setColor(Color.YELLOW);
        g2d.setFont(new Font("Arial", Font.BOLD, 50));
        g2d.drawString(String.valueOf(score), (PANEL_WIDTH / 2) - 20, 50);

        // Only draw the ball if the game is running
        if (running) {
            g2d.setColor(Color.WHITE);
            g2d.fillOval(ballX, ballY, ballDiameter, ballDiameter);
        }
        
        // DRAW GAME OVER SCREEN
        if (!running) {
            // Set color and font for "GAME OVER"
            g2d.setColor(Color.RED);
            g2d.setFont(new Font("Arial", Font.BOLD, 75));
            FontMetrics fm = g2d.getFontMetrics();
            
            // Center "GAME OVER"
            String gameOverMsg = "GAME OVER";
            int msgX = (PANEL_WIDTH - fm.stringWidth(gameOverMsg)) / 2;
            int msgY = PANEL_HEIGHT / 2;
            g2d.drawString(gameOverMsg, msgX, msgY);
            
            // Set font for "Click to Restart"
            g2d.setColor(Color.WHITE);
            g2d.setFont(new Font("Arial", Font.PLAIN, 20));
            fm = g2d.getFontMetrics();
            
            // Center "Click to Restart"
            String restartMsg = "Click to Restart";
            int restartX = (PANEL_WIDTH - fm.stringWidth(restartMsg)) / 2;
            int restartY = (PANEL_HEIGHT / 2) + fm.getHeight() + 20; // 20 pixels below
            g2d.drawString(restartMsg, restartX, restartY);
        }
    }

    // --- MouseMotionListener Methods (no change) ---
    @Override
    public void mouseMoved(MouseEvent e) {
        int newPaddleX = e.getX() - (paddleWidth / 2);
        if (newPaddleX < 0) paddleX = 0;
        else if (newPaddleX > PANEL_WIDTH - paddleWidth) paddleX = PANEL_WIDTH - paddleWidth;
        else paddleX = newPaddleX;
    }
    @Override
    public void mouseDragged(MouseEvent e) { mouseMoved(e); }

    // --- MouseListener Methods (for restart) ---
    @Override
    public void mousePressed(MouseEvent e) {
        // If the game is over, a mouse press will restart it
        if (!running) {
            resetGame();
        }
    }
    
    // We don't need these, but they are required by the interface
    @Override
    public void mouseClicked(MouseEvent e) {}
    @Override
    public void mouseReleased(MouseEvent e) {}
    @Override
    public void mouseEntered(MouseEvent e) {}
    @Override
    public void mouseExited(MouseEvent e) {}
    
}