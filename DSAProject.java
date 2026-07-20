import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import java.util.List;
import java.text.SimpleDateFormat;

public class DSAProject {

    // ─── Data ───────────────────────────────────────────────────────────────────
    private static Map<String, Integer> cart = new LinkedHashMap<>();
    private static final int STACK_LIMIT = 4;
    private static final Map<String, Integer> prices = new HashMap<>();
    private static final Queue<String> libraryQueue = new LinkedList<>();
    private static boolean showShortestPath = false;

    // ─── Theme Colors ────────────────────────────────────────────────────────────
    private static final Color BG = new Color(13, 15, 20);
    private static final Color PANEL = new Color(20, 23, 32);
    private static final Color CARD = new Color(28, 32, 48);
    private static final Color BORDER = new Color(42, 47, 63);
    private static final Color ACCENT = new Color(108, 99, 255);
    private static final Color GREEN = new Color(0, 229, 160);
    private static final Color AMBER = new Color(255, 181, 71);
    private static final Color RED_COL = new Color(255, 83, 112);
    private static final Color TEXT = new Color(232, 234, 240);
    private static final Color MUTED = new Color(122, 128, 153);

    private static final Font TITLE_FONT = new Font("SansSerif", Font.BOLD, 14);
    private static final Font BODY_FONT = new Font("SansSerif", Font.PLAIN, 13);
    private static final Font MONO_FONT = new Font("Monospaced", Font.PLAIN, 12);
    private static final Font SMALL_FONT = new Font("SansSerif", Font.PLAIN, 11);

    static {
        prices.put("Vanilla", 150);
        prices.put("Chocolate", 200);
        prices.put("Strawberry", 250);
        prices.put("Pen", 10);
        prices.put("Pencil", 5);
        prices.put("Marker", 15);
        prices.put("Geometry Box", 3);
        prices.put("Book", 20);
        prices.put("Copy", 12);
        prices.put("Scale", 8);

        libraryQueue.add("C++");
        libraryQueue.add("History");
        libraryQueue.add("Novel");
        libraryQueue.add("Physics");
    }

    // ─── Main ────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            JFrame frame = new JFrame("DSA Project Dashboard");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            frame.setSize(820, 120);
            frame.setLocationRelativeTo(null);
            frame.getContentPane().setBackground(BG);

            JPanel header = makeHeader();
            JPanel nav = makeNav(frame);

            frame.setLayout(new BorderLayout(0, 0));
            frame.add(header, BorderLayout.NORTH);
            frame.add(nav, BorderLayout.CENTER);
            frame.pack();
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }

    // ─── Header ──────────────────────────────────────────────────────────────────
    private static JPanel makeHeader() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 14));
        p.setBackground(PANEL);
        p.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));

        JLabel logo = new JLabel("DSA");
        logo.setFont(new Font("Monospaced", Font.BOLD, 13));
        logo.setForeground(Color.WHITE);
        logo.setOpaque(true);
        logo.setBackground(ACCENT);
        logo.setBorder(new EmptyBorder(6, 10, 6, 10));

        JPanel logoWrap = new JPanel();
        logoWrap.setBackground(PANEL);
        logoWrap.add(logo);

        JLabel title = new JLabel("DSA Project Dashboard");
        title.setFont(new Font("SansSerif", Font.BOLD, 18));
        title.setForeground(TEXT);

        JLabel sub = new JLabel("  Data Structures & Algorithms — Interactive");
        sub.setFont(MONO_FONT);
        sub.setForeground(MUTED);

        p.add(logoWrap);
        p.add(title);
        p.add(sub);
        return p;
    }

    // ─── Nav Panel ───────────────────────────────────────────────────────────────
    private static JPanel makeNav(JFrame frame) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 20));
        p.setBackground(BG);

        String[] labels = { "Show Graph", "Shortest Path", "Binary Tree", "Cart / Stack", "Checkout", "Library Queue",
                "Issue Book", "Ice Cream Shop" };
        Color[] colors = { ACCENT, GREEN, AMBER, ACCENT, GREEN, AMBER, ACCENT, RED_COL };
        Runnable[] actions = {
                () -> showGraph(false),
                () -> showGraph(true),
                () -> showBinaryTree(),
                () -> showCart(),
                () -> checkout(),
                () -> showLibrary(),
                () -> issueBook(),
                () -> generateBill()
        };

        for (int i = 0; i < labels.length; i++) {
            final int idx = i;
            JButton btn = makeButton(labels[i], colors[i]);
            btn.addActionListener(e -> actions[idx].run());
            p.add(btn);
        }
        return p;
    }

    // ─── Button Factory ──────────────────────────────────────────────────────────
    private static JButton makeButton(String text, Color accent) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed()) {
                    g2.setColor(accent);
                } else if (getModel().isRollover()) {
                    g2.setColor(accent.darker());
                } else {
                    g2.setColor(CARD);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(accent);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(BODY_FONT);
        btn.setForeground(TEXT);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(9, 18, 9, 18));
        return btn;
    }

    // ─── Styled Dialog Frame
    // ──────────────────────────────────────────────────────
    private static JFrame makeDialog(String title, int w, int h) {
        JFrame f = new JFrame(title);
        f.setSize(w, h);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.setLocationRelativeTo(null);
        f.getContentPane().setBackground(BG);
        return f;
    }

    private static JPanel sectionPanel(String title) {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG);
        outer.setBorder(new EmptyBorder(16, 16, 16, 16));

        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(PANEL);
        card.setBorder(BorderFactory.createLineBorder(BORDER, 1));

        JPanel hdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        hdr.setBackground(PANEL);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        JLabel lbl = new JLabel(title);
        lbl.setFont(TITLE_FONT);
        lbl.setForeground(TEXT);
        hdr.add(lbl);

        card.add(hdr, BorderLayout.NORTH);
        outer.add(card, BorderLayout.CENTER);
        return outer;
    }

    // ─── Graph ───────────────────────────────────────────────────────────────────
    private static void showGraph(boolean highlight) {
        JFrame f = makeDialog(highlight ? "Shortest Path — Dijkstra's Algorithm" : "Graph Visualization", 680, 580);
        f.setLayout(new BorderLayout());

        String[] nodeNames = { "House", "F1: House", "F2: House", "Stationary", "Ice Cream", "Library" };
        Color[] nodeColors = { ACCENT, RED_COL, GREEN, AMBER, ACCENT, RED_COL };
        int[][] edges = {
                { 0, 4, 3 }, { 4, 0, 6 }, { 4, 3, 3 }, { 3, 5, 2 }, { 0, 1, 4 }, { 1, 0, 3 }, { 1, 2, 2 }, { 2, 0, 7 },
                { 2, 3, 11 }, { 5, 4, 1 }
        };

        List<Integer> path = highlight ? findShortestPath(0, 3, edges, nodeNames.length) : new ArrayList<>();

        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                int W = getWidth(), H = getHeight();
                int cx = W / 2, cy = H / 2, r = Math.min(W, H) / 2 - 80;

                Point[] pts = new Point[nodeNames.length];
                for (int i = 0; i < nodeNames.length; i++) {
                    double a = 2 * Math.PI * i / nodeNames.length - Math.PI / 2;
                    pts[i] = new Point((int) (cx + r * Math.cos(a)), (int) (cy + r * Math.sin(a)));
                }

                // edges
                for (int[] e : edges) {
                    Point p1 = pts[e[0]], p2 = pts[e[1]];
                    boolean isPath = isPathEdge(e[0], e[1], path);
                    double dx = p2.x - p1.x, dy = p2.y - p1.y, dist = Math.sqrt(dx * dx + dy * dy);
                    int ox = (int) (-dy * 9 / dist), oy = (int) (dx * 9 / dist);
                    g2.setStroke(new BasicStroke(isPath ? 2.5f : 1.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.setColor(isPath ? GREEN : new Color(60, 68, 90));
                    int sx = p1.x + ox, sy = p1.y + oy, ex = p2.x + ox, ey = p2.y + oy;
                    g2.drawLine(sx, sy, ex, ey);
                    drawArrowHead(g2, sx, sy, ex, ey, isPath ? GREEN : new Color(60, 68, 90));
                    // cost label
                    int lx = (sx + ex) / 2, ly = (sy + ey) / 2;
                    g2.setFont(MONO_FONT);
                    g2.setColor(isPath ? GREEN : MUTED);
                    g2.drawString(String.valueOf(e[2]), lx + 4, ly - 4);
                }

                // nodes
                for (int i = 0; i < nodeNames.length; i++) {
                    int x = pts[i].x, y = pts[i].y;
                    boolean inPath = path.contains(i);
                    // glow ring
                    g2.setColor(new Color(nodeColors[i].getRed(), nodeColors[i].getGreen(), nodeColors[i].getBlue(),
                            inPath ? 60 : 20));
                    g2.fillOval(x - 32, y - 32, 64, 64);
                    // main circle
                    g2.setColor(inPath ? nodeColors[i]
                            : new Color(nodeColors[i].getRed(), nodeColors[i].getGreen(), nodeColors[i].getBlue(),
                                    180));
                    g2.fillOval(x - 22, y - 22, 44, 44);
                    g2.setColor(inPath ? Color.WHITE : nodeColors[i].darker());
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawOval(x - 22, y - 22, 44, 44);
                    // label
                    g2.setFont(SMALL_FONT);
                    g2.setColor(TEXT);
                    FontMetrics fm = g2.getFontMetrics();
                    int tw = fm.stringWidth(nodeNames[i]);
                    g2.drawString(nodeNames[i], x - tw / 2, y - 28);
                    // index
                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    g2.setColor(inPath ? BG : TEXT);
                    g2.drawString(String.valueOf(i), x - 4, y + 5);
                }

                // path label
                if (highlight && !path.isEmpty()) {
                    StringBuilder sb = new StringBuilder("Shortest: ");
                    for (int n : path)
                        sb.append(nodeNames[n]).append(" → ");
                    String s = sb.substring(0, sb.length() - 3);
                    g2.setFont(MONO_FONT);
                    g2.setColor(GREEN);
                    g2.drawString(s, 16, getHeight() - 16);
                }
            }
        };
        canvas.setBackground(BG);

        // Info bar
        JPanel info = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        info.setBackground(PANEL);
        info.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));
        if (highlight) {
            JLabel lbl = new JLabel("Dijkstra's Algorithm — House (0) to Stationary (3)");
            lbl.setFont(MONO_FONT);
            lbl.setForeground(GREEN);
            info.add(lbl);
        } else {
            JLabel lbl = new JLabel("Directed weighted graph with 6 nodes and 10 edges");
            lbl.setFont(MONO_FONT);
            lbl.setForeground(MUTED);
            info.add(lbl);
        }

        f.add(canvas, BorderLayout.CENTER);
        f.add(info, BorderLayout.SOUTH);
        f.setVisible(true);
    }

    private static void drawArrowHead(Graphics2D g2, int x1, int y1, int x2, int y2, Color c) {
        int sz = 9;
        double angle = Math.atan2(y2 - y1, x2 - x1);
        int ax1 = (int) (x2 - sz * Math.cos(angle - 0.4)), ay1 = (int) (y2 - sz * Math.sin(angle - 0.4));
        int ax2 = (int) (x2 - sz * Math.cos(angle + 0.4)), ay2 = (int) (y2 - sz * Math.sin(angle + 0.4));
        g2.setColor(c);
        g2.setStroke(new BasicStroke(1.5f));
        g2.drawLine(x2, y2, ax1, ay1);
        g2.drawLine(x2, y2, ax2, ay2);
    }

    private static boolean isPathEdge(int f, int t, List<Integer> path) {
        for (int i = 0; i < path.size() - 1; i++)
            if (path.get(i) == f && path.get(i + 1) == t)
                return true;
        return false;
    }

    // ─── Dijkstra ────────────────────────────────────────────────────────────────
    private static List<Integer> findShortestPath(int start, int end, int[][] edges, int n) {
        int INF = Integer.MAX_VALUE;
        int[] dist = new int[n];
        Arrays.fill(dist, INF);
        dist[start] = 0;
        int[] prev = new int[n];
        Arrays.fill(prev, -1);
        boolean[] visited = new boolean[n];
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[1]));
        pq.offer(new int[] { start, 0 });
        while (!pq.isEmpty()) {
            int[] cur = pq.poll();
            int node = cur[0];
            if (visited[node])
                continue;
            visited[node] = true;
            for (int[] e : edges) {
                if (e[0] == node && dist[node] + e[2] < dist[e[1]]) {
                    dist[e[1]] = dist[node] + e[2];
                    prev[e[1]] = node;
                    pq.offer(new int[] { e[1], dist[e[1]] });
                }
            }
        }
        List<Integer> path = new ArrayList<>();
        for (int at = end; at != -1; at = prev[at])
            path.add(0, at);
        return dist[end] == INF ? new ArrayList<>() : path;
    }

    // ─── Binary Tree
    // ──────────────────────────────────────────────────────────────
    private static void showBinaryTree() {
        JFrame f = makeDialog("Binary Search Tree — Stationery Items", 760, 440);

        JPanel canvas = new JPanel() {
            final String[][] labels = { { "Pen", "$10" }, { "Pencil", "$5" }, { "Marker", "$15" }, { "Geo Box", "$3" },
                    { "Book", "$20" }, { "Copy", "$12" }, { "Scale", "$8" } };
            final int[] px = { 380, 210, 550, 110, 310, 450, 650 };
            final int[] py = { 60, 160, 160, 270, 270, 270, 270 };
            final int[][] treeEdges = { { 0, 1 }, { 0, 2 }, { 1, 3 }, { 1, 4 }, { 2, 5 }, { 2, 6 } };
            final Color[] nc = { ACCENT, RED_COL, AMBER, GREEN, GREEN, GREEN, GREEN };

            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

                // edges
                g2.setColor(BORDER);
                g2.setStroke(new BasicStroke(1.5f));
                for (int[] e : treeEdges)
                    g2.drawLine(px[e[0]], py[e[0]] + 24, px[e[1]], py[e[1]] - 24);

                // nodes
                for (int i = 0; i < labels.length; i++) {
                    // glow
                    g2.setColor(new Color(nc[i].getRed(), nc[i].getGreen(), nc[i].getBlue(), 30));
                    g2.fillOval(px[i] - 34, py[i] - 34, 68, 68);
                    // fill
                    g2.setColor(new Color(nc[i].getRed(), nc[i].getGreen(), nc[i].getBlue(), 200));
                    g2.fillOval(px[i] - 26, py[i] - 26, 52, 52);
                    g2.setColor(nc[i]);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawOval(px[i] - 26, py[i] - 26, 52, 52);
                    // text
                    g2.setFont(new Font("SansSerif", Font.BOLD, 11));
                    g2.setColor(BG);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString(labels[i][0], px[i] - fm.stringWidth(labels[i][0]) / 2, py[i] - 2);
                    g2.setFont(MONO_FONT);
                    g2.setColor(new Color(0, 0, 0, 180));
                    g2.drawString(labels[i][1], px[i] - fm.stringWidth(labels[i][1]) / 2 + 2, py[i] + 12);
                }

                // legend
                g2.setFont(SMALL_FONT);
                g2.setColor(MUTED);
                g2.drawString("Root: Pen $10  |  Left subtree = lower prices  |  Right subtree = higher prices", 16,
                        getHeight() - 14);
            }
        };
        canvas.setBackground(BG);
        f.add(canvas);
        f.setVisible(true);
    }

    // ─── Cart (Stack)
    // ─────────────────────────────────────────────────────────────
    private static JPanel cartPanel;
    private static JPanel stackVisual;

    private static void showCart() {
        JFrame f = makeDialog("Cart — Stack (max 4 items)", 560, 520);
        f.setLayout(new BorderLayout());

        // Header
        JPanel hdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        hdr.setBackground(PANEL);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        JLabel title = new JLabel("Shopping Cart — Stack Implementation");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT);
        hdr.add(title);

        // Stack slot visualizer
        stackVisual = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        stackVisual.setBackground(PANEL);
        stackVisual.setBorder(new EmptyBorder(0, 10, 0, 10));
        refreshStackVisual();
        hdr.add(Box.createHorizontalStrut(20));
        hdr.add(new JLabel("Stack:") {
            {
                setFont(SMALL_FONT);
                setForeground(MUTED);
            }
        });
        hdr.add(stackVisual);

        // Cart items list
        cartPanel = new JPanel();
        cartPanel.setLayout(new BoxLayout(cartPanel, BoxLayout.Y_AXIS));
        cartPanel.setBackground(PANEL);
        cartPanel.setBorder(new EmptyBorder(10, 14, 10, 14));
        refreshCartPanel();

        JScrollPane scroll = new JScrollPane(cartPanel);
        scroll.setBorder(null);
        scroll.setBackground(PANEL);
        scroll.getViewport().setBackground(PANEL);

        // Buttons
        JPanel btns = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
        btns.setBackground(BG);
        btns.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, BORDER));

        JButton pushBtn = makeButton("+ Push Item", ACCENT);
        JButton popBtn = makeButton("- Pop Item", RED_COL);
        JButton outBtn = makeButton("Checkout", GREEN);

        pushBtn.addActionListener(e -> {
            if (cart.size() >= STACK_LIMIT) {
                showStyledMessage(f, "Stack Overflow!", "Cart is full (4/4). Pop an item first.", RED_COL);
                return;
            }
            String[] items = { "Pen", "Pencil", "Marker", "Geometry Box", "Book", "Copy", "Scale" };
            String item = (String) JOptionPane.showInputDialog(f, "Select item to push:", "Push to Stack",
                    JOptionPane.PLAIN_MESSAGE, null, items, items[0]);
            if (item == null)
                return;
            String qs = JOptionPane.showInputDialog(f, "Quantity:", "1");
            try {
                int q = Integer.parseInt(qs.trim());
                if (q < 1)
                    throw new NumberFormatException();
                cart.put(item, cart.getOrDefault(item, 0) + q);
                refreshCartPanel();
                refreshStackVisual();
            } catch (Exception ex) {
                showStyledMessage(f, "Invalid", "Please enter a valid quantity.", RED_COL);
            }
        });

        popBtn.addActionListener(e -> {
            if (cart.isEmpty()) {
                showStyledMessage(f, "Empty", "Nothing to pop.", MUTED);
                return;
            }
            String last = cart.keySet().stream().reduce((a, b) -> b).orElse(null);
            if (last != null) {
                cart.remove(last);
                refreshCartPanel();
                refreshStackVisual();
            }
        });

        outBtn.addActionListener(e -> {
            checkout();
            refreshCartPanel();
            refreshStackVisual();
        });

        btns.add(pushBtn);
        btns.add(popBtn);
        btns.add(outBtn);

        f.add(hdr, BorderLayout.NORTH);
        f.add(scroll, BorderLayout.CENTER);
        f.add(btns, BorderLayout.SOUTH);
        f.setVisible(true);
    }

    private static void refreshCartPanel() {
        if (cartPanel == null)
            return;
        cartPanel.removeAll();
        if (cart.isEmpty()) {
            JLabel empty = new JLabel("// cart is empty — push some items");
            empty.setFont(MONO_FONT);
            empty.setForeground(MUTED);
            empty.setBorder(new EmptyBorder(30, 10, 30, 10));
            cartPanel.add(empty);
        } else {
            int idx = 0;
            List<String> keys = new ArrayList<>(cart.keySet());
            for (int i = keys.size() - 1; i >= 0; i--) {
                String item = keys.get(i);
                int qty = cart.get(item);
                int price = prices.getOrDefault(item, 0) * qty;
                boolean isTop = (i == keys.size() - 1);
                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(isTop ? new Color(ACCENT.getRed(), ACCENT.getGreen(), ACCENT.getBlue(), 30) : CARD);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, isTop ? 3 : 0, 1, 0, isTop ? ACCENT : BORDER),
                        new EmptyBorder(10, 12, 10, 12)));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));
                JLabel nameL = new JLabel(item + (isTop ? "  [top]" : ""));
                nameL.setFont(isTop ? TITLE_FONT : BODY_FONT);
                nameL.setForeground(isTop ? ACCENT : TEXT);
                JLabel priceL = new JLabel("×" + qty + "   Rs. " + price);
                priceL.setFont(MONO_FONT);
                priceL.setForeground(GREEN);
                row.add(nameL, BorderLayout.WEST);
                row.add(priceL, BorderLayout.EAST);
                cartPanel.add(row);
                cartPanel.add(Box.createVerticalStrut(4));
                idx++;
            }
        }
        cartPanel.revalidate();
        cartPanel.repaint();
    }

    private static void refreshStackVisual() {
        if (stackVisual == null)
            return;
        stackVisual.removeAll();
        for (int i = 0; i < STACK_LIMIT; i++) {
            JPanel slot = new JPanel();
            slot.setPreferredSize(new Dimension(22, 10));
            slot.setBackground(i < cart.size() ? ACCENT : CARD);
            slot.setBorder(BorderFactory.createLineBorder(BORDER, 1));
            stackVisual.add(slot);
        }
        stackVisual.revalidate();
        stackVisual.repaint();
    }

    // ─── Checkout ────────────────────────────────────────────────────────────────
    private static void checkout() {
        if (cart.isEmpty()) {
            showStyledMessage(null, "Empty Cart", "Add items before checking out.", MUTED);
            return;
        }
        JFrame f = makeDialog("Checkout Receipt", 420, 400);
        f.setLayout(new BorderLayout());

        JPanel hdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        hdr.setBackground(PANEL);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        JLabel t = new JLabel("Checkout Receipt");
        t.setFont(TITLE_FONT);
        t.setForeground(TEXT);
        hdr.add(t);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(16, 16, 16, 16));

        double total = 0;
        for (Map.Entry<String, Integer> en : cart.entrySet()) {
            int p = prices.getOrDefault(en.getKey(), 0) * en.getValue();
            total += p;
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(CARD);
            row.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER), new EmptyBorder(9, 12, 9, 12)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            JLabel l = new JLabel(en.getKey() + " × " + en.getValue());
            l.setFont(BODY_FONT);
            l.setForeground(TEXT);
            JLabel r = new JLabel("Rs. " + p);
            r.setFont(MONO_FONT);
            r.setForeground(MUTED);
            row.add(l, BorderLayout.WEST);
            row.add(r, BorderLayout.EAST);
            body.add(row);
            body.add(Box.createVerticalStrut(4));
        }

        JPanel totalRow = new JPanel(new BorderLayout());
        totalRow.setBackground(new Color(GREEN.getRed(), GREEN.getGreen(), GREEN.getBlue(), 25));
        totalRow.setBorder(new EmptyBorder(12, 12, 12, 12));
        totalRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        JLabel tl = new JLabel("TOTAL");
        tl.setFont(TITLE_FONT);
        tl.setForeground(GREEN);
        JLabel tr2 = new JLabel("Rs. " + (int) total);
        tr2.setFont(new Font("Monospaced", Font.BOLD, 16));
        tr2.setForeground(GREEN);
        totalRow.add(tl, BorderLayout.WEST);
        totalRow.add(tr2, BorderLayout.EAST);
        body.add(Box.createVerticalStrut(10));
        body.add(totalRow);

        JButton close = makeButton("Clear Cart & Close", RED_COL);
        close.addActionListener(e -> {
            cart.clear();
            refreshCartPanel();
            refreshStackVisual();
            f.dispose();
        });
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        footer.setBackground(BG);
        footer.add(close);

        f.add(hdr, BorderLayout.NORTH);
        f.add(new JScrollPane(body) {
            {
                setBorder(null);
                getViewport().setBackground(BG);
            }
        }, BorderLayout.CENTER);
        f.add(footer, BorderLayout.SOUTH);
        f.setVisible(true);
    }

    // ─── Library ─────────────────────────────────────────────────────────────────
    private static JPanel libQueuePanel;

    private static void showLibrary() {
        JFrame f = makeDialog("Library — Queue (FIFO)", 500, 420);
        f.setLayout(new BorderLayout());

        JPanel hdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        hdr.setBackground(PANEL);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        JLabel t = new JLabel("Library Book Queue");
        t.setFont(TITLE_FONT);
        t.setForeground(TEXT);
        hdr.add(t);

        libQueuePanel = new JPanel();
        libQueuePanel.setLayout(new BoxLayout(libQueuePanel, BoxLayout.Y_AXIS));
        libQueuePanel.setBackground(BG);
        libQueuePanel.setBorder(new EmptyBorder(12, 16, 12, 16));
        renderLibraryPanel();

        JScrollPane scroll = new JScrollPane(libQueuePanel);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(BG);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        footer.setBackground(BG);
        JButton close = makeButton("Close", MUTED);
        close.addActionListener(e -> f.dispose());
        footer.add(close);

        f.add(hdr, BorderLayout.NORTH);
        f.add(scroll, BorderLayout.CENTER);
        f.add(footer, BorderLayout.SOUTH);
        f.setVisible(true);
    }

    private static void renderLibraryPanel() {
        if (libQueuePanel == null)
            return;
        libQueuePanel.removeAll();
        if (libraryQueue.isEmpty()) {
            JLabel empty = new JLabel("// queue is empty");
            empty.setFont(MONO_FONT);
            empty.setForeground(MUTED);
            empty.setBorder(new EmptyBorder(30, 10, 30, 10));
            libQueuePanel.add(empty);
        } else {
            int pos = 1;
            for (String book : libraryQueue) {
                boolean isFront = pos == 1;
                JPanel row = new JPanel(new BorderLayout());
                row.setBackground(CARD);
                row.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, isFront ? 3 : 0, 1, 0, isFront ? GREEN : BORDER),
                        new EmptyBorder(10, 12, 10, 12)));
                row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));

                JLabel posLabel = new JLabel(String.valueOf(pos));
                posLabel.setFont(new Font("Monospaced", Font.BOLD, 13));
                posLabel.setForeground(isFront ? GREEN : MUTED);
                posLabel.setPreferredSize(new Dimension(28, 20));

                JLabel nameLabel = new JLabel(book);
                nameLabel.setFont(BODY_FONT);
                nameLabel.setForeground(TEXT);

                JLabel badge = new JLabel(isFront ? " [front of queue] " : "");
                badge.setFont(MONO_FONT);
                badge.setForeground(GREEN);

                JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
                left.setBackground(CARD);
                left.add(posLabel);
                left.add(nameLabel);
                left.add(badge);
                row.add(left, BorderLayout.WEST);
                libQueuePanel.add(row);
                libQueuePanel.add(Box.createVerticalStrut(5));
                pos++;
            }
        }
        libQueuePanel.revalidate();
        libQueuePanel.repaint();
    }

    // ─── Issue Book ──────────────────────────────────────────────────────────────
    private static void issueBook() {
        String[] books = libraryQueue.toArray(new String[0]);
        if (books.length == 0) {
            showStyledMessage(null, "Library Empty", "No books currently available.", MUTED);
            return;
        }

        String book = (String) JOptionPane.showInputDialog(null, "Select book to issue:", "Issue Book",
                JOptionPane.PLAIN_MESSAGE, null, books, books[0]);
        if (book == null)
            return;

        libraryQueue.remove(book);
        renderLibraryPanel();

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        Date today = new Date();
        Calendar cal = Calendar.getInstance();
        cal.setTime(today);
        cal.add(Calendar.DATE, 7);

        JFrame f = makeDialog("Book Issued", 400, 260);
        f.setLayout(new BorderLayout());

        JPanel hdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        hdr.setBackground(PANEL);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        JLabel t = new JLabel("Book Issued Successfully");
        t.setFont(TITLE_FONT);
        t.setForeground(GREEN);
        hdr.add(t);

        JPanel body = new JPanel();
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBackground(BG);
        body.setBorder(new EmptyBorder(20, 20, 20, 20));

        String[][] rows = { { "Book", book }, { "Issue Date", sdf.format(today) },
                { "Due Date", sdf.format(cal.getTime()) } };
        Color[] rc = { ACCENT, TEXT, AMBER };
        for (int i = 0; i < rows.length; i++) {
            JPanel row = new JPanel(new BorderLayout());
            row.setBackground(CARD);
            row.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                    new EmptyBorder(10, 12, 10, 12)));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
            JLabel kl = new JLabel(rows[i][0]);
            kl.setFont(MONO_FONT);
            kl.setForeground(MUTED);
            JLabel vl = new JLabel(rows[i][1]);
            vl.setFont(TITLE_FONT);
            vl.setForeground(rc[i]);
            row.add(kl, BorderLayout.WEST);
            row.add(vl, BorderLayout.EAST);
            body.add(row);
            body.add(Box.createVerticalStrut(5));
        }

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        footer.setBackground(BG);
        JButton ok = makeButton("Close", GREEN);
        ok.addActionListener(e -> f.dispose());
        footer.add(ok);

        f.add(hdr, BorderLayout.NORTH);
        f.add(body, BorderLayout.CENTER);
        f.add(footer, BorderLayout.SOUTH);
        f.setVisible(true);
    }

    // ─── Ice Cream Shop ──────────────────────────────────────────────────────────
    private static void generateBill() {
        JFrame f = makeDialog("Ice Cream Shop", 540, 480);
        f.setLayout(new BorderLayout());

        JPanel hdr = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 10));
        hdr.setBackground(PANEL);
        hdr.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER));
        JLabel t = new JLabel("Ice Cream Shop — Bill Generator");
        t.setFont(TITLE_FONT);
        t.setForeground(TEXT);
        hdr.add(t);

        String[] flavors = { "Vanilla", "Chocolate", "Strawberry" };
        Color[] fColors = { AMBER, new Color(120, 80, 40), RED_COL };
        String[] icons = { "♦", "●", "♥" };
        JSpinner[] spinners = new JSpinner[3];

        JPanel flavorArea = new JPanel(new GridLayout(1, 3, 12, 0));
        flavorArea.setBackground(BG);
        flavorArea.setBorder(new EmptyBorder(16, 16, 16, 16));

        for (int i = 0; i < 3; i++) {
            final int ii = i;
            JPanel card = new JPanel();
            card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
            card.setBackground(CARD);
            card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(BORDER, 1), new EmptyBorder(14, 14, 14, 14)));
            JLabel ico = new JLabel(icons[i], SwingConstants.CENTER);
            ico.setFont(new Font("SansSerif", Font.BOLD, 28));
            ico.setForeground(fColors[i]);
            ico.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel nm = new JLabel(flavors[i], SwingConstants.CENTER);
            nm.setFont(TITLE_FONT);
            nm.setForeground(TEXT);
            nm.setAlignmentX(Component.CENTER_ALIGNMENT);
            JLabel pr = new JLabel("Rs. " + prices.get(flavors[i]), SwingConstants.CENTER);
            pr.setFont(MONO_FONT);
            pr.setForeground(MUTED);
            pr.setAlignmentX(Component.CENTER_ALIGNMENT);
            spinners[i] = new JSpinner(new SpinnerNumberModel(0, 0, 99, 1));
            spinners[i].setFont(BODY_FONT);
            spinners[i].setBackground(PANEL);
            JComponent sp = spinners[i].getEditor();
            if (sp instanceof JSpinner.DefaultEditor) {
                ((JSpinner.DefaultEditor) sp).getTextField().setBackground(PANEL);
                ((JSpinner.DefaultEditor) sp).getTextField().setForeground(TEXT);
                ((JSpinner.DefaultEditor) sp).getTextField().setFont(MONO_FONT);
            }
            card.add(ico);
            card.add(Box.createVerticalStrut(8));
            card.add(nm);
            card.add(Box.createVerticalStrut(4));
            card.add(pr);
            card.add(Box.createVerticalStrut(12));
            card.add(spinners[i]);
            flavorArea.add(card);
        }

        JTextArea billArea = new JTextArea(6, 30);
        billArea.setFont(MONO_FONT);
        billArea.setEditable(false);
        billArea.setBackground(CARD);
        billArea.setForeground(TEXT);
        billArea.setBorder(new EmptyBorder(12, 14, 12, 14));
        billArea.setText("// select quantities above and click Generate Bill");
        JScrollPane scroll = new JScrollPane(billArea);
        scroll.setBorder(BorderFactory.createLineBorder(BORDER, 1));
        JPanel billWrap = new JPanel(new BorderLayout());
        billWrap.setBackground(BG);
        billWrap.setBorder(new EmptyBorder(0, 16, 0, 16));
        billWrap.add(scroll);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 12));
        footer.setBackground(BG);
        JButton gen = makeButton("Generate Bill", GREEN);
        gen.addActionListener(e -> {
            StringBuilder sb = new StringBuilder();
            sb.append("=== ICE CREAM SHOP RECEIPT ===\n\n");
            double total = 0;
            boolean any = false;
            for (int i = 0; i < 3; i++) {
                int qty = (int) (Integer.valueOf(spinners[i].getValue().toString()));
                if (qty > 0) {
                    int cost = prices.get(flavors[i]) * qty;
                    sb.append(String.format("%-14s x%d  =  Rs. %d%n", flavors[i], qty, cost));
                    total += cost;
                    any = true;
                }
            }
            if (!any) {
                sb.append("No items selected.");
            } else {
                sb.append("\n─────────────────────────────\n");
                sb.append(String.format("%-14s        Rs. %.0f%n", "TOTAL", total));
            }
            billArea.setText(sb.toString());
        });
        footer.add(gen);

        f.add(hdr, BorderLayout.NORTH);
        f.add(flavorArea, BorderLayout.CENTER);
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(BG);
        bottom.add(billWrap, BorderLayout.CENTER);
        bottom.add(footer, BorderLayout.SOUTH);
        f.add(bottom, BorderLayout.SOUTH);
        f.setVisible(true);
    }

    // ─── Utility ─────────────────────────────────────────────────────────────────
    private static void showStyledMessage(Component parent, String title, String message, Color color) {
        JOptionPane.showMessageDialog(parent, message, title, JOptionPane.INFORMATION_MESSAGE);
    }
}
