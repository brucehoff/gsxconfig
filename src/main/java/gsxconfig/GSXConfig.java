package gsxconfig;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class GSXConfig implements ConfigureI {
    private static final boolean VERBOSE = false;
    private static final boolean VERBOSE2 = false;
    private static final String ip = "169.254.1.1";
    private final Parameters params = new Parameters();

    public static void main(String[] args) throws Exception {
        ConfigureI config = new GSXConfig();
        new GSXConfigUI(config);
    }

    public GSXConfig() {
    }

    private GSXSocketClient wifly = null;

    @Override
    public boolean isConnected() {
        return this.wifly != null;
    }

    public void waitForSubdomain(String ip, Progress progress) {
        while (true) {
            try {
                String addr = InetAddress.getLocalHost().getHostAddress();
                if (addr.startsWith(ip.substring(0, 7))) {
                    break;
                }
            } catch (UnknownHostException e) {
                throw new RuntimeException(e);
            }

            if (progress != null && progress.isCancelled()) {
                throw new RuntimeException("Cancelled upon user request.");
            }

            try {
                Thread.sleep(500L);
            } catch (InterruptedException e) {
            }
        }
    }

    @Override
    public void connect(String ip, Progress progress) {
        long startTime = System.currentTimeMillis();

        try {
            this.waitForSubdomain(ip, progress);
            String addr = InetAddress.getLocalHost().getHostAddress();
            if (!addr.startsWith(ip.substring(0, 7))) {
                throw new RuntimeException("Not on correct domain.  This machine: " + addr + " but target IP: " + ip);
            }
            long beforeConnect = System.currentTimeMillis();
            this.wifly = new GSXSocketClient();
            this.wifly.connect(ip, 2000);
            long delta = System.currentTimeMillis() - beforeConnect;
            String deltaS = delta < 1000L ? "" + delta + " ms." : "" + delta / 1000L + " secs.";
            if (VERBOSE) {
                // Original logging statement was compiled out (VERBOSE == false); text unknown.
                o("Connected to " + ip + " in " + deltaS);
            }

            this.sendCommand(Arrays.asList(new String[]{"set com idle 0", "aok"}, new String[]{"set sys autoconn 0", "aok"}), null);
        } catch (Exception e) {
            if (this.wifly != null) {
                this.wifly.close();
            }

            this.wifly = null;
            throw new RuntimeException(e);
        } finally {
            if (VERBOSE) {
                // Original logging statement was compiled out (VERBOSE == false); text unknown.
                o("connect took " + (System.currentTimeMillis() - startTime) + " ms.");
            }
        }
    }

    @Override
    public void disconnect() {
        if (!this.isConnected()) {
            return;
        }
        this.wifly.close();
        this.wifly = null;
    }

    @Override
    public String configure(Progress progress, boolean credentialsOnly) {
        try {
            this.params.setInterval(0);
            this.params.setWakeTimer(21594);
            this.params.setProtocol(18);
            this.params.setSleepTimer(7);
            this.params.setIdle(2);
            this.params.setAutoConn(1);
            this.params.setDhcp(3);
            this.params.setIpAddr("0.0.0.0");
            this.params.setHostAddr("0.0.0.0");
            this.params.setNetMask("255.255.255.0");
            this.params.setDns("192.168.2.1");
            this.params.setIpFlags(7);
            this.params.setSensors(255);
            this.params.setName("www.omwatcher.com");
            this.params.setHostPort(80);
            this.params.setJoinTimer(4500);
            String mac = this.getMac();
            this.params.setFormat(23);
            this.params.setRemote("GET /om?id=" + this.getMac() + "&e=");
            this.params.setDeviceId("WiFly-GSX");
            this.params.setJoin(1);
            this.params.setTimeEnable(5);
            List<String[]> cmds = new ArrayList<>();
            if (credentialsOnly) {
                cmds.addAll(this.params.credentialsOnlyConfigList());
            } else {
                cmds.addAll(this.params.configList());
            }

            cmds.add(new String[]{"save", ""});
            this.sendCommand(cmds, progress);
            String s = this.getData("get everything");
            Parameters params2 = new Parameters(s);
            List<String> skip = new ArrayList<>();
            skip.add("Dns");
            skip.add("NetMask");
            if (Parameters.isWEP(this.params.getAuth())) {
                skip.add("PassPhrase");
            } else if (Parameters.isWPA(this.params.getAuth())) {
                skip.add("Keynum");
                skip.add("WepKey");
            }

            String diff = null;
            if (credentialsOnly) {
                diff = this.params.diffCredentialsOnly(params2);
            } else {
                diff = this.params.diff(params2, skip);
            }

            return diff == null ? null : "Failed to set all parameters:\n" + diff;
        } finally {
            this.wifly.close();
            this.disconnect();
        }
    }

    @Override
    public String getIP() {
        return ip;
    }

    @Override
    public String getMac() {
        String mac = this.getData("get mac");
        return parseMac(mac);
    }

    @Override
    public void retrieve() {
        String s = this.getData("get everything");
        this.params.populate(s);
    }

    @Override
    public Parameters getParameters() {
        return this.params;
    }

    private static String parseMac(String s) {
        if (!s.startsWith("Mac Addr=")) {
            throw new IllegalArgumentException("Illegal MAC address " + s);
        } else {
            s = s.substring(9);
            int i = s.indexOf("\r");
            if (i >= 0) {
                s = s.substring(0, i);
            }

            return s;
        }
    }

    private static void o(Object s) {
        System.out.println(s);
    }

    private static final int NUM_TRIES = 3;
    private static final int GET_DATA_RETRY_COUNT = 3;
    private static final String EOL = "\r\n";

    private void sendCommand(List<String[]> cmdResps, Progress progress) {
        try {
            String s;
            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
            }

            this.sendOutput("exit" + EOL);
            s = this.drainInput();

            try {
                Thread.sleep(100L);
            } catch (InterruptedException e) {
            }

            for (int i = 0; i < NUM_TRIES; i++) {
                this.sendOutput("$$$" + EOL);

                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                }

                s = this.drainInput().trim();

                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                }

                if (s.toUpperCase().startsWith("MD") || s.toUpperCase().startsWith("D")) {
                    break;
                }

                if (i >= NUM_TRIES - 1) {
                    throw new RuntimeException("Failed to enter command mode.  Received <" + s + ">");
                }

                o("sendCommand: received " + s + " but expected 'CMD'.  Will retry.");
            }

            int counter = 0;

            for (String[] cmdResp : cmdResps) {
                double progressLevel = (double)(counter++) / (double)cmdResps.size();
                if (progress != null) {
                    progress.set(progressLevel);
                }

                if (progress != null && progress.isCancelled()) {
                    throw new RuntimeException("Cancelled upon user request.");
                }

                String cmd = cmdResp[0];
                String ack = cmdResp[1];
                this.sendOutput(cmd + EOL);

                try {
                    Thread.sleep(1000L);
                } catch (InterruptedException e) {
                }

                s = this.drainInput().trim();
                int i = s.indexOf(cmd.substring(1));
                if (i >= 0) {
                    s = s.substring(i + cmd.length() - 1).toUpperCase().trim();
                } else {
                    i = s.indexOf(cmd.substring(2));
                    if (i >= 0) {
                        s = s.substring(i + cmd.length() - 2).toUpperCase().trim();
                    }
                }

                if (ack != null && !s.startsWith(ack.toUpperCase())) {
                    throw new RuntimeException("Failed to execute command " + cmd + ".  Expected <" + ack + ">, but received <" + s + ">");
                }
            }

            this.sendOutput("exit" + EOL);
            s = this.drainInput();
            if (progress != null) {
                progress.set(1.0);
            }
        } catch (IOException ioe) {
            throw new RuntimeException(ioe);
        }
    }

    private String getData(String getCmd) {
        for (int retryCounter = 0; retryCounter < GET_DATA_RETRY_COUNT; retryCounter++) {
            try {
                this.sendOutput("exit" + EOL);

                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                }

                String s = this.drainInput();
                this.sendOutput("$$$" + EOL);
                s = this.drainInput().trim();

                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                }

                if (!s.toUpperCase().startsWith("M") && !s.toUpperCase().startsWith("D")) {
                    throw new IOException("Failed to enter command mode.  Received <" + s + ">");
                }

                this.sendOutput(getCmd + EOL);

                try {
                    Thread.sleep(100L);
                } catch (InterruptedException e) {
                }

                String ans = this.drainInput().trim();
                int i = ans.indexOf(getCmd.substring(1));
                if (i >= 0) {
                    ans = ans.substring(i + getCmd.length() - 1).trim();
                }

                this.sendOutput("exit" + EOL);
                s = this.drainInput();
                return ans;
            } catch (IOException ioe) {
                o("Hit exception but will retry: " + ioe.getMessage());
                if (retryCounter >= GET_DATA_RETRY_COUNT - 1) {
                    throw new RuntimeException(ioe);
                }
            }
        }

        throw new RuntimeException("GetData: Max retries exceeeded for " + getCmd);
    }

    public String drainInput() throws IOException {
        StringBuffer sb = new StringBuffer();
        String s;
        boolean firstTime = true;
        InputStream is = this.wifly.getInputStream();
        do {
            s = firstTime ? getInput(is, 200L) : getInput(is);
            firstTime = false;
            if (s != null && s.length() > 0) {
                sb.append(s);
            }
        } while (s != null && s.length() > 0);

        return sb.toString();
    }

    public static String getInput(InputStream is) throws IOException {
        return getInput(is, 50L);
    }

    public static String getInput(final InputStream is, long joinDelay) throws IOException {
        StringBuffer sb = new StringBuffer();
        final MutableInt mi = new MutableInt();
        if (VERBOSE2) {
            // RECONSTRUCTION NOTE: the original jar contains GSXConfig$2 but no GSXConfig$1, i.e.
            // an anonymous class existed in a block that javac compiled out (constant-false flag).
            // Its contents are unknown; this placeholder keeps inner-class numbering identical.
            new Object() {
            };
        }

        int i;
        do {
            Thread thread = new Thread() {
                @Override
                public void run() {
                    try {
                        mi.set(is.read());
                    } catch (IOException e) {
                        e.printStackTrace();
                        mi.set(-1);
                    }
                }
            };
            mi.set(-1);
            thread.start();

            try {
                thread.join(joinDelay);
            } catch (InterruptedException e) {
            }

            i = mi.get();
            if (i > 0) {
                sb.append((char)i);
            }

            if (sb.length() > 0 && sb.length() % 200 == 0) {
                o("\t" + sb);
            }
        } while (i >= 32);

        return sb.toString();
    }

    private void sendOutput(String s) throws IOException {
        OutputStream os = this.wifly.getOutputStream();
        os.write(s.getBytes());
        os.flush();
    }
}
