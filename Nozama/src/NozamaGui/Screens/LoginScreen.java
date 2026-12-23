package NozamaGui.Screens;

import DataTypes.*;
import Model.*;
import NozamaGui.Picture;
import NozamaGui.Ui;

import javax.swing.*;
import java.awt.*;

/** Sign in, or use one of the two demo accounts. */
public class LoginScreen extends Ui.Screen
{
    private final Ui.Field username = new Ui.Field("Username", ""), password = new Ui.Field("Password", "", new JPasswordField());

    private final Ui.Button buyer = new Ui.Button("Shop as the buyer", Ui.Look.GOLD, () -> quickSignIn(true)),
            seller = new Ui.Button("Run the store", Ui.Look.GHOST, () -> quickSignIn(false));

    public LoginScreen()
    {
        JPanel intro = Ui.column();
        intro.add(Box.createVerticalGlue());
        intro.add(Ui.label("Nozama", Ui.WIDE, 84, Color.WHITE));
        intro.add(Ui.gap(8));
        JTextArea words = Ui.words("Shop as the buyer, or run the store as the seller.", 24, Color.WHITE);
        intro.add(words);
        intro.add(Ui.gap(26));
        intro.add(Ui.snug(Ui.row(buyer,
                seller)));
        intro.add(Box.createVerticalGlue());

        Ui.Button go = new Ui.Button("Sign in", Ui.Look.MAIN, this::trySignIn);
        username.box.addActionListener(e -> password.box.requestFocusInWindow());
        password.box.addActionListener(e -> trySignIn());

        Ui.Card card = new Ui.Card(null, 34);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.add(Ui.label("Sign in", Ui.BOLD, 30, Ui.INK));
        card.add(Ui.gap(18));
        card.add(username);
        card.add(password);
        card.add(Ui.gap(8));
        card.add(go);
        card.setPreferredSize(new Dimension(400, card.getPreferredSize().height));
        JPanel right = Ui.clear(new GridBagLayout());
        right.add(card);

        setBorder(BorderFactory.createEmptyBorder(0, 64, 60, 64));
        add(intro);
        add(right, BorderLayout.EAST);
        NozamaSystem.getInstance().notifyObservers(this);
    }

    /** Uses a demo account. The next screen can take a moment to draw, so the button answers first. */
    private void quickSignIn(boolean shopping)
    {
        Ui.Button pressed = shopping ? buyer : seller;
        pressed.setPreferredSize(pressed.getSize());
        pressed.setText("One moment…");
        buyer.setEnabled(false);
        seller.setEnabled(false);
        Timer soon = new Timer(60, e -> signIn(shopping ? "username" : "seller1", shopping ? "password" : "password1"));
        soon.setRepeats(false);
        soon.start();
    }

    private void trySignIn()
    {
        if (username.check(username.text().isEmpty() ? "Type your username" : null))
            signIn(username.text(), String.valueOf(((JPasswordField) password.box).getPassword()));
    }

    private void signIn(String name, String word)
    {
        NozamaSystem store = NozamaSystem.getInstance();
        User user = store.logIn(name, word);
        if (user == null || user.getAccount() == null)
        {
            password.check("That username and password don't match");
            buyer.setText("Shop as the buyer");
            seller.setText("Run the store");
            buyer.setEnabled(true);
            seller.setEnabled(true);
            return;
        }
        store.setCurrentUser(user);
        user.getAccount().OnLogIn();
    }
}
