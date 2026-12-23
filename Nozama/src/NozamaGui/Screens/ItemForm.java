package NozamaGui.Screens;

import DataTypes.*;
import Model.*;
import NozamaGui.Picture;
import NozamaGui.Ui;

import javax.swing.*;
import java.awt.*;

/** The boxes for one product. Adding and editing both use it. */
abstract class ItemForm extends Ui.Screen
{
    protected final NozamaSystem store = NozamaSystem.getInstance();
    private final Ui.Field name, price, cost, stock, about;
    private final Picture picture = new Picture(null, 240);
    private final JLabel worth = Ui.label(" ", Ui.BOLD, 17, Ui.MAIN);

    ItemForm(String title, String button, SellerAccount vendor, Item item)
    {
        name = new Ui.Field("Name", item == null ? "" : item.getName()).onChange(this::refresh);
        price = new Ui.Field("You sell it for ($)", item == null ? "" : item.getSellPrice()).onChange(this::refresh);
        cost = new Ui.Field("It costs you ($)", item == null ? "" : item.getInvoicePrice()).onChange(this::refresh);
        stock = new Ui.Field("How many you have", item == null ? "1" : String.valueOf(item.getQuantity()));
        about = new Ui.Field("Description", item == null ? "" : item.getDescription());

        JPanel two = Ui.clear(new GridLayout(1, 3, 16, 0));
        two.add(price);
        two.add(cost);
        two.add(stock);

        JPanel form = Ui.column();
        form.add(name);
        form.add(Ui.gap(10));
        form.add(Ui.snug(two));
        form.add(worth);
        form.add(Ui.gap(14));
        form.add(about);

        JPanel left = Ui.column();
        left.add(picture);
        left.add(Ui.gap(10));
        JTextArea note = Ui.words("The picture comes from the name.", 15, Ui.SOFT);
        note.setPreferredSize(new Dimension(240, 40));
        left.add(note);

        Ui.Card card = new Ui.Card(new BorderLayout(32, 20), 34);
        card.add(Ui.label(title, Ui.BOLD, 30, Ui.INK), BorderLayout.NORTH);
        card.add(left, BorderLayout.WEST);
        card.add(Ui.scroll(form, new Color(0xcf9a63)));
        card.add(Ui.row(new Ui.Button(button, Ui.Look.MAIN, () -> submit(vendor)), new Ui.Button("Cancel", Ui.Look.LIGHT, () -> new SellerDashboard(vendor))), BorderLayout.SOUTH);
        for (Ui.Field f : new Ui.Field[]{name, price, cost, stock, about})
            f.box.addActionListener(e -> submit(vendor));
        setBorder(BorderFactory.createEmptyBorder(10, 80, 60, 80));
        add(card);
        refresh();
        store.notifyObservers(this);
    }

    /** Saves a product that has already been checked. */
    abstract void save(String name, String cost, String price, String about, String stock);

    @Override
    public void shown()
    {
        name.box.requestFocusInWindow();
    }

    private void refresh()
    {
        picture.show(name.text());
        String p = amount(price.text()), c = amount(cost.text());
        if (p == null || c == null)
        {
            worth.setText(" ");
            return;
        }
        float gain = Float.parseFloat(p) - Float.parseFloat(c);
        worth.setText("You " + (gain < 0 ? "lose " : "make ") + Ui.money(Math.abs(gain)) + " each time.");
    }

    private void submit(SellerAccount vendor)
    {
        String p = amount(price.text()), c = amount(cost.text());
        boolean ok = name.check(name.text().isEmpty() ? "Give it a name" : null)
                & price.check(p == null || Float.parseFloat(p) == 0 ? "Try an amount like 15.00" : null)
                & cost.check(c == null ? "Try an amount like 10.00" : null)
                & stock.check(isStock(stock.text()) ? null : "Use 1 to 999");
        if (!ok)
            return;
        save(name.text(), c, p, about.text(), stock.text());
        store.updateInventoryJson();
        new SellerDashboard(vendor);
        store.say(name.text() + " is saved");
    }

    static boolean isStock(String text)
    {
        return text.matches("[1-9]\\d{0,2}");
    }

    /** @return the amount written with two decimals, or null if it isn't one */
    static String amount(String text)
    {
        String t = text.replaceFirst("^\\$", "").replace(",", "");
        return t.matches("\\d{1,5}(\\.\\d{1,2})?|\\.\\d{1,2}") ? String.format(java.util.Locale.US, "%.2f", Double.parseDouble(t)) : null;
    }
}
