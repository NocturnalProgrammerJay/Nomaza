package NozamaGui.Screens;

import DataTypes.*;
import Model.*;
import NozamaGui.Picture;
import NozamaGui.Ui;

import javax.swing.*;
import java.awt.*;

/** What the shopper has chosen, with coupons and the total. */
public class CartScreen extends Ui.Screen
{
    private final NozamaSystem store = NozamaSystem.getInstance();
    private final Cart cart = store.getCart();
    private final Ui.Card lines = new Ui.Card(new BorderLayout(0, 16), 28);
    private final JPanel sums = Ui.column();

    public CartScreen()
    {
        Ui.Card side = new Ui.Card(null, 28);
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setPreferredSize(new Dimension(350, 0));
        side.add(Ui.label("Coupons", Ui.BOLD, 20, Ui.INK));
        side.add(Ui.gap(10));
        side.add(Ui.snug(Ui.row(new Ui.Ticket("5% off", cart.fiveOff, on -> { cart.fiveOff = on; drawSums(); }),
                new Ui.Ticket("10% off", cart.tenOff, on -> { cart.tenOff = on; drawSums(); }))));
        side.add(Ui.gap(26));
        side.add(sums);
        side.add(Box.createVerticalGlue());
        add(lines);
        add(side, BorderLayout.EAST);
        draw();
        store.notifyObservers(this);
    }

    private void draw()
    {
        JPanel list = Ui.column();
        for (IItem item : cart.getCart())
        {
            JLabel price = Ui.label(Ui.money(Float.parseFloat(item.getSellPrice()) * cart.quantityOf(item)), Ui.REGULAR, 16, Ui.SOFT);
            Ui.Stepper count = new Ui.Stepper(item.getName(), cart.quantityOf(item), 0, item.getQuantity(), n -> {
                cart.setQuantity(item, n);
                price.setText(Ui.money(Float.parseFloat(item.getSellPrice()) * n));
                if (n == 0)
                    draw();
                else
                    drawSums();
            });
            list.add(line(new Picture(item, 68), item.getName(), price, count));
        }
        lines.removeAll();
        lines.add(Ui.label(cart.getCart().isEmpty() ? "Your cart is empty" : "Your cart", Ui.BOLD, 30, Ui.INK), BorderLayout.NORTH);
        lines.add(Ui.scroll(list, new Color(0xcf9a63)));
        lines.revalidate();
        lines.repaint();
        drawSums();
    }

    static JPanel line(JComponent picture, String name, JComponent below, JComponent end)
    {
        JPanel words = Ui.column();
        words.add(Box.createVerticalGlue());
        words.add(Ui.label(name, Ui.BOLD, 18, Ui.INK));
        words.add(below);
        words.add(Box.createVerticalGlue());
        JPanel right = Ui.clear(new GridBagLayout());
        right.add(end);
        JPanel row = Ui.clear(new BorderLayout(16, 0));
        row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, Ui.LINE), BorderFactory.createEmptyBorder(12, 0, 12, 4)));
        row.add(picture, BorderLayout.WEST);
        row.add(words);
        row.add(right, BorderLayout.EAST);
        return Ui.snug(row);
    }

    static JPanel sum(String name, String amount, float size)
    {
        JPanel row = Ui.clear(new BorderLayout());
        row.add(Ui.label(name, size > 20 ? Ui.BOLD : Ui.REGULAR, size, Ui.INK), BorderLayout.WEST);
        row.add(Ui.label(amount, size > 20 ? Ui.BOLD : Ui.REGULAR, size, Ui.INK), BorderLayout.EAST);
        return Ui.snug(row);
    }

    private void drawSums()
    {
        float full = cart.getTotal(), total = cart.getDiscountedTotal();
        sums.removeAll();
        if (full - total > .004)
            sums.add(sum("You save", Ui.money(full - total), 17));
        sums.add(sum("Total", Ui.money(total), 28));
        sums.add(Ui.gap(20));
        if (!cart.getCart().isEmpty())
        {
            sums.add(Ui.snug(new Ui.Button("Check out", Ui.Look.MAIN, CheckoutScreen::new)));
            sums.add(Ui.gap(10));
        }
        sums.add(Ui.snug(new Ui.Button("Keep shopping", Ui.Look.LIGHT, CustomerDashboard::new)));
        sums.revalidate();
        sums.repaint();
    }
}
