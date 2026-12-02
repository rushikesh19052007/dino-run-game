import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.io.File;
import javax.sound.sampled.*;

public class GamePanel extends JPanel {

    // ====== GAME STATES ======
    boolean gameStarted = false;
    boolean gameOver = false;
    boolean victory = false;

    boolean victorySoundPlayed = false;
    boolean gameOverSoundPlayed = false;

    // ====== GROUND ======
    int groundY = 240;

    // ====== DINO ======
    int dinoWidth = 70;
    int dinoHeight = 70;
    int dinoX = 100;
    int dinoY;
    int velocityY = 0;
    int gravity = 1;
    boolean isJumping = false;

    // ====== OBSTACLE (Smaller than dino) ======
    int obstacleWidth = 30;
    int obstacleHeight = 50;
    int obstacleX = 800;
    int obstacleY;
    int obstacleSpeed = 4;

    // ====== SCORE ======
    int score = 0;
    int winningScore = 2000;

    Timer timer;

    // ====== IMAGES ======
    Image dinoImage;
    Image cactusImage;
    Image wifiImage;

    public GamePanel() {

        setBackground(Color.WHITE);
        setFocusable(true);

        dinoY = groundY - dinoHeight;
        obstacleY = groundY - obstacleHeight;

        dinoImage = new ImageIcon("assets/dino.jpeg").getImage();
        cactusImage = new ImageIcon("assets/cactus.jpeg").getImage();
        wifiImage = new ImageIcon("assets/wifi.jpeg").getImage();

        timer = new Timer(10, e -> updateGame());
        timer.start();

        addKeyListener(new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {

                // START GAME (only once at beginning)
                if (!gameStarted && e.getKeyCode() == KeyEvent.VK_SPACE) {
                    gameStarted = true;
                }

                // JUMP
                if (gameStarted && !gameOver && !victory &&
                        e.getKeyCode() == KeyEvent.VK_SPACE && !isJumping) {

                    velocityY = -22;
                    isJumping = true;
                    playSound("assets/jump.wav");
                }

                // RESTART
                if ((gameOver || victory) && e.getKeyCode() == KeyEvent.VK_R) {
                    restartGame();
                }
            }
        });
    }

    public void updateGame() {

        if (!gameStarted) {
            repaint();
            return;
        }

        if (!gameOver && !victory) {

            score++;

            // ===== VICTORY =====
            if (score >= winningScore) {
                victory = true;

                if (!victorySoundPlayed) {
                    playSound("assets/victory.wav");
                    victorySoundPlayed = true;
                }
                repaint();
                return;
            }

            // ===== JUMP PHYSICS =====
            velocityY += gravity;
            dinoY += velocityY;

            if (dinoY >= groundY - dinoHeight) {
                dinoY = groundY - dinoHeight;
                velocityY = 0;
                isJumping = false;
            }

            // ===== OBSTACLE MOVEMENT =====
            obstacleX -= obstacleSpeed;

            if (obstacleX < -obstacleWidth) {
                obstacleX = 800;
            }

            // ===== COLLISION =====
            Rectangle dinoRect = new Rectangle(dinoX, dinoY, dinoWidth, dinoHeight);
            Rectangle obstacleRect = new Rectangle(obstacleX, obstacleY, obstacleWidth, obstacleHeight);

            if (dinoRect.intersects(obstacleRect)) {
                gameOver = true;

                if (!gameOverSoundPlayed) {
                    playSound("assets/gameover.wav");
                    gameOverSoundPlayed = true;
                }
            }
        }

        repaint();
    }

    public void restartGame() {

        dinoY = groundY - dinoHeight;
        velocityY = 0;
        obstacleX = 800;

        score = 0;
        gameOver = false;
        victory = false;

        victorySoundPlayed = false;
        gameOverSoundPlayed = false;
    }

    public void playSound(String soundPath) {
        try {
            File soundFile = new File(soundPath);
            if (!soundFile.exists()) return;

            AudioInputStream audioStream = AudioSystem.getAudioInputStream(soundFile);
            Clip clip = AudioSystem.getClip();
            clip.open(audioStream);
            clip.start();
        } catch (Exception e) {
            System.out.println("Sound format issue");
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        // ===== START SCREEN =====
        if (!gameStarted) {
            g.setFont(new Font("Arial", Font.BOLD, 28));
            g.drawString("DINO RUN - Offline Survival", 200, 100);

            g.setFont(new Font("Arial", Font.PLAIN, 20));
            g.drawString("Press SPACE to Start", 300, 150);
            return;
        }

        // ===== GROUND =====
        g.setColor(Color.GRAY);
        g.fillRect(0, groundY, 800, 5);

        // ===== IMAGES =====
        g.drawImage(dinoImage, dinoX, dinoY, dinoWidth, dinoHeight, null);
        g.drawImage(cactusImage, obstacleX, obstacleY, obstacleWidth, obstacleHeight, null);

        // ===== SCORE =====
        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 16));
        g.drawString("Score: " + score, 680, 30);

        // ===== GAME OVER =====
        if (gameOver) {
            g.setFont(new Font("Arial", Font.BOLD, 22));
            g.drawString("GAME OVER - Press R to Restart", 200, 120);
        }

        // ===== VICTORY =====
        if (victory) {
            g.drawImage(wifiImage, 360, 60, 80, 80, null);

            g.setFont(new Font("Arial", Font.BOLD, 22));
            g.drawString("INTERNET CONNECTED!", 250, 160);
            g.drawString("Dino is finally free!", 270, 190);
            g.drawString("Press R to Play Again", 250, 220);
        }
    }
}