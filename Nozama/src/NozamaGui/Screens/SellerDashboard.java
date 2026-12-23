package NozamaGui.Screens;

import DataTypes.*;
import Model.*;
import NozamaGui.Picture;
import NozamaGui.Ui;

import javax.swing.*;
import java.awt.*;

/** The seller's profit and everything they're selling. */
public class SellerDashboard extends Ui.Screen
{
    private final NozamaSystem store = NozamaSystem.getInstance();

    public SellerDashboard(SellerAccount vendor)
    {
        Ui.Card money = new Ui.Card(new GridLayout(1, 3, 20, 0), 26);
        boolean loss = vendor.getProfit() < 0;
        money.add(stat(loss ? "Loss" : "Profit", Math.abs(vendor.getProfit()), Ui.WIDE, 40, Ui.MAIN));
        money.add(stat("Sales", vendor.getRevenues(), Ui.BOLD, 28, Ui.INK));
        money.add(stat("Costs", vendor.getCosts(), Ui.BOLD, 28, Ui.INK));

        JPanel list = Ui.column();
        for (IItem item : store.getInventory())
            if (item.getVendor() == vendor)
                list.add(listing(item, vendor));
        if (list.getComponentCount() == 0)
            list.add(Ui.words("Nothing for sale yet. Add your first product.", 18, Ui.SOFT));

        JPanel bar = Ui.clear(new BorderLayout());
        bar.add(Ui.label("Your listings", Ui.BOLD, 28, Ui.INK), BorderLayout.WEST);
        bar.add(Ui.row(new Ui.Button("Add a product", Ui.Look.MAIN, () -> new AddItemScreen(vendor)), new Ui.Button("Add a bundle", Ui.Look.LIGHT, () -> new AddBundleScreen(vendor, null))), BorderLayout.EAST);

        Ui.Card card = new Ui.Card(new BorderLayout(0, 14), 28);
        card.add(bar, BorderLayout.NORTH);
        card.add(Ui.scroll(list, new Color(0xcf9a63)));
        add(money, BorderLayout.NORTH);
        add(card);
        store.notifyObservers(this);
    }

    private JPanel stat(String name, float amount, Font font, float size, Color color)
    {
        JPanel p = Ui.column();
        p.add(Box.createVerticalGlue());
        p.add(Ui.label(name, Ui.BOLD, 16, Ui.SOFT));
        p.add(Ui.label(Ui.money(amount), font, size, color));
        return p;
    }

    private JPanel listing(IItem item, SellerAccount vendor)
    {
        float cost = 0, price = Float.parseFloat(item.getSellPrice());
        if (item.isBundle())
            for (Item part : ((Bundle) item).getItemList())
                cost += Float.parseFloat(part.getInvoicePrice()) * part.getQuantity();
        else
            cost = Float.parseFloat(((Item) item).getInvoicePrice());

        Ui.Button edit = new Ui.Button("Edit", Ui.Look.LIGHT, () -> {
            if (item.isBundle())
                new AddBundleScreen(vendor, (Bundle) item);
            else
                new EditItemScreen(vendor, (Item) item);
        });
        edit.getAccessibleContext().setAccessibleName("Edit " + item.getName());
        Ui.Button[] delete = new Ui.Button[1];
        delete[0] = new Ui.Button("Delete", Ui.Look.LIGHT, () -> {
            if (!delete[0].getText().equals("Really delete?")) // Ask once before deleting
            {
                delete[0].setText("Really delete?");
                return;
            }
            store.removeListing(item);
            store.updateInventoryJson();
            new SellerDashboard(vendor);
            store.say("Deleted " + item.getName());
        });
        delete[0].addFocusListener(new java.awt.event.FocusAdapter()
        {
            @Override
            public void focusLost(java.awt.event.FocusEvent e)
            {
                delete[0].setText("Delete");
            }
        });
        String made = price < cost ? "loses " + Ui.money(cost - price) : "makes " + Ui.money(price - cost);
        return CartScreen.line(new Picture(item, 60), item.getName(), Ui.label(item.getQuantity() + " in stock  ·  " + Ui.money(price) + ", " + made + " each", Ui.REGULAR, 16, Ui.SOFT), Ui.row(edit, delete[0]));
    }
}
