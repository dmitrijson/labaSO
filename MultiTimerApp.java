import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.Timer;
import java.util.TimerTask;
import java.util.Date;

public class MultiTimerApp extends JFrame {
    private JTextArea logArea;
    private JTextField intervalField;
    private JTextField specificTimeField;
    private JTextField periodicDelayField;
    private JTextField periodicIntervalField;
    private JButton intervalButton;
    private JButton specificTimeButton;
    private JButton periodicButton;
    private JButton clearButton;
    
    private int taskCounter = 1;
    private Timer periodicTimer;
    
    public MultiTimerApp() {
        setTitle("Multi Timer - Laboratory Work");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        initComponents();
        setupLayout();
        setupEventHandlers();
        
        logMessage("=== LABORATORY WORK ===");
        logMessage("Application with multiple timers");
        logMessage("Modes: 1. Interval 2. Specific time 3. Periodic");
    }
    
    private void initComponents() {
        logArea = new JTextArea();
        logArea.setEditable(false);
        logArea.setBackground(new Color(240, 240, 240));
        
        intervalField = new JTextField("3000", 8);
        specificTimeField = new JTextField("5000", 8);
        periodicDelayField = new JTextField("1000", 6);
        periodicIntervalField = new JTextField("2000", 6);
        
        intervalButton = new JButton("Start Interval Timer");
        specificTimeButton = new JButton("Start Time Timer");
        periodicButton = new JButton("Start Periodic Timer");
        clearButton = new JButton("Clear Log");
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout(10, 10));
        
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new GridLayout(4, 1, 5, 5));
        
        JPanel intervalPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        intervalPanel.setBorder(BorderFactory.createTitledBorder("1. Interval Timer"));
        intervalPanel.add(new JLabel("Interval (ms):"));
        intervalPanel.add(intervalField);
        intervalPanel.add(intervalButton);
        
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        timePanel.setBorder(BorderFactory.createTitledBorder("2. Specific Time Timer"));
        timePanel.add(new JLabel("Time (ms from now):"));
        timePanel.add(specificTimeField);
        timePanel.add(specificTimeButton);
        
        JPanel periodicPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        periodicPanel.setBorder(BorderFactory.createTitledBorder("3. Periodic Timer"));
        periodicPanel.add(new JLabel("Delay (ms):"));
        periodicPanel.add(periodicDelayField);
        periodicPanel.add(new JLabel("Period (ms):"));
        periodicPanel.add(periodicIntervalField);
        periodicPanel.add(periodicButton);
        
        JPanel clearPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        clearPanel.add(clearButton);
        
        controlPanel.add(intervalPanel);
        controlPanel.add(timePanel);
        controlPanel.add(periodicPanel);
        controlPanel.add(clearPanel);
        
        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Execution Log"));
        
        add(controlPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        
        ((JPanel)getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }
    
    private void setupEventHandlers() {
        intervalButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startIntervalTimer();
            }
        });
        
        specificTimeButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startSpecificTimeTimer();
            }
        });
        
        periodicButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                startPeriodicTimer();
            }
        });
        
        clearButton.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                logArea.setText("");
                taskCounter = 1;
                logMessage("=== LOG CLEARED ===");
            }
        });
    }
    
    private void startIntervalTimer() {
        try {
            long delay = Long.parseLong(intervalField.getText().trim());
            if (delay <= 0) throw new NumberFormatException();
            
            final int currentTask = taskCounter;
            taskCounter++;
            
            logMessage("TASK " + currentTask + ": Interval timer " + delay + "ms");
            
            Timer timer = new Timer("IntervalTimer-" + currentTask);
            timer.schedule(new TimerTask() {
                public void run() {
                    String message = "COMPLETED " + currentTask + ": Interval timer fired (" + delay + "ms)";
                    logMessage(message);
                    timer.cancel();
                }
            }, delay);
            
        } catch (NumberFormatException ex) {
            showError("Invalid interval value");
        }
    }
    
    private void startSpecificTimeTimer() {
        try {
            long delay = Long.parseLong(specificTimeField.getText().trim());
            if (delay <= 0) throw new NumberFormatException();
            
            final int currentTask = taskCounter;
            taskCounter++;
            
            Date executionTime = new Date(System.currentTimeMillis() + delay);
            
            logMessage("TASK " + currentTask + ": Time timer at " + executionTime);
            
            Timer timer = new Timer("SpecificTimeTimer-" + currentTask);
            timer.schedule(new TimerTask() {
                public void run() {
                    String message = "COMPLETED " + currentTask + ": Time timer fired";
                    logMessage(message);
                    timer.cancel();
                }
            }, executionTime);
            
        } catch (NumberFormatException ex) {
            showError("Invalid time value");
        }
    }
    
    private void startPeriodicTimer() {
        try {
            long delay = Long.parseLong(periodicDelayField.getText().trim());
            long period = Long.parseLong(periodicIntervalField.getText().trim());
            
            if (delay <= 0 || period <= 0) throw new NumberFormatException();
            
            final int currentTask = taskCounter;
            taskCounter++;
            
            if (periodicTimer != null) {
                periodicTimer.cancel();
                logMessage("Previous periodic timer stopped");
            }
            
            logMessage("TASK " + currentTask + ": Periodic timer (delay=" + delay + "ms, period=" + period + "ms)");
            
            periodicTimer = new Timer("PeriodicTimer-" + currentTask);
            final int[] executionCount = {0};
            
            periodicTimer.schedule(new TimerTask() {
                public void run() {
                    executionCount[0]++;
                    String message = "COMPLETED " + currentTask + ": Periodic timer #" + executionCount[0];
                    logMessage(message);
                    
                    if (executionCount[0] >= 3) {
                        logMessage("Periodic timer " + currentTask + " stopped after 3 executions");
                        periodicTimer.cancel();
                        periodicTimer = null;
                    }
                }
            }, delay, period);
            
        } catch (NumberFormatException ex) {
            showError("Invalid periodic timer parameters");
        }
    }
    
    private void logMessage(final String message) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                logArea.append("[" + new Date() + "] " + message + "\n");
                logArea.setCaretPosition(logArea.getDocument().getLength());
            }
        });
    }
    
    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
    
    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            public void run() {
                new MultiTimerApp().setVisible(true);
            }
        });
    }
}