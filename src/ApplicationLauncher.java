import view.MainFrame;
import javax.swing.SwingUtilities;


public class ApplicationLauncher {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> launchUI());
    }

    private static void launchUI() {
        MainFrame frame = new MainFrame();
        frame.setVisible(true);
    }
}