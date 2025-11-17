package oops;
import javax.swing.JFrame;

public class GameFrame extends JFrame {

    GamePanel panel;

    public GameFrame() {
        panel = new GamePanel();
        
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setTitle("Bouncing Ball Game");
        
        this.add(panel);
        this.pack(); // Sizes the window to fit the panel
        
        this.setLocationRelativeTo(null); // Centers the window on screen
        this.setResizable(false);
        this.setVisible(true);
    }

    public static void main(String[] args) {
        // We create the GameFrame, which in turn creates the GamePanel
        new GameFrame();
    }
}