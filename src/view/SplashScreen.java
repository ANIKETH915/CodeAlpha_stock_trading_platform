package view;

import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JWindow;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.geom.RoundRectangle2D;

/**
 * Simple splash screen shown for ~2 seconds at startup.
 * Displays the TradeFlow brand with a fade-in effect and loading animation,
 * then runs the provided callback to open the Dashboard.
 */
public class SplashScreen extends JWindow {

    private static final Color BG = new Color(25, 118, 210);
    private static final Color TEXT = Color.WHITE;
    private static final Color SUBTLE = new Color(187, 222, 251);

    private float opacityValue = 0f;
    private final Runnable onFinished;
    private final JProgressBar progressBar;
    private final JLabel loadingLabel;

    /**
     * @param onFinished callback invoked on the EDT after the splash finishes
     */
    public SplashScreen(Runnable onFinished) {
        this.onFinished = onFinished;

        setSize(420, 260);
        setLocationRelativeTo(null);
        setShape(new RoundRectangle2D.Double(0, 0, 420, 260, 18, 18));

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG);
        root.setPreferredSize(new Dimension(420, 260));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel brand = new JLabel("TradeFlow", SwingConstants.CENTER);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 32));
        brand.setForeground(TEXT);

        JLabel tagline = new JLabel("Stock Trading Simulator", SwingConstants.CENTER);
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        tagline.setForeground(SUBTLE);

        loadingLabel = new JLabel("Loading", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        loadingLabel.setForeground(SUBTLE);

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setPreferredSize(new Dimension(220, 8));
        progressBar.setForeground(Color.WHITE);
        progressBar.setBackground(new Color(13, 71, 161));
        progressBar.setBorderPainted(false);

        gbc.gridy = 0;
        gbc.insets = new Insets(28, 24, 2, 24);
        root.add(brand, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(2, 24, 28, 24);
        root.add(tagline, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(8, 80, 4, 80);
        root.add(progressBar, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(4, 24, 20, 24);
        root.add(loadingLabel, gbc);

        setContentPane(root);
        setOpacity(0f);
    }

    /**
     * Shows the splash, animates fade-in + progress (~2 seconds), then opens the dashboard.
     */
    public void showSplash() {
        setVisible(true);

        Timer fadeTimer = new Timer(40, null);
        fadeTimer.addActionListener(e -> {
            opacityValue += 0.08f;
            if (opacityValue >= 1f) {
                opacityValue = 1f;
                setOpacity(1f);
                fadeTimer.stop();
            } else {
                setOpacity(opacityValue);
            }
        });
        fadeTimer.start();

        final int[] step = {0};
        final String[] dots = {"", ".", "..", "..."};

        // 40 ticks * 50ms = 2000ms
        Timer loadTimer = new Timer(50, null);
        loadTimer.addActionListener(e -> {
            step[0]++;
            progressBar.setValue(Math.min(100, (step[0] * 100) / 40));
            loadingLabel.setText("Loading" + dots[(step[0] / 4) % dots.length]);

            if (step[0] >= 40) {
                loadTimer.stop();
                fadeTimer.stop();
                setVisible(false);
                dispose();
                if (onFinished != null) {
                    onFinished.run();
                }
            }
        });
        loadTimer.start();
    }
}
