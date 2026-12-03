package com.pharmacy.service;

import com.pharmacy.dsa.ActionStack;
import com.pharmacy.dsa.DosageSequenceGraph;
import com.pharmacy.dsa.DrugInteractionGraph;
import com.pharmacy.dsa.ExpiryMinHeap;
import com.pharmacy.dsa.MedicineDynamicList;
import com.pharmacy.dsa.MedicineHashTable;
import com.pharmacy.dsa.MergeSorter;
import com.pharmacy.dsa.PatientCircularQueue;
import com.pharmacy.dsa.PharmacyRouteGraph;
import com.pharmacy.dsa.PrefixBinarySearch;
import com.pharmacy.dsa.SalesDoublyLinkedList;
import com.pharmacy.model.ActionRecord;
import com.pharmacy.model.InteractionEdge;
import com.pharmacy.model.MedicineBatch;
import com.pharmacy.model.PatientTicket;
import com.pharmacy.model.SaleRecord;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Central business service coordinating all 10 custom DSA structures without any java.util collections.
 */
public class PharmacyEngine {

    public static class CartItem {
        private final MedicineBatch batch;
        private int quantity;

        public CartItem(MedicineBatch batch, int quantity) {
            this.batch = batch;
            this.quantity = quantity;
        }

        public MedicineBatch getBatch() {
            return batch;
        }

        public int getQuantity() {
            return quantity;
        }

        public void setQuantity(int quantity) {
            this.quantity = quantity;
        }

        public double getLineTotal() {
            return batch.getUnitPrice() * quantity;
        }
    }

    public static class BenchmarkRow {
        private final String structureName;
        private final String operation;
        private final String bigO;
        private final long durationNs;

        public BenchmarkRow(String structureName, String operation, String bigO, long durationNs) {
            this.structureName = structureName;
            this.operation = operation;
            this.bigO = bigO;
            this.durationNs = durationNs;
        }

        public String getStructureName() {
            return structureName;
        }

        public String getOperation() {
            return operation;
        }

        public String getBigO() {
            return bigO;
        }

        public long getDurationNs() {
            return durationNs;
        }
    }

    private final MedicineDynamicList inventoryList;
    private final MedicineHashTable batchLookupTable;
    private final ExpiryMinHeap expiryHeap;
    private final PatientCircularQueue patientQueue;
    private final SalesDoublyLinkedList salesHistory;
    private final DrugInteractionGraph interactionGraph;
    private final DosageSequenceGraph dosageGraph;
    private final PharmacyRouteGraph routeGraph;

    private final ActionStack undoStack;
    private final ActionStack redoStack;

    private CartItem[] cart;
    private int cartSize;
    private PatientTicket currentPatient;
    private int invoiceCounter = 1004;
    private int ticketCounter = 105;

    public PharmacyEngine() {
        this.inventoryList = new MedicineDynamicList(16);
        this.batchLookupTable = new MedicineHashTable(32);
        this.expiryHeap = new ExpiryMinHeap(16);
        this.patientQueue = new PatientCircularQueue(16);
        this.salesHistory = new SalesDoublyLinkedList();
        this.interactionGraph = new DrugInteractionGraph(24);
        this.dosageGraph = new DosageSequenceGraph(24);
        this.routeGraph = new PharmacyRouteGraph(16);

        this.undoStack = new ActionStack(32);
        this.redoStack = new ActionStack(32);
        this.cart = new CartItem[16];
        this.cartSize = 0;

        seedSampleData();
    }

    private void seedSampleData() {
        // 10 realistic pharmacy medicine batches
        addBatch(new MedicineBatch("B-101", "Coumadin 5mg", "Warfarin", "Rack A-01", 18.50, 45, 12));
        addBatch(new MedicineBatch("B-102", "Ecotrin 81mg", "Aspirin", "Rack A-04", 6.20, 120, 40));
        addBatch(new MedicineBatch("B-103", "Advil 400mg", "Ibuprofen", "Rack B-02", 8.75, 95, 25));
        addBatch(new MedicineBatch("B-104", "Amoxil 500mg", "Amoxicillin", "Rack C-01", 14.00, 60, 5));
        addBatch(new MedicineBatch("B-105", "Prilosec 20mg", "Omeprazole", "Rack C-05", 11.30, 80, 18));
        addBatch(new MedicineBatch("B-106", "Panadol 500mg", "Paracetamol", "Rack B-06", 4.50, 200, 90));
        addBatch(new MedicineBatch("B-107", "Lipitor 20mg", "Atorvastatin", "Rack D-02", 24.00, 35, 9));
        addBatch(new MedicineBatch("B-108", "Biaxin 500mg", "Clarithromycin", "Rack D-08", 29.50, 25, 3));
        addBatch(new MedicineBatch("B-109", "Glucophage 500mg", "Metformin", "Rack E-01", 9.80, 140, 65));
        addBatch(new MedicineBatch("B-110", "Ciproxin 500mg", "Ciprofloxacin", "Rack E-04", 21.40, 50, 15));

        // Clinical Drug-Interaction Graph (Undirected)
        interactionGraph.addInteraction("Warfarin", "Aspirin", InteractionEdge.SEVERE,
                "SEVERE: Concurrent Warfarin + Aspirin markedly increases risk of GI/intracranial hemorrhage.");
        interactionGraph.addInteraction("Warfarin", "Ibuprofen", InteractionEdge.SEVERE,
                "SEVERE: NSAIDs displace Warfarin from plasma proteins & impair platelets; avoid combination.");
        interactionGraph.addInteraction("Atorvastatin", "Clarithromycin", InteractionEdge.SEVERE,
                "SEVERE: Clarithromycin inhibits CYP3A4, risking severe Atorvastatin myopathy/rhabdomyolysis.");
        interactionGraph.addInteraction("Aspirin", "Ibuprofen", InteractionEdge.MODERATE,
                "MODERATE: Ibuprofen may antagonize the cardioprotective antiplatelet effect of Aspirin.");
        interactionGraph.addInteraction("Ciprofloxacin", "Warfarin", InteractionEdge.MODERATE,
                "MODERATE: Ciprofloxacin may potentiate Warfarin anticoagulation; monitor INR closely.");
        interactionGraph.addInteraction("Omeprazole", "Atorvastatin", InteractionEdge.MILD,
                "MILD: Minor absorption shift possible; monitor lipid response.");

        // Safe Dosage Sequence Rules (DAG)
        dosageGraph.addSequenceRule("Amoxicillin", "Omeprazole");
        dosageGraph.addSequenceRule("Omeprazole", "Ibuprofen");
        dosageGraph.addSequenceRule("Paracetamol", "Ciprofloxacin");
        dosageGraph.addSequenceRule("Metformin", "Atorvastatin");

        // 4 waiting patients in Circular Queue
        patientQueue.enqueue(new PatientTicket("T-101", "Kamala Perera", new String[]{"B-104", "B-105"}));
        patientQueue.enqueue(new PatientTicket("T-102", "Nimal Silva", new String[]{"B-101", "B-102"}));
        patientQueue.enqueue(new PatientTicket("T-103", "Ayesha Fernando", new String[]{"B-106", "B-110"}));
        patientQueue.enqueue(new PatientTicket("T-104", "Ruwan Jayasinghe", new String[]{"B-107", "B-109"}));

        // 3 initial completed sales in Doubly Linked List
        salesHistory.addLast(new SaleRecord("INV-1001", "Saman Kumara", "Panadol 500mg x2, Amoxil 500mg x1", 23.00, "2026-12-01 09:15"));
        salesHistory.addLast(new SaleRecord("INV-1002", "Dilani Wijeratne", "Prilosec 20mg x1, Glucophage 500mg x2", 30.90, "2026-12-01 10:02"));
        salesHistory.addLast(new SaleRecord("INV-1003", "Kasun Mendis", "Lipitor 20mg x1", 24.00, "2026-12-01 11:20"));

        // Demo Medical District Weighted Graph for Dijkstra's Shortest Path (LO4)
        int hq = routeGraph.addLocation("SmartPharmacy HQ", "HQ", 0.13, 0.50);
        int depot = routeGraph.addLocation("Central Med Depot", "DEPOT", 0.37, 0.22);
        int clinic = routeGraph.addLocation("City Care Clinic", "CLINIC", 0.39, 0.54);
        int lakeside = routeGraph.addLocation("Lakeside Pharmacy", "PHARMACY", 0.32, 0.82);
        int northRx = routeGraph.addLocation("Colombo North Rx", "PHARMACY", 0.64, 0.18);
        int genHosp = routeGraph.addLocation("General Hospital", "HOSPITAL", 0.66, 0.48);
        int metroLab = routeGraph.addLocation("Metro Lab Supply", "LAB", 0.62, 0.80);
        int heartCtr = routeGraph.addLocation("Heart Care Center", "HOSPITAL", 0.87, 0.28);
        int southRx = routeGraph.addLocation("Southside Pharmacy", "PHARMACY", 0.86, 0.72);

        routeGraph.addRoad(hq, depot, 2.4, 0.0);
        routeGraph.addRoad(hq, clinic, 1.6, 6.5);      // Main Avenue (traffic-sensitive!)
        routeGraph.addRoad(hq, lakeside, 2.1, 0.0);
        routeGraph.addRoad(depot, clinic, 1.5, 0.0);
        routeGraph.addRoad(depot, northRx, 2.2, 0.0);
        routeGraph.addRoad(depot, genHosp, 3.1, 0.0);
        routeGraph.addRoad(clinic, genHosp, 1.9, 4.0); // Main Avenue continuation (traffic-sensitive!)
        routeGraph.addRoad(clinic, metroLab, 2.3, 0.0);
        routeGraph.addRoad(lakeside, clinic, 1.8, 0.0);
        routeGraph.addRoad(lakeside, metroLab, 2.6, 0.0);
        routeGraph.addRoad(northRx, genHosp, 2.0, 0.0);
        routeGraph.addRoad(northRx, heartCtr, 2.5, 0.0);
        routeGraph.addRoad(genHosp, heartCtr, 2.1, 0.0);
        routeGraph.addRoad(genHosp, metroLab, 1.7, 0.0);
        routeGraph.addRoad(genHosp, southRx, 2.4, 0.0);
        routeGraph.addRoad(metroLab, southRx, 1.9, 0.0);
        routeGraph.addRoad(heartCtr, southRx, 2.8, 0.0);
    }

    public boolean addBatch(MedicineBatch batch) {
        if (batch == null || batch.getBatchId() == null || batch.getBatchId().trim().isEmpty()) {
            return false;
        }
        if (batchLookupTable.containsKey(batch.getBatchId())) {
            return false;
        }
        inventoryList.add(batch);
        batchLookupTable.put(batch.getBatchId(), batch);
        expiryHeap.insert(batch);
        return true;
    }

    public MedicineBatch extractPriorityBatch() {
        MedicineBatch top = expiryHeap.extractMin();
        if (top != null) {
            if (top.getStockQty() > 1) {
                top.setStockQty(top.getStockQty() - 1);
                expiryHeap.insert(top);
            } else {
                top.setStockQty(0);
            }
        }
        return top;
    }

    public MedicineBatch[] getPrioritySnapshot() {
        return expiryHeap.getSortedSnapshot();
    }

    public MedicineBatch[] getAllBatches() {
        return inventoryList.toArray();
    }

    public MedicineBatch[] getSortedBatches(MergeSorter.SortBy criteria) {
        return MergeSorter.sort(inventoryList.toArray(), criteria);
    }

    public MedicineBatch[] searchByPrefix(String prefix) {
        return PrefixBinarySearch.searchByPrefix(inventoryList.toArray(), prefix);
    }

    public MedicineBatch lookupByBatchId(String batchId) {
        return batchLookupTable.get(batchId);
    }

    public PatientTicket callNextPatient() {
        currentPatient = patientQueue.dequeue();
        return currentPatient;
    }

    public void enqueueWalkInPatient(String name, String[] requestedBatchIds) {
        String ticketNo = "T-" + (ticketCounter++);
        patientQueue.enqueue(new PatientTicket(ticketNo, name, requestedBatchIds));
    }

    public PatientTicket getCurrentPatient() {
        return currentPatient;
    }

    public PatientTicket[] getWaitingPatients() {
        return patientQueue.toArray();
    }

    public boolean addToCart(String batchId, int qty) {
        if (qty <= 0) {
            return false;
        }
        MedicineBatch batch = batchLookupTable.get(batchId);
        if (batch == null) {
            return false;
        }
        int existingQty = getCartQuantityFor(batchId);
        if (existingQty + qty > batch.getStockQty()) {
            return false;
        }
        applyCartDelta(batch, qty);
        undoStack.push(new ActionRecord(ActionRecord.ADD_ITEM, batch.getBatchId(), qty));
        redoStack.clear();
        return true;
    }

    public boolean removeFromCart(String batchId, int qty) {
        if (qty <= 0) {
            return false;
        }
        MedicineBatch batch = batchLookupTable.get(batchId);
        if (batch == null) {
            return false;
        }
        int existingQty = getCartQuantityFor(batchId);
        if (existingQty <= 0) {
            return false;
        }
        int actualRemove = Math.min(existingQty, qty);
        applyCartDelta(batch, -actualRemove);
        undoStack.push(new ActionRecord(ActionRecord.REMOVE_ITEM, batch.getBatchId(), actualRemove));
        redoStack.clear();
        return true;
    }

    public boolean undoLastAction() {
        if (undoStack.isEmpty()) {
            return false;
        }
        ActionRecord action = undoStack.pop();
        MedicineBatch batch = batchLookupTable.get(action.getBatchId());
        if (batch == null) {
            return false;
        }
        if (ActionRecord.ADD_ITEM.equals(action.getActionType())) {
            applyCartDelta(batch, -action.getQuantity());
        } else {
            applyCartDelta(batch, action.getQuantity());
        }
        redoStack.push(action);
        return true;
    }

    public boolean redoLastAction() {
        if (redoStack.isEmpty()) {
            return false;
        }
        ActionRecord action = redoStack.pop();
        MedicineBatch batch = batchLookupTable.get(action.getBatchId());
        if (batch == null) {
            return false;
        }
        if (ActionRecord.ADD_ITEM.equals(action.getActionType())) {
            applyCartDelta(batch, action.getQuantity());
        } else {
            applyCartDelta(batch, -action.getQuantity());
        }
        undoStack.push(action);
        return true;
    }

    public boolean canUndo() {
        return !undoStack.isEmpty();
    }

    public boolean canRedo() {
        return !redoStack.isEmpty();
    }

    public void clearCart() {
        for (int i = 0; i < cartSize; i++) {
            cart[i] = null;
        }
        cartSize = 0;
        undoStack.clear();
        redoStack.clear();
    }

    public CartItem[] getCartItems() {
        CartItem[] result = new CartItem[cartSize];
        for (int i = 0; i < cartSize; i++) {
            result[i] = cart[i];
        }
        return result;
    }

    public double getCartTotal() {
        double total = 0.0;
        for (int i = 0; i < cartSize; i++) {
            total += cart[i].getLineTotal();
        }
        return total;
    }

    public InteractionEdge[] getCartInteractions() {
        String[] ingredients = getCartActiveIngredients();
        return interactionGraph.findInteractionsInCart(ingredients);
    }

    public boolean hasSevereCartInteraction() {
        return interactionGraph.hasSevereInteraction(getCartInteractions());
    }

    /**
     * Returns the shortest unweighted BFS interaction path (minimum hops) between
     * any two active ingredients in the current POS cart.
     */
    public String[] getCartShortestInteractionPath() {
        return interactionGraph.findShortestPathInCart(getCartActiveIngredients());
    }

    public String[] findShortestInteractionPath(String drugA, String drugB) {
        return interactionGraph.findShortestInteractionPath(drugA, drugB);
    }

    public PharmacyRouteGraph getRouteGraph() {
        return routeGraph;
    }

    public PharmacyRouteGraph.DijkstraResult computeShortestDeliveryRoute(int sourceId, int targetId) {
        return routeGraph.computeShortestPath(sourceId, targetId);
    }

    public PharmacyRouteGraph.DijkstraResult findClosestPartnerPharmacy(int sourceId) {
        return routeGraph.findClosestPartnerPharmacy(sourceId);
    }

    public String[] getCartDosageSequence() {
        return dosageGraph.getTopologicalOrderFor(getCartActiveIngredients());
    }

    /**
     * Completes checkout, deducts inventory stock, rebuilds FEFO heap,
     * appends SaleRecord to Doubly Linked List, and clears cart.
     */
    public SaleRecord checkout(String patientNameOverride) {
        if (cartSize == 0 || hasSevereCartInteraction()) {
            return null;
        }
        String patientName = (patientNameOverride != null && !patientNameOverride.trim().isEmpty())
                ? patientNameOverride.trim()
                : (currentPatient != null ? currentPatient.getPatientName() : "Walk-In Patient");

        StringBuilder summary = new StringBuilder();
        double total = 0.0;

        for (int i = 0; i < cartSize; i++) {
            CartItem item = cart[i];
            MedicineBatch b = item.getBatch();
            int newStock = Math.max(0, b.getStockQty() - item.getQuantity());
            b.setStockQty(newStock);
            total += item.getLineTotal();

            if (i > 0) {
                summary.append(", ");
            }
            summary.append(b.getDrugName()).append(" x").append(item.getQuantity());
        }

        expiryHeap.rebuildFrom(inventoryList.toArray());

        String invoiceId = "INV-" + (invoiceCounter++);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"));
        SaleRecord record = new SaleRecord(invoiceId, patientName, summary.toString(), total, timestamp);
        salesHistory.addLast(record);

        clearCart();
        currentPatient = null;
        return record;
    }

    public SaleRecord[] getSalesHistory(boolean newestFirst) {
        return newestFirst ? salesHistory.getNewestFirst() : salesHistory.getOldestFirst();
    }

    public int getTotalInventoryUnits() {
        MedicineBatch[] all = inventoryList.toArray();
        int sum = 0;
        for (int i = 0; i < all.length; i++) {
            sum += all[i].getStockQty();
        }
        return sum;
    }

    public int getExpiringSoonCount(int thresholdDays) {
        MedicineBatch[] all = inventoryList.toArray();
        int count = 0;
        for (int i = 0; i < all.length; i++) {
            if (all[i].getStockQty() > 0 && all[i].getDaysUntilExpiry() <= thresholdDays) {
                count++;
            }
        }
        return count;
    }

    public int getBatchCount() {
        return inventoryList.size();
    }

    public int getWaitingPatientCount() {
        return patientQueue.size();
    }

    public int getSalesCount() {
        return salesHistory.size();
    }

    /**
     * Measures real nanosecond execution times across all custom DSA structures.
     */
    public BenchmarkRow[] runLiveBenchmark() {
        final int N = 1000;
        MedicineBatch[] synthetic = new MedicineBatch[N];
        for (int i = 0; i < N; i++) {
            synthetic[i] = new MedicineBatch(
                    "SYN-" + (1000 + i),
                    "Med_" + (N - i),
                    "Ingredient_" + (i % 50),
                    "Rack Z-" + (i % 20),
                    10.0 + (i % 40),
                    20 + (i % 100),
                    1 + (i % 365)
            );
        }

        BenchmarkRow[] rows = new BenchmarkRow[11];

        // 1. MedicineDynamicList
        long t0 = System.nanoTime();
        MedicineDynamicList dyn = new MedicineDynamicList(16);
        for (int i = 0; i < N; i++) {
            dyn.add(synthetic[i]);
        }
        long t1 = System.nanoTime();
        rows[0] = new BenchmarkRow("MedicineDynamicList", "Insert " + N + " batches", "O(1) amortized", t1 - t0);

        // 2. ExpiryMinHeap
        t0 = System.nanoTime();
        ExpiryMinHeap heap = new ExpiryMinHeap(16);
        for (int i = 0; i < N; i++) {
            heap.insert(synthetic[i]);
        }
        heap.extractMin();
        t1 = System.nanoTime();
        rows[1] = new BenchmarkRow("ExpiryMinHeap", "Insert " + N + " + Extract-Min", "O(log n)", t1 - t0);

        // 3. MergeSorter
        t0 = System.nanoTime();
        MedicineBatch[] sorted = MergeSorter.sort(synthetic, MergeSorter.SortBy.NAME);
        t1 = System.nanoTime();
        rows[2] = new BenchmarkRow("MergeSorter", "Sort " + N + " batches by NAME", "O(n log n)", t1 - t0);

        // 4. PrefixBinarySearch
        t0 = System.nanoTime();
        PrefixBinarySearch.searchByPrefix(sorted, "Med_5");
        t1 = System.nanoTime();
        rows[3] = new BenchmarkRow("PrefixBinarySearch", "Prefix search in " + N + " items", "O(log n + k)", t1 - t0);

        // 5. MedicineHashTable
        MedicineHashTable table = new MedicineHashTable(32);
        for (int i = 0; i < N; i++) {
            table.put(synthetic[i].getBatchId(), synthetic[i]);
        }
        t0 = System.nanoTime();
        for (int i = 0; i < 100; i++) {
            table.get("SYN-" + (1000 + i * 7));
        }
        t1 = System.nanoTime();
        rows[4] = new BenchmarkRow("MedicineHashTable", "100 Batch ID lookups", "O(1) avg", t1 - t0);

        // 6. ActionStack
        t0 = System.nanoTime();
        ActionStack stack = new ActionStack(16);
        for (int i = 0; i < N; i++) {
            stack.push(new ActionRecord(ActionRecord.ADD_ITEM, "SYN-1000", 1));
        }
        for (int i = 0; i < N; i++) {
            stack.pop();
        }
        t1 = System.nanoTime();
        rows[5] = new BenchmarkRow("ActionStack", N + " push + " + N + " pop ops", "O(1)", t1 - t0);

        // 7. PatientCircularQueue
        t0 = System.nanoTime();
        PatientCircularQueue queue = new PatientCircularQueue(16);
        for (int i = 0; i < N; i++) {
            queue.enqueue(new PatientTicket("T-" + i, "Patient " + i, new String[0]));
        }
        for (int i = 0; i < N; i++) {
            queue.dequeue();
        }
        t1 = System.nanoTime();
        rows[6] = new BenchmarkRow("PatientCircularQueue", N + " enqueue + dequeue", "O(1)", t1 - t0);

        // 8. SalesDoublyLinkedList
        t0 = System.nanoTime();
        SalesDoublyLinkedList dll = new SalesDoublyLinkedList();
        for (int i = 0; i < N; i++) {
            dll.addLast(new SaleRecord("INV-" + i, "Patient", "Summary", 15.0, "2026-12-01"));
        }
        dll.getNewestFirst();
        t1 = System.nanoTime();
        rows[7] = new BenchmarkRow("SalesDoublyLinkedList", "Insert " + N + " + reverse traverse", "O(1) / O(n)", t1 - t0);

        // 9. DrugInteractionGraph
        t0 = System.nanoTime();
        interactionGraph.findInteractionsInCart(new String[]{"Warfarin", "Aspirin", "Ibuprofen", "Omeprazole"});
        interactionGraph.findShortestInteractionPath("Aspirin", "Ciprofloxacin");
        t1 = System.nanoTime();
        rows[8] = new BenchmarkRow("DrugInteractionGraph", "BFS Shortest Path & Interaction", "O(V + E)", t1 - t0);

        // 10. DosageSequenceGraph
        t0 = System.nanoTime();
        dosageGraph.hasCycleDFS();
        dosageGraph.getTopologicalOrder();
        t1 = System.nanoTime();
        rows[9] = new BenchmarkRow("DosageSequenceGraph", "DFS cycle check + Topo Sort", "O(V + E)", t1 - t0);

        // 11. PharmacyRouteGraph (Dijkstra)
        t0 = System.nanoTime();
        routeGraph.computeShortestPath(0, 5);
        routeGraph.findClosestPartnerPharmacy(0);
        t1 = System.nanoTime();
        rows[10] = new BenchmarkRow("PharmacyRouteGraph", "Dijkstra Shortest Path (MinHeap)", "O((V+E) log V)", t1 - t0);

        return rows;
    }

    private String[] getCartActiveIngredients() {
        String[] ingredients = new String[cartSize];
        for (int i = 0; i < cartSize; i++) {
            ingredients[i] = cart[i].getBatch().getActiveIngredient();
        }
        return ingredients;
    }

    private int getCartQuantityFor(String batchId) {
        for (int i = 0; i < cartSize; i++) {
            if (cart[i].getBatch().getBatchId().equalsIgnoreCase(batchId)) {
                return cart[i].getQuantity();
            }
        }
        return 0;
    }

    private void applyCartDelta(MedicineBatch batch, int delta) {
        for (int i = 0; i < cartSize; i++) {
            if (cart[i].getBatch().getBatchId().equalsIgnoreCase(batch.getBatchId())) {
                int updated = cart[i].getQuantity() + delta;
                if (updated <= 0) {
                    for (int j = i; j < cartSize - 1; j++) {
                        cart[j] = cart[j + 1];
                    }
                    cart[--cartSize] = null;
                } else {
                    cart[i].setQuantity(updated);
                }
                return;
            }
        }
        if (delta > 0) {
            if (cartSize == cart.length) {
                CartItem[] next = new CartItem[cart.length * 2];
                for (int i = 0; i < cartSize; i++) {
                    next[i] = cart[i];
                }
                cart = next;
            }
            cart[cartSize++] = new CartItem(batch, delta);
        }
    }
}
