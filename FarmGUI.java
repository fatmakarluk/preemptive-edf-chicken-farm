import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class FarmGUI extends JFrame implements SimulationController.SimulationListener {
    private final List<ChickenPanel> chickenPanels;
    private final List<Chicken> chickens;
    private final JLabel timerLabel;
    private final JLabel statsLabel;

    public FarmGUI(List<Chicken> chickens, String scenarioTitle) {
        this.chickens = chickens;
        this.chickenPanels = new ArrayList<>();

        setTitle("Preemptive EDF Tavuk Çiftliği Simülasyonu - " + scenarioTitle);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 720);
        setLocationRelativeTo(null); // Pencereyi ekranın ortasında aç
        setLayout(new BorderLayout(10, 10));

        // ÜST BİLGİ PANELİ (Süre ve Özet İstatistik)
        JPanel topHeader = new JPanel(new GridLayout(1, 2, 10, 0));
        topHeader.setBackground(new Color(44, 62, 80));
        topHeader.setBorder(BorderFactory.createEmptyBorder(12, 20, 12, 20));

        timerLabel = new JLabel("Süre: 0 / 90 sn", SwingConstants.LEFT);
        timerLabel.setForeground(Color.WHITE);
        timerLabel.setFont(new Font("SansSerif", Font.BOLD, 18));

        statsLabel = new JLabel("Yemlik Kapasitesi: 0 / 3  |  Hayatta: 10  |  Ölü: 0", SwingConstants.RIGHT);
        statsLabel.setForeground(new Color(236, 240, 241));
        statsLabel.setFont(new Font("SansSerif", Font.BOLD, 15));

        topHeader.add(timerLabel);
        topHeader.add(statsLabel);
        add(topHeader, BorderLayout.NORTH);

        // ORTA ALAN: 10 Tavuk Paneli (2 satır x 5 sütun düzeni)
        JPanel gridPanel = new JPanel(new GridLayout(2, 5, 10, 10));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 15, 15));
        gridPanel.setBackground(new Color(245, 246, 250));

        for (Chicken c : chickens) {
            ChickenPanel panel = new ChickenPanel(c);
            chickenPanels.add(panel);
            gridPanel.add(panel);
        }

        add(gridPanel, BorderLayout.CENTER);
    }

    @Override
    public void onTick(int currentSecond) {
        // Swing güncellemelerini güvenli EDT thread'ine devrediyoruz
        SwingUtilities.invokeLater(() -> {
            timerLabel.setText("Süre: " + currentSecond + " / " + SimulationController.SIMULATION_DURATION + " sn");

            int eatingCount = 0;
            int deadCount = 0;
            for (Chicken c : chickens) {
                if (c.getChickenState() == ChickenState.YIYOR) eatingCount++;
                if (c.getChickenState() == ChickenState.OLU) deadCount++;
            }
            int aliveCount = chickens.size() - deadCount;
            statsLabel.setText(String.format("Yemlik Kapasitesi: %d / 3  |  Hayatta: %d  |  Ölü: %d",
                    eatingCount, aliveCount, deadCount));

            for (ChickenPanel panel : chickenPanels) {
                panel.updatePanel();
            }
        });
    }

    @Override
    public void onSimulationFinished(double[][] saturationHistory) {
        SwingUtilities.invokeLater(() -> {
            timerLabel.setText("Süre: 90 / 90 sn (TAMAMLANDI)");

            // 90 saniye dolduğunda yeni bir pencerede Doygunluk Grafiğini aç
            JFrame graphFrame = new JFrame("90 Saniyelik Tavuk Doygunluk Grafiği");
            graphFrame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            graphFrame.add(new SaturationGraphPanel(saturationHistory));
            graphFrame.pack();
            graphFrame.setLocationRelativeTo(this);
            graphFrame.setVisible(true);
        });
    }
}