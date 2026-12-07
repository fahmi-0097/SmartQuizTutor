package smartquiztutor;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

// Main window. Holds the DataManager, applies the blue theme and switches between screens.
public class MainAppGUI extends JFrame {

    // Shared colours (other panels can use MainAppGUI.BLUE etc.)
    public static final Color BLUE = new Color(30, 90, 160);
    public static final Color LIGHT_BLUE = new Color(232, 240, 250);
    public static final Color RED = new Color(200, 40, 40);
    public static final Color GREEN = new Color(0, 130, 0);

    private DataManager dm = new DataManager();          // the ONE shared DataManager
    private CardLayout cardLayout = new CardLayout();    // shows one screen at a time
    private JPanel container = new JPanel(cardLayout);
    private JPanel currentDashboard = null;

    public MainAppGUI() {
        super("Smart Quiz & Study Tutor");
        dm.loadAll();                                    // load all .txt files at startup

        container.add(new LoginPanel(dm, this), "login");
        add(container);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                dm.saveAll();                            // save everything when the window closes
            }
        });

        setSize(800, 600);
        setLocationRelativeTo(null);                     // centre on screen
        showLogin();
    }

    // Show the login screen
    public void showLogin() {
        cardLayout.show(container, "login");
    }

    // Show the correct dashboard for the user who logged in
    public void showDashboard(User user) {
        if (currentDashboard != null) {
            container.remove(currentDashboard);          // remove the old dashboard
        }

        if (user instanceof Student) {
            currentDashboard = new StudentPanel(dm, (Student) user, this);
        } else if (user instanceof Educator) {
            currentDashboard = new EducatorPanel(dm, this, (Educator) user);
        } else {
            return;
        }

        container.add(currentDashboard, "dashboard");
        cardLayout.show(container, "dashboard");
        container.revalidate();
        container.repaint();
    }

    // Applies the blue Nimbus theme to the whole app
    private static void applyTheme() {
        try {
            UIManager.put("nimbusBase", BLUE);                 // buttons, tabs, headers
            UIManager.put("nimbusBlueGrey", new Color(120, 150, 190));
            UIManager.put("control", LIGHT_BLUE);              // panel background
            UIManager.put("nimbusSelectionBackground", BLUE);  // selected tab or item
            UIManager.put("nimbusFocus", new Color(90, 150, 220));
            UIManager.put("defaultFont", new Font("Arial", Font.PLAIN, 14));

            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception e) {
            // if Nimbus is not available, Swing keeps its default look
        }
    }

    // The program starts here
    public static void main(String[] args) {
        applyTheme();                      // must run BEFORE any window is created
        SwingUtilities.invokeLater(() -> new MainAppGUI().setVisible(true));
    }
}