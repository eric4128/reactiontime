import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.LinkedList;
import java.util.Random;

public class ReactionGame extends JPanel implements MouseListener {

    private Rectangle target;
    private boolean targetVisible = false;
    private boolean roundActive = false;

    private long startTimeNano;
    private long reactionTime;

    private String message = "Click to start";
    private String averageMessage = "";

    private Random random = new Random();
    private LinkedList<Long> lastFiveTimes = new LinkedList<>();

    public ReactionGame() {
        addMouseListener(this);
        setPreferredSize(new Dimension(900, 650));
        setBackground(Color.WHITE);
    }

    private void startRound() {

        // 如果已有5次数据，计算平均
        if (lastFiveTimes.size() == 5) {
            long sum = 0;
            for (long t : lastFiveTimes) {
                sum += t;
            }
            long avg = sum / 5;
            averageMessage = "Average of last 5: " + avg + " ms";
        }

        message = "Wait...";
        targetVisible = false;
        roundActive = true;
        reactionTime = 0;
        repaint();

        int delay = 2000 + random.nextInt(3000);

        javax.swing.Timer timer =
                new javax.swing.Timer(delay, e -> spawnTarget());

        timer.setRepeats(false);
        timer.start();
    }

    private void spawnTarget() {
        int size = 60 + random.nextInt(100);
        int x = random.nextInt(getWidth() - size);
        int y = random.nextInt(getHeight() - size);

        target = new Rectangle(x, y, size, size);
        targetVisible = true;
        startTimeNano = System.nanoTime();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        if (targetVisible) {
            g.setColor(Color.BLUE);
            g.fillRect(target.x, target.y, target.width, target.height);
        }

        g.setColor(Color.BLACK);
        g.setFont(new Font("Arial", Font.BOLD, 18));

        g.drawString(message, 20, 30);

        if (reactionTime > 0) {
            g.drawString("Reaction Time: " + reactionTime + " ms", 20, 60);
        }

        if (!averageMessage.isEmpty()) {
            g.drawString(averageMessage, 20, 90);
        }
    }

    @Override
    public void mousePressed(MouseEvent e) {

        if (!roundActive) {
            startRound();
            return;
        }

        if (!targetVisible) {
            message = "Too early! Click to restart.";
            roundActive = false;
            repaint();
            return;
        }

        if (target.contains(e.getPoint())) {

            reactionTime =
                    (System.nanoTime() - startTimeNano) / 1_000_000;

            lastFiveTimes.add(reactionTime);

            if (lastFiveTimes.size() > 5) {
                lastFiveTimes.removeFirst();
            }

            message = "Click to play again";
            roundActive = false;
            targetVisible = false;
            repaint();
        }
    }

    public void mouseReleased(MouseEvent e) {}
    public void mouseClicked(MouseEvent e) {}
    public void mouseEntered(MouseEvent e) {}
    public void mouseExited(MouseEvent e) {}

    public static void main(String[] args) {

        JFrame frame = new JFrame("Reaction Time Test");
        ReactionGame game = new ReactionGame();

        frame.add(game);
        frame.pack();
        frame.setLocationRelativeTo(null);
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setVisible(true);
    }
}