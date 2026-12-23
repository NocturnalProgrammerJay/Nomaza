package NozamaGui.Screens;

import DataTypes.*;
import Model.*;
import NozamaGui.Picture;
import NozamaGui.Ui;

import javax.swing.*;
import java.awt.*;

/** One last look at the order, then a thank you. */
public class CheckoutScreen extends Ui.Screen
{
    private final NozamaSystem store = NozamaSystem.getInstance();
    private final Ui.Card card = new Ui.Card(new BorderLayout(0, 18), 34);

    public CheckoutScreen()
    {
        Cart cart = store.getCart();
        JPanel list = Ui.column();
        for (IItem item : cart.getCart())
            list.add(CartScreen.line(new Picture(item, 56), item.getName(), Ui.label(cart.quantityOf(item) + " × " + Ui.money(Float.parseFloat(item.getSellPrice())), Ui.REGULAR, 16, Ui.SOFT),
                    Ui.label(Ui.money(Float.parseFloat(item.getSellPrice()) * cart.quantityOf(item)), Ui.BOLD, 18, Ui.INK)));

        JPanel bottom = Ui.column();
        float saved = cart.getTotal() - cart.getDiscountedTotal();
        if (saved > .004)
            bottom.add(CartScreen.sum("Coupons", "-" + Ui.money(saved), 17));
        bottom.add(CartScreen.sum("Total", Ui.money(cart.getDiscountedTotal()), 28));
        bottom.add(Ui.gap(16));
        bottom.add(Ui.snug(Ui.row(new Ui.Button("Place order", Ui.Look.MAIN, this::placeOrder), new Ui.Button("Back to cart", Ui.Look.LIGHT, CartScreen::new))));

        card.add(Ui.label("Check your order", Ui.BOLD, 30, Ui.INK), BorderLayout.NORTH);
        card.add(Ui.scroll(list, new Color(0xcf9a63)));
        card.add(bottom, BorderLayout.SOUTH);
        setBorder(BorderFactory.createEmptyBorder(10, 200, 32, 200));
        add(card);
        store.notifyObservers(this);
    }

    private void placeOrder()
    {
        String paid = Ui.money(store.getCart().getDiscountedTotal());
        store.checkout();
        store.updateInventoryJson();
        store.updateProfitsJSON();

        JPanel thanks = Ui.column();
        thanks.add(Box.createVerticalGlue());
        thanks.add(Ui.label("Thank you for", Ui.WIDE, 44, Ui.INK));
        thanks.add(Ui.label("shopping at Nozama!", Ui.WIDE, 44, Ui.INK));
        thanks.add(Ui.gap(12));
        thanks.add(Ui.label("You paid " + paid + ".", Ui.REGULAR, 20, Ui.INK));
        thanks.add(Ui.gap(24));
        thanks.add(Ui.snug(Ui.row(new Ui.Button("Keep shopping", Ui.Look.MAIN, CustomerDashboard::new))));
        thanks.add(Box.createVerticalGlue());
        card.removeAll();
        card.add(thanks);
        card.revalidate();
        store.notifyObservers(this);
    }
}
