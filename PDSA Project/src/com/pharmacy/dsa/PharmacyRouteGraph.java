package com.pharmacy.dsa;

/**
 * Custom Weighted Undirected Graph with Dijkstra's Shortest Path Algorithm — O((V + E) log V)
 * using a custom array-based Binary Min-Heap Priority Queue and zero java.util collections.
 * Models a demo pharmacy & medical district delivery network with optional live traffic rerouting.
 */
public class PharmacyRouteGraph {

    public static class LocationNode {
        private final int id;
        private final String name;
        private final String category; // HQ, PHARMACY, HOSPITAL, CLINIC, DEPOT, LAB
        private final double normX;    // 0.0 .. 1.0 map coordinate
        private final double normY;

        public LocationNode(int id, String name, String category, double normX, double normY) {
            this.id = id;
            this.name = name;
            this.category = category;
            this.normX = normX;
            this.normY = normY;
        }

        public int getId() { return id; }
        public String getName() { return name; }
        public String getCategory() { return category; }
        public double getNormX() { return normX; }
        public double getNormY() { return normY; }

        @Override
        public String toString() {
            return name;
        }
    }

    public static class RoadEdge {
        private final int fromId;
        private final int toId;
        private final double baseDistanceKm;
        private final double trafficPenaltyKm;

        public RoadEdge(int fromId, int toId, double baseDistanceKm, double trafficPenaltyKm) {
            this.fromId = fromId;
            this.toId = toId;
            this.baseDistanceKm = baseDistanceKm;
            this.trafficPenaltyKm = trafficPenaltyKm;
        }

        public int getFromId() { return fromId; }
        public int getToId() { return toId; }
        public double getBaseDistanceKm() { return baseDistanceKm; }
        public double getTrafficPenaltyKm() { return trafficPenaltyKm; }
        public boolean isTrafficSensitive() { return trafficPenaltyKm > 0.0; }
        public double getEffectiveWeight(boolean trafficActive) {
            return trafficActive ? (baseDistanceKm + trafficPenaltyKm) : baseDistanceKm;
        }
    }

    public static class DijkstraResult {
        private final int sourceId;
        private final int targetId;
        private final int[] pathNodeIds;
        private final String[] pathNames;
        private final double totalDistanceKm;
        private final double[] allDistances;
        private final int[] allPredecessors;
        private final long durationNs;

        public DijkstraResult(
                int sourceId,
                int targetId,
                int[] pathNodeIds,
                String[] pathNames,
                double totalDistanceKm,
                double[] allDistances,
                int[] allPredecessors,
                long durationNs) {
            this.sourceId = sourceId;
            this.targetId = targetId;
            this.pathNodeIds = pathNodeIds;
            this.pathNames = pathNames;
            this.totalDistanceKm = totalDistanceKm;
            this.allDistances = allDistances;
            this.allPredecessors = allPredecessors;
            this.durationNs = durationNs;
        }

        public int getSourceId() { return sourceId; }
        public int getTargetId() { return targetId; }
        public int[] getPathNodeIds() { return pathNodeIds; }
        public String[] getPathNames() { return pathNames; }
        public double getTotalDistanceKm() { return totalDistanceKm; }
        public double[] getAllDistances() { return allDistances; }
        public int[] getAllPredecessors() { return allPredecessors; }
        public long getDurationNs() { return durationNs; }
        public int getEstimatedMinutes() {
            return Math.max(1, (int) Math.round(totalDistanceKm * 2.4));
        }
    }

    // Adjacency list linked node
    private static class AdjEdge {
        final int to;
        final RoadEdge road;
        AdjEdge next;

        AdjEdge(int to, RoadEdge road, AdjEdge next) {
            this.to = to;
            this.road = road;
            this.next = next;
        }
    }

    // Custom Binary Min-Heap Priority Queue for Dijkstra (zero java.util.PriorityQueue)
    private static class DistMinHeap {
        private int[] nodeIds;
        private double[] dists;
        private int size;

        DistMinHeap(int cap) {
            int c = Math.max(16, cap);
            this.nodeIds = new int[c];
            this.dists = new double[c];
            this.size = 0;
        }

        boolean isEmpty() {
            return size == 0;
        }

        void push(int nodeId, double dist) {
            if (size == nodeIds.length) {
                int[] nextIds = new int[nodeIds.length * 2];
                double[] nextDists = new double[dists.length * 2];
                for (int i = 0; i < size; i++) {
                    nextIds[i] = nodeIds[i];
                    nextDists[i] = dists[i];
                }
                nodeIds = nextIds;
                dists = nextDists;
            }
            int idx = size++;
            nodeIds[idx] = nodeId;
            dists[idx] = dist;
            while (idx > 0) {
                int parent = (idx - 1) / 2;
                if (dists[idx] < dists[parent]) {
                    swap(idx, parent);
                    idx = parent;
                } else {
                    break;
                }
            }
        }

        int popMinNode() {
            int top = nodeIds[0];
            size--;
            nodeIds[0] = nodeIds[size];
            dists[0] = dists[size];
            int idx = 0;
            while (true) {
                int left = 2 * idx + 1;
                int right = 2 * idx + 2;
                int smallest = idx;
                if (left < size && dists[left] < dists[smallest]) {
                    smallest = left;
                }
                if (right < size && dists[right] < dists[smallest]) {
                    smallest = right;
                }
                if (smallest != idx) {
                    swap(idx, smallest);
                    idx = smallest;
                } else {
                    break;
                }
            }
            return top;
        }

        double peekMinDist() {
            return dists[0];
        }

        private void swap(int a, int b) {
            int ti = nodeIds[a];
            nodeIds[a] = nodeIds[b];
            nodeIds[b] = ti;
            double td = dists[a];
            dists[a] = dists[b];
            dists[b] = td;
        }
    }

    private LocationNode[] nodes;
    private AdjEdge[] adjList;
    private int nodeCount;
    private RoadEdge[] allRoads;
    private int roadCount;
    private boolean trafficCongestionActive;

    public PharmacyRouteGraph(int capacity) {
        int cap = Math.max(16, capacity);
        this.nodes = new LocationNode[cap];
        this.adjList = new AdjEdge[cap];
        this.nodeCount = 0;
        this.allRoads = new RoadEdge[cap * 2];
        this.roadCount = 0;
        this.trafficCongestionActive = false;
    }

    public int addLocation(String name, String category, double normX, double normY) {
        if (nodeCount == nodes.length) {
            int nextCap = nodes.length * 2;
            LocationNode[] nextNodes = new LocationNode[nextCap];
            AdjEdge[] nextAdj = new AdjEdge[nextCap];
            for (int i = 0; i < nodeCount; i++) {
                nextNodes[i] = nodes[i];
                nextAdj[i] = adjList[i];
            }
            nodes = nextNodes;
            adjList = nextAdj;
        }
        int id = nodeCount++;
        nodes[id] = new LocationNode(id, name, category, normX, normY);
        return id;
    }

    public void addRoad(int fromId, int toId, double distanceKm, double trafficPenaltyKm) {
        if (fromId < 0 || fromId >= nodeCount || toId < 0 || toId >= nodeCount || fromId == toId) {
            return;
        }
        RoadEdge road = new RoadEdge(fromId, toId, distanceKm, trafficPenaltyKm);
        if (roadCount == allRoads.length) {
            RoadEdge[] next = new RoadEdge[allRoads.length * 2];
            for (int i = 0; i < roadCount; i++) {
                next[i] = allRoads[i];
            }
            allRoads = next;
        }
        allRoads[roadCount++] = road;
        adjList[fromId] = new AdjEdge(toId, road, adjList[fromId]);
        adjList[toId] = new AdjEdge(fromId, road, adjList[toId]);
    }

    public void setTrafficCongestionActive(boolean active) {
        this.trafficCongestionActive = active;
    }

    public boolean isTrafficCongestionActive() {
        return trafficCongestionActive;
    }

    public LocationNode[] getAllLocations() {
        LocationNode[] out = new LocationNode[nodeCount];
        for (int i = 0; i < nodeCount; i++) {
            out[i] = nodes[i];
        }
        return out;
    }

    public RoadEdge[] getAllRoads() {
        RoadEdge[] out = new RoadEdge[roadCount];
        for (int i = 0; i < roadCount; i++) {
            out[i] = allRoads[i];
        }
        return out;
    }

    public int getLocationCount() {
        return nodeCount;
    }

    /**
     * Runs Dijkstra's Shortest Path Algorithm in O((V + E) log V) using our custom Binary Min-Heap.
     */
    public DijkstraResult computeShortestPath(int sourceId, int targetId) {
        long t0 = System.nanoTime();
        double[] dist = new double[nodeCount];
        int[] prev = new int[nodeCount];
        boolean[] settled = new boolean[nodeCount];

        for (int i = 0; i < nodeCount; i++) {
            dist[i] = Double.POSITIVE_INFINITY;
            prev[i] = -1;
        }

        if (sourceId >= 0 && sourceId < nodeCount) {
            dist[sourceId] = 0.0;
            DistMinHeap pq = new DistMinHeap(nodeCount * 2);
            pq.push(sourceId, 0.0);

            while (!pq.isEmpty()) {
                double d = pq.peekMinDist();
                int u = pq.popMinNode();
                if (settled[u] || d > dist[u]) {
                    continue;
                }
                settled[u] = true;

                AdjEdge edge = adjList[u];
                while (edge != null) {
                    int v = edge.to;
                    if (!settled[v]) {
                        double weight = edge.road.getEffectiveWeight(trafficCongestionActive);
                        double cand = dist[u] + weight;
                        if (cand < dist[v]) {
                            dist[v] = cand;
                            prev[v] = u;
                            pq.push(v, cand);
                        }
                    }
                    edge = edge.next;
                }
            }
        }

        // Reconstruct shortest path from targetId back to sourceId
        int[] pathIds = new int[0];
        String[] pathNames = new String[0];
        double totalKm = (targetId >= 0 && targetId < nodeCount) ? dist[targetId] : Double.POSITIVE_INFINITY;

        if (targetId >= 0 && targetId < nodeCount && !Double.isInfinite(totalKm)) {
            int len = 0;
            int cur = targetId;
            while (cur != -1) {
                len++;
                cur = prev[cur];
            }
            pathIds = new int[len];
            pathNames = new String[len];
            cur = targetId;
            for (int i = len - 1; i >= 0; i--) {
                pathIds[i] = cur;
                pathNames[i] = nodes[cur].getName();
                cur = prev[cur];
            }
        }

        long elapsed = System.nanoTime() - t0;
        return new DijkstraResult(sourceId, targetId, pathIds, pathNames, totalKm, dist, prev, elapsed);
    }

    /**
     * Runs Dijkstra from sourceId and automatically finds the closest partner pharmacy (category "PHARMACY").
     */
    public DijkstraResult findClosestPartnerPharmacy(int sourceId) {
        DijkstraResult scan = computeShortestPath(sourceId, sourceId);
        double[] dists = scan.getAllDistances();
        int bestId = -1;
        double bestDist = Double.POSITIVE_INFINITY;

        for (int i = 0; i < nodeCount; i++) {
            if (i != sourceId && "PHARMACY".equalsIgnoreCase(nodes[i].getCategory()) && dists[i] < bestDist) {
                bestDist = dists[i];
                bestId = i;
            }
        }
        if (bestId == -1) {
            bestId = (sourceId == 0 && nodeCount > 1) ? 1 : 0;
        }
        return computeShortestPath(sourceId, bestId);
    }
}
