package com.pharmacy.dsa;

import com.pharmacy.model.InteractionEdge;

/**
 * Custom Undirected Graph using Adjacency Lists + BFS traversal (O(V + E))
 * to detect clinical drug-to-drug interactions among active ingredients in the cart.
 */
public class DrugInteractionGraph {

    private static class AdjNode {
        final int targetVertex;
        final InteractionEdge edge;
        AdjNode next;

        AdjNode(int targetVertex, InteractionEdge edge, AdjNode next) {
            this.targetVertex = targetVertex;
            this.edge = edge;
            this.next = next;
        }
    }

    private String[] vertices;
    private AdjNode[] adjList;
    private int vertexCount;

    public DrugInteractionGraph(int initialCapacity) {
        int cap = Math.max(16, initialCapacity);
        this.vertices = new String[cap];
        this.adjList = new AdjNode[cap];
        this.vertexCount = 0;
    }

    public DrugInteractionGraph() {
        this(24);
    }

    public void addInteraction(String drugA, String drugB, String severity, String warningMessage) {
        if (drugA == null || drugB == null) {
            return;
        }
        String a = drugA.trim();
        String b = drugB.trim();
        if (a.isEmpty() || b.isEmpty() || a.equalsIgnoreCase(b)) {
            return;
        }
        int idxA = getOrAddVertex(a);
        int idxB = getOrAddVertex(b);

        InteractionEdge edge = new InteractionEdge(a, b, severity, warningMessage);
        adjList[idxA] = new AdjNode(idxB, edge, adjList[idxA]);
        adjList[idxB] = new AdjNode(idxA, edge, adjList[idxB]);
    }

    /**
     * Runs BFS starting from each active ingredient in the cart to discover
     * any direct interaction edges connecting two ingredients present in the cart.
     */
    public InteractionEdge[] findInteractionsInCart(String[] activeIngredients) {
        if (activeIngredients == null || activeIngredients.length < 2 || vertexCount == 0) {
            return new InteractionEdge[0];
        }

        boolean[] inCart = new boolean[vertexCount];
        for (int i = 0; i < activeIngredients.length; i++) {
            int idx = findVertexIndex(activeIngredients[i]);
            if (idx != -1) {
                inCart[idx] = true;
            }
        }

        InteractionEdge[] found = new InteractionEdge[vertexCount * 2 + 8];
        int foundCount = 0;

        boolean[] visited = new boolean[vertexCount];
        int[] queue = new int[vertexCount];

        for (int start = 0; start < vertexCount; start++) {
            if (!inCart[start] || visited[start]) {
                continue;
            }
            int head = 0;
            int tail = 0;
            queue[tail++] = start;
            visited[start] = true;

            while (head < tail) {
                int u = queue[head++];
                AdjNode curr = adjList[u];
                while (curr != null) {
                    int v = curr.targetVertex;
                    if (inCart[u] && inCart[v] && u < v) {
                        if (foundCount == found.length) {
                            found = growEdgeArray(found);
                        }
                        found[foundCount++] = curr.edge;
                    }
                    if (!visited[v] && inCart[v]) {
                        visited[v] = true;
                        queue[tail++] = v;
                    }
                    curr = curr.next;
                }
            }
        }

        InteractionEdge[] result = new InteractionEdge[foundCount];
        for (int i = 0; i < foundCount; i++) {
            result[i] = found[i];
        }
        return result;
    }

    public boolean hasSevereInteraction(InteractionEdge[] edges) {
        if (edges == null) {
            return false;
        }
        for (int i = 0; i < edges.length; i++) {
            if (InteractionEdge.SEVERE.equalsIgnoreCase(edges[i].getSeverity())) {
                return true;
            }
        }
        return false;
    }

    /**
     * Finds the shortest unweighted interaction path (minimum hops) between two active ingredients
     * using Breadth-First Search (BFS) with parent pointer reconstruction in O(V + E).
     * Returns an ordered String[] of drug names from sourceDrug to targetDrug, or empty array if unreachable.
     */
    public String[] findShortestInteractionPath(String sourceDrug, String targetDrug) {
        if (sourceDrug == null || targetDrug == null || vertexCount == 0) {
            return new String[0];
        }
        int src = findVertexIndex(sourceDrug);
        int dst = findVertexIndex(targetDrug);
        if (src == -1 || dst == -1) {
            return new String[0];
        }
        if (src == dst) {
            return new String[]{vertices[src]};
        }

        boolean[] visited = new boolean[vertexCount];
        int[] parent = new int[vertexCount];
        for (int i = 0; i < vertexCount; i++) {
            parent[i] = -1;
        }
        int[] queue = new int[vertexCount];
        int head = 0;
        int tail = 0;

        visited[src] = true;
        queue[tail++] = src;

        boolean reached = false;
        while (head < tail) {
            int u = queue[head++];
            if (u == dst) {
                reached = true;
                break;
            }
            AdjNode curr = adjList[u];
            while (curr != null) {
                int v = curr.targetVertex;
                if (!visited[v]) {
                    visited[v] = true;
                    parent[v] = u;
                    queue[tail++] = v;
                }
                curr = curr.next;
            }
        }

        if (!reached) {
            return new String[0];
        }

        // Reconstruct path from dst back to src using parent pointers
        int len = 0;
        int step = dst;
        while (step != -1) {
            len++;
            step = parent[step];
        }
        String[] path = new String[len];
        step = dst;
        for (int i = len - 1; i >= 0; i--) {
            path[i] = vertices[step];
            step = parent[step];
        }
        return path;
    }

    /**
     * Finds the overall shortest interaction path (minimum hops >= 1) between any two distinct
     * active ingredients currently in the cart via BFS. Direct conflicts (1 hop) are found first.
     */
    public String[] findShortestPathInCart(String[] activeIngredients) {
        if (activeIngredients == null || activeIngredients.length < 2 || vertexCount == 0) {
            return new String[0];
        }
        String[] bestPath = new String[0];
        for (int i = 0; i < activeIngredients.length; i++) {
            for (int j = i + 1; j < activeIngredients.length; j++) {
                if (activeIngredients[i] == null || activeIngredients[j] == null
                        || activeIngredients[i].equalsIgnoreCase(activeIngredients[j])) {
                    continue;
                }
                String[] candidate = findShortestInteractionPath(activeIngredients[i], activeIngredients[j]);
                if (candidate.length >= 2 && (bestPath.length == 0 || candidate.length < bestPath.length)) {
                    bestPath = candidate;
                    if (bestPath.length == 2) {
                        return bestPath; // 1 hop is the minimum possible conflict path
                    }
                }
            }
        }
        return bestPath;
    }

    private int getOrAddVertex(String name) {
        int existing = findVertexIndex(name);
        if (existing != -1) {
            return existing;
        }
        if (vertexCount == vertices.length) {
            int nextCap = vertices.length * 2;
            String[] nextV = new String[nextCap];
            AdjNode[] nextAdj = new AdjNode[nextCap];
            for (int i = 0; i < vertexCount; i++) {
                nextV[i] = vertices[i];
                nextAdj[i] = adjList[i];
            }
            vertices = nextV;
            adjList = nextAdj;
        }
        vertices[vertexCount] = name;
        return vertexCount++;
    }

    private int findVertexIndex(String name) {
        if (name == null) {
            return -1;
        }
        String trimmed = name.trim();
        for (int i = 0; i < vertexCount; i++) {
            if (vertices[i].equalsIgnoreCase(trimmed)) {
                return i;
            }
        }
        return -1;
    }

    private InteractionEdge[] growEdgeArray(InteractionEdge[] arr) {
        InteractionEdge[] next = new InteractionEdge[arr.length * 2];
        for (int i = 0; i < arr.length; i++) {
            next[i] = arr[i];
        }
        return next;
    }
}
