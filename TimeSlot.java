// A half-open time interval [start, end): start is the pickup date/time and end is the
// drop-off date/time. Two slots compare as equal (0) when they overlap, so a schedule
// BST keyed by TimeSlot can answer "is there a ride overlapping this slot?" with findKey.
public class TimeSlot implements ITimeSlot {
    private final IDateTime start;
    private final IDateTime end;

    // Throws IllegalArgumentException unless start is before end.
    public TimeSlot(IDateTime start, IDateTime end) {
        if (start == null || end == null) {
            throw new IllegalArgumentException("A time slot needs a start and an end.");
        }
        if (start.compareTo(end) >= 0) {
            throw new IllegalArgumentException("The start of a time slot must be before its end.");
        }
        this.start = start;
        this.end = end;
    }

    @Override
    public IDateTime getStart() {
        return start;
    }

    @Override
    public IDateTime getEnd() {
        return end;
    }

    // Negative if this slot ends at or before other starts, positive if this slot starts at
    // or after other ends, 0 if they overlap. Because the interval is half-open, a slot that
    // starts exactly when another ends does not overlap it.
    @Override
    public int compareTo(ITimeSlot other) {
        if (end.compareTo(other.getStart()) <= 0) {
            return -1;
        }
        if (start.compareTo(other.getEnd()) >= 0) {
            return 1;
        }
        return 0;
    }

    @Override
    public String toString() {
        return start.format() + " - " + end.format();
    }
}
