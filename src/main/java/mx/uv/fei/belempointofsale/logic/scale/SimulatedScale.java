package mx.uv.fei.belempointofsale.logic.scale;

import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.LongSupplier;

import mx.uv.fei.belempointofsale.dataaccess.scale.ScaleLink;
import mx.uv.fei.belempointofsale.dataaccess.scale.ScaleLinkException;
import mx.uv.fei.belempointofsale.dataaccess.scale.ScaleRequest;


public final class SimulatedScale {

    public static final long SHAKE_MILLIS = 2000;
    private static final long SHAKE_RANGE_MILLI = 40;
    private static final String ANSWER = "%s,GS,%+.3fkg";
    private static final String STABLE_FLAG = "ST";
    private static final String MOVING_FLAG = "US";
    private static final String OVERLOAD_ANSWER = "OL,GS,  OL  kg";
    private static final long OVERLOAD_MILLI = 40_000;
    private static final double MILLI_PER_KILOGRAM = 1000.0;
    private static final String DISCONNECTED_MESSAGE = "The simulated scale is disconnected";

    private final LongSupplier clockMillis;
    private volatile long weightMilli;
    private volatile long shakeUntilMillis;
    private volatile boolean isConnected = true;

    public SimulatedScale(LongSupplier clockMillis) {
        this.clockMillis = clockMillis;
    }

    public void put(long newWeightMilli) {
        weightMilli = newWeightMilli;
        shakeUntilMillis = clockMillis.getAsLong() + SHAKE_MILLIS / 2;
    }

    public void shake() {
        shakeUntilMillis = clockMillis.getAsLong() + SHAKE_MILLIS;
    }

    public void setConnected(boolean connected) {
        isConnected = connected;
    }

    public boolean isConnected() {
        return isConnected;
    }

    public long weightMilli() {
        return weightMilli;
    }

    public boolean isShaking() {
        return clockMillis.getAsLong() < shakeUntilMillis;
    }

    ScaleLink link() {
        return new SimulatedLink();
    }

    private String answer() throws ScaleLinkException {
        if (!isConnected) {
            throw new ScaleLinkException(DISCONNECTED_MESSAGE);
        }
        String answer;
        if (weightMilli > OVERLOAD_MILLI) {
            answer = OVERLOAD_ANSWER;
        } else if (isShaking()) {
            long jitter = ThreadLocalRandom.current().nextLong(-SHAKE_RANGE_MILLI, SHAKE_RANGE_MILLI + 1);
            answer = String.format(Locale.ROOT, ANSWER, MOVING_FLAG, (weightMilli + jitter) / MILLI_PER_KILOGRAM);
        } else {
            answer = String.format(Locale.ROOT, ANSWER, STABLE_FLAG, weightMilli / MILLI_PER_KILOGRAM);
        }
        return answer;
    }

    private final class SimulatedLink implements ScaleLink {

        @Override
        public String exchange(ScaleRequest request) throws ScaleLinkException {
            return answer();
        }

        @Override
        public void close() {
        }
    }
}
