
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;

public class DSAVisualizerAdvanced extends JFrame {

    public DSAVisualizerAdvanced() {

        setTitle("DSA Visualizer - Swing Advanced");
        setSize(1300, 850);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        UIManager.put("Panel.background", new Color(18, 18, 18));
        UIManager.put("Button.background", new Color(40, 40, 40));
        UIManager.put("Button.foreground", Color.WHITE);
        UIManager.put("Label.foreground", Color.WHITE);

        JTabbedPane tabs = new JTabbedPane();
        tabs.setBackground(new Color(25, 25, 25));
        tabs.setForeground(Color.WHITE);

        tabs.add("Sorting", new SortingPanel());
        tabs.add("Graph", new GraphPanel());

        add(tabs);
        setVisible(true);
    }

    // =========================================================
    // ======================= SORTING ==========================
    // =========================================================
    class SortingPanel extends JPanel {

        private int[] array;
        private int size = 80;
        private int delay = 20;
        private boolean running = false;
        private boolean stepMode = false;
        private boolean nextStep = false;

        private JLabel complexity = new JLabel("<html>Select Algorithm</html>");

        SortingPanel() {

            setLayout(new BorderLayout());
            setBackground(new Color(18, 18, 18));
            generateArray();

            JPanel top = new JPanel();
            top.setBackground(new Color(25, 25, 25));

            JButton bubble = new JButton("Bubble");
            JButton merge = new JButton("Merge");
            JButton heap = new JButton("Heap");
            JButton quick = new JButton("Quick");
            JButton insertion = new JButton("Insertion");
            JButton reset = new JButton("Reset");
            JButton stepBtn = new JButton("Step Mode");
            JButton nextBtn = new JButton("Next");

            JSlider speed = new JSlider(1, 100, 20);
            speed.addChangeListener(e -> delay = speed.getValue());

            bubble.addActionListener(e -> {
                complexity.setText("<html>Bubble<br>O(n²)</html>");
                startSort(this::bubbleSort);
            });

            merge.addActionListener(e -> {
                complexity.setText("<html>Merge<br>O(n log n)</html>");
                startSort(() -> mergeSort(0, size - 1));
            });

            heap.addActionListener(e -> {
                complexity.setText("<html>Heap<br>O(n log n)</html>");
                startSort(this::heapSort);
            });

            quick.addActionListener(e -> {
                complexity.setText("<html>Quick<br>Avg: O(n log n)</html>");
                startSort(() -> quickSort(0, size - 1));
            });

            insertion.addActionListener(e -> {
                complexity.setText("<html>Insertion<br>O(n²)</html>");
                startSort(this::insertionSort);
            });

            reset.addActionListener(e -> {
                running = false;
                generateArray();
                repaint();
            });

            stepBtn.addActionListener(e -> stepMode = !stepMode);
            nextBtn.addActionListener(e -> nextStep = true);

            top.add(bubble);
            top.add(insertion);
            top.add(merge);
            top.add(quick);
            top.add(heap);
            top.add(stepBtn);
            top.add(nextBtn);
            top.add(reset);
            top.add(new JLabel("Speed"));
            top.add(speed);

            JPanel right = new JPanel();
            right.setBackground(new Color(30, 30, 30));
            right.add(complexity);

            add(top, BorderLayout.NORTH);
            add(right, BorderLayout.EAST);
        }

        private void generateArray() {
            array = new int[size];
            Random r = new Random();
            for (int i = 0; i < size; i++) {
                array[i] = r.nextInt(500) + 20;
            }
        }

        private void startSort(Runnable algo) {
            if (running) {
                return;
            }
            running = true;
            new Thread(() -> {
                algo.run();
                running = false;
            }).start();
        }

        private void pause() {
            try {
                if (stepMode) {
                    while (!nextStep) {
                        Thread.sleep(1);
                    }
                    nextStep = false;
                } else {
                    Thread.sleep(delay);
                }
            } catch (Exception ignored) {
            }
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            int width = getWidth() / size;
            g.setColor(Color.CYAN);
            for (int i = 0; i < size; i++) {
                g.fillRect(i * width, getHeight() - array[i] - 50, width - 2, array[i]);
            }
        }

        // ---- Sorting Algorithms ----
        private void bubbleSort() {
            for (int i = 0; i < size - 1; i++) {
                for (int j = 0; j < size - i - 1; j++) {
                    if (array[j] > array[j + 1]) {
                        swap(j, j + 1);
                    }
                }
            }
        }

        private void insertionSort() {
            for (int i = 1; i < size; i++) {
                int key = array[i];
                int j = i - 1;
                while (j >= 0 && array[j] > key) {
                    array[j + 1] = array[j];
                    j--;
                    repaint();
                    pause();
                }
                array[j + 1] = key;
            }
        }

        private void mergeSort(int l, int r) {
            if (l < r) {
                int m = (l + r) / 2;
                mergeSort(l, m);
                mergeSort(m + 1, r);
                merge(l, m, r);
            }
        }

        private void merge(int l, int m, int r) {
            int[] temp = new int[r - l + 1];
            int i = l, j = m + 1, k = 0;
            while (i <= m && j <= r) {
                temp[k++] = (array[i] <= array[j]) ? array[i++] : array[j++];
            }
            while (i <= m) {
                temp[k++] = array[i++];
            }
            while (j <= r) {
                temp[k++] = array[j++];
            }
            for (int x = 0; x < temp.length; x++) {
                array[l + x] = temp[x];
                repaint();
                pause();
            }
        }

        private void quickSort(int l, int h) {
            if (l < h) {
                int pi = partition(l, h);
                quickSort(l, pi - 1);
                quickSort(pi + 1, h);
            }
        }

        private int partition(int l, int h) {
            int pivot = array[h];
            int i = l - 1;
            for (int j = l; j < h; j++) {
                if (array[j] < pivot) {
                    i++;
                    swap(i, j);
                }
            }
            swap(i + 1, h);
            return i + 1;
        }

        private void heapSort() {
            for (int i = size / 2 - 1; i >= 0; i--) {
                heapify(size, i);
            }
            for (int i = size - 1; i > 0; i--) {
                swap(0, i);
                heapify(i, 0);
            }
        }

        private void heapify(int n, int i) {
            int largest = i;
            int l = 2 * i + 1, r = 2 * i + 2;
            if (l < n && array[l] > array[largest]) {
                largest = l;
            }
            if (r < n && array[r] > array[largest]) {
                largest = r;
            }
            if (largest != i) {
                swap(i, largest);
                heapify(n, largest);
            }
        }

        private void swap(int i, int j) {
            int t = array[i];
            array[i] = array[j];
            array[j] = t;
            repaint();
            pause();
        }
    }

    // =========================================================
    // ======================== GRAPH ===========================
    // =========================================================
    class GraphPanel extends JPanel {

        private static final int ROWS = 20, COLS = 20, CELL = 30;
        private Node[][] grid = new Node[ROWS][COLS];
        private Node startNode, endNode;

        private boolean running = false;
        private boolean paused = false;
        private int delay = 40;

        private boolean draggingStart = false;
        private boolean draggingEnd = false;

        class Node {

            int r, c;
            boolean wall = false, visited = false, path = false;
            int dist = Integer.MAX_VALUE, f = Integer.MAX_VALUE;
            Node parent;

            Node(int r, int c) {
                this.r = r;
                this.c = c;
            }
        }

        GraphPanel() {
            setLayout(new BorderLayout());
            initializeGrid();

            JPanel top = new JPanel();
            JButton bfs = new JButton("BFS");
            JButton dfs = new JButton("DFS");
            JButton dijkstra = new JButton("Dijkstra");
            JButton astar = new JButton("A*");
            JButton pauseBtn = new JButton("Pause/Resume");
            JButton reset = new JButton("Reset");

            bfs.addActionListener(e -> startAlgo(this::runBFS));
            dfs.addActionListener(e -> startAlgo(this::runDFS));
            dijkstra.addActionListener(e -> startAlgo(this::runDijkstra));
            astar.addActionListener(e -> startAlgo(this::runAStar));

            pauseBtn.addActionListener(e -> paused = !paused);
            reset.addActionListener(e -> {
                running = false;
                initializeGrid();
                repaint();
            });

            top.add(bfs);
            top.add(dfs);
            top.add(dijkstra);
            top.add(astar);
            top.add(pauseBtn);
            top.add(reset);

            add(top, BorderLayout.NORTH);

            addMouseListener(new MouseAdapter() {
                public void mousePressed(MouseEvent e) {
                    int r = e.getY() / CELL;
                    int c = e.getX() / CELL;
                    if (r >= ROWS || c >= COLS) {
                        return;
                    }
                    if (grid[r][c] == startNode) {
                        draggingStart = true;
                    } else if (grid[r][c] == endNode) {
                        draggingEnd = true;
                    } else {
                        grid[r][c].wall = !grid[r][c].wall;
                    }
                    repaint();
                }

                public void mouseReleased(MouseEvent e) {
                    draggingStart = false;
                    draggingEnd = false;
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                public void mouseDragged(MouseEvent e) {
                    int r = e.getY() / CELL;
                    int c = e.getX() / CELL;
                    if (r >= ROWS || c >= COLS) {
                        return;
                    }
                    if (draggingStart) {
                        startNode = grid[r][c];
                    } else if (draggingEnd) {
                        endNode = grid[r][c];
                    }
                    repaint();
                }
            });
        }

        private void pauseCheck() {
            while (paused) {
                try {
                    Thread.sleep(50);
                } catch (Exception ignored) {
                }
            }
        }

        private void initializeGrid() {
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    grid[r][c] = new Node(r, c);
                }
            }
            startNode = grid[0][0];
            endNode = grid[ROWS - 1][COLS - 1];
        }

        private void startAlgo(Runnable algo) {
            if (running) {
                return;
            }
            running = true;
            paused = false;
            new Thread(() -> {
                algo.run();
                running = false;
            }).start();
        }

        private void runBFS() {
            Queue<Node> q = new LinkedList<>();
            startNode.visited = true;
            q.add(startNode);
            while (!q.isEmpty()) {
                pauseCheck();
                Node cur = q.poll();
                if (cur == endNode) {
                    reconstruct();
                    return;
                }
                for (Node nb : neighbors(cur)) {
                    if (!nb.visited && !nb.wall) {
                        nb.visited = true;
                        nb.parent = cur;
                        q.add(nb);
                    }
                }
                repaint();
                sleep();
            }
        }

        private void runDFS() {
            Stack<Node> s = new Stack<>();
            startNode.visited = true;
            s.push(startNode);
            while (!s.isEmpty()) {
                pauseCheck();
                Node cur = s.pop();
                if (cur == endNode) {
                    reconstruct();
                    return;
                }
                for (Node nb : neighbors(cur)) {
                    if (!nb.visited && !nb.wall) {
                        nb.visited = true;
                        nb.parent = cur;
                        s.push(nb);
                    }
                }
                repaint();
                sleep();
            }
        }

        private void runDijkstra() {
            PriorityQueue<Node> pq = new PriorityQueue<>(Comparator.comparingInt(n -> n.dist));
            startNode.dist = 0;
            pq.add(startNode);
            while (!pq.isEmpty()) {
                pauseCheck();
                Node cur = pq.poll();
                if (cur == endNode) {
                    reconstruct();
                    return;
                }
                for (Node nb : neighbors(cur)) {
                    if (nb.wall) {
                        continue;
                    }
                    int nd = cur.dist + 1;
                    if (nd < nb.dist) {
                        nb.dist = nd;
                        nb.parent = cur;
                        pq.add(nb);
                    }
                }
                repaint();
                sleep();
            }
        }

        private void runAStar() {
            PriorityQueue<Node> open = new PriorityQueue<>(Comparator.comparingInt(n -> n.f));
            startNode.dist = 0;
            startNode.f = heuristic(startNode, endNode);
            open.add(startNode);
            while (!open.isEmpty()) {
                pauseCheck();
                Node cur = open.poll();
                if (cur == endNode) {
                    reconstruct();
                    return;
                }
                for (Node nb : neighbors(cur)) {
                    if (nb.wall) {
                        continue;
                    }
                    int g = cur.dist + 1;
                    if (g < nb.dist) {
                        nb.dist = g;
                        nb.f = g + heuristic(nb, endNode);
                        nb.parent = cur;
                        open.add(nb);
                    }
                }
                repaint();
                sleep();
            }
        }

        private int heuristic(Node a, Node b) {
            return Math.abs(a.r - b.r) + Math.abs(a.c - b.c);
        }

        private List<Node> neighbors(Node n) {
            List<Node> list = new ArrayList<>();
            int[][] d = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
            for (int[] dir : d) {
                int r = n.r + dir[0], c = n.c + dir[1];
                if (r >= 0 && c >= 0 && r < ROWS && c < COLS) {
                    list.add(grid[r][c]);
                }
            }
            return list;
        }

        private void reconstruct() {
            Node cur = endNode;
            while (cur != null) {
                cur.path = true;
                cur = cur.parent;
            }
            repaint();
        }

        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            for (int r = 0; r < ROWS; r++) {
                for (int c = 0; c < COLS; c++) {
                    Node n = grid[r][c];
                    if (n == startNode) {
                        g.setColor(Color.GREEN);
                    } else if (n == endNode) {
                        g.setColor(Color.RED);
                    } else if (n.wall) {
                        g.setColor(Color.BLACK);
                    } else if (n.path) {
                        g.setColor(Color.YELLOW);
                    } else if (n.visited) {
                        g.setColor(Color.CYAN);
                    } else {
                        g.setColor(new Color(40, 40, 40));
                    }
                    g.fillRect(c * CELL, r * CELL, CELL, CELL);
                    g.setColor(Color.DARK_GRAY);
                    g.drawRect(c * CELL, r * CELL, CELL, CELL);
                }
            }
        }

        private void sleep() {
            try {
                Thread.sleep(delay);
            } catch (Exception ignored) {
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DSAVisualizerAdvanced::new);
    }
}
