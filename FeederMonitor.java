import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class FeederMonitor {
    private static final int MAX_CAPACITY = 3;
    private static final long WATCHDOG_INTERVAL_MS = 100L;
    private static final long CRITICAL_THRESHOLD_MS = 6000L;
    private static final long MAX_SIMULATION_MS = 90_000L;

    private final ReentrantLock lock = new ReentrantLock(true);
    private final Condition feederUpdated = lock.newCondition();

    private final List<Chicken> waitingList = new ArrayList<>();
    private final List<Chicken> eatingList = new ArrayList<>();

    private int pendingInitialRequests = 0;
    private volatile long simStartMs = System.currentTimeMillis();
    private volatile boolean logEnabled = false;
    private volatile boolean shutdownRequested = false;

    public void expectInitialRequests(int n) {
        lock.lock();
        try { pendingInitialRequests = n; } finally { lock.unlock(); }
    }

    public void setSimulationStart(long startMs) {
        this.simStartMs = startMs;
        this.shutdownRequested = false;
    }

    public void setLogEnabled(boolean enabled) { this.logEnabled = enabled; }

    public void shutdown() {
        lock.lock();
        try {
            shutdownRequested = true;
            feederUpdated.signalAll();
        } finally {
            lock.unlock();
        }
    }

    private boolean isSimulationOver(long now) {
        if (shutdownRequested || (now - simStartMs) >= MAX_SIMULATION_MS) {
            shutdownRequested = true;
            return true;
        }
        return false;
    }

    public void requestAndEat(Chicken chicken) throws InterruptedException {
        lock.lock();
        try {
            long now = System.currentTimeMillis();
            if (isSimulationOver(now) || chicken.getChickenState() == ChickenState.OLU) return;

            if (chicken.getChickenState() == ChickenState.TOK) {
                if (chicken.getRemainingFullMs() > 0) return;
                chicken.becomeHungry(now);
                log(chicken, "ACIKTI (ölüme " + chicken.getMaxStarveTime() + " sn)");
            }

            if (!waitingList.contains(chicken)) {
                waitingList.add(chicken);
            }

            if (pendingInitialRequests > 0) {
                if (--pendingInitialRequests == 0) monitorAndSchedule(now);
            } else {
                monitorAndSchedule(now);
            }

            while (!Thread.currentThread().isInterrupted()) {
                now = System.currentTimeMillis();
                if (isSimulationOver(now)) {
                    feederUpdated.signalAll();
                    return;
                }

                switch (chicken.getChickenState()) {
                    case ACIKTI: {
                        long remStarveMs = chicken.getRemainingStarveMs();
                        if (remStarveMs <= 0) {
                            killHungry(chicken);
                            monitorAndSchedule(now);
                            return;
                        }
                        monitorAndSchedule(now);
                        if (chicken.getChickenState() != ChickenState.ACIKTI) break;

                        feederUpdated.await(Math.max(10L, Math.min(remStarveMs, WATCHDOG_INTERVAL_MS)), TimeUnit.MILLISECONDS);
                        break;
                    }
                    case YIYOR: {
                        long remEatMs = (chicken.getPhaseStartTimeMs() + chicken.getMaxEatTime() * 1000L) - now;
                        if (remEatMs <= 0) {
                            leaveFeeder(chicken, now, false, null);
                            monitorAndSchedule(now);
                            return;
                        }
                        feederUpdated.await(Math.max(10L, Math.min(remEatMs, WATCHDOG_INTERVAL_MS)), TimeUnit.MILLISECONDS);
                        break;
                    }
                    default:
                        return;
                }
            }
        } finally {
            lock.unlock();
        }
    }

    private void monitorAndSchedule(long now) {
        if (isSimulationOver(now)) return;
        boolean changed = false;
        Set<Chicken> evictedThisRound = new HashSet<>();

        List<Chicken> deadOnes = new ArrayList<>();
        for (Chicken c : waitingList) {
            if (c.getRemainingStarveMs() <= 0) deadOnes.add(c);
        }
        for (Chicken d : deadOnes) {
            killHungry(d);
            changed = true;
        }

        while (!waitingList.isEmpty()) {
            Chicken mostCritical = pickMostCriticalWaiting(evictedThisRound);
            if (mostCritical == null) break;

            if (eatingList.size() < MAX_CAPACITY) {
                waitingList.remove(mostCritical);
                eatingList.add(mostCritical);
                long remBefore = mostCritical.getRemainingStarveMs();
                mostCritical.startEating(now);
                log(mostCritical, "YEMLİĞE GİRDİ (ölüme kalan: " + remBefore + " ms)");
                changed = true;
                continue;
            }

            Chicken victim = pickEvictableChicken(mostCritical, now);
            if (victim != null) {
                log(victim, "KOVULDU <- Tavuk " + mostCritical.getChickenId()
                        + " ölüme çok yaklaştı (kalan: " + mostCritical.getRemainingStarveMs() + " ms)");
                leaveFeeder(victim, now, true, evictedThisRound);
                changed = true;
            } else {
                break;
            }
        }

        if (changed) feederUpdated.signalAll();
    }

    private void leaveFeeder(Chicken chicken, long now, boolean preempted, Set<Chicken> evictedThisRound) {
        eatingList.remove(chicken);
        long maxEatMs = chicken.getMaxEatTime() * 1000L;
        long eatenMs = Math.max(0, Math.min(maxEatMs, now - chicken.getPhaseStartTimeMs()));

        if (eatenMs < 150 && preempted) {
            chicken.backToHungryKeepingDeadline(now);
            if (!waitingList.contains(chicken)) waitingList.add(chicken);
            if (evictedThisRound != null) evictedThisRound.add(chicken);
            return;
        }

        long fullMs = (long) (((double) eatenMs / maxEatMs) * chicken.getMaxFullTime() * 1000L);
        chicken.startFull(eatenMs, fullMs, now);
        log(chicken, (preempted ? "KISMİ" : "TAM") + " TOK (yenen: " + eatenMs + " ms, tokluk: " + fullMs + " ms)");
    }

    private void killHungry(Chicken chicken) {
        waitingList.remove(chicken);
        eatingList.remove(chicken);
        chicken.markDead();
        log(chicken, "ÖLDÜ (açlık eşiği doldu)");
        feederUpdated.signalAll();
    }

    private Chicken pickMostCriticalWaiting(Set<Chicken> excluded) {
        Chicken best = null;
        for (Chicken c : waitingList) {
            if (excluded != null && excluded.contains(c)) continue;
            if (best == null) {
                best = c;
            } else {
                long remC = c.getRemainingStarveMs();
                long remBest = best.getRemainingStarveMs();
                if (remC < remBest || (remC == remBest && c.getChickenId() < best.getChickenId())) {
                    best = c;
                }
            }
        }
        return best;
    }

    private Chicken pickEvictableChicken(Chicken challenger, long now) {
        long challengerRemMs = challenger.getRemainingStarveMs();
        Chicken bestVictim = null;
        double highestEatenRatio = -1.0;

        for (Chicken eating : eatingList) {
            long maxEatMs = eating.getMaxEatTime() * 1000L;
            double eatenRatio = (double) Math.max(0, now - eating.getPhaseStartTimeMs()) / maxEatMs;

            if (eatenRatio < 0.40 && challengerRemMs > 3000L) continue;

            boolean challengerMoreUrgent = (challengerRemMs < CRITICAL_THRESHOLD_MS)
                                        || (challengerRemMs < eating.getMaxStarveTime() * 500L);

            if (challengerMoreUrgent && eatenRatio > highestEatenRatio) {
                highestEatenRatio = eatenRatio;
                bestVictim = eating;
            }
        }
        return bestVictim;
    }

    private void log(Chicken c, String msg) {
        if (!logEnabled) return;
        System.out.printf("[%6.2f sn] Tavuk %d (C=%d T=%d S=%d): %s%n",
                (System.currentTimeMillis() - simStartMs) / 1000.0,
                c.getChickenId(), c.getMaxEatTime(), c.getMaxFullTime(), c.getMaxStarveTime(), msg);
    }
}