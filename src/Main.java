import gui.MainFrame;
import utils.CSVUtil;
import javax.swing.*;
import java.io.File;


public class Main {

    public static void main(String[] args) {
        
        String dataDir = "data/";
        if (!new File(dataDir + "college.csv").exists()) {
            if (new File("../data/college.csv").exists()) {
                dataDir = "../data/";
            }
        }
        CSVUtil.setDataDir(dataDir);

        
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        final String finalDataDir = dataDir;
        SwingUtilities.invokeLater(() -> {
            CSVUtil.setDataDir(finalDataDir);
            MainFrame frame = new MainFrame();
            frame.setVisible(true);
        });
    }
}
