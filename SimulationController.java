import java.util.ArrayList;
import java.util.List;

public class SimulationController extends Thread {
    public static final int SIMULATION_DURATION = 90; // 90 saniye

    private final List<Chicken> chickens;
    private final FeederMonitor monitor;
    private volatile boolean running = false;

    private double[][] saturationHistory;
    private SimulationListener listener;

    public interface SimulationListener {
        void onTick(int currentSecond);
        void onSimulationFinished(double[][] saturationHistory);
    }

    public SimulationController(FeederMonitor monitor) {
        super("Simulation-Controller");
        this.monitor = monitor;
        this.chickens = new ArrayList<>();
    }

    public void setListener(SimulationListener listener) { this.listener = listener; }
    public void addChicken(Chicken chicken) { chickens.add(chicken); }
    public List<Chicken> getChickens() { return chickens; }
    public boolean isRunning() { return running; }

    @Override
    public void run() {
        // Grafik verisi tavuk sayısına göre ayrılır (10'a sabitlenmez)
        saturationHistory = new double[chickens.size()][SIMULATION_DURATION + 1];

        running = true;
        long startTimeMs = System.currentTimeMillis();
        monitor.setSimulationStart(startTimeMs);
        monitor.expectInitialRequests(chickens.size());

        // Önce TÜM saatleri eşitle, SONRA thread'leri başlat
        for (Chicken c : chickens) c.syncStartClock(startTimeMs);
        for (Chicken c : chickens) c.start();

        recordCurrentSaturation(0);
        if (listener != null) listener.onTick(0);

        int lastRecordedSecond = 0;
        long lastGuiMs = 0;

        try {
            while (running) {
                long elapsedMs = System.currentTimeMillis() - startTimeMs;
                int currentSecond = (int) (elapsedMs / 1000L);

                // Her tam saniye geçişinde grafik verisini kaydet.
                // NOT: Ölüm tespiti artık burada YAPILMAZ. Ölümü yalnızca monitör (kilit altında)
                // belirler; aksi halde kilitsiz yazma yarışı (race condition) oluşurdu.
                while (lastRecordedSecond < currentSecond && lastRecordedSecond < SIMULATION_DURATION) {
                    lastRecordedSecond++;
                    recordCurrentSaturation(lastRecordedSecond);
                }

                // Arayüzü ~100 ms'de bir güncelle
                if (listener != null && elapsedMs - lastGuiMs >= 100) {
                    lastGuiMs = elapsedMs;
                    listener.onTick(Math.min(SIMULATION_DURATION, currentSecond));
                }

                if (elapsedMs >= SIMULATION_DURATION * 1000L) break;

                Thread.sleep(20); // saniye sınırını ~20 ms hassasiyetle yakala
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } finally {
            running = false;
            for (Chicken c : chickens) c.interrupt();
            if (listener != null) listener.onSimulationFinished(saturationHistory);
        }
    }

    private void recordCurrentSaturation(int second) {
        if (second > SIMULATION_DURATION) return;
        for (int i = 0; i < chickens.size(); i++) {
            saturationHistory[i][second] = chickens.get(i).getSaturationPercentage();
        }
    }
}