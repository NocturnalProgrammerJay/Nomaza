package NozamaGui;

import DataTypes.Bundle;
import DataTypes.IItem;
import DataTypes.Item;

import javax.swing.JComponent;
import java.awt.*;
import java.awt.geom.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A product's picture, drawn in code so it stays sharp at any size.
 * The picture is chosen from the product's name. Anything it doesn't recognize gets a box.
 */
public class Picture extends JComponent
{
    /** Words to look for, the color, then the shapes on a 200 by 200 grid. C means the product's color. */
    private static final String[][] ART = {
            {"shirt|tee|hoodie|sweater|jersey", "e4572e", "f C|M70 38 34 56 18 92l26 12 10-16v76h92V88l10 16 26-12-16-36-36-18c-4 14-16 22-30 22S74 52 70 38z;f 0002|M54 88v76h20V74zM146 88v76h-14V74z;s fff9 5|M70 38c4 14 16 22 30 22s26-8 30-22"},
            {"headphone|earphone|headset|earbud", "4056a1", "s C 15|M42 122V98a58 58 0 0 1 116 0v24;s fff6 4|M52 84a50 50 0 0 1 36-34;f 2b2320|R26 108 36 60 17;f 2b2320|R138 108 36 60 17;f C|R50 112 17 52 8;f C|R133 112 17 52 8"},
            {"mug|cup|coffee|tea\\b", "2a9d8f", "s C 14|M134 84h12a22 22 0 0 1 0 46h-14;f C|M42 66h96v76a26 26 0 0 1-26 26H68a26 26 0 0 1-26-26z;f fff4|M54 80h10v62a14 14 0 0 0 4 12c-9-1-14-7-14-16z;f fff|E90 66 48 11;f 5a3521|E90 67 40 7;s 0002 5|M76 46c-7-8 7-12 0-22M100 46c-7-8 7-12 0-22"},
            {"backpack|bag|purse", "c98a16", "s 2b2320 9|M80 42V32a20 14 0 0 1 40 0v10;f 2b2320|R28 96 22 54 10;f 2b2320|R150 96 22 54 10;f C|M42 88a50 50 0 0 1 50-50h16a50 50 0 0 1 50 50v66a20 20 0 0 1-20 20H62a20 20 0 0 1-20-20z;f 0002|R58 108 84 54 13;s fff9 5|M66 122h68M70 78h60;f fff|R92 117 16 17 5"},
            {"lamp|light", "d1495b", "f ffe08a99|M74 88l-46 78h112l-22-94z;s 2b2320 9|M148 164 164 98 116 54;f C|E164 98 9 9;f C|M120 34a10 10 0 0 0-14 2L68 84c-3 4 0 8 5 7l49-18c12-5 14-29-2-39z;f 2b2320|R112 160 68 13 6"},
            {"plant|flower|tree|cactus", "4f8a3c", "f C|M98 122C42 116 34 74 38 48c34 4 58 24 60 74zM102 118c-4-48 22-74 62-76 2 40-18 72-62 76z;f C|M100 118c-20-30-18-66 2-92 20 26 20 62-2 92z;s fff6 3|M100 116V56M94 112C84 86 68 70 52 62M106 110c8-24 24-40 42-52;f c96f45|M58 116h84l-10 50a10 10 0 0 1-10 8H78a10 10 0 0 1-10-8z;f e08a5d|R52 112 96 16 6"},
            {"notebook|book|journal|diary", "7b5ea7", "f fff|R54 32 104 142 10;f C|R44 28 104 142 10;f 0002|M54 28h12v142H54a10 10 0 0 1-10-10V38a10 10 0 0 1 10-10z;f fff|R82 56 50 30 5;s C 4|M90 67h34M90 76h20;f ffc83d|M116 170h12v18l-6-5-6 5z"},
            {"camera|webcam", "3d5a80", "f 2b2320|M70 52h46l8 16H62z;f C|R24 64 152 98 17;f 0002|M24 90h152v44H24z;f 2b2320|E100 112 37 37;f 59728f|E100 112 26 26;f 1b2430|E100 112 15 15;f fffc|E91 103 6 6;f fff|R138 73 26 12 4;f ff6b57|E42 78 6 6"},
            {"", "c07a3a", "f C|M34 72 100 44l66 28v74l-66 30-66-30z;f 0002|M100 102l66-30v74l-66 30z;f fff5|M34 72l66 30 66-30-66-28z;f fff9|M62 60l66 29v24l-14 6V96L49 66z"},
    };

    private static class Layer
    {
        Shape shape;
        Color color;
        boolean own;
    }

    private static final List<List<Layer>> DRAWINGS = new ArrayList<>();

    static
    {
        for (String[] art : ART)
        {
            List<Layer> layers = new ArrayList<>();
            for (String part : art[2].split(";"))
            {
                String[] half = part.split("\\|"), how = half[0].split(" ");
                Layer l = new Layer();
                l.own = how[1].equals("C");
                l.color = l.own ? color(art[1]) : color(how[1]);
                l.shape = shape(half[1]);
                if (how[0].equals("s"))
                    l.shape = new BasicStroke(Float.parseFloat(how[2]), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND).createStrokedShape(l.shape);
                layers.add(l);
            }
            DRAWINGS.add(layers);
        }
    }

    private final int size;
    private List<Integer> kinds = new ArrayList<>();

    public Picture(IItem item, int size)
    {
        this.size = size;
        setAlignmentX(0);
        if (item != null)
            show(item);
    }

    public void show(IItem item)
    {
        List<Integer> found = new ArrayList<>();
        if (item.isBundle())
        {
            for (Item part : ((Bundle) item).getItemList())
                if (found.size() < 4)
                    found.add(kind(part.getName()));
        }
        if (found.isEmpty())
            found.add(kind(item.getName()));
        kinds = found;
        repaint();
    }

    public void show(String name)
    {
        kinds = new ArrayList<>(List.of(kind(name)));
        repaint();
    }

    static int kind(String name)
    {
        for (int i = 0; i < ART.length - 1; i++)
            if (Pattern.compile("(?i)(?:" + ART[i][0] + ")").matcher(name).find())
                return i;
        return ART.length - 1;
    }

    @Override
    public Dimension getPreferredSize()
    {
        return new Dimension(size, size);
    }

    @Override
    public Dimension getMaximumSize()
    {
        return new Dimension(size, size);
    }

    @Override
    protected void paintComponent(Graphics g)
    {
        if (kinds.isEmpty())
            return;
        Graphics2D g2 = Ui.smooth(g);
        int w = getWidth(), h = getHeight();
        Color c = color(ART[kinds.get(0)][1]);
        g2.setPaint(new RadialGradientPaint(w / 2f, h * .38f, Math.max(w, h) * .75f, new float[]{0, 1}, new Color[]{Color.WHITE, mix(c, new Color(0xfff6e8), .26f)}));
        float round = Math.min(40, Math.min(w, h) * .34f);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, round, round));
        double box = Math.min(w, h) * .82;
        double left = (w - box) / 2, top = (h - box) / 2;
        int n = kinds.size();
        if (n == 1)
            draw(g2, kinds.get(0), left, top, box);
        else
            for (int i = 0; i < n; i++)
            {
                double half = box / 2;
                double x = n == 2 ? i * half : n == 3 && i == 0 ? half / 2 : (n == 3 ? i - 1 : i % 2) * half;
                double y = n == 2 ? half / 2 : n == 3 ? (i == 0 ? 0 : half) : i / 2 * half;
                draw(g2, kinds.get(i), left + x, top + y, half);
            }
        g2.dispose();
    }

    private static void draw(Graphics2D g, int kind, double x, double y, double size)
    {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.translate(x, y);
        g2.scale(size / 200, size / 200);
        for (Layer l : DRAWINGS.get(kind))
        {
            g2.setColor(l.color);
            g2.fill(l.shape);
        }
        g2.dispose();
    }

    private static Color mix(Color a, Color b, float share)
    {
        return new Color((int) (a.getRed() * share + b.getRed() * (1 - share)), (int) (a.getGreen() * share + b.getGreen() * (1 - share)), (int) (a.getBlue() * share + b.getBlue() * (1 - share)));
    }

    private static Color color(String hex)
    {
        if (hex.length() < 6)
            hex = hex.replaceAll("(.)", "$1$1");
        int rgb = Integer.parseInt(hex.substring(0, 6), 16), alpha = hex.length() > 6 ? Integer.parseInt(hex.substring(6), 16) : 255;
        return new Color(rgb >> 16, rgb >> 8 & 255, rgb & 255, alpha);
    }

    /** Reads an outline: R is a rounded box, E is an oval, and the rest is SVG path notation. */
    private static Shape shape(String text)
    {
        Matcher m = Pattern.compile("[A-Za-z]|-?\\d*\\.?\\d+").matcher(text);
        List<String> t = new ArrayList<>();
        while (m.find())
            t.add(m.group());
        double[] n = new double[7];
        char op = t.get(0).charAt(0);
        if (op == 'R' || op == 'E')
        {
            for (int i = 1; i < t.size(); i++)
                n[i - 1] = Double.parseDouble(t.get(i));
            return op == 'R' ? new RoundRectangle2D.Double(n[0], n[1], n[2], n[3], n[4] * 2, n[4] * 2) : new Ellipse2D.Double(n[0] - n[2], n[1] - n[3], n[2] * 2, n[3] * 2);
        }
        Path2D p = new Path2D.Double();
        double x = 0, y = 0, cx = 0, cy = 0, sx = 0, sy = 0;
        for (int i = 0; i < t.size(); )
        {
            if (Character.isLetter(t.get(i).charAt(0)))
                op = t.get(i++).charAt(0);
            char big = Character.toUpperCase(op);
            if (big == 'Z')
            {
                p.closePath();
                x = sx;
                y = sy;
                continue;
            }
            int count = "HV".indexOf(big) >= 0 ? 1 : big == 'C' ? 6 : big == 'S' ? 4 : big == 'A' ? 7 : 2;
            for (int k = 0; k < count; k++)
                n[k] = Double.parseDouble(t.get(i++));
            boolean near = op != big; // Small letters count from the last point
            if (near)
            {
                if (big == 'H')
                    n[0] += x;
                else if (big == 'V')
                    n[0] += y;
                else
                    for (int k = big == 'A' ? 5 : 0; k < count; k++)
                        n[k] += (k - (big == 'A' ? 5 : 0)) % 2 == 0 ? x : y;
            }
            double nx = big == 'H' ? n[0] : big == 'V' ? x : n[count - 2], ny = big == 'V' ? n[0] : big == 'H' ? y : n[count - 1];
            if (big == 'M')
            {
                p.moveTo(nx, ny);
                sx = nx;
                sy = ny;
                op = near ? 'l' : 'L'; // More points after a move are lines
            }
            else if (big == 'C')
            {
                p.curveTo(n[0], n[1], n[2], n[3], nx, ny);
                cx = n[2];
                cy = n[3];
            }
            else if (big == 'S')
            {
                p.curveTo(2 * x - cx, 2 * y - cy, n[0], n[1], nx, ny);
                cx = n[0];
                cy = n[1];
            }
            else if (big == 'A')
                p.append(arc(x, y, n[0], n[1], n[3] != 0, n[4] != 0, nx, ny), true);
            else
                p.lineTo(nx, ny);
            x = nx;
            y = ny;
        }
        return p;
    }

    private static Arc2D arc(double x, double y, double rx, double ry, boolean large, boolean sweep, double nx, double ny)
    {
        double dx = (x - nx) / 2, dy = (y - ny) / 2, size = dx * dx / (rx * rx) + dy * dy / (ry * ry);
        if (size > 1)
        {
            rx *= Math.sqrt(size);
            ry *= Math.sqrt(size);
        }
        double a = rx * rx * dy * dy + ry * ry * dx * dx;
        double k = (large == sweep ? -1 : 1) * Math.sqrt(Math.max(0, (rx * rx * ry * ry - a) / a));
        double mx = k * rx * dy / ry, my = -k * ry * dx / rx, cx = mx + (x + nx) / 2, cy = my + (y + ny) / 2;
        double from = Math.toDegrees(Math.atan2((dy - my) / ry, (dx - mx) / rx)), turn = Math.toDegrees(Math.atan2((-dy - my) / ry, (-dx - mx) / rx)) - from;
        if (sweep && turn < 0)
            turn += 360;
        if (!sweep && turn > 0)
            turn -= 360;
        return new Arc2D.Double(cx - rx, cy - ry, rx * 2, ry * 2, -from, -turn, Arc2D.OPEN);
    }
}
