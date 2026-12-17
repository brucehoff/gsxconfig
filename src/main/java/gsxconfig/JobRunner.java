package gsxconfig;

import javax.swing.JProgressBar;

public class JobRunner implements Progress {
    private boolean cancelled;
    private JProgressBar pb;

    public JobRunner(JProgressBar pb) {
        this.pb = pb;
    }

    public void execute(final Executable job, final Callback finished) {
        this.setCancelled(false);
        final Progress progress = this;
        Thread thread = new Thread() {
            @Override
            public void run() {
                String msg = null;

                try {
                    msg = job.execute(progress);
                } catch (Exception e) {
                    msg = e.getMessage();
                    if (msg == null) {
                        msg = e.toString();
                    }

                    if (msg == null) {
                        msg = "Error";
                    }

                    e.printStackTrace();
                }

                if (finished != null) {
                    finished.call(msg);
                }

                JobRunner.this.set(0.0);
            }
        };
        thread.start();
    }

    @Override
    public void set(double p) {
        if (this.pb == null) {
            return;
        }
        this.pb.setValue((int)(100.0 * p));
        this.pb.validate();
    }

    public void setCancelled(boolean b) {
        this.cancelled = b;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }
}
