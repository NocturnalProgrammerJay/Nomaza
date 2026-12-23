package NozamaGui.Screens;

import DataTypes.*;
import Model.*;
import NozamaGui.Picture;
import NozamaGui.Ui;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.RoundRectangle2D;

/** The shop: every product on the left, and the chosen one on the right. */
public class CustomerDashboard extends Ui.Screen
{
    private final NozamaSystem store = NozamaSystem.getInstance();
    private final Ui.Card detail = new Ui.Card(new BorderLayout(), 22);
    private final JPanel goods = Ui.clear(new Ui.Grid(190, 16));
    private IItem chosen;

    public CustomerDashboard()
    {
        this(null);
    }

    public CustomerDashboard(IItem start)
    {
        for (IItem item : store.getInventory())
            goods.add(new Product(item));
        if (goods.getComponentCount() == 0)
            goods.add(Ui.words("Everything is sold out. Sign in as the seller to add something.", 20, Color.WHITE));
        else
        {
            detail.setPreferredSize(new Dimension(330, 0));
            add(detail, BorderLayout.EAST);
            choose(start != null && store.getInventory().contains(start) ? start : store.getInventory().get(0));
        }
        add(Ui.scroll(goods, new Color(255, 255, 255, 120)));
        store.notifyObservers(this);
    }

    private void choose(IItem item)
    {
        chosen = item;
        goods.repaint();
        int left = item.getQuantity() - store.getCart().quantityOf(item);

        JPanel words = Ui.column();
        words.add(Ui.gap(16));
        JTextArea name = Ui.words(item.getName(), 25, Ui.INK);
        name.setFont(Ui.BOLD.deriveFont(25f));
        words.add(name);
        words.add(Ui.label(Ui.money(Float.parseFloat(item.getSellPrice())), Ui.BOLD, 22, Ui.MAIN));
        words.add(Ui.gap(10));
        if (item.isBundle())
        {
            for (Item part : ((Bundle) item).getItemList())
                words.add(Ui.words(part.getQuantity() + " × " + part.getName(), 17, Ui.INK));
        }
        else if (!((Item) item).getDescription().isEmpty())
            words.add(Ui.words(((Item) item).getDescription(), 17, Ui.INK));
        words.add(Ui.gap(10));
        words.add(Ui.label(left == 0 ? "They're all in your cart" : left + (left == item.getQuantity() ? " in stock" : " more in stock"), Ui.REGULAR, 16, Ui.SOFT));

        JPanel top = Ui.column();
        top.add(new Picture(item, 284));
        top.add(words);

        detail.removeAll();
        detail.add(Ui.scroll(top, new Color(0xcf9a63)));
        if (left > 0)
        {
            Ui.Stepper count = new Ui.Stepper(item.getName(), 1, 1, left, n -> {});
            JPanel buy = Ui.clear(new BorderLayout(10, 0));
            buy.setBorder(BorderFactory.createEmptyBorder(14, 0, 0, 0));
            buy.add(count, BorderLayout.WEST);
            buy.add(new Ui.Button("Add to cart", Ui.Look.MAIN, () -> {
                int added = count.get();
                store.getCart().setQuantity(item, store.getCart().quantityOf(item) + added);
                choose(item);
                store.say("Added " + added + " × " + item.getName());
            }));
            detail.add(buy, BorderLayout.SOUTH);
        }
        detail.revalidate();
        detail.repaint();
    }

    /** One product in the grid. */
    private class Product extends JButton
    {
        private final IItem item;

        Product(IItem item)
        {
            this.item = item;
            setUI(new javax.swing.plaf.basic.BasicButtonUI());
            setLayout(new BorderLayout(0, 10));
            setBorder(BorderFactory.createEmptyBorder(10, 10, 14, 10));
            setContentAreaFilled(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            getAccessibleContext().setAccessibleName(item.getName() + ", " + Ui.money(Float.parseFloat(item.getSellPrice())));
            JPanel words = Ui.column();
            words.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
            words.add(Ui.label(item.getName(), Ui.BOLD, 18, Ui.INK));
            words.add(Ui.label(Ui.money(Float.parseFloat(item.getSellPrice())), Ui.BOLD, 18, Ui.MAIN));
            words.add(Ui.label(item.getQuantity() < 4 ? "Only " + item.getQuantity() + " left" : item.isBundle() ? "Bundle" : " ", Ui.REGULAR, 14, Ui.SOFT));
            add(new Picture(item, 160));
            add(words, BorderLayout.SOUTH);
            addActionListener(e -> choose(item));
        }

        @Override
        public Dimension getPreferredSize()
        {
            return getLayout().preferredLayoutSize(this);
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            Graphics2D g2 = Ui.smooth(g);
            RoundRectangle2D shape = new RoundRectangle2D.Float(2, 2, getWidth() - 4, getHeight() - 4, 44, 44);
            g2.setColor(getModel().isRollover() ? Ui.TINT : Ui.PAPER);
            g2.fill(shape);
            if (item == chosen || isFocusOwner())
            {
                g2.setColor(Ui.GOLD);
                g2.setStroke(new BasicStroke(4));
                g2.draw(shape);
            }
            g2.dispose();
        }
    }
}
