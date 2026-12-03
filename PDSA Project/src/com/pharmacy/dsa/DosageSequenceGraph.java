package com.pharmacy.dsa;

/**
 * Custom Directed Graph with DFS Cycle Detection (hasCycleDFS) and Topological Sort
 * (getTopologicalOrder) in O(V + E) to validate safe multi-drug administration sequences.
 */
public class DosageSequenceGraph {

    private static class AdjNode {
        final int to;
        AdjNode next;

        AdjNode(int to, AdjNode next) {
            this.to = to;
            this.next = next;
        }
    }

    private String[] vertices;
    private AdjNode[] adjList;
    private int vertexCount;

    public DosageSequenceGraph(int initialCapacity) {
        int cap = Math.max(16, initialCapacity);
        this.vertices = new String[cap];
        this.adjList = new AdjNode[cap];
        this.vertexCount = 0;
    }

    public DosageSequenceGraph() {
        this(24);
    }

    /**
     * Adds a directed precedence rule: beforeDrug must be administered before afterDrug.
     * Prevents adding an edge if it would create a circular dependency.
     */
    public boolean addSequenceRule(String beforeDrug, String afterDrug) {
        if (beforeDrug == null || afterDrug == null) {
            return false;
        }
        String from = beforeDrug.trim();
        String to = afterDrug.trim();
        if (from.isEmpty() || to.isEmpty() || from.equalsIgnoreCase(to)) {
            return false;
        }
        int u = getOrAddVertex(from);
        int v = getOrAddVertex(to);

        // Avoid duplicate edge
        AdjNode curr = adjList[u];
        while (curr != null) {
            if (curr.to == v) {
                return true;
            }
            curr = curr.next;
        }

        adjList[u] = new AdjNode(v, adjList[u]);
        if (hasCycleDFS()) {
            // Rollback edge to preserve DAG property
            adjList[u] = adjList[u].next;
            return false;
        }
        return true;
    }

    /**
     * Adds an edge without rollback (for testing cycle detection explicitly if needed).
     */
    public void addRawRule(String beforeDrug, String afterDrug) {
        int u = getOrAddVertex(beforeDrug.trim());
        int v = getOrAddVertex(afterDrug.trim());
        adjList[u] = new AdjNode(v, adjList[u]);
    }

    /**
     * Detects cycles in O(V + E) using 3-color DFS (0=unvisited, 1=visiting, 2=visited).
     */
    public boolean hasCycleDFS() {
        int[] state = new int[vertexCount];
        for (int i = 0; i < vertexCount; i++) {
            if (state[i] == 0) {
                if (dfsCycle(i, state)) {
                    return true;
                }
            }
        }
        return false;
    }

    private boolean dfsCycle(int u, int[] state) {
        state[u] = 1;
        AdjNode curr = adjList[u];
        while (curr != null) {
            int v = curr.to;
            if (state[v] == 1) {
                return true;
            }
            if (state[v] == 0 && dfsCycle(v, state)) {
                return true;
            }
            curr = curr.next;
        }
        state[u] = 2;
        return false;
    }

    /**
     * Computes a Topological Sort of all registered drugs in O(V + E) using DFS post-order.
     * Returns an empty array if a cycle exists.
     */
    public String[] getTopologicalOrder() {
        if (hasCycleDFS() || vertexCount == 0) {
            return new String[0];
        }
        boolean[] visited = new boolean[vertexCount];
        int[] stack = new int[vertexCount];
        int[] topPtr = new int[]{0};

        for (int i = 0; i < vertexCount; i++) {
            if (!visited[i]) {
                dfsTopo(i, visited, stack, topPtr);
            }
        }

        String[] order = new String[vertexCount];
        for (int i = 0; i < vertexCount; i++) {
            order[i] = vertices[stack[vertexCount - 1 - i]];
        }
        return order;
    }

    /**
     * Returns the topologically ordered administration sequence filtered to the given active ingredients.
     */
    public String[] getTopologicalOrderFor(String[] activeIngredients) {
        if (activeIngredients == null || activeIngredients.length == 0) {
            return new String[0];
        }
        String[] fullOrder = getTopologicalOrder();
        String[] result = new String[activeIngredients.length];
        int count = 0;

        // First add drugs in topological order that appear in activeIngredients
        for (int i = 0; i < fullOrder.length; i++) {
            if (containsIgnoreCase(activeIngredients, fullOrder[i])
                    && !containsIgnoreCaseCounted(result, count, fullOrder[i])) {
                result[count++] = fullOrder[i];
            }
        }
        // Append any cart drugs that had no precedence rules
        for (int i = 0; i < activeIngredients.length; i++) {
            if (activeIngredients[i] != null
                    && !containsIgnoreCaseCounted(result, count, activeIngredients[i])) {
                result[count++] = activeIngredients[i];
            }
        }

        String[] trimmed = new String[count];
        for (int i = 0; i < count; i++) {
            trimmed[i] = result[i];
        }
        return trimmed;
    }

    private void dfsTopo(int u, boolean[] visited, int[] stack, int[] topPtr) {
        visited[u] = true;
        AdjNode curr = adjList[u];
        while (curr != null) {
            if (!visited[curr.to]) {
                dfsTopo(curr.to, visited, stack, topPtr);
            }
            curr = curr.next;
        }
        stack[topPtr[0]++] = u;
    }

    private boolean containsIgnoreCase(String[] arr, String target) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] != null && arr[i].trim().equalsIgnoreCase(target.trim())) {
                return true;
            }
        }
        return false;
    }

    private boolean containsIgnoreCaseCounted(String[] arr, int count, String target) {
        for (int i = 0; i < count; i++) {
            if (arr[i] != null && arr[i].trim().equalsIgnoreCase(target.trim())) {
                return true;
            }
        }
        return false;
    }

    private int getOrAddVertex(String name) {
        for (int i = 0; i < vertexCount; i++) {
            if (vertices[i].equalsIgnoreCase(name)) {
                return i;
            }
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
}
