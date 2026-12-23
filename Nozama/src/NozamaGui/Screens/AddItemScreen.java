package NozamaGui.Screens;

import DataTypes.*;
import Model.*;
import NozamaGui.Picture;
import NozamaGui.Ui;

import javax.swing.*;
import java.awt.*;

/** Put a new product on sale. */
public class AddItemScreen extends ItemForm
{
    private final SellerAccount vendor;

    public AddItemScreen(SellerAccount vendor)
    {
        super("Add a product", "Put it on sale", vendor, null);
        this.vendor = vendor;
    }

    @Override
    void save(String name, String cost, String price, String about, String stock)
    {
        store.getInventory().add(0, new Item(store.getNextID(), name, cost, price, about, stock, vendor.getUserName()));
    }
}
