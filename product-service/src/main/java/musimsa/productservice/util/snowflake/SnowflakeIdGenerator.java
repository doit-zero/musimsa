package musimsa.productservice.util.snowflake;

public class SnowflakeIdGenerator {

    private final long nodeId;
    private final long nodeBits = 10L;
    private final long sequenceBits = 12L;

    private long lastTimestamp = -1L;
    private long sequence = 0L;

    private final long maxNodeId = ~(-1L << nodeBits);
    private final long maxSequence = ~(-1L << sequenceBits);

    private final long nodeShift = sequenceBits;
    private final long timestampShift = sequenceBits + nodeBits;
    private final long epoch = 1672531200000L;

    public SnowflakeIdGenerator(long nodeId) {
        if (nodeId > maxNodeId || nodeId < 0) throw new IllegalArgumentException("Invalid nodeId");
        this.nodeId = nodeId;
    }

    public synchronized long nextId() {
        long now = System.currentTimeMillis();

        if (now < lastTimestamp) {
            // clock rollback 처리
            now = waitUntilNextMillis(lastTimestamp);
        }

        if (lastTimestamp == now) {
            sequence = (sequence + 1) & maxSequence;
            if (sequence == 0) {
                // sequence overflow -> 다음 밀리초까지 대기
                now = waitUntilNextMillis(lastTimestamp);
            }
        } else {
            sequence = 0L;
        }

        lastTimestamp = now;
        return ((now - epoch) << timestampShift) | (nodeId << nodeShift) | sequence;
    }

    private long waitUntilNextMillis(long lastTimestamp) {
        long now = System.currentTimeMillis();
        while (now <= lastTimestamp) {
            now = System.currentTimeMillis();
        }
        return now;
    }
}
