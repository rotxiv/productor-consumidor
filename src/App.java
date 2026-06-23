import javax.swing.JFrame;
import javax.swing.SwingUtilities;

import presentation.Principal;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("Buscador de Archivos");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(900, 600);
            frame.setLocationRelativeTo(null);
            frame.setContentPane(new Principal());
            frame.setVisible(true);
        });
    }
}
