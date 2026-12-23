package NozamaGui;

import NozamaGui.Screens.LoginScreen;

import javax.swing.SwingUtilities;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.*;

/**
 * Opens the store. Run with "web" to fill the whole screen, which is how it runs inside a web page.
 */
public class Start
{
    public static void main(String[] args) throws IOException
    {
        boolean web = args.length > 0 && args[0].equals("web");
        // A web page keeps its own folder, so it never opens what the 2022 version saved in the same browser
        Path data = web ? Paths.get("nozama-store") : Paths.get("Nozama", "testdata");
        if (!web && !Files.isDirectory(data))
            data = Paths.get(System.getProperty("user.home"), ".nozama"); // Opened from the jar, away from the project
        Files.createDirectories(data);
        for (String name : new String[]{"users.json", "items.json", "profits.json"})
        {
            Path file = data.resolve(name);
            if (Files.exists(file))
                continue;
            try (InputStream in = Start.class.getResourceAsStream("/testdata/" + name))
            {
                Files.copy(in, file);
            }
        }
        System.setProperty("nozama.data", data + "/");
        System.setProperty("nozama.web", String.valueOf(web));
        System.setProperty("awt.useSystemAAFontSettings", "on");
        SwingUtilities.invokeLater(LoginScreen::new);
    }
}
