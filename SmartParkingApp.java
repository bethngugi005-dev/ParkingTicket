import javax.swing.*;
import java.awt.*;
import java.util.*;

// --- 1. CORE DATA STRUCTURES DEFINITIONS ---
enum ElementSize {
    SMALL(1), MEDIUM(2), LARGE(3);
    private final int val;
    ElementSize(int val) { this.val = val; }
    public boolean fitsIn(ElementSize spotSize) { return this.val <= spotSize.val; }
}

class AllocationSpot implements Comparable<AllocationSpot> {
    private final int id;
    private final ElementSize size;
    private boolean open = true;

    public AllocationSpot(int id, ElementSize size) { this.id = id; this.size = size; }
    public int getId() { return id; }
    public ElementSize getSize() { return size; }
    public boolean isOpen() { return open; }
    public void setOpen(boolean open) { this.open = open; }
    @Override public int compareTo(AllocationSpot o) { return Integer.compare(this.id, o.id); }
}

class TrackingAllocator {
    private final Map<String, AllocationSpot> activePlates = new HashMap<>();
    private final Map<ElementSize, PriorityQueue<AllocationSpot>> minHeaps = new HashMap<>();
    private final java.util.List<AllocationSpot> allSpotsList = new ArrayList<>();

    public TrackingAllocator() {
        for (ElementSize s : ElementSize.values()) { minHeaps.put(s, new PriorityQueue<>()); }
    }
    public void registerSpot(int id, ElementSize size) {
        AllocationSpot spot = new AllocationSpot(id, size);
        minHeaps.get(size).add(spot);
        allSpotsList.add(spot);
    }
    public AllocationSpot allocateVehicle(String plate, ElementSize vSize) {
        if (activePlates.containsKey(plate)) return null;
        for (ElementSize sSize : ElementSize.values()) {
            if (vSize.fitsIn(sSize)) {
                PriorityQueue<AllocationSpot> heap = minHeaps.get(sSize);
                if (heap != null && !heap.isEmpty()) {
                    AllocationSpot target = heap.poll();
                    target.setOpen(false);
                    activePlates.put(plate, target);
                    return target;
                }
            }
        }
        return null;
    }
    public boolean removeVehicle(String plate) {
        AllocationSpot spot = activePlates.remove(plate);
        if (spot == null) return false;
        spot.setOpen(true);
        minHeaps.get(spot.getSize()).add(spot);
        return true;
    }
    public java.util.List<AllocationSpot> fetchList() { return allSpotsList; }
    public AllocationSpot findByPlate(String p) { return activePlates.get(p); }
}

// --- 2. INTERACTIVE INTERFACE ---
public class SmartParkingApp extends JFrame {
    private final TrackingAllocator engine = new TrackingAllocator();
    private final JTextField plateField = new JTextField(10);
    private final JComboBox<ElementSize> dropDown = new JComboBox<>(ElementSize.values());
    private final JTextArea logs = new JTextArea(8, 30);
    private final JPanel visualGrid = new JPanel();
    private final Map<Integer, JLabel> graphicalCards = new HashMap<>();

    public SmartParkingApp() {
        engine.registerSpot(101, ElementSize.SMALL);
        engine.registerSpot(102, ElementSize.SMALL);
        engine.registerSpot(201, ElementSize.MEDIUM);
        engine.registerSpot(202, ElementSize.MEDIUM);
        engine.registerSpot(301, ElementSize.LARGE);

        setTitle("Theme E3: Priority Queue Allocation App");
        setSize(750, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        controls.setBorder(BorderFactory.createTitledBorder("Control Terminal"));
        controls.add(new JLabel("Plate ID:")); controls.add(plateField);
        controls.add(new JLabel("Size Class:")); controls.add(dropDown);

        JButton btnPark = new JButton("Park Car");
        JButton btnExit = new JButton("Release");
        controls.add(btnPark); controls.add(btnExit);
        add(controls, BorderLayout.NORTH);

        visualGrid.setLayout(new GridLayout(2, 3, 12, 12));
        visualGrid.setBorder(BorderFactory.createTitledBorder("Lot Real-Time Allocation Matrix"));
        for (AllocationSpot spot : engine.fetchList()) {
            JLabel card = new JLabel("<html><center><b>Spot " + spot.getId() + "</b><br>" + spot.getSize() + "<br>[VACANT]</center></html>", SwingConstants.CENTER);
            card.setOpaque(true); card.setBackground(new Color(46, 204, 113)); card.setForeground(Color.WHITE);
            card.setBorder(BorderFactory.createLineBorder(Color.DARK_GRAY, 2));
            graphicalCards.put(spot.getId(), card); visualGrid.add(card);
        }
        add(visualGrid, BorderLayout.CENTER);

        logs.setEditable(false); logs.setBackground(new Color(240, 240, 240));
        JScrollPane scroller = new JScrollPane(logs);
        scroller.setBorder(BorderFactory.createTitledBorder("Operational Output Stream"));
        add(scroller, BorderLayout.SOUTH);

        btnPark.addActionListener(e -> {
            String plate = plateField.getText().trim().toUpperCase();
            if (plate.isEmpty()) { logs.append("⚠️ Input error: Plate cannot be empty.\n"); return; }
            AllocationSpot res = engine.allocateVehicle(plate, (ElementSize) dropDown.getSelectedItem());
            if (res != null) {
                logs.append("✅ Allocated [" + plate + "] to optimal Spot " + res.getId() + "\n");
                JLabel lbl = graphicalCards.get(res.getId());
                lbl.setBackground(new Color(231, 76, 60));
                lbl.setText("<html><center><b>Spot " + res.getId() + "</b><br>" + plate + "<br>[OCCUPIED]</center></html>");
                plateField.setText("");
            } else { logs.append("❌ Core Exception: Allocation failure, no matching spots found.\n"); }
        });

        btnExit.addActionListener(e -> {
            String plate = plateField.getText().trim().toUpperCase();
            AllocationSpot match = engine.findByPlate(plate);
            if (match != null && engine.removeVehicle(plate)) {
                logs.append("🔄 Extracted [" + plate + "]. Heap reclaiming Spot " + match.getId() + "\n");
                JLabel lbl = graphicalCards.get(match.getId());
                lbl.setBackground(new Color(46, 204, 113));
                lbl.setText("<html><center><b>Spot " + match.getId() + "</b><br>" + match.getSize() + "<br>[VACANT]</center></html>");
                plateField.setText("");
            } else { logs.append("❌ Query Alert: Vehicle target signature not indexed.\n"); }
        });
    }

    public static void main(String[] args) { SwingUtilities.invokeLater(() -> new SmartParkingApp().setVisible(true)); }
}