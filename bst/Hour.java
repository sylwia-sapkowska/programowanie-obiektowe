public class Hour implements Comparable<Hour> {
    private int hour;
    private int minute;

    public Hour(int hour, int minute) {
        this.hour = hour;
        this.minute = minute;
    }

    @Override
    public int compareTo(Hour o) {
        if (this.hour != o.hour) {
            return Integer.compare(this.hour, o.hour);
        }
        return Integer.compare(this.minute, o.minute);
    }

    @Override
    public String toString() {
        return String.format("%02d:%02d", hour, minute);
    }
}