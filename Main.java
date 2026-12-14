import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        // Senaryo 1 için false, Senaryo 2 (Tavuk 0, 2, 8 S değerleri düşürülmüş) için true yapın
        boolean useModifiedSet = false;

        int[][] chickenParams = {
                {14, 5, 6}, // Tavuk 0
                {6,  5, 4}, // Tavuk 1
                {12, 6, 7}, // Tavuk 2
                {5,  5, 3}, // Tavuk 3
                {15, 4, 6}, // Tavuk 4
                {7,  6, 4}, // Tavuk 5
                {10, 4, 3}, // Tavuk 6
                {4,  4, 3}, // Tavuk 7
                {12, 5, 5}, // Tavuk 8
                {7,  5, 4}  // Tavuk 9
        };
        String scenarioTitle = "Senaryo 1 (Orijinal Veri Seti)";

        if (useModifiedSet) {
            chickenParams[0][2] = 10; // Tavuk 0 S = 10
            chickenParams[2][2] = 11; // Tavuk 2 S = 11
            chickenParams[8][2] = 12; // Tavuk 8 S = 12
            scenarioTitle = "Senaryo 2 (Tavuk 0, 2, 8 S Değerleri Düşürülmüş)";
        }

        FeederMonitor monitor = new FeederMonitor();
        monitor.setLogEnabled(true);
        SimulationController controller = new SimulationController(monitor);

        for (int i = 0; i < chickenParams.length; i++) {
            controller.addChicken(new Chicken(
                    i, chickenParams[i][0], chickenParams[i][1], chickenParams[i][2], monitor, controller));
        }

        final String title = scenarioTitle;
        SwingUtilities.invokeLater(() -> {
            FarmGUI gui = new FarmGUI(controller.getChickens(), title);
            controller.setListener(gui);
            gui.setVisible(true);
            controller.start();
        });
    }
}