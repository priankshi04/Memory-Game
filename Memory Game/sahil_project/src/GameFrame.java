import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.*;
import java.util.List;

public class GameFrame extends JFrame {
    private User user;
    private JButton[][] cards;
    private String[][] symbols;
    private boolean[][] revealed;
    private JButton firstCard, secondCard;
    private int firstRow, firstCol, secondRow, secondCol;
    private int score = 0;
    private int pairsFound = 0;
    private javax.swing.Timer gameTimer;
    private int timeLeft = 45;
    private JLabel scoreLabel, timerLabel, userLabel;
    
    private final String[] SYMBOLS = {"♠", "♥", "♦", "♣", "★", "♪", "♫", "☀", "☂", "☃"};
    
    public GameFrame(User user) {
        this.user = user;
        setTitle("MemoryFlip Game");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 600);
        setLocationRelativeTo(null);
        
        initializeGame();
        setupUI();
        startTimer();
    }
    
    private void initializeGame() {
        cards = new JButton[4][5];
        symbols = new String[4][5];
        revealed = new boolean[4][5];
        
        List<String> gameSymbols = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            gameSymbols.add(SYMBOLS[i]);
            gameSymbols.add(SYMBOLS[i]);
        }
        Collections.shuffle(gameSymbols);
        
        int index = 0;
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                symbols[i][j] = gameSymbols.get(index++);
            }
        }
    }
    
    private void setupUI() {
        setLayout(new BorderLayout());
        
        // Top bar with game title and user info
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBackground(new Color(25, 25, 112));
        topBar.setPreferredSize(new Dimension(700, 60));
        
        JLabel titleLabel = new JLabel("MemoryFlip");
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 0));
        
        userLabel = new JLabel("Hello " + user.getUsername() + "!");
        userLabel.setForeground(Color.WHITE);
        userLabel.setFont(new Font("Arial", Font.BOLD, 16));
        userLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 0, 20));
        
        topBar.add(titleLabel, BorderLayout.WEST);
        topBar.add(userLabel, BorderLayout.EAST);
        
        // Info panel for score and timer
        JPanel infoPanel = new JPanel(new FlowLayout());
        scoreLabel = new JLabel("Score: 0");
        timerLabel = new JLabel("Time: 45");
        scoreLabel.setFont(new Font("Arial", Font.BOLD, 14));
        timerLabel.setFont(new Font("Arial", Font.BOLD, 14));
        
        infoPanel.add(scoreLabel);
        infoPanel.add(Box.createHorizontalStrut(30));
        infoPanel.add(timerLabel);
        
        JPanel gamePanel = new JPanel(new GridLayout(4, 5, 5, 5));
        for (int i = 0; i < 4; i++) {
            for (int j = 0; j < 5; j++) {
                cards[i][j] = new JButton("?");
                cards[i][j].setFont(new Font("Segoe UI Symbol", Font.BOLD, 28));
                cards[i][j].setForeground(new Color(25, 25, 112));
                cards[i][j].setPreferredSize(new Dimension(80, 80));
                
                final int row = i, col = j;
                cards[i][j].addActionListener(e -> cardClicked(row, col));
                gamePanel.add(cards[i][j]);
            }
        }
        
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.add(topBar, BorderLayout.NORTH);
        northPanel.add(infoPanel, BorderLayout.SOUTH);
        
        add(northPanel, BorderLayout.NORTH);
        add(gamePanel, BorderLayout.CENTER);
    }
    
    private void cardClicked(int row, int col) {
        if (revealed[row][col] || (firstCard != null && secondCard != null)) return;
        
        cards[row][col].setText(symbols[row][col]);
        revealed[row][col] = true;
        
        if (firstCard == null) {
            firstCard = cards[row][col];
            firstRow = row;
            firstCol = col;
        } else if (secondCard == null) {
            secondCard = cards[row][col];
            secondRow = row;
            secondCol = col;
            
            javax.swing.Timer checkTimer = new javax.swing.Timer(1000, e -> checkMatch());
            checkTimer.setRepeats(false);
            checkTimer.start();
        }
    }
    
    private void checkMatch() {
        if (symbols[firstRow][firstCol].equals(symbols[secondRow][secondCol])) {
            score += 10;
            pairsFound++;
            scoreLabel.setText("Score: " + score);
            
            if (pairsFound == 10) {
                gameOver();
            }
        } else {
            cards[firstRow][firstCol].setText("?");
            cards[secondRow][secondCol].setText("?");
            revealed[firstRow][firstCol] = false;
            revealed[secondRow][secondCol] = false;
        }
        
        firstCard = secondCard = null;
    }
    
    private void startTimer() {
        gameTimer = new javax.swing.Timer(1000, e -> {
            timeLeft--;
            timerLabel.setText("Time: " + timeLeft);
            
            if (timeLeft <= 0) {
                gameOver();
            }
        });
        gameTimer.start();
    }
    
    private void gameOver() {
        gameTimer.stop();
        
        boolean newHighScore = score > user.getHighestScore();
        if (newHighScore) {
            user.updateHighestScore(score);
        }
        
        String message = "Game Over!\nYour Score: " + score + 
                        "\nHighest Score: " + user.getHighestScore();
        if (newHighScore) {
            message += "\n🎉 Highest Score!! 🎉";
        }
        
        int option = JOptionPane.showOptionDialog(this, message, "Game Over",
                JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE, null,
                new String[]{"Restart Game", "Exit"}, "Restart Game");
        
        if (option == 0) {
            restartGame();
        } else {
            System.exit(0);
        }
    }
    
    private void restartGame() {
        if (gameTimer != null) {
            gameTimer.stop();
        }
        
        score = 0;
        pairsFound = 0;
        timeLeft = 45;
        firstCard = secondCard = null;
        
        // Reinitialize arrays
        cards = new JButton[4][5];
        symbols = new String[4][5];
        revealed = new boolean[4][5];
        
        initializeGame();
        
        // Recreate UI
        getContentPane().removeAll();
        setupUI();
        revalidate();
        repaint();
        
        startTimer();
    }
}