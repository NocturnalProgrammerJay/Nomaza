package NozamaGui;

import DataTypes.IObserver;
import DataTypes.SellerAccount;
import DataTypes.User;
import Model.NozamaSystem;
import NozamaGui.Screens.CartScreen;
import NozamaGui.Screens.LoginScreen;

import javax.swing.*;
import java.awt.*;

/**
 * The store's one window. When a screen is ready, the system tells the view, and the view shows it.
 */
public class View implements IObserver
{
    private JFrame window;
    private final JPanel content = new JPanel(new BorderLayout());
    private final JPanel menu = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
    private final JLabel message = Ui.label(" ", Ui.BOLD, 16, Ui.GOLD);
    private final Timer clear = new Timer(4500, e -> message.setText(" "));

    @Override
    public void update(JComponent screen)
    {
        if (window == null)
            open();
        drawMenu(screen);
        content.removeAll();
        content.add(screen);
        content.revalidate();
        content.repaint();
        window.setVisible(true);
        if (screen instanceof Ui.Screen)
            ((Ui.Screen) screen).shown();
    }

    /** Shows a short message at the top of the window. */
    public void say(String text)
    {
        message.setText(text);
        clear.restart();
        if (window != null)
            drawMenu(content.getComponentCount() > 0 ? (JComponent) content.getComponent(0) : null);
    }

    private void open()
    {
        window = new JFrame("Nozama");
        window.setBackground(Ui.DARK);
        window.getRootPane().setBackground(Ui.DARK);
        window.getLayeredPane().setBackground(Ui.DARK);
        boolean web = Boolean.getBoolean("nozama.web");
        window.setUndecorated(web);
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        clear.setRepeats(false);

        JPanel top = Ui.clear(new BorderLayout(24, 0));
        top.setBorder(BorderFactory.createEmptyBorder(18, 32, 14, 32));
        top.add(Ui.label("Nozama", Ui.WIDE, 28, Color.WHITE), BorderLayout.WEST);
        message.setHorizontalAlignment(SwingConstants.CENTER);
        top.add(message);
        menu.setOpaque(false);
        top.add(menu, BorderLayout.EAST);
        content.setOpaque(false);

        JPanel root = new Ui.Backdrop();
        root.add(top, BorderLayout.NORTH);
        root.add(content);
        window.setContentPane(root);
        if (web)
            window.setBounds(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
        else
        {
            window.setSize(1240, 800);
            window.setMinimumSize(new Dimension(900, 640));
            window.setLocationRelativeTo(null);
        }
    }

    private void drawMenu(JComponent screen)
    {
        NozamaSystem store = NozamaSystem.getInstance();
        User user = store.getCurrentUser();
        menu.removeAll();
        if (user != null)
        {
            boolean seller = user.getAccount() instanceof SellerAccount;
            if (!seller && !(screen instanceof CartScreen))
            {
                int count = store.getCart().count();
                menu.add(new Ui.Button("Cart (" + count + ")", Ui.Look.GOLD, CartScreen::new));
            }
            menu.add(new Ui.Button("Sign out", Ui.Look.GHOST, () -> {
                store.setCurrentUser(null);
                new LoginScreen();
            }));
        }
        menu.revalidate();
        menu.repaint();
    }
}
