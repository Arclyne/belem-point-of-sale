package mx.uv.fei.belempointofsale.logic.scale;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.function.LongSupplier;

import mx.uv.fei.belempointofsale.dataaccess.scale.ScaleLink;
import mx.uv.fei.belempointofsale.dataaccess.scale.ScaleLinkException;
import mx.uv.fei.belempointofsale.dataaccess.scale.ScaleLinkOpener;
import mx.uv.fei.belempointofsale.dataaccess.scale.ScaleRequest;
import mx.uv.fei.belempointofsale.dto.ScalePortDTO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public final class ScaleMonitor {

    public static final long RETRY_MILLIS = 2000;
    private static final Logger LOG = LoggerFactory.getLogger(ScaleMonitor.class);
    private static final long POLL_MILLIS = 150;
    private static final int DETECT_TRIES = 2;
    private static final int MAX_UNREADABLE_ANSWERS = 3;
    private static final long JOIN_MILLIS = 1500;
    private static final String THREAD_NAME = "scale-monitor";
    private static final String LINK_LOST_MESSAGE = "Scale link lost: {}";
    private static final String DETECTED_MESSAGE = "Scale answers to {}: {}";
    private static final String UNREADABLE_MESSAGE = "Scale answer not understood: {}";

    private final ScaleLinkOpener opener;
    private final SimulatedScale simulatedScale;
    private final LongSupplier clockMillis;
    private final List<Consumer<ScaleReading>> listeners = new CopyOnWriteArrayList<>();
    private final Object lock = new Object();
    private final StabilityTracker tracker = new StabilityTracker();
    private ScaleSettings settings = ScaleSettings.none();
    private long generation;
    private boolean isRunning;
    private Thread worker;
    private volatile ScaleReading current = ScaleReading.of(ScaleCondition.OFF);

    public ScaleMonitor(ScaleLinkOpener opener, SimulatedScale simulatedScale, LongSupplier clockMillis) {
        this.opener = opener;
        this.simulatedScale = simulatedScale;
        this.clockMillis = clockMillis;
    }

    public void start(ScaleSettings initialSettings) {
        synchronized (lock) {
            settings = initialSettings;
            if (!isRunning) {
                isRunning = true;
                worker = Thread.ofPlatform().daemon().name(THREAD_NAME).start(this::run);
            }
        }
    }

    public void apply(ScaleSettings newSettings) {
        synchronized (lock) {
            if (!newSettings.equals(settings)) {
                settings = newSettings;
                generation++;
                lock.notifyAll();
            }
        }
    }

    public ScaleSettings settings() {
        synchronized (lock) {
            return settings;
        }
    }

    public ScaleReading current() {
        return current;
    }

    public SimulatedScale simulatedScale() {
        return simulatedScale;
    }

    public List<ScalePortDTO> findPorts() {
        return opener.findPorts();
    }

    public void addListener(Consumer<ScaleReading> listener) {
        listeners.add(listener);
    }

    public void removeListener(Consumer<ScaleReading> listener) {
        listeners.remove(listener);
    }

    public void shutdown() {
        Thread running;
        synchronized (lock) {
            isRunning = false;
            generation++;
            lock.notifyAll();
            running = worker;
        }
        if (running != null) {
            try {
                running.join(JOIN_MILLIS);
            } catch (InterruptedException _) {
                Thread.currentThread().interrupt();
            }
        }
    }

    private void run() {
        long seenGeneration = -1;
        while (isRunning()) {
            ScaleSettings active;
            long activeGeneration;
            synchronized (lock) {
                active = settings;
                activeGeneration = generation;
            }
            if (activeGeneration != seenGeneration) {
                seenGeneration = activeGeneration;
                publish(ScaleReading.of(initialCondition(active)));
            }
            if (active.mode() == ScaleMode.NONE) {
                waitForChange(activeGeneration, Long.MAX_VALUE);
            } else if (active.mode() == ScaleMode.SERIAL && !active.hasPort()) {
                publish(ScaleReading.of(ScaleCondition.NO_ANSWER));
                waitForChange(activeGeneration, Long.MAX_VALUE);
            } else {
                followScale(active, activeGeneration);
            }
        }
    }

    private ScaleCondition initialCondition(ScaleSettings active) {
        return active.mode() == ScaleMode.NONE ? ScaleCondition.OFF : ScaleCondition.CONNECTING;
    }

    private void followScale(ScaleSettings active, long activeGeneration) {
        try (ScaleLink link = openLink(active)) {
            Optional<ScaleRequest> request = detectRequest(link, active.protocol(), activeGeneration);
            if (request.isPresent()) {
                readWhileCurrent(link, request.get(), activeGeneration);
            } else if (isCurrent(activeGeneration)) {
                publish(ScaleReading.of(ScaleCondition.NO_ANSWER));
                waitForChange(activeGeneration, RETRY_MILLIS);
            }
        } catch (ScaleLinkException e) {
            LOG.debug(LINK_LOST_MESSAGE, e.getMessage());
            if (isCurrent(activeGeneration)) {
                publish(ScaleReading.of(ScaleCondition.NO_ANSWER));
                waitForChange(activeGeneration, RETRY_MILLIS);
            }
        }
    }

    private ScaleLink openLink(ScaleSettings active) throws ScaleLinkException {
        return active.mode() == ScaleMode.SIMULATED
                ? simulatedScale.link()
                : opener.open(active.portName(), active.baudRate());
    }

    private Optional<ScaleRequest> detectRequest(ScaleLink link, ScaleProtocol protocol, long activeGeneration)
            throws ScaleLinkException {
        Optional<ScaleRequest> detected = Optional.empty();
        for (ScaleRequest candidate : protocol.candidates()) {
            for (int attempt = 0; attempt < DETECT_TRIES && detected.isEmpty() && isCurrent(activeGeneration); attempt++) {
                String answer = link.exchange(candidate);
                if (WeightAnswerParser.parse(answer).isPresent()) {
                    LOG.info(DETECTED_MESSAGE, candidate, answer);
                    detected = Optional.of(candidate);
                }
            }
            if (detected.isPresent()) {
                break;
            }
        }
        return detected;
    }

    private void readWhileCurrent(ScaleLink link, ScaleRequest request, long activeGeneration)
            throws ScaleLinkException {
        tracker.reset();
        int unreadable = 0;
        while (isCurrent(activeGeneration) && unreadable < MAX_UNREADABLE_ANSWERS) {
            String answer = link.exchange(request);
            Optional<WeightAnswer> parsed = WeightAnswerParser.parse(answer);
            if (parsed.isPresent()) {
                unreadable = 0;
                publish(tracker.update(parsed.get(), answer, clockMillis.getAsLong()));
            } else {
                unreadable++;
                LOG.debug(UNREADABLE_MESSAGE, answer);
            }
            waitForChange(activeGeneration, POLL_MILLIS);
        }
        if (isCurrent(activeGeneration)) {
            publish(ScaleReading.of(ScaleCondition.NO_ANSWER));
        }
    }

    private boolean isRunning() {
        synchronized (lock) {
            return isRunning;
        }
    }

    private boolean isCurrent(long activeGeneration) {
        synchronized (lock) {
            return isRunning && generation == activeGeneration;
        }
    }

    private void waitForChange(long activeGeneration, long maxMillis) {
        long deadline = maxMillis == Long.MAX_VALUE ? Long.MAX_VALUE : System.nanoTime() + TimeUnit.MILLISECONDS.toNanos(maxMillis);
        synchronized (lock) {
            try {
                while (isRunning && generation == activeGeneration) {
                    if (deadline == Long.MAX_VALUE) {
                        lock.wait();
                    } else {
                        long remaining = TimeUnit.NANOSECONDS.toMillis(deadline - System.nanoTime());
                        if (remaining <= 0) {
                            break;
                        }
                        lock.wait(remaining);
                    }
                }
            } catch (InterruptedException _) {
                Thread.currentThread().interrupt();
                isRunning = false;
            }
        }
    }

    private void publish(ScaleReading reading) {
        if (!Objects.equals(reading, current)) {
            current = reading;
            listeners.forEach(listener -> listener.accept(reading));
        }
    }
}
