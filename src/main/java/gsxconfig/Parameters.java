package gsxconfig;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.StringTokenizer;

public class Parameters {
    private int beacon;
    private int probe;
    private String address;
    private int port;
    private int interval;
    private char cmdChar;
    private String open;
    private String close;
    private String remote;
    private int idle;
    private int match;
    private int size;
    private int timer;
    private String dns;
    private String name;
    private String backup;
    private String ipIf;
    private int dhcp;
    private String ipAddr;
    private int ipPort;
    private String netMask;
    private String gateway;
    private String hostAddr;
    private int hostPort;
    private int protocol;
    private int mtu;
    private int ipFlags;
    private String backupAddr;
    private int joinTimer;
    private int replace;
    private String deviceId;
    private String password;
    private int format;
    private int sensors;
    private int sleepTimer;
    private int wakeTimer;
    private int trigger;
    private int autoConn;
    private int ioFunc;
    private int ioMask;
    private int printLvl;
    private String ssid;
    private int chan;
    private int extAnt;
    private int join;
    private int auth;
    private int mask;
    private int rate;
    private int linkMon;
    private String passPhrase;
    private int keynum;
    private String wepKey;
    private int timeEnable;
    private int uartMode;

    public int getHostPort() {
        return this.hostPort;
    }

    public void setHostPort(int hostPort) {
        this.hostPort = hostPort;
    }

    public Parameters() {
    }

    public Parameters(String s) {
        this.populate(s);
    }

    public void populate(String s) {
        this.setBeacon(Integer.parseInt(extract(s, "Beacon=")));
        this.setProbe(Integer.parseInt(extract(s, "Probe=")));
        String bcast = extract(s, "BCAST=");
        int colon = bcast.indexOf(":");
        if (colon < 0) {
            throw new RuntimeException(bcast);
        }
        this.setAddress(bcast.substring(0, colon));
        this.setPort(Integer.parseInt(bcast.substring(colon + 1)));
        this.setInterval(Integer.parseInt(extract(s, "Interval=0x"), 16));
        this.setOpen(extract(s, "OPEN="));
        this.setClose(extract(s, "CLOSE="));
        this.setRemote(extract(s, "REMOTE="));
        this.setIdle(Integer.parseInt(extract(s, "IdleTimer=")));
        this.setMatch(Integer.parseInt(extract(s, "MatchChar=")));
        this.setSize(Integer.parseInt(extract(s, "FlushSize=")));
        this.setTimer(Integer.parseInt(extract(s, "FlushTimer=")));
        this.setCmdChar(extract(s, "CmdChar=").charAt(0));
        this.setDns(extract(s, "DNS="));
        this.setName(extract(s, "Name="));
        this.setBackup(extract(s, "Backup="));
        this.setIpIf(extract(s, "IF="));
        String dhcpString = extract(s, "DHCP=");
        int dhcp = 0;
        if ("OFF".equalsIgnoreCase(dhcpString)) {
            dhcp = 0;
        } else if ("ON".equalsIgnoreCase(dhcpString)) {
            dhcp = 1;
        } else if ("CACHE".equalsIgnoreCase(dhcpString)) {
            dhcp = 3;
        } else {
            throw new IllegalArgumentException(dhcpString);
        }
        this.setDhcp(dhcp);
        String ip = extract(s, "IP=");
        colon = ip.indexOf(":");
        if (colon < 0) {
            throw new RuntimeException(ip);
        }
        this.setIpAddr(ip.substring(0, colon));
        this.setIpPort(Integer.parseInt(ip.substring(colon + 1)));
        this.setNetMask(extract(s, "NM="));
        this.setGateway(extract(s, "GW="));
        String host = extract(s, "HOST=");
        colon = host.indexOf(":");
        if (colon < 0) {
            throw new RuntimeException(host);
        }
        this.setHostAddr(host.substring(0, colon));
        this.setHostPort(Integer.parseInt(host.substring(colon + 1)));
        String proto = extract(s, "PROTO=");
        int protoCode = 0;
        if (proto.indexOf("UDP") >= 0) {
            protoCode |= 1;
        }
        if (proto.indexOf("TCP") >= 0) {
            protoCode |= 2;
        }
        if (proto.indexOf("HTTP") >= 0) {
            protoCode |= 16;
        }
        this.setProtocol(protoCode);
        this.setMtu(Integer.parseInt(extract(s, "MTU=")));
        this.setIpFlags(Integer.parseInt(extract(s, "FLAGS=0x"), 16));
        this.setBackupAddr(extract(s, "BACKUP="));
        this.setSleepTimer(Integer.parseInt(extract(s, "SleepTmr=")));
        this.setWakeTimer(Integer.parseInt(extract(s, "WakeTmr=")));
        this.setTrigger(Integer.parseInt(extract(s, "Trigger=0x"), 16));
        this.setAutoConn(Integer.parseInt(extract(s, "Autoconn=")));
        this.setIoFunc(Integer.parseInt(extract(s, "IoFunc=0x"), 16));
        this.setIoMask(Integer.parseInt(extract(s, "IoMask=0x"), 16));
        this.setPrintLvl(Integer.parseInt(extract(s, "PrintLvl=0x"), 16));
        this.setJoinTimer(Integer.parseInt(extract(s, "JoinTmr=")));
        this.setReplace(Integer.parseInt(extract(s, "Replace=0x"), 16));
        this.setDeviceId(extract(s, "DeviceId="));
        this.setPassword(extract(s, "Password="));
        String format = extract(s, "Format=0x");
        if (format == null || format.length() == 0) {
            this.setFormat(0);
        } else {
            this.setFormat(Integer.parseInt(format, 16));
        }
        String sensors = extract(s, "Sensor=0x");
        if (sensors == null || sensors.length() == 0) {
            this.setSensors(0);
        } else {
            this.setSensors(Integer.parseInt(sensors, 16));
        }
        this.setSsid(extract(s, "SSID="));
        this.setChan(Integer.parseInt(extract(s, "Chan=")));
        this.setExtAnt(Integer.parseInt(extract(s, "ExtAnt=")));
        this.setJoin(Integer.parseInt(extract(s, "Join=")));
        this.setAuth(authNum(extract(s, "Auth=")));
        this.setMask(Integer.parseInt(extract(s, "Mask=0x"), 16));
        this.setRate(Integer.parseInt(extract(s, "Rate=", ", ")));
        this.setLinkMon(Integer.parseInt(extract(s, "Linkmon=")));
        this.setPassPhrase(extract(s, "Passphrase="));
        String keynumString = extract(s, "Keynum=");
        if (keynumString != null && keynumString.length() > 0) {
            this.setKeynum(Integer.parseInt(keynumString));
        }
        this.setWepKey(extract(s, "Key="));
        this.setTimeEnable(Integer.parseInt(extract(s, "TimeEna=")));
        this.setUartMode(Integer.parseInt(extract(s, "Mode=0x"), 16));
    }

    public List<String[]> configList() {
        List<String[]> ans = new ArrayList<>();
        ans.add(new String[]{"set adhoc beacon " + this.getBeacon(), "aok"});
        ans.add(new String[]{"set adhoc probe " + this.getProbe(), "aok"});
        ans.add(new String[]{"set broadcast address " + this.getAddress(), "aok"});
        ans.add(new String[]{"set broadcast interval " + this.getInterval(), "aok"});
        ans.add(new String[]{"set broadcast port " + this.getPort(), "aok"});
        ans.add(new String[]{"set com $ " + this.getCmdChar(), "aok"});
        ans.add(new String[]{"set com open " + this.getOpen(), "aok"});
        ans.add(new String[]{"set com close " + this.getClose(), "aok"});
        ans.add(new String[]{"set com remote " + this.getRemote().replace(' ', '$'), "aok"});
        ans.add(new String[]{"set com idle " + this.getIdle(), "aok"});
        ans.add(new String[]{"set com match " + this.getMatch(), "aok"});
        ans.add(new String[]{"set com size " + this.getSize(), "aok"});
        ans.add(new String[]{"set com time " + this.getTimer(), "aok"});
        if (0 == this.getDhcp()) {
            ans.add(new String[]{"set dns address " + this.getDns(), "aok"});
        }

        ans.add(new String[]{"set dns name " + this.getName(), "aok"});
        ans.add(new String[]{"set dns backup " + this.getBackup(), "aok"});
        ans.add(new String[]{"set ip dchp " + this.getDhcp(), "aok"});
        ans.add(new String[]{"set ip address " + this.getIpAddr(), "aok"});
        if (0 == this.getDhcp()) {
            ans.add(new String[]{"set ip netmask " + this.getNetMask(), "aok"});
            ans.add(new String[]{"set ip gateway " + this.getGateway(), "aok"});
        }

        ans.add(new String[]{"set ip localport " + this.getIpPort(), "aok"});
        ans.add(new String[]{"set ip backup " + this.getBackup(), "aok"});
        ans.add(new String[]{"set ip flags " + this.getIpFlags(), "aok"});
        ans.add(new String[]{"set ip host " + this.getHostAddr(), "aok"});
        ans.add(new String[]{"set ip remote " + this.getHostPort(), "aok"});
        ans.add(new String[]{"set ip protocol " + this.getProtocol(), "aok"});
        ans.add(new String[]{"set option jointmr " + this.getJoinTimer(), "aok"});
        ans.add(new String[]{"set option replace " + this.getReplace(), "aok"});
        ans.add(new String[]{"set option deviceid " + this.getDeviceId(), "aok"});
        if (this.getPassword() != null && this.getPassword().length() > 0) {
            ans.add(new String[]{"set option password " + this.getPassword(), "aok"});
        }

        ans.add(new String[]{"set system autoconn " + this.getAutoConn(), "aok"});
        ans.add(new String[]{"set system iofunc " + this.getIoFunc(), "aok"});
        ans.add(new String[]{"set system mask " + this.getIoMask(), "aok"});
        ans.add(new String[]{"set system printlvl " + this.getPrintLvl(), "aok"});
        ans.add(new String[]{"set system sleep " + this.getSleepTimer(), "aok"});
        ans.add(new String[]{"set system trigger " + this.getTrigger(), "aok"});
        ans.add(new String[]{"set system wake " + this.getWakeTimer(), "aok"});
        ans.add(new String[]{"set wlan auth " + this.getAuth(), "aok"});
        ans.add(new String[]{"set wlan channel " + this.getChan(), "aok"});
        ans.add(new String[]{"set wlan join " + this.getJoin(), "aok"});
        if (isWEP(this.getAuth())) {
            ans.add(new String[]{"set wlan key " + this.getWepKey(), ""});
            ans.add(new String[]{"set wlan num " + this.getKeynum(), "aok"});
        } else if (isWPA(this.getAuth())) {
            ans.add(new String[]{"set wlan phrase " + this.getPassPhrase(), ""});
        }

        ans.add(new String[]{"set wlan mask " + this.getMask(), "aok"});
        ans.add(new String[]{"set wlan ssid " + this.getSsid().replace(' ', '$'), ""});
        ans.add(new String[]{"set q sensor " + hexFormat(this.getSensors()), "aok"});
        ans.add(new String[]{"set option format " + this.getFormat(), "aok"});
        ans.add(new String[]{"set time enable " + this.getTimeEnable(), "aok"});
        ans.add(new String[]{"set uart mode " + this.getUartMode(), "aok"});
        ans.add(new String[]{"set wlan ssid " + this.getSsid().replace(' ', '$'), ""});
        return ans;
    }

    public List<String[]> credentialsOnlyConfigList() {
        List<String[]> ans = new ArrayList<>();
        ans.add(new String[]{"set wlan auth " + this.getAuth(), "aok"});
        if (isWEP(this.getAuth())) {
            ans.add(new String[]{"set wlan key " + this.getWepKey(), ""});
            ans.add(new String[]{"set wlan num " + this.getKeynum(), "aok"});
        } else if (isWPA(this.getAuth())) {
            ans.add(new String[]{"set wlan phrase " + this.getPassPhrase(), ""});
        }

        ans.add(new String[]{"set wlan ssid " + this.getSsid().replace(' ', '$'), ""});
        return ans;
    }

    public static String hexFormat(int i) {
        return "0x" + Integer.toHexString(i).toUpperCase();
    }

    protected static String removeWS(String s) {
        if (s == null) {
            return s;
        }
        StringTokenizer st = new StringTokenizer(s);
        StringBuffer sb = new StringBuffer();
        while (st.hasMoreTokens()) {
            sb.append(st.nextToken());
        }
        return sb.toString();
    }

    protected static String extract(String s, String prefix) {
        return extract(s, prefix, "\r");
    }

    protected static String extract(String s, String prefix, String suffix) {
        int i = s.toUpperCase().indexOf(prefix.toUpperCase());
        if (i < 0) {
            return null;
        }
        int start = i + prefix.length();
        int end = s.toUpperCase().indexOf(suffix.toUpperCase(), start);
        if (end < 0) {
            return s.substring(start);
        }
        return s.substring(start, end);
    }

    public int getBeacon() {
        return this.beacon;
    }

    public void setBeacon(int beacon) {
        this.beacon = beacon;
    }

    public int getProbe() {
        return this.probe;
    }

    public void setProbe(int probe) {
        this.probe = probe;
    }

    public String getAddress() {
        return this.address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getPort() {
        return this.port;
    }

    public void setPort(int port) {
        this.port = port;
    }

    public int getInterval() {
        return this.interval;
    }

    public void setInterval(int interval) {
        this.interval = interval;
    }

    public char getCmdChar() {
        return this.cmdChar;
    }

    public void setCmdChar(char cmdChar) {
        this.cmdChar = cmdChar;
    }

    public String getOpen() {
        return this.open;
    }

    public void setOpen(String open) {
        this.open = open;
    }

    public String getClose() {
        return this.close;
    }

    public void setClose(String close) {
        this.close = close;
    }

    public String getRemote() {
        return this.remote;
    }

    public void setRemote(String remote) {
        this.remote = remote;
    }

    public int getIdle() {
        return this.idle;
    }

    public void setIdle(int idle) {
        this.idle = idle;
    }

    public int getMatch() {
        return this.match;
    }

    public void setMatch(int match) {
        this.match = match;
    }

    public int getSize() {
        return this.size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public int getTimer() {
        return this.timer;
    }

    public void setTimer(int timer) {
        this.timer = timer;
    }

    public String getDns() {
        return this.dns;
    }

    public void setDns(String dns) {
        this.dns = dns;
    }

    public String getName() {
        return this.name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getBackup() {
        return this.backup;
    }

    public void setBackup(String backup) {
        this.backup = backup;
    }

    public String getIpIf() {
        return this.ipIf;
    }

    public void setIpIf(String ipIf) {
        this.ipIf = ipIf;
    }

    public int getDhcp() {
        return this.dhcp;
    }

    public void setDhcp(int dhcp) {
        this.dhcp = dhcp;
    }

    public String getIpAddr() {
        return this.ipAddr;
    }

    public void setIpAddr(String ipAddr) {
        this.ipAddr = ipAddr;
    }

    public int getIpPort() {
        return this.ipPort;
    }

    public void setIpPort(int ipPort) {
        this.ipPort = ipPort;
    }

    public String getNetMask() {
        return this.netMask;
    }

    public void setNetMask(String netMask) {
        this.netMask = netMask;
    }

    public String getGateway() {
        return this.gateway;
    }

    public void setGateway(String gateway) {
        this.gateway = gateway;
    }

    public String getHostAddr() {
        return this.hostAddr;
    }

    public void setHostAddr(String hostAddr) {
        this.hostAddr = hostAddr;
    }

    public int getProtocol() {
        return this.protocol;
    }

    public void setProtocol(int protocol) {
        this.protocol = protocol;
    }

    public int getMtu() {
        return this.mtu;
    }

    public void setMtu(int mtu) {
        this.mtu = mtu;
    }

    public int getIpFlags() {
        return this.ipFlags;
    }

    public void setIpFlags(int ipFlags) {
        this.ipFlags = ipFlags;
    }

    public String getBackupAddr() {
        return this.backupAddr;
    }

    public void setBackupAddr(String backupAddr) {
        this.backupAddr = backupAddr;
    }

    public int getJoinTimer() {
        return this.joinTimer;
    }

    public void setJoinTimer(int joinTimer) {
        this.joinTimer = joinTimer;
    }

    public int getReplace() {
        return this.replace;
    }

    public void setReplace(int replace) {
        this.replace = replace;
    }

    public String getDeviceId() {
        return this.deviceId;
    }

    public void setDeviceId(String deviceId) {
        this.deviceId = deviceId;
    }

    public String getPassword() {
        return this.password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public int getFormat() {
        return this.format;
    }

    public void setFormat(int format) {
        this.format = format;
    }

    public int getSensors() {
        return this.sensors;
    }

    public void setSensors(int sensors) {
        this.sensors = sensors;
    }

    public int getSleepTimer() {
        return this.sleepTimer;
    }

    public void setSleepTimer(int sleepTimer) {
        this.sleepTimer = sleepTimer;
    }

    public int getWakeTimer() {
        return this.wakeTimer;
    }

    public void setWakeTimer(int wakeTimer) {
        this.wakeTimer = wakeTimer;
    }

    public int getTrigger() {
        return this.trigger;
    }

    public void setTrigger(int trigger) {
        this.trigger = trigger;
    }

    public int getAutoConn() {
        return this.autoConn;
    }

    public void setAutoConn(int autoConn) {
        this.autoConn = autoConn;
    }

    public int getIoFunc() {
        return this.ioFunc;
    }

    public void setIoFunc(int ioFunc) {
        this.ioFunc = ioFunc;
    }

    public int getIoMask() {
        return this.ioMask;
    }

    public void setIoMask(int ioMask) {
        this.ioMask = ioMask;
    }

    public int getPrintLvl() {
        return this.printLvl;
    }

    public void setPrintLvl(int printLvl) {
        this.printLvl = printLvl;
    }

    public String getSsid() {
        return this.ssid;
    }

    public void setSsid(String ssid) {
        this.ssid = ssid;
    }

    public int getChan() {
        return this.chan;
    }

    public void setChan(int chan) {
        this.chan = chan;
    }

    public int getExtAnt() {
        return this.extAnt;
    }

    public void setExtAnt(int extAnt) {
        this.extAnt = extAnt;
    }

    public int getJoin() {
        return this.join;
    }

    public void setJoin(int join) {
        this.join = join;
    }

    public int getAuth() {
        return this.auth;
    }

    public static boolean isWEP(int auth) {
        return auth == 1;
    }

    public static boolean isWPA(int auth) {
        return auth == 2 || auth == 3 || auth == 4;
    }

    public static int authNum(String a) {
        if (a == null) {
            throw new NullPointerException();
        } else if ("OPEN".equalsIgnoreCase(a)) {
            return 0;
        } else if ("WEP".equalsIgnoreCase(a)) {
            return 1;
        } else if ("WPA1".equalsIgnoreCase(a)) {
            return 2;
        } else if ("MIXED".equalsIgnoreCase(a)) {
            return 3;
        } else if ("WPA2".equalsIgnoreCase(a)) {
            return 4;
        } else if ("AUTO".equalsIgnoreCase(a)) {
            return 5;
        } else if ("ADHOC".equalsIgnoreCase(a)) {
            return 6;
        } else {
            throw new RuntimeException(a);
        }
    }

    public void setAuth(int auth) {
        this.auth = auth;
    }

    public int getMask() {
        return this.mask;
    }

    public void setMask(int mask) {
        this.mask = mask;
    }

    public int getRate() {
        return this.rate;
    }

    public void setRate(int rate) {
        this.rate = rate;
    }

    public int getLinkMon() {
        return this.linkMon;
    }

    public void setLinkMon(int linkMon) {
        this.linkMon = linkMon;
    }

    public String getPassPhrase() {
        return this.passPhrase;
    }

    public void setPassPhrase(String passPhrase) {
        this.passPhrase = passPhrase;
    }

    public int getKeynum() {
        return this.keynum;
    }

    public void setKeynum(int keynum) {
        this.keynum = keynum;
    }

    public String getWepKey() {
        return this.wepKey;
    }

    public void setWepKey(String wepKey) {
        String s = removeWS(wepKey);
        this.wepKey = s == null ? null : s.toLowerCase();
    }

    public int getTimeEnable() {
        return this.timeEnable;
    }

    public void setTimeEnable(int timeEnable) {
        this.timeEnable = timeEnable;
    }

    public int getUartMode() {
        return this.uartMode;
    }

    public void setUartMode(int uartMode) {
        this.uartMode = uartMode;
    }

    @Override
    public int hashCode() {
        final int prime = 31;
        int result = 1;
        result = prime * result + (this.address == null ? 0 : this.address.hashCode());
        result = prime * result + this.auth;
        result = prime * result + this.autoConn;
        result = prime * result + (this.backup == null ? 0 : this.backup.hashCode());
        result = prime * result + (this.backupAddr == null ? 0 : this.backupAddr.hashCode());
        result = prime * result + this.beacon;
        result = prime * result + this.chan;
        result = prime * result + (this.close == null ? 0 : this.close.hashCode());
        result = prime * result + this.cmdChar;
        result = prime * result + (this.deviceId == null ? 0 : this.deviceId.hashCode());
        result = prime * result + this.dhcp;
        result = prime * result + (this.dns == null ? 0 : this.dns.hashCode());
        result = prime * result + this.extAnt;
        result = prime * result + this.format;
        result = prime * result + (this.gateway == null ? 0 : this.gateway.hashCode());
        result = prime * result + (this.hostAddr == null ? 0 : this.hostAddr.hashCode());
        result = prime * result + this.hostPort;
        result = prime * result + this.idle;
        result = prime * result + this.interval;
        result = prime * result + this.ioFunc;
        result = prime * result + this.ioMask;
        result = prime * result + (this.ipAddr == null ? 0 : this.ipAddr.hashCode());
        result = prime * result + this.ipFlags;
        result = prime * result + (this.ipIf == null ? 0 : this.ipIf.hashCode());
        result = prime * result + this.ipPort;
        result = prime * result + this.join;
        result = prime * result + this.joinTimer;
        result = prime * result + this.keynum;
        result = prime * result + this.linkMon;
        result = prime * result + this.mask;
        result = prime * result + this.match;
        result = prime * result + this.mtu;
        result = prime * result + (this.name == null ? 0 : this.name.hashCode());
        result = prime * result + (this.netMask == null ? 0 : this.netMask.hashCode());
        result = prime * result + (this.open == null ? 0 : this.open.hashCode());
        result = prime * result + (this.passPhrase == null ? 0 : this.passPhrase.hashCode());
        result = prime * result + (this.password == null ? 0 : this.password.hashCode());
        result = prime * result + this.port;
        result = prime * result + this.printLvl;
        result = prime * result + this.probe;
        result = prime * result + this.protocol;
        result = prime * result + this.rate;
        result = prime * result + (this.remote == null ? 0 : this.remote.hashCode());
        result = prime * result + this.replace;
        result = prime * result + this.sensors;
        result = prime * result + this.size;
        result = prime * result + this.sleepTimer;
        result = prime * result + (this.ssid == null ? 0 : this.ssid.hashCode());
        result = prime * result + this.timeEnable;
        result = prime * result + this.timer;
        result = prime * result + this.trigger;
        result = prime * result + this.wakeTimer;
        result = prime * result + (this.wepKey == null ? 0 : this.wepKey.hashCode());
        return result;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) {
            return true;
        } else if (obj == null) {
            return false;
        } else if (this.getClass() != obj.getClass()) {
            return false;
        } else {
            Parameters other = (Parameters)obj;
            if (this.address == null) {
                if (other.address != null) {
                    return false;
                }
            } else if (!this.address.equals(other.address)) {
                return false;
            }

            if (this.auth != other.auth) {
                return false;
            } else if (this.autoConn != other.autoConn) {
                return false;
            } else {
                if (this.backup == null) {
                    if (other.backup != null) {
                        return false;
                    }
                } else if (!this.backup.equals(other.backup)) {
                    return false;
                }

                if (this.backupAddr == null) {
                    if (other.backupAddr != null) {
                        return false;
                    }
                } else if (!this.backupAddr.equals(other.backupAddr)) {
                    return false;
                }

                if (this.beacon != other.beacon) {
                    return false;
                } else if (this.chan != other.chan) {
                    return false;
                } else {
                    if (this.close == null) {
                        if (other.close != null) {
                            return false;
                        }
                    } else if (!this.close.equals(other.close)) {
                        return false;
                    }

                    if (this.cmdChar != other.cmdChar) {
                        return false;
                    } else {
                        if (this.deviceId == null) {
                            if (other.deviceId != null) {
                                return false;
                            }
                        } else if (!this.deviceId.equals(other.deviceId)) {
                            return false;
                        }

                        if (this.dhcp != other.dhcp) {
                            return false;
                        } else {
                            if (this.dns == null) {
                                if (other.dns != null) {
                                    return false;
                                }
                            } else if (!this.dns.equals(other.dns)) {
                                return false;
                            }

                            if (this.extAnt != other.extAnt) {
                                return false;
                            } else if (this.format != other.format) {
                                return false;
                            } else {
                                if (this.gateway == null) {
                                    if (other.gateway != null) {
                                        return false;
                                    }
                                } else if (!this.gateway.equals(other.gateway)) {
                                    return false;
                                }

                                if (this.hostAddr == null) {
                                    if (other.hostAddr != null) {
                                        return false;
                                    }
                                } else if (!this.hostAddr.equals(other.hostAddr)) {
                                    return false;
                                }

                                if (this.hostPort != other.hostPort) {
                                    return false;
                                } else if (this.idle != other.idle) {
                                    return false;
                                } else if (this.interval != other.interval) {
                                    return false;
                                } else if (this.ioFunc != other.ioFunc) {
                                    return false;
                                } else if (this.ioMask != other.ioMask) {
                                    return false;
                                } else {
                                    if (this.ipAddr == null) {
                                        if (other.ipAddr != null) {
                                            return false;
                                        }
                                    } else if (!this.ipAddr.equals(other.ipAddr)) {
                                        return false;
                                    }

                                    if (this.ipFlags != other.ipFlags) {
                                        return false;
                                    } else {
                                        if (this.ipIf == null) {
                                            if (other.ipIf != null) {
                                                return false;
                                            }
                                        } else if (!this.ipIf.equals(other.ipIf)) {
                                            return false;
                                        }

                                        if (this.ipPort != other.ipPort) {
                                            return false;
                                        } else if (this.join != other.join) {
                                            return false;
                                        } else if (this.joinTimer != other.joinTimer) {
                                            return false;
                                        } else if (this.keynum != other.keynum) {
                                            return false;
                                        } else if (this.linkMon != other.linkMon) {
                                            return false;
                                        } else if (this.mask != other.mask) {
                                            return false;
                                        } else if (this.match != other.match) {
                                            return false;
                                        } else if (this.mtu != other.mtu) {
                                            return false;
                                        } else {
                                            if (this.name == null) {
                                                if (other.name != null) {
                                                    return false;
                                                }
                                            } else if (!this.name.equals(other.name)) {
                                                return false;
                                            }

                                            if (this.netMask == null) {
                                                if (other.netMask != null) {
                                                    return false;
                                                }
                                            } else if (!this.netMask.equals(other.netMask)) {
                                                return false;
                                            }

                                            if (this.open == null) {
                                                if (other.open != null) {
                                                    return false;
                                                }
                                            } else if (!this.open.equals(other.open)) {
                                                return false;
                                            }

                                            if (this.passPhrase == null) {
                                                if (other.passPhrase != null) {
                                                    return false;
                                                }
                                            } else if (!this.passPhrase.equals(other.passPhrase)) {
                                                return false;
                                            }

                                            if (this.password == null) {
                                                if (other.password != null) {
                                                    return false;
                                                }
                                            } else if (!this.password.equals(other.password)) {
                                                return false;
                                            }

                                            if (this.port != other.port) {
                                                return false;
                                            } else if (this.printLvl != other.printLvl) {
                                                return false;
                                            } else if (this.probe != other.probe) {
                                                return false;
                                            } else if (this.protocol != other.protocol) {
                                                return false;
                                            } else if (this.rate != other.rate) {
                                                return false;
                                            } else {
                                                if (this.remote == null) {
                                                    if (other.remote != null) {
                                                        return false;
                                                    }
                                                } else if (!this.remote.equals(other.remote)) {
                                                    return false;
                                                }

                                                if (this.replace != other.replace) {
                                                    return false;
                                                } else if (this.sensors != other.sensors) {
                                                    return false;
                                                } else if (this.size != other.size) {
                                                    return false;
                                                } else if (this.sleepTimer != other.sleepTimer) {
                                                    return false;
                                                } else {
                                                    if (this.ssid == null) {
                                                        if (other.ssid != null) {
                                                            return false;
                                                        }
                                                    } else if (!this.ssid.equals(other.ssid)) {
                                                        return false;
                                                    }

                                                    if (this.timeEnable != other.timeEnable) {
                                                        return false;
                                                    } else if (this.timer != other.timer) {
                                                        return false;
                                                    } else if (this.trigger != other.trigger) {
                                                        return false;
                                                    } else if (this.wakeTimer != other.wakeTimer) {
                                                        return false;
                                                    } else {
                                                        if (this.wepKey == null) {
                                                            if (other.wepKey != null) {
                                                                return false;
                                                            }
                                                        } else if (!this.wepKey.equals(other.wepKey)) {
                                                            return false;
                                                        }

                                                        return true;
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    public String diff(Parameters that, List<String> skip) {
        Method[] methods = Parameters.class.getMethods();
        String ans = "";

        for (Method m : methods) {
            String name = m.getName();
            if (!name.startsWith("get")) {
                continue;
            }
            String field = name.substring(3);
            if (skip.contains(field)) {
                continue;
            }
            try {
                Object o1 = m.invoke(this);
                Object o2 = m.invoke(that);
                if (o1 == null && o2 == null) {
                    continue;
                }
                if (o1 == null) {
                    ans = ans + field + ": null    " + o2 + "\n";
                }
                if (o2 == null) {
                    ans = ans + field + ": " + o1 + "    null\n";
                }
                if (o1.equals(o2)) {
                    continue;
                }
                ans = ans + field + ": " + o1 + "    " + o2 + "\n";
            } catch (Exception e) {
                throw new RuntimeException("method=" + m.getName(), e);
            }
        }

        if (ans.length() == 0) {
            return null;
        }
        return ans;
    }

    public String diffCredentialsOnly(Parameters that) {
        String ans = "";
        if (this.getAuth() != that.getAuth()) {
            ans = ans + "auth: " + this.getAuth() + "    " + that.getAuth() + "\n";
        }

        if (isWEP(this.getAuth())) {
            if (!this.getWepKey().equals(that.getWepKey())) {
                ans = ans + "wepKey: " + this.getWepKey() + "    " + that.getWepKey() + "\n";
            }

            if (this.getKeynum() != that.getKeynum()) {
                ans = ans + "keynum: " + this.getKeynum() + "    " + that.getKeynum() + "\n";
            }
        } else if (isWPA(this.getAuth()) && !this.getPassPhrase().equals(that.getPassPhrase())) {
            ans = ans + "pass phrase: " + this.getPassPhrase() + "    " + that.getPassPhrase() + "\n";
        }

        if (!this.getSsid().equals(that.getSsid())) {
            ans = ans + "ssid: " + this.getSsid() + "    " + that.getSsid() + "\n";
        }

        if (ans.length() == 0) {
            return null;
        }
        return ans;
    }
}
