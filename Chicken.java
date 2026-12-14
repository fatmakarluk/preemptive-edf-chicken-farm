public class Chicken extends Thread {
    private final int id;
    private final int maxEatTime;      // Ci (saniye)
    private final int maxFullTime;     // Ti (saniye)
    private final int maxStarveTime;   // Si (saniye)

    private volatile ChickenState state;
    private volatile long phaseStartTimeMs;
    private volatile long currentFullDurationMs;
    private volatile long absoluteDeadlineMs;
    private volatile long accumulatedEatMs;

    private final FeederMonitor monitor;
    private final SimulationController controller;

    public Chicken(int id, int maxEatTime, int maxFullTime, int maxStarveTime,
                   FeederMonitor monitor, SimulationController controller) {
        super("Chicken-" + id);
        this.id = id;
        this.maxEatTime = maxEatTime;
        this.maxFullTime = maxFullTime;
        this.maxStarveTime = maxStarveTime;
        this.monitor = monitor;
        this.controller = controller;

        long now = System.currentTimeMillis();
        this.phaseStartTimeMs = now;
        this.absoluteDeadlineMs = now + (maxStarveTime * 1000L);
        this.state = ChickenState.ACIKTI;
    }

    public void syncStartClock(long startTimeMs) {
        if (this.state == ChickenState.ACIKTI) {
            this.phaseStartTimeMs = startTimeMs;
            this.absoluteDeadlineMs = startTimeMs + (maxStarveTime * 1000L);
        }
    }

    @Override
    public void run() {
        try {
            while (controller.isRunning() && state != ChickenState.OLU) {
                if (state == ChickenState.TOK) {
                    long remainingMs = getRemainingFullMs();
                    if (remainingMs > 0) {
                        Thread.sleep(Math.min(remainingMs, 100L));
                        continue;
                    }
                }
                monitor.requestAndEat(this);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    void becomeHungry(long now) {
        this.accumulatedEatMs = 0;
        this.phaseStartTimeMs = now;
        this.absoluteDeadlineMs = now + (maxStarveTime * 1000L);
        this.state = ChickenState.ACIKTI;
    }

    void startEating(long now) {
        this.accumulatedEatMs = 0;
        this.phaseStartTimeMs = now;
        this.state = ChickenState.YIYOR;
    }

    void startFull(long eatenMs, long fullDurationMs, long now) {
        this.accumulatedEatMs = eatenMs;
        this.currentFullDurationMs = fullDurationMs;
        this.phaseStartTimeMs = now;
        this.state = ChickenState.TOK;
    }

    void backToHungryKeepingDeadline(long now) {
        this.accumulatedEatMs = 0;
        this.phaseStartTimeMs = now;
        this.state = ChickenState.ACIKTI;
    }

    void markDead() {
        this.state = ChickenState.OLU;
    }

    public long getRemainingFullMs() {
        if (state != ChickenState.TOK) return 0;
        return Math.max(0, (phaseStartTimeMs + currentFullDurationMs) - System.currentTimeMillis());
    }

    public int getRemainingFullTime() {
        return (int) Math.ceil(getRemainingFullMs() / 1000.0);
    }

    public long getRemainingStarveMs() {
        if (state == ChickenState.OLU) return 0;
        if (state != ChickenState.ACIKTI) return maxStarveTime * 1000L;
        return Math.max(0, absoluteDeadlineMs - System.currentTimeMillis());
    }

    public int getRemainingStarveTime() {
        if (state == ChickenState.OLU) return 0;
        if (state != ChickenState.ACIKTI) return maxStarveTime;
        return (int) Math.ceil(getRemainingStarveMs() / 1000.0);
    }

    public int getEatenTime() {
        long totalEatMs = (state == ChickenState.YIYOR)
                ? accumulatedEatMs + (System.currentTimeMillis() - phaseStartTimeMs)
                : accumulatedEatMs;
        return (int) Math.min(maxEatTime, Math.floor(totalEatMs / 1000.0));
    }

    public double getSaturationPercentage() {
        long now = System.currentTimeMillis();
        switch (state) {
            case TOK:
                if (maxFullTime == 0) return 0;
                return (Math.max(0, (phaseStartTimeMs + currentFullDurationMs) - now) / (maxFullTime * 1000.0)) * 100.0;
            case YIYOR:
                if (maxEatTime == 0) return 0;
                double eatenMs = Math.min(maxEatTime * 1000.0, accumulatedEatMs + (now - phaseStartTimeMs));
                return (eatenMs / (maxEatTime * 1000.0)) * 100.0;
            case ACIKTI:
                if (maxStarveTime == 0) return -100;
                double starvedRatio = 1.0 - (Math.max(0, absoluteDeadlineMs - now) / (maxStarveTime * 1000.0));
                return -(starvedRatio * 100.0);
            default:
                return -100.0;
        }
    }

    public int getChickenId() { return id; }
    public int getMaxEatTime() { return maxEatTime; }
    public int getMaxFullTime() { return maxFullTime; }
    public int getMaxStarveTime() { return maxStarveTime; }
    public ChickenState getChickenState() { return state; }
    public long getPhaseStartTimeMs() { return phaseStartTimeMs; }
}