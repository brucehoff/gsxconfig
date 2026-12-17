package gsxconfig;

import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Toolkit;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JProgressBar;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

public class GSXConfigUI extends JFrame {
    private final JLabel macLabel = new JLabel();
    private final JTextField ipTextField = new JTextField();
    private final JTextField ssidTextField = new JTextField();
    private JTextField pwTextField = new JPasswordField();
    private final JCheckBox hideCheckBox = new JCheckBox("Hide", true);
    private final JCheckBox credentialsOnlyCheckBox = new JCheckBox("Download wi-fi credentials only", true);
    private JButton configure;
    private final JProgressBar pb = new JProgressBar();
    private final JButton cancel = new JButton("Cancel");
    private final JCheckBox[] senseCBs = new JCheckBox[4];
    private static final String[] SECURITY_CHOICES = new String[]{
        "Open (Default)", "WEP-128", "WPA1", "Mixed WPA1 & WPA2-PSK", "WPA2-PSK", "Not Used", "Adhoc, Join any Adhoc network"
    };
    private final JComboBox securityComboBox = new JComboBox<>(SECURITY_CHOICES);
    private static final int UI_WIDTH = 400;
    private static final int FIELD_HEIGHT = 30;

    public GSXConfigUI(ConfigureI config) {
        super("Device Configuration");
        this.init(config);
    }

    public void init(final ConfigureI config) {
        this.setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        Container p = this.getContentPane();
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JPanel ipPanel = new JPanel();
        ipPanel.setLayout(new BoxLayout(ipPanel, BoxLayout.X_AXIS));
        ipPanel.add(new JLabel("IP:       "));
        this.ipTextField.setText(config.getIP());
        this.ipTextField.setMaximumSize(new Dimension(UI_WIDTH, FIELD_HEIGHT));
        ipPanel.add(this.ipTextField);
        final Container parent = this;
        final JobRunner uploadRunner = new JobRunner(null);
        final JDialog uploadDialog = new JDialog(this, "Waiting for Upload.", true);
        Container d = uploadDialog.getContentPane();
        d.setLayout(new BoxLayout(d, BoxLayout.Y_AXIS));
        JLabel waitLabel = new JLabel("Waiting for Upload...");
        waitLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        d.add(waitLabel);
        JButton uploadCancel = new JButton("Cancel");
        uploadCancel.setAlignmentX(Component.CENTER_ALIGNMENT);
        d.add(uploadCancel);
        uploadCancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                uploadRunner.setCancelled(true);
            }
        });
        uploadDialog.setSize(200, 100);
        final Executable uploadJob = new Executable() {
            @Override
            public String execute(Progress p) {
                parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
                return connectAndUpload(config, parent, p);
            }
        };
        final Callback uploadFinished = new Callback() {
            @Override
            public void call(String msg) {
                uploadDialog.setVisible(false);
                parent.setCursor(Cursor.getPredefinedCursor(Cursor.DEFAULT_CURSOR));
                if (msg != null) {
                    JOptionPane.showMessageDialog(parent, msg);
                }
            }
        };
        final JButton connect = new JButton("Upload");
        connect.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                uploadRunner.execute(uploadJob, uploadFinished);
                int w = uploadDialog.getSize().width;
                int h = uploadDialog.getSize().height;
                int x = parent.getLocation().x + (parent.getWidth() - w) / 2;
                int y = parent.getLocation().y + (parent.getHeight() - h) / 2;
                uploadDialog.setLocation(x, y);
                uploadDialog.setVisible(true);
            }
        });
        ipPanel.add(connect);
        p.add(ipPanel);
        JPanel macPanel = new JPanel();
        macPanel.setLayout(new BoxLayout(macPanel, BoxLayout.X_AXIS));
        macPanel.add(new JLabel("Device ID "));
        this.macLabel.setText("");
        this.macLabel.setMaximumSize(new Dimension(UI_WIDTH, FIELD_HEIGHT));
        macPanel.add(this.macLabel);
        p.add(macPanel);
        JPanel ssidPanel = new JPanel();
        ssidPanel.setLayout(new BoxLayout(ssidPanel, BoxLayout.X_AXIS));
        ssidPanel.add(new JLabel("SSID:     "));
        this.ssidTextField.setText("");
        this.ssidTextField.setMaximumSize(new Dimension(UI_WIDTH, FIELD_HEIGHT));
        ssidPanel.add(this.ssidTextField);
        p.add(ssidPanel);
        JPanel securityPanel = new JPanel();
        securityPanel.setLayout(new BoxLayout(securityPanel, BoxLayout.X_AXIS));
        securityPanel.add(new JLabel("Security: "));
        securityPanel.add(this.securityComboBox);
        this.securityComboBox.setMaximumSize(new Dimension(UI_WIDTH, FIELD_HEIGHT));
        this.securityComboBox.setSelectedIndex(0);
        p.add(securityPanel);
        final JPanel pwPanel = new JPanel();
        pwPanel.setLayout(new BoxLayout(pwPanel, BoxLayout.X_AXIS));
        pwPanel.add(new JLabel("PW:       "));
        this.pwTextField.setText("");
        this.pwTextField.setMaximumSize(new Dimension(UI_WIDTH, FIELD_HEIGHT));
        pwPanel.add(this.pwTextField);
        this.hideCheckBox.addChangeListener(new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                String text = "";
                if (pwTextField != null) {
                    text = pwTextField.getText();
                }

                pwPanel.remove(pwTextField);
                pwTextField = hideCheckBox.isSelected() ? new JPasswordField() : new JTextField();
                pwTextField.setText(text);
                pwPanel.add(pwTextField, 1);
                pwPanel.validate();
            }
        });
        pwPanel.add(this.hideCheckBox);
        p.add(pwPanel);
        JPanel sensePanel = new JPanel();
        sensePanel.setLayout(new BoxLayout(sensePanel, BoxLayout.X_AXIS));
        sensePanel.add(new JLabel("Trigger: "));

        for (int i = 0; i < 4; i++) {
            this.senseCBs[i] = new JCheckBox("Sense" + i);
            sensePanel.add(this.senseCBs[i]);
        }

        p.add(sensePanel);
        p.add(this.credentialsOnlyCheckBox);
        this.configure = new JButton("Download");
        final Executable downloadJob = new Executable() {
            @Override
            public String execute(Progress p) {
                return config.configure(p, credentialsOnlyCheckBox.isSelected());
            }
        };
        final Callback downloadFinished = new Callback() {
            @Override
            public void call(String msg) {
                if (msg == null) {
                    msg = "Download complete.";
                }

                JOptionPane.showMessageDialog(parent, msg);
                cancel.setEnabled(false);
                configure.setEnabled(false);
                connect.setEnabled(true);
            }
        };
        final JobRunner downloadRunner = new JobRunner(this.pb);
        this.configure.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                try {
                    Parameters p = config.getParameters();
                    p.setTrigger(getTriggerValue(senseCBs));
                    p.setSsid(ssidTextField.getText());
                    int i = securityComboBox.getSelectedIndex();
                    p.setAuth(i);
                    if (Parameters.isWEP(i)) {
                        p.setWepKey(pwTextField.getText());
                    } else if (Parameters.isWPA(i)) {
                        p.setPassPhrase(pwTextField.getText());
                    }

                    cancel.setEnabled(true);
                    configure.setEnabled(false);
                    connect.setEnabled(false);
                    downloadRunner.execute(downloadJob, downloadFinished);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(parent, ex.getMessage());
                    throw new RuntimeException(ex);
                }
            }
        });
        this.configure.setEnabled(false);
        JPanel progressPanel = new JPanel();
        progressPanel.setLayout(new BoxLayout(progressPanel, BoxLayout.X_AXIS));
        this.pb.setMinimumSize(new Dimension(100, 50));
        progressPanel.add(this.configure);
        progressPanel.add(this.pb);
        this.cancel.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                downloadRunner.setCancelled(true);
            }
        });
        this.cancel.setEnabled(false);
        progressPanel.add(this.cancel);
        p.add(progressPanel);
        this.setSize(UI_WIDTH, 250);
        Dimension dim = Toolkit.getDefaultToolkit().getScreenSize();
        int w = this.getSize().width;
        int h = this.getSize().height;
        int x = (dim.width - w) / 2;
        int y = (dim.height - h) / 2;
        this.setLocation(x, y);
        this.addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                config.disconnect();
                System.exit(0);
            }
        });
        this.setVisible(true);
    }

    public static int getTriggerValue(JCheckBox[] cbs) {
        int ans = 0;

        for (int i = 0; i < cbs.length; i++) {
            if (cbs[i].isSelected()) {
                ans += 1 << i;
            }
        }

        return ans;
    }

    private String connectAndUpload(ConfigureI config, Container parent, Progress progress) {
        try {
            if (!config.isConnected()) {
                config.connect(this.ipTextField.getText(), progress);
            }

            config.retrieve();
            String mac = config.getMac();
            this.macLabel.setText(mac);
            Parameters params = config.getParameters();

            for (int i = 0; i < 4; i++) {
                this.senseCBs[i].setSelected((params.getTrigger() & 1 << i) > 0);
            }

            this.ssidTextField.setText(params.getSsid());
            if (Parameters.isWPA(params.getAuth())) {
                this.pwTextField.setText(params.getPassPhrase());
            } else if (Parameters.isWEP(params.getAuth())) {
                this.pwTextField.setText(params.getWepKey());
            } else {
                this.pwTextField.setText("");
            }

            this.securityComboBox.setSelectedIndex(params.getAuth());
            this.configure.setEnabled(true);
            return null;
        } catch (Exception e) {
            e.printStackTrace();
            return e.getMessage();
        }
    }

    static {
        try {
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
