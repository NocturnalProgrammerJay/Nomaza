package NozamaGui.Screens;

import DataTypes.*;
import Model.*;
import NozamaGui.Picture;
import NozamaGui.Ui;

import javax.swing.*;
import java.awt.*;
import java.util.*;
import java.util.List;

/** Sell several products together. Also used to change a bundle. */
public class AddBundleScreen extends Ui.Screen
{
    private final NozamaSystem store = NozamaSystem.getInstance();
    private final Ui.Field name, stock;
    private final Map<Item, Integer> chosen = new LinkedHashMap<>();
    private final JLabel worth = Ui.label(" ", Ui.BOLD, 17, Ui.MAIN);

    public AddBundleScreen(SellerAccount vendor, Bundle bundle)
    {
        name = new Ui.Field("Name", bundle == null ? "" : bundle.getName());
        stock = new Ui.Field("How many you have", bundle == null ? "1" : String.valueOf(bundle.getQuantity()));

        // What's already inside comes first, then the seller's other products
        Set<String> inside = new HashSet<>();
        if (bundle != null)
            for (Item part : bundle.getItemList())
            {
                chosen.put(part, part.getQuantity());
                inside.add(part.getID());
            }
        for (IItem item : store.getInventory())
            if (!item.isBundle() && item.getVendor() == vendor && !inside.contains(item.getID()))
                chosen.put((Item) item, 0);

        JPanel list = Ui.column();
        for (Item item : new ArrayList<>(chosen.keySet()))
            list.add(CartScreen.line(new Picture(item, 48), item.getName(), Ui.label(Ui.money(Float.parseFloat(item.getSellPrice())), Ui.REGULAR, 16, Ui.SOFT),
                    new Ui.Stepper(item.getName(), chosen.get(item), 0, 20, n -> { chosen.put(item, n); refresh(); })));

        JPanel left = Ui.column();
        left.setPreferredSize(new Dimension(300, 0));
        left.add(name);
        left.add(Ui.gap(4));
        left.add(stock);
        left.add(worth);

        Ui.Card card = new Ui.Card(new BorderLayout(32, 20), 34);
        card.add(Ui.label(bundle == null ? "Add a bundle" : "Edit " + bundle.getName(), Ui.BOLD, 30, Ui.INK), BorderLayout.NORTH);
        card.add(left, BorderLayout.WEST);
        card.add(Ui.scroll(list, new Color(0xcf9a63)));
        card.add(Ui.row(new Ui.Button(bundle == null ? "Put it on sale" : "Save changes", Ui.Look.MAIN, () -> submit(vendor, bundle)), new Ui.Button("Cancel", Ui.Look.LIGHT, () -> new SellerDashboard(vendor))), BorderLayout.SOUTH);
        setBorder(BorderFactory.createEmptyBorder(10, 80, 32, 80));
        add(card);
        refresh();
        store.notifyObservers(this);
    }

    @Override
    public void shown()
    {
        name.box.requestFocusInWindow();
    }

    private void refresh()
    {
        float price = 0;
        for (Map.Entry<Item, Integer> e : chosen.entrySet())
            price += Float.parseFloat(e.getKey().getSellPrice()) * e.getValue();
        worth.setForeground(Ui.MAIN);
        worth.setText(price > 0 ? "Sells for " + Ui.money(price) : "Choose what goes inside");
    }

    private void submit(SellerAccount vendor, Bundle bundle)
    {
        List<Item> parts = new ArrayList<>();
        for (Map.Entry<Item, Integer> e : chosen.entrySet())
        {
            Item i = e.getKey();
            if (e.getValue() > 0)
                parts.add(new Item(i.getID(), i.getName(), i.getInvoicePrice(), i.getSellPrice(), i.getDescription(), String.valueOf(e.getValue()), vendor.getUserName()));
        }
        boolean ok = name.check(name.text().isEmpty() ? "Give it a name" : null) & stock.check(ItemForm.isStock(stock.text()) ? null : "Use 1 to 999");
        if (parts.isEmpty())
        {
            worth.setForeground(Ui.WRONG);
            worth.setText("Choose at least one product");
        }
        if (!ok || parts.isEmpty())
            return;
        if (bundle == null)
            store.getInventory().add(0, new Bundle("b" + store.getNextID(), name.text(), vendor.getUserName(), stock.text(), parts.toArray(new Item[0])));
        else
        {
            bundle.setName(name.text());
            bundle.setQuantity(stock.text());
            bundle.getItemList().clear();
            bundle.getItemList().addAll(parts);
            store.getCart().setQuantity(bundle, store.getCart().quantityOf(bundle));
        }
        store.updateInventoryJson();
        new SellerDashboard(vendor);
        store.say(name.text() + " is saved");
    }
}
