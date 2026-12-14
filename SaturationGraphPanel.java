import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

public class SaturationGraphPanel extends JPanel {
    private final double[][] saturationHistory; 

    
    private static final Color[] CHICKEN_COLORS = {
            new Color(230, 25, 75),   
            new Color(60, 180, 75),   
            new Color(0, 130, 200),   
            new Color(245, 130, 48),  
            new Color(145, 30, 180),  
            new Color(70, 240, 240),  
            new Color(240, 50, 230),  
            new Color(128, 128, 0),   
            new Color(0, 0, 128),     
            new Color(170, 110, 40)   
    };

    public SaturationGraphPanel(double[][] saturationHistory) {
        this.saturationHistory = saturationHistory;
        setPreferredSize(new Dimension(1000, 620));
        setBackground(Color.WHITE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        int leftPad = 70;
        int rightPad = 140; 
        int topPad = 50;
        int bottomPad = 60;

        int graphWidth = width - leftPad - rightPad;
        int graphHeight = height - topPad - bottomPad;
        int zeroY = topPad + (graphHeight / 2); 
        int halfHeight = graphHeight / 2;

        
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 16));
        g2.drawString("90 Saniyelik Tavuk Doygunluk - Açlık Grafiği (-%100 ile +%100)", leftPad, 30);

        
        g2.setFont(new Font("SansSerif", Font.PLAIN, 11));
        int[] yLevels = {100, 75, 50, 25, 0, -25, -50, -75, -100};
        for (int level : yLevels) {
            int y = (int) (zeroY - (level / 100.0) * halfHeight);

            if (level == 0) {
                g2.setColor(Color.DARK_GRAY);
                g2.setStroke(new BasicStroke(1.5f)); 
            } else {
                g2.setColor(new Color(230, 230, 230));
                g2.setStroke(new BasicStroke(1.0f));
            }
            g2.drawLine(leftPad, y, leftPad + graphWidth, y);

            g2.setColor(Color.BLACK);
            String label = (level > 0 ? "+" : "") + level + "%";
            g2.drawString(label, leftPad - 45, y + 4);
        }

        
        int maxSeconds = saturationHistory[0].length - 1; 
        for (int sec = 0; sec <= maxSeconds; sec += 10) {
            int x = leftPad + (int) (((double) sec / maxSeconds) * graphWidth);
            g2.setColor(new Color(230, 230, 230));
            g2.drawLine(x, topPad, x, topPad + graphHeight);

            g2.setColor(Color.BLACK);
            g2.drawString(sec + "s", x - 8, topPad + graphHeight + 20);
        }

        
        g2.setColor(Color.BLACK);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(leftPad, topPad, leftPad, topPad + graphHeight); 
        g2.drawString("Zaman (Saniye)", leftPad + graphWidth / 2 - 40, height - 15);

        
        g2.setStroke(new BasicStroke(2.0f));
        for (int i = 0; i < saturationHistory.length; i++) {
            g2.setColor(CHICKEN_COLORS[i % CHICKEN_COLORS.length]);

            for (int sec = 0; sec < maxSeconds; sec++) {
                int x1 = leftPad + (int) (((double) sec / maxSeconds) * graphWidth);
                int y1 = (int) (zeroY - (saturationHistory[i][sec] / 100.0) * halfHeight);

                int x2 = leftPad + (int) (((double) (sec + 1) / maxSeconds) * graphWidth);
                int y2 = (int) (zeroY - (saturationHistory[i][sec + 1] / 100.0) * halfHeight);

                g2.drawLine(x1, y1, x2, y2);
            }
        }

        
        int legendX = leftPad + graphWidth + 20;
        int legendY = topPad + 20;
        g2.setFont(new Font("SansSerif", Font.BOLD, 12));
        g2.setColor(Color.BLACK);
        g2.drawString("Tavuklar:", legendX, legendY - 10);

        for (int i = 0; i < saturationHistory.length; i++) {
            int itemY = legendY + (i * 25);
            g2.setColor(CHICKEN_COLORS[i % CHICKEN_COLORS.length]);
            g2.fillRect(legendX, itemY, 18, 12);

            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 12));
            g2.drawString("Tavuk " + i, legendX + 25, itemY + 11);
        }
    }
}