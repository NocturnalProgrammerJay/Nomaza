package NozamaGui;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.io.InputStream;
import java.util.Locale;
import java.util.function.IntConsumer;

/**
 * The store's colors, lettering and controls. Every screen is built from these.
 */
public final class Ui
{
    public static final Color DARK = new Color(0x170a02), PAPER = new Color(0xfffaf2), INK = new Color(0x2d1606),
            SOFT = new Color(0x6f4e37), LINE = new Color(0xf2dcc0), MAIN = new Color(0xb34700), DEEP = new Color(0x7f3000),
            TINT = new Color(0xfff0dc), GOLD = new Color(0xffc247), WRONG = new Color(0xb3261e), RING = new Color(0xffb300);
    public static final Font REGULAR = font("Regular"), BOLD = font("Bold"), WIDE = font("Wide");

    private Ui() {}

    private static Font font(String name)
    {
        try (InputStream in = Ui.class.getResourceAsStream("/fonts/Archivo-" + name + ".ttf"))
        {
            return Font.createFont(Font.TRUETYPE_FONT, in);
        }
        catch (Exception e)
        {
            return new Font(Font.SANS_SERIF, name.equals("Regular") ? Font.PLAIN : Font.BOLD, 16);
        }
    }

    public static String money(double amount)
    {
        return (amount < -0.004 ? "-" : "") + String.format(Locale.US, "$%,.2f", Math.abs(amount));
    }

    public static Graphics2D smooth(Graphics g)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        return g2;
    }

    /* Text */

    public static JLabel label(String text, Font font, float size, Color color)
    {
        JLabel l = new JLabel(text)
        {
            @Override
            protected void paintComponent(Graphics g)
            {
                Graphics2D g2 = smooth(g);
                super.paintComponent(g2);
                g2.dispose();
            }
        };
        l.putClientProperty("html.disable", true); // Product names are always shown as plain text
        l.setFont(font.deriveFont(size));
        l.setForeground(color);
        l.setAlignmentX(0);
        return l;
    }

    /** Text that wraps onto as many lines as it needs. */
    public static JTextArea words(String text, float size, Color color)
    {
        JTextArea t = new JTextArea(text)
        {
            @Override
            protected void paintComponent(Graphics g)
            {
                Graphics2D g2 = smooth(g);
                super.paintComponent(g2);
                g2.dispose();
            }

            @Override
            public Dimension getMaximumSize()
            {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        t.setFont(REGULAR.deriveFont(size));
        t.setForeground(color);
        t.setLineWrap(true);
        t.setWrapStyleWord(true);
        t.setEditable(false);
        t.setFocusable(false);
        t.setOpaque(false);
        t.setBorder(null);
        t.setAlignmentX(0);
        return t;
    }

    /* Containers */

    public static JPanel clear(LayoutManager layout)
    {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        p.setAlignmentX(0);
        return p;
    }

    public static JPanel column()
    {
        JPanel p = clear(null);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    public static JPanel row(Component... parts)
    {
        JPanel p = clear(new FlowLayout(FlowLayout.LEFT, 0, 0));
        for (int i = 0; i < parts.length; i++)
        {
            if (i > 0)
                p.add(Box.createHorizontalStrut(10));
            p.add(parts[i]);
        }
        return p;
    }

    public static Component gap(int height)
    {
        return Box.createRigidArea(new Dimension(1, height));
    }

    /** Stops a BoxLayout from stretching something taller than it needs. */
    public static <T extends JComponent> T snug(T c)
    {
        c.setMaximumSize(new Dimension(Integer.MAX_VALUE, c.getPreferredSize().height));
        c.setAlignmentX(0);
        return c;
    }

    /** A screen that wants to know when it has been shown, usually to place the cursor. */
    public static class Screen extends JPanel
    {
        public Screen()
        {
            super(new BorderLayout(20, 20));
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(10, 32, 32, 32));
        }

        public void shown() {}
    }

    public static class Card extends JPanel
    {
        public Card(LayoutManager layout, int padding)
        {
            super(layout);
            setOpaque(false);
            setAlignmentX(0);
            setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            Graphics2D g2 = smooth(g);
            g2.setColor(PAPER);
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 48, 48));
            g2.dispose();
        }
    }

    /** The dark background with two soft bands of orange. */
    public static class Backdrop extends JPanel
    {
        private Image picture;

        public Backdrop()
        {
            super(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            int w = getWidth(), h = getHeight();
            if (picture == null || picture.getWidth(null) != w || picture.getHeight(null) != h)
            {
                picture = createImage(w, h);
                if (picture == null)
                    return;
                Graphics2D g2 = smooth(picture.getGraphics());
                g2.setPaint(new LinearGradientPaint(0, 0, w, h, new float[]{0, .2f, .42f, .6f, .82f, 1},
                        new Color[]{new Color(0x7a3508), new Color(0xb9580f), DARK, new Color(0x2a1204), new Color(0x8a3d10), new Color(0x4a1c1c)}));
                g2.fillRect(0, 0, w, h);
                g2.dispose();
            }
            g.drawImage(picture, 0, 0, null);
        }
    }

    /** A grid that fits as many columns as there is room for. */
    public static class Grid implements LayoutManager
    {
        private final int min, gap;

        public Grid(int min, int gap)
        {
            this.min = min;
            this.gap = gap;
        }

        private int columns(int width)
        {
            return Math.max(1, (width + gap) / (min + gap));
        }

        private int tallest(Container parent)
        {
            int tall = 0;
            for (Component c : parent.getComponents())
                tall = Math.max(tall, c.getPreferredSize().height);
            return tall;
        }

        @Override
        public Dimension preferredLayoutSize(Container parent)
        {
            int width = parent.getWidth() > 0 ? parent.getWidth() : 700, count = parent.getComponentCount(), columns = columns(width);
            int rows = (count + columns - 1) / columns;
            return new Dimension(min, Math.max(0, rows * (tallest(parent) + gap) - gap));
        }

        @Override
        public Dimension minimumLayoutSize(Container parent)
        {
            return new Dimension(min, 0);
        }

        @Override
        public void layoutContainer(Container parent)
        {
            int columns = columns(parent.getWidth()), width = (parent.getWidth() - gap * (columns - 1)) / columns, height = tallest(parent);
            for (int i = 0; i < parent.getComponentCount(); i++)
                parent.getComponent(i).setBounds(i % columns * (width + gap), i / columns * (height + gap), width, height);
        }

        @Override
        public void addLayoutComponent(String name, Component c) {}

        @Override
        public void removeLayoutComponent(Component c) {}
    }

    private static class Tall extends JPanel implements Scrollable
    {
        Tall(JComponent inside)
        {
            super(new BorderLayout());
            setOpaque(false);
            add(inside, BorderLayout.NORTH);
            // The grid's height depends on its width, so measure again when the width changes
            addComponentListener(new ComponentAdapter()
            {
                @Override
                public void componentResized(ComponentEvent e)
                {
                    inside.revalidate();
                }
            });
        }

        @Override
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }

        @Override
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 28; }

        @Override
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return r.height - 40; }

        @Override
        public boolean getScrollableTracksViewportWidth() { return true; }

        @Override
        public boolean getScrollableTracksViewportHeight() { return false; }
    }

    /** Lets something scroll up and down, with a slim bar. */
    public static JScrollPane scroll(JComponent inside, Color bar)
    {
        JScrollPane s = new JScrollPane(new Tall(inside), JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        s.setBorder(null);
        s.setOpaque(false);
        s.getViewport().setOpaque(false);
        s.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        JScrollBar v = s.getVerticalScrollBar();
        v.setOpaque(false);
        v.setPreferredSize(new Dimension(16, 0));
        v.setUI(new BasicScrollBarUI()
        {
            @Override
            protected JButton createDecreaseButton(int o) { return none(); }

            @Override
            protected JButton createIncreaseButton(int o) { return none(); }

            private JButton none()
            {
                JButton b = new JButton();
                b.setPreferredSize(new Dimension());
                return b;
            }

            @Override
            protected void paintTrack(Graphics g, JComponent c, Rectangle r) {}

            @Override
            protected void paintThumb(Graphics g, JComponent c, Rectangle r)
            {
                Graphics2D g2 = smooth(g);
                g2.setColor(bar);
                g2.fillRoundRect(r.x + 7, r.y + 2, 8, r.height - 4, 8, 8);
                g2.dispose();
            }
        });
        return s;
    }

    /* Controls */

    public enum Look { MAIN, LIGHT, GOLD, GHOST }

    public static class Button extends JButton
    {
        private final Look look;

        public Button(String text, Look look, Runnable action)
        {
            super(text);
            this.look = look;
            setUI(new BasicButtonUI());
            putClientProperty("html.disable", true);
            setFont(BOLD.deriveFont(16f));
            setForeground(look == Look.GOLD ? INK : look == Look.LIGHT ? Ui.MAIN : Color.WHITE);
            setBorder(BorderFactory.createEmptyBorder(11, 22, 11, 22));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setAlignmentX(0);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> action.run());
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            Graphics2D g2 = smooth(g);
            boolean over = getModel().isRollover() && isEnabled();
            RoundRectangle2D shape = new RoundRectangle2D.Float(2, 2, getWidth() - 4, getHeight() - 4, getHeight(), getHeight());
            if (!isEnabled())
                g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, .45f));
            if (look == Look.MAIN)
                g2.setColor(over ? DEEP : Ui.MAIN);
            else if (look == Look.GOLD)
                g2.setColor(over ? new Color(0xffd680) : Ui.GOLD);
            else if (look == Look.LIGHT)
                g2.setColor(over ? TINT : Color.WHITE);
            else
                g2.setColor(new Color(0, 0, 0, over ? 150 : 90));
            g2.fill(shape);
            if (look == Look.LIGHT || look == Look.GHOST)
            {
                g2.setColor(look == Look.LIGHT ? Ui.MAIN : new Color(255, 255, 255, 130));
                g2.setStroke(new BasicStroke(2));
                g2.draw(shape);
            }
            if (isFocusOwner())
                ring(g2, shape);
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    static void ring(Graphics2D g2, Shape shape)
    {
        g2.setColor(RING);
        g2.setStroke(new BasicStroke(4));
        g2.draw(shape);
    }

    /** Minus, a number, plus. */
    public static class Stepper extends JPanel
    {
        private final JLabel number = label("", BOLD, 17, INK);
        private final JButton less, more;
        private final IntConsumer changed;
        private int value, min, max;

        public Stepper(String name, int value, int min, int max, IntConsumer changed)
        {
            super(new BorderLayout());
            this.changed = changed;
            setOpaque(false);
            setAlignmentX(0);
            less = sign("One less " + name, -1);
            more = sign("One more " + name, 1);
            number.setHorizontalAlignment(SwingConstants.CENTER);
            number.setPreferredSize(new Dimension(34, 44));
            add(less, BorderLayout.WEST);
            add(number);
            add(more, BorderLayout.EAST);
            setMaximumSize(getPreferredSize());
            set(value, min, max);
        }

        public void set(int value, int min, int max)
        {
            this.min = min;
            this.max = max;
            this.value = Math.max(min, Math.min(value, max));
            number.setText(String.valueOf(this.value));
            less.setEnabled(this.value > min);
            more.setEnabled(this.value < max);
        }

        public int get()
        {
            return value;
        }

        private JButton sign(String name, int way)
        {
            JButton b = new JButton()
            {
                @Override
                protected void paintComponent(Graphics g)
                {
                    Graphics2D g2 = smooth(g);
                    if (getModel().isRollover() && isEnabled())
                    {
                        g2.setColor(Color.WHITE);
                        g2.fillOval(3, 3, getWidth() - 6, getHeight() - 6);
                    }
                    if (isFocusOwner())
                        ring(g2, new RoundRectangle2D.Float(3, 3, getWidth() - 6, getHeight() - 6, 44, 44));
                    g2.setColor(isEnabled() ? Ui.MAIN : new Color(0xd9b48f));
                    g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    int x = getWidth() / 2, y = getHeight() / 2;
                    g2.drawLine(x - 6, y, x + 6, y);
                    if (way > 0)
                        g2.drawLine(x, y - 6, x, y + 6);
                    g2.dispose();
                }
            };
            b.setUI(new BasicButtonUI());
            b.setPreferredSize(new Dimension(44, 44));
            b.setBorder(null);
            b.setContentAreaFilled(false);
            b.setOpaque(false);
            b.setRolloverEnabled(true);
            b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            b.getAccessibleContext().setAccessibleName(name);
            b.addActionListener(e -> {
                set(value + way, min, max);
                changed.accept(value);
            });
            return b;
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            Graphics2D g2 = smooth(g);
            g2.setColor(TINT);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
        }
    }

    /** A ticket that can be switched on and off, for coupons. */
    public static class Ticket extends JToggleButton
    {
        public Ticket(String text, boolean on, java.util.function.Consumer<Boolean> changed)
        {
            super(text, on);
            setUI(new javax.swing.plaf.basic.BasicToggleButtonUI());
            setFont(BOLD.deriveFont(16f));
            setForeground(INK);
            setBorder(BorderFactory.createEmptyBorder(13, 46, 13, 20));
            setContentAreaFilled(false);
            setFocusPainted(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addActionListener(e -> changed.accept(isSelected()));
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            Graphics2D g2 = smooth(g);
            RoundRectangle2D shape = new RoundRectangle2D.Float(2, 2, getWidth() - 4, getHeight() - 4, 28, 28);
            if (isSelected())
            {
                g2.setColor(GOLD);
                g2.fill(shape);
            }
            else
            {
                g2.setColor(new Color(0xcf9a63));
                g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{6, 5}, 0));
                g2.draw(shape);
            }
            int y = getHeight() / 2 - 9;
            g2.setStroke(new BasicStroke(2.4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(INK);
            g2.drawRoundRect(17, y, 18, 18, 6, 6);
            if (isSelected())
            {
                Path2D tick = new Path2D.Float();
                tick.moveTo(21, y + 9);
                tick.lineTo(25, y + 13);
                tick.lineTo(31, y + 5);
                g2.draw(tick);
            }
            if (isFocusOwner())
                ring(g2, shape);
            super.paintComponent(g2);
            g2.dispose();
        }
    }

    /** A labelled box to type in, with room for a message when something is wrong. */
    public static class Field extends JPanel
    {
        public final JTextField box;
        private final JLabel wrong = label(" ", BOLD, 14, WRONG);
        private boolean bad;

        public Field(String name, String value, JTextField box)
        {
            this.box = box;
            setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
            setOpaque(false);
            setAlignmentX(0);
            JLabel title = label(name, BOLD, 16, INK);
            title.setLabelFor(box);
            box.setText(value);
            box.setFont(REGULAR.deriveFont(17f));
            box.setForeground(INK);
            box.setCaretColor(INK);
            box.setSelectionColor(GOLD);
            box.setSelectedTextColor(INK);
            box.setOpaque(false);
            box.setAlignmentX(0);
            box.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
            box.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
            box.addFocusListener(new FocusAdapter()
            {
                @Override
                public void focusGained(FocusEvent e) { Field.this.repaint(); }

                @Override
                public void focusLost(FocusEvent e) { Field.this.repaint(); }
            });
            onChange(() -> {
                if (bad)
                    check(null);
            });
            add(title);
            add(gap(6));
            add(box);
            add(gap(2));
            add(wrong);
        }

        public Field(String name, String value)
        {
            this(name, value, new JTextField());
        }

        public String text()
        {
            return box.getText().trim();
        }

        /** Shows what's wrong, or clears the message when given null. Returns true when it's fine. */
        public boolean check(String problem)
        {
            bad = problem != null;
            wrong.setText(bad ? problem : " ");
            repaint();
            return !bad;
        }

        public Field onChange(Runnable action)
        {
            box.getDocument().addDocumentListener(new DocumentListener()
            {
                @Override
                public void insertUpdate(DocumentEvent e) { action.run(); }

                @Override
                public void removeUpdate(DocumentEvent e) { action.run(); }

                @Override
                public void changedUpdate(DocumentEvent e) { action.run(); }
            });
            return this;
        }

        @Override
        protected void paintComponent(Graphics g)
        {
            Graphics2D g2 = smooth(g);
            Rectangle r = box.getBounds();
            RoundRectangle2D shape = new RoundRectangle2D.Float(r.x + 1.5f, r.y + 1.5f, r.width - 3, r.height - 3, 28, 28);
            g2.setColor(Color.WHITE);
            g2.fill(shape);
            g2.setColor(bad ? WRONG : box.isFocusOwner() ? Ui.MAIN : LINE);
            g2.setStroke(new BasicStroke(box.isFocusOwner() ? 3 : 2));
            g2.draw(shape);
            g2.dispose();
        }
    }
}
