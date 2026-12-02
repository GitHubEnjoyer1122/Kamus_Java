package com.mycompany.kamus;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;

public class MabarLobbyDialog extends JDialog {

    private final GameArenaPanel arenaPanel = new GameArenaPanel();

    public MabarLobbyDialog(Frame owner) {
        super(owner, "MABAR — 2-Paddle Brick Breaker", true);
        setSize(760, 520);
        setLocationRelativeTo(owner);
        setLayout(new BorderLayout(8, 8));
        getContentPane().setBackground(new Color(30, 41, 59));

        JLabel infoLabel = new JLabel(
                "P1 (Kiri): [A] Kiri, [D] Kanan   |   P2 (Kanan): [←] Kiri, [→] Kanan   |   [R] Reset Bola",
                SwingConstants.CENTER
        );
        infoLabel.setFont(new Font("SansSerif", Font.BOLD, 12));
        infoLabel.setForeground(Color.WHITE);
        add(infoLabel, BorderLayout.NORTH);

        add(arenaPanel, BorderLayout.CENTER);

        JButton btnRestart = new JButton("Mulai Ulang");
        btnRestart.addActionListener(e -> {
            arenaPanel.resetGame(true);
            arenaPanel.requestFocusInWindow();
        });
        add(btnRestart, BorderLayout.SOUTH);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowOpened(WindowEvent e) {
                arenaPanel.requestFocusInWindow();
                arenaPanel.startLoop();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                arenaPanel.stopLoop();
            }
        });
    }

    private static class Brick {
        final Rectangle rect;
        boolean broken;

        Brick(int x, int y, int w, int h) {
            this.rect = new Rectangle(x, y, w, h);
            this.broken = false;
        }
    }

    private static class GameArenaPanel extends JPanel implements KeyListener {

        private static final int ARENA_W = 720;
        private static final int ARENA_H = 420;
        private static final int PADDLE_W = 145;
        private static final int PADDLE_H = 7;
        private static final int PADDLE_Y = 345;
        private static final int PADDLE_SPEED = 7;
        private static final int BALL_SIZE = 18;

        private final Timer gameTimer;
        private final List<Brick> bricks = new ArrayList<>();

        private int p1X = 110;
        private int p2X = 435;

        private double ballX;
        private double ballY;
        private double ballVx = 3.8;
        private double ballVy = -3.8;

        private int score = 0;
        private String statusText = "";
        private boolean roundOver = false;

        private boolean aPressed;
        private boolean dPressed;
        private boolean leftPressed;
        private boolean rightPressed;

        GameArenaPanel() {
            setPreferredSize(new Dimension(ARENA_W, ARENA_H));
            setBackground(new Color(112, 146, 190));
            setFocusable(true);
            addKeyListener(this);

            initBricks();
            resetBall(true);

            gameTimer = new Timer(16, (ActionEvent e) -> updateGame());
        }

        void startLoop() {
            if (!gameTimer.isRunning()) {
                gameTimer.start();
            }
        }

        void stopLoop() {
            if (gameTimer.isRunning()) {
                gameTimer.stop();
            }
        }

        void resetGame(boolean fullReset) {
            if (fullReset) {
                score = 0;
                initBricks();
            }
            p1X = 110;
            p2X = 435;
            resetBall(true);
        }

        private void initBricks() {
            bricks.clear();
            int cols = 9;
            int rows = 3;
            int brickW = ARENA_W / cols;
            int brickH = 26;

            for (int r = 0; r < rows; r++) {
                for (int c = 0; c < cols; c++) {
                    bricks.add(new Brick(c * brickW, r * brickH, brickW, brickH));
                }
            }
        }

        private void resetBall(boolean serveLeft) {
            ballX = ARENA_W / 2.0 - BALL_SIZE / 2.0;
            ballY = 175.0;
            ballVx = serveLeft ? -3.8 : 3.8;
            ballVy = 3.6;
            roundOver = false;
            statusText = "";
        }

        private void updateGame() {
            if (aPressed) {
                p1X -= PADDLE_SPEED;
            }
            if (dPressed) {
                p1X += PADDLE_SPEED;
            }
            if (leftPressed) {
                p2X -= PADDLE_SPEED;
            }
            if (rightPressed) {
                p2X += PADDLE_SPEED;
            }

            // Batasi papan kiri & kanan agar tidak keluar area dan saling menembus berlebihan
            p1X = Math.max(8, Math.min(p1X, ARENA_W / 2 - PADDLE_W - 6));
            p2X = Math.max(ARENA_W / 2 + 6, Math.min(p2X, ARENA_W - PADDLE_W - 8));

            if (!roundOver) {
                ballX += ballVx;
                ballY += ballVy;

                // Pantulan dinding kiri, kanan, atas
                if (ballX <= 0) {
                    ballX = 0;
                    ballVx = Math.abs(ballVx);
                } else if (ballX + BALL_SIZE >= ARENA_W) {
                    ballX = ARENA_W - BALL_SIZE;
                    ballVx = -Math.abs(ballVx);
                }

                if (ballY <= 0) {
                    ballY = 0;
                    ballVy = Math.abs(ballVy);
                }

                Rectangle ballRect = new Rectangle(
                        (int) Math.round(ballX),
                        (int) Math.round(ballY),
                        BALL_SIZE,
                        BALL_SIZE
                );

                // Tabrakan dengan blok merah
                int remainingBricks = 0;
                for (Brick brick : bricks) {
                    if (!brick.broken) {
                        if (ballRect.intersects(brick.rect)) {
                            brick.broken = true;
                            score += 10;
                            ballVy = -ballVy;
                            ballRect.y = (int) Math.round(ballY);
                        } else {
                            remainingBricks++;
                        }
                    }
                }

                if (remainingBricks == 0) {
                    initBricks();
                }

                // Pantulan papan kiri (Player 1)
                Rectangle p1Rect = new Rectangle(p1X, PADDLE_Y, PADDLE_W, PADDLE_H);
                if (ballVy > 0 && ballRect.intersects(p1Rect)) {
                    ballY = PADDLE_Y - BALL_SIZE;
                    double hitPos = ((ballX + BALL_SIZE / 2.0) - (p1X + PADDLE_W / 2.0)) / (PADDLE_W / 2.0);
                    ballVx = hitPos * 5.0;
                    if (Math.abs(ballVx) < 1.5) {
                        ballVx = (ballVx >= 0 ? 1.5 : -1.5);
                    }
                    ballVy = -Math.abs(ballVy);
                }

                // Pantulan papan kanan (Player 2)
                Rectangle p2Rect = new Rectangle(p2X, PADDLE_Y, PADDLE_W, PADDLE_H);
                if (ballVy > 0 && ballRect.intersects(p2Rect)) {
                    ballY = PADDLE_Y - BALL_SIZE;
                    double hitPos = ((ballX + BALL_SIZE / 2.0) - (p2X + PADDLE_W / 2.0)) / (PADDLE_W / 2.0);
                    ballVx = hitPos * 5.0;
                    if (Math.abs(ballVx) < 1.5) {
                        ballVx = (ballVx >= 0 ? 1.5 : -1.5);
                    }
                    ballVy = -Math.abs(ballVy);
                }

                // Bola jatuh ke bawah
                if (ballY > ARENA_H) {
                    roundOver = true;
                    statusText = "Bola jatuh! Tekan [R] atau klik Mulai Ulang";
                }
            }

            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            // Gambar blok merah dengan garis putih seperti sketsa
            for (Brick brick : bricks) {
                if (!brick.broken) {
                    g2.setColor(new Color(237, 28, 36));
                    g2.fillRect(brick.rect.x, brick.rect.y, brick.rect.width, brick.rect.height);

                    g2.setColor(Color.WHITE);
                    g2.drawRect(brick.rect.x, brick.rect.y, brick.rect.width, brick.rect.height);
                }
            }

            // Garis pemisah samar tengah arena
            g2.setColor(new Color(255, 255, 255, 55));
            g2.drawLine(ARENA_W / 2, 85, ARENA_W / 2, ARENA_H - 10);

            // Papan kiri (P1) & papan kanan (P2) warna putih
            g2.setColor(Color.WHITE);
            g2.fillRect(p1X, PADDLE_Y, PADDLE_W, PADDLE_H);
            g2.fillRect(p2X, PADDLE_Y, PADDLE_W, PADDLE_H);

            // Bola putih
            g2.fillOval((int) Math.round(ballX), (int) Math.round(ballY), BALL_SIZE, BALL_SIZE);

            // Skor kecil di pojok
            g2.setFont(new Font("SansSerif", Font.BOLD, 13));
            g2.drawString("Skor: " + score, 12, ARENA_H - 12);

            if (roundOver && !statusText.isEmpty()) {
                g2.setFont(new Font("SansSerif", Font.BOLD, 18));
                int textW = g2.getFontMetrics().stringWidth(statusText);
                g2.drawString(statusText, (ARENA_W - textW) / 2, ARENA_H / 2 + 20);
            }

            g2.dispose();
        }

        @Override
        public void keyPressed(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_A -> aPressed = true;
                case KeyEvent.VK_D -> dPressed = true;
                case KeyEvent.VK_LEFT -> leftPressed = true;
                case KeyEvent.VK_RIGHT -> rightPressed = true;
                case KeyEvent.VK_R -> resetGame(false);
                default -> { }
            }
        }

        @Override
        public void keyReleased(KeyEvent e) {
            switch (e.getKeyCode()) {
                case KeyEvent.VK_A -> aPressed = false;
                case KeyEvent.VK_D -> dPressed = false;
                case KeyEvent.VK_LEFT -> leftPressed = false;
                case KeyEvent.VK_RIGHT -> rightPressed = false;
                default -> { }
            }
        }

        @Override
        public void keyTyped(KeyEvent e) {
            // Tidak dipakai agar pergerakan papan responsif via keyPressed/keyReleased
        }
    }
}