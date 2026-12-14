import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.plaf.basic.BasicProgressBarUI;

public class ChickenPanel extends JPanel {
    private final Chicken chicken;

    private final JLabel titleLabel;
    private final JLabel statusLabel;
    private final JProgressBar eatBar;
    private final JProgressBar fullBar;
    private final JProgressBar starveBar;

    public ChickenPanel(Chicken chicken) {
        this.chicken = chicken;

        setLayout(new BorderLayout(6, 8));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(140, 140, 140), 2, true),
                BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));

        
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 2, 4));
        topPanel.setOpaque(false);

        String headerText = String.format("Tavuk %d  (C:%ds | T:%ds | S:%ds)",
                chicken.getChickenId(),
                chicken.getMaxEatTime(),
                chicken.getMaxFullTime(),
                chicken.getMaxStarveTime());
        titleLabel = new JLabel(headerText, SwingConstants.CENTER);
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        titleLabel.setForeground(new Color(33, 37, 41));

        statusLabel = new JLabel("TOK", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        statusLabel.setOpaque(true); 
        statusLabel.setForeground(Color.WHITE);
        statusLabel.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));

        topPanel.add(titleLabel);
        topPanel.add(statusLabel);
        add(topPanel, BorderLayout.NORTH);

        
        JPanel barsPanel = new JPanel(new GridLayout(3, 1, 4, 6));
        barsPanel.setOpaque(false);

        eatBar = createStyledBar(0, chicken.getMaxEatTime(), new Color(13, 110, 253));       
        fullBar = createStyledBar(0, chicken.getMaxFullTime(), new Color(25, 135, 84));     
        starveBar = createStyledBar(0, chicken.getMaxStarveTime(), new Color(220, 53, 69)); 

        barsPanel.add(wrapWithLabel("Yeme İlerlemesi:", eatBar));
        barsPanel.add(wrapWithLabel("Kalan Tokluk:", fullBar));
        barsPanel.add(wrapWithLabel("Ölüm Geri Sayımı:", starveBar));

        add(barsPanel, BorderLayout.CENTER);

        updatePanel();
    }

    private JProgressBar createStyledBar(int min, int max, Color foregroundColor) {
        JProgressBar bar = new JProgressBar(min, max);
        bar.setStringPainted(true);
        bar.setForeground(foregroundColor);
        bar.setBackground(new Color(233, 236, 239));
        bar.setFont(new Font("SansSerif", Font.BOLD, 11));
        bar.setBorder(BorderFactory.createLineBorder(new Color(180, 180, 180), 1));

        
        bar.setUI(new BasicProgressBarUI() {
            @Override
            protected Color getSelectionBackground() {
                return Color.BLACK; 
            }

            @Override
            protected Color getSelectionForeground() {
                return Color.WHITE; 
            }
        });
        return bar;
    }

    private JPanel wrapWithLabel(String labelText, JProgressBar bar) {
        JPanel wrapper = new JPanel(new BorderLayout(2, 2));
        wrapper.setOpaque(false);
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("SansSerif", Font.BOLD, 11));
        label.setForeground(new Color(52, 58, 64));
        wrapper.add(label, BorderLayout.NORTH);
        wrapper.add(bar, BorderLayout.CENTER);
        return wrapper;
    }

    public void updatePanel() {
        ChickenState currentState = chicken.getChickenState();

        
        setBackground(currentState.getBackgroundColor());
        statusLabel.setBackground(currentState.getBadgeColor());
        statusLabel.setText(currentState.getDisplayName());

        
        int eaten = chicken.getEatenTime();
        int maxEat = chicken.getMaxEatTime();
        eatBar.setValue(eaten);
        eatBar.setString(eaten + " / " + maxEat + " sn");

        
        int remFull = chicken.getRemainingFullTime();
        int maxFull = chicken.getMaxFullTime();
        fullBar.setValue(remFull);
        fullBar.setString(remFull + " / " + maxFull + " sn");

        
        int remStarve = chicken.getRemainingStarveTime();
        int maxStarve = chicken.getMaxStarveTime();
        starveBar.setValue(remStarve);
        starveBar.setString(remStarve + " / " + maxStarve + " sn");

        if (currentState == ChickenState.OLU) {
            eatBar.setString("ÖLDÜ");
            fullBar.setString("0 / " + maxFull + " sn");
            starveBar.setString("0 / " + maxStarve + " sn");
        }
    }
}