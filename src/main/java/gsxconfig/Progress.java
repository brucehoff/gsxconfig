package gsxconfig;

public interface Progress {
    void set(double p);

    boolean isCancelled();
}
