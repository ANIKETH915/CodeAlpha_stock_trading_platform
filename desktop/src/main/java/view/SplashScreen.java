package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;

/**
 * Simple splash screen shown for ~2 seconds at startup.
 * Displays the TradeFlow brand with a fade-in effect and loading animation,
 * then runs the provided callback to open the Dashboard.
 */
public class SplashScreen extends JWindow {

    private static final Color BG = new Color(10, 15, 30);
    private static final Color TEXT = new Color(241, 245, 249);
    private static final Color SUBTLE = new Color(148, 163, 184);

    private float opacityValue = 0f;
    private final boolean translucencySupported;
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

        boolean shapeSupported = false;
        boolean fadeSupported = false;
        try {
            GraphicsDevice gd = GraphicsEnvironment.getLocalGraphicsEnvironment().getDefaultScreenDevice();
            shapeSupported = gd.isWindowTranslucencySupported(
                    GraphicsDevice.WindowTranslucency.PERPIXEL_TRANSPARENT);
            fadeSupported = gd.isWindowTranslucencySupported(
                    GraphicsDevice.WindowTranslucency.TRANSLUCENT);
        } catch (RuntimeException ignored) {
            // Fall back to opaque rectangular window on unsupported environments.
        }

        if (shapeSupported) {
            try {
                setShape(new RoundRectangle2D.Double(0, 0, 420, 260, 18, 18));
            } catch (UnsupportedOperationException ignored) {
                // Safe opaque fallback
            }
        }

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(BG);
        root.setPreferredSize(new Dimension(420, 260));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.anchor = GridBagConstraints.CENTER;

        // Custom painted TradeFlow Logo
        JPanel logoPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                // Draw logo background
                g2.setColor(new Color(99, 102, 241));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);

                g2.setColor(Color.WHITE);
                g2.setStroke(new BasicStroke(2.5f));
                // Trend Line
                g2.drawLine(10, 26, 18, 18);
                g2.drawLine(18, 18, 22, 22);
                g2.drawLine(22, 22, 30, 12);
                // Arrow
                g2.drawLine(25, 12, 30, 12);
                g2.drawLine(30, 17, 30, 12);
                g2.dispose();
            }
        };
        logoPanel.setPreferredSize(new Dimension(40, 40));
        logoPanel.setOpaque(false);

        JLabel brand = new JLabel("TradeFlow", SwingConstants.CENTER);
        brand.setFont(new Font("Segoe UI", Font.BOLD, 34));
        brand.setForeground(TEXT);

        JLabel tagline = new JLabel("Stock Trading Simulator", SwingConstants.CENTER);
        tagline.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tagline.setForeground(SUBTLE);

        loadingLabel = new JLabel("Loading", SwingConstants.CENTER);
        loadingLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        loadingLabel.setForeground(SUBTLE);

        progressBar = new JProgressBar(0, 100);
        progressBar.setValue(0);
        progressBar.setStringPainted(false);
        progressBar.setPreferredSize(new Dimension(220, 6));
        progressBar.setForeground(new Color(99, 102, 241));
        progressBar.setBackground(new Color(30, 41, 59));
        progressBar.setBorderPainted(false);

        gbc.gridy = 0;
        gbc.insets = new Insets(20, 24, 8, 24);
        root.add(logoPanel, gbc);

        gbc.gridy = 1;
        gbc.insets = new Insets(0, 24, 2, 24);
        root.add(brand, gbc);

        gbc.gridy = 2;
        gbc.insets = new Insets(0, 24, 24, 24);
        root.add(tagline, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(8, 80, 4, 80);
        root.add(progressBar, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(4, 24, 16, 24);
        root.add(loadingLabel, gbc);

        setContentPane(root);
        this.translucencySupported = fadeSupported && applyOpacity(0f);
        if (!this.translucencySupported) {
            this.opacityValue = 1f;
        }
    }

    private boolean applyOpacity(float opacity) {
        try {
            setOpacity(opacity);
            return true;
        } catch (UnsupportedOperationException | SecurityException ignored) {
            return false;
        }
    }

    /**
     * Shows the splash, animates fade-in + progress (~2 seconds), then opens the dashboard.
     */
    public void showSplash() {
        setVisible(true);

        Timer fadeTimer = translucencySupported ? new Timer(40, null) : null;
        if (fadeTimer != null) {
            fadeTimer.addActionListener(e -> {
                opacityValue += 0.08f;
                if (opacityValue >= 1f) {
                    opacityValue = 1f;
                    applyOpacity(1f);
                    fadeTimer.stop();
                } else {
                    applyOpacity(opacityValue);
                }
            });
            fadeTimer.start();
        }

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
                if (fadeTimer != null) {
                    fadeTimer.stop();
                }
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
