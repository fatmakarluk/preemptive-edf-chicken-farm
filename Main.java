import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        
        boolean useModifiedSet = false;
        int[][] chickenParams = {
                {15, 20, 25}, 
                {4,  15,  6}, 
                {12, 25, 22}, 
                {5,  12,  7}, 
                {15, 30, 28}, 
                {6,  18,  8}, 
                {10, 22, 15}, 
                {3,  10,  4}, 
                {14, 28, 24}, 
                {7,  19, 10}  
        };
        String scenarioTitle = "Senaryo 1 (Orijinal Veri Seti)";

        if (useModifiedSet) {
            chickenParams[0][2] = 10; 
            chickenParams[2][2] = 11; 
            chickenParams[8][2] = 12; 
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