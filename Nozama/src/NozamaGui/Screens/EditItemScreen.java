package NozamaGui.Screens;

import DataTypes.*;
import Model.*;
import NozamaGui.Picture;
import NozamaGui.Ui;

import javax.swing.*;
import java.awt.*;

/** Change a product that's already on sale. */
public class EditItemScreen extends ItemForm
{
    private final Item item;

    public EditItemScreen(SellerAccount vendor, Item item)
    {
        super("Edit " + item.getName(), "Save changes", vendor, item);
        this.item = item;
    }

    @Override
    void save(String name, String cost, String price, String about, String stock)
    {
        item.setName(name);
        item.setInvoicePrice(cost);
        item.setSellPrice(price);
        item.setDescription(about);
        item.setQuantity(stock);
        store.getCart().setQuantity(item, store.getCart().quantityOf(item)); // The cart can't hold more than the new stock
    }
}
