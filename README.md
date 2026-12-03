# 💊 SmartPharmacyManager

> **A desktop clinical pharmacy management & decision-support suite where every workflow — expiry prioritisation, rack lookup, patient queueing, drug-interaction blocking, dosage ordering and emergency delivery routing — is powered by a purpose-built data structure written from scratch.**

![Java](https://img.shields.io/badge/Java-17-E76F51?logo=openjdk&logoColor=white)
![Swing](https://img.shields.io/badge/UI-Swing%20%2B%20Graphics2D-5A5B56)
![Build](https://img.shields.io/badge/build-Apache%20Ant%20%2B%20NetBeans-D4A017)
![PDSA](https://img.shields.io/badge/PDSA-11%20Custom%20DSAs-E6FF2A)
![Collections](https://img.shields.io/badge/java.util.Collections-NONE%20%E2%80%94%200%20uses-brightgreen)

---

## 📸 Preview

**FEFO Dynamics** — the live expiry-risk dashboard, showing the FEFO Risk Wave, the Binary Min-Heap tree, the `ExpiryMinHeap` priority queue with `Extract-Min O(log n)`, and the batch entry form that syncs 3 data structures at once.

![SmartPharmacyManager — FEFO Dynamics dashboard](screenshots/fefo-dynamics-dashboard.png)

*Warm-Stone clinical UI: 6 top-pill dashboards, acid-lime accents and hand-drawn `Graphics2D` charts — no charting library.*

---

## 🚀 Quick Start

**Option 1 — run the prebuilt JAR (Java 17+ required)**

```bash
java -jar "PDSA Project/dist/SmartPharmacyManager.jar"
```

**Option 2 — build from source with Ant**

```bash
cd "PDSA Project"
ant            # compiles + packages dist/SmartPharmacyManager.jar
ant run        # compiles and launches the app
ant clean      # removes build/ and dist/
```

**Option 3 — NetBeans / IntelliJ / VS Code**

1. Open the folder `PDSA Project`
2. Set the project JDK to **Java 17 or newer**
3. Press **F6** — main class is `com.pharmacy.ui.MainDashboard`

---

## ✨ What It Does

| # | Workflow | How it works |
|---|----------|--------------|
| 🗓️ | **FEFO expiry risk management** | Surfaces the highest-risk batch automatically via a binary **Min-Heap** |
| 🔍 | **Instant physical rack lookup** | Finds Batch ID + rack location in **O(1)** average with a chaining **Hash Table** |
| ⌨️ | **Live type-ahead search & sorting** | **Merge Sort** `O(n log n)` + lower-bound **prefix binary search** `O(log n + k)` |
| 🧑‍🤝‍🧑 | **Fair FIFO patient counter queue** | Walk-in & prescription patients in a ring-buffer **Circular Queue** |
| ⚠️ | **Clinical drug-interaction guard** | **BFS** conflict scan blocks unsafe checkouts and prints the 1-hop / 2-hop shortest interaction chain |
| 💊 | **Safe multi-drug dosage ordering** | **DAG** with 3-colour DFS cycle detection + **topological sort** |
| 🗺️ | **Weighted shortest-path delivery** | Custom **Min-Heap Dijkstra** `O((V+E) log V)` over a clickable 9-node vector city map with live traffic rerouting |
| ↩️ | **Reversible POS billing & audit trail** | Dual **Stacks** for Undo/Redo + bidirectional **Doubly Linked List** ledger + live `N=1,000` nanosecond benchmark |

---

## 🧮 The 11 Custom Data Structures

> **Core PDSA rule:** `100%` zero `java.util` collections — every structure is built from primitive arrays and hand-rolled nodes.

| Class | Data Structure | Algorithm / Operation | Complexity |
|-------|----------------|----------------------|------------|
| `MedicineDynamicList` | 2×-growing dynamic array | Indexed add / get | `O(1)` amortised |
| `MedicineHashTable` | Separate chaining hash table | Base-31 rolling hash, load factor > 0.75 triggers rehash | `O(1)` avg |
| `ExpiryMinHeap` | Binary heap ordered by `-riskScore` | Floyd's bottom-up `heapify`, `extractMin` | `O(n)` build, `O(log n)` pop |
| `MergeSorter` | Non-mutating recursive merge sort | Sort by EXPIRY · PRICE · STOCK · NAME | `O(n log n)` |
| `PrefixBinarySearch` | Lower-bound binary search | Prefix collector for type-ahead | `O(log n + k)` |
| `PatientCircularQueue` | Ring buffer `(ptr+1) % cap` | Enqueue / dequeue / peek with 2× resize | `O(1)` |
| `ActionStack` | Array-based LIFO stack | POS Undo & Redo | `O(1)` |
| `SalesDoublyLinkedList` | Doubly linked list (head/tail/prev/next) | Append + bidirectional audit scan | `O(1)` append |
| `DrugInteractionGraph` | Undirected graph | BFS conflict scan + BFS `parent[]` shortest-path trace | `O(V+E)` |
| `DosageSequenceGraph` | Directed acyclic graph | 3-colour DFS cycle rollback + topological sort | `O(V+E)` |
| `PharmacyRouteGraph` | Weighted undirected graph | Custom `DistMinHeap` **Dijkstra** | `O((V+E) log V)` |

---

## 🖥️ The 6 Dashboards

| Dashboard | Interactive Controls | Powered By |
|-----------|---------------------|------------|
| **1 · FEFO Dynamics** | Filter chips (All / Critical / Soon / Safe), rainbow expiry timeline, live min-heap tree, *Dispense Priority*, *Add Medicine Batch* form | `ExpiryMinHeap`, `MedicineDynamicList`, `MedicineHashTable` |
| **2 · Inventory** | Rack Finder search, drug-prefix filter, sort dropdown, stock-by-rack bar chart, valuation box | `MedicineHashTable`, `PrefixBinarySearch`, `MergeSorter` |
| **3 · Patients** | Live ring-buffer diagram with FRONT/REAR markers, waiting-queue table, prescription chips, *Call Next Patient to POS* | `PatientCircularQueue`, `MedicineHashTable` |
| **4 · POS Guard** | Walk-in enqueue, prescription cart, Undo/Redo, interaction-guard card, live BFS graph, safe-dosage chips, checkout | `ActionStack`, `DrugInteractionGraph`, `DosageSequenceGraph` |
| **5 · Route Map** | Clickable 9-node / 17-road vector city map, start & destination dropdowns, *Closest Pharmacy*, traffic-reroute toggle, `dist[]`/`prev[]` table | `PharmacyRouteGraph` + Min-Heap Dijkstra |
| **6 · Audit & Big-O** | Revenue wave chart, log-scale 11-DSA speed chart, sales ledger with *Flip Order*, live `N=1,000` nanosecond benchmark table | `SalesDoublyLinkedList`, `System.nanoTime()` profiler |

Under the hood there are **7 hand-drawn `Graphics2D` visuals** — timeline wave, heap tree, rack bars, ring queue, BFS graph, revenue wave, benchmark bars and the Dijkstra vector map. No charting library is used.

---

## 🏗️ Architecture

Four clean layers, **20 Java source files**:

```
PDSA Project/
├── build.xml                     # Ant build (compile / jar / run / clean)
├── manifest.mf
├── dist/
│   └── SmartPharmacyManager.jar  # prebuilt, runnable
├── nbproject/                    # NetBeans project config
└── src/com/pharmacy/
    ├── dsa/        (11)  MedicineHashTable, ExpiryMinHeap, MergeSorter,
    │                        PrefixBinarySearch, PatientCircularQueue, ActionStack,
    │                        SalesDoublyLinkedList, DrugInteractionGraph,
    │                        DosageSequenceGraph, PharmacyRouteGraph,
    │                        MedicineDynamicList
    ├── model/       (5)  MedicineBatch, PatientTicket, SaleRecord,
    │                        InteractionEdge, ActionRecord
    ├── service/     (1)  PharmacyEngine   ← central facade syncing all 11 DSAs
    └── ui/          (3)  MainDashboard, Theme, DashboardCharts
```

`PharmacyEngine` is the single orchestration facade — the UI never touches a data structure directly.

---

## 🎨 Design System

A warm-stone clinical editorial theme, entirely custom:

| Token | Hex | Role |
|-------|-----|------|
| Charcoal Shell | `#5A5B56` | App chrome & top bar |
| Stone Canvas | `#E4E4DC` | Page background |
| Alabaster Card | `#F3F3EE` | Card surfaces |
| Acid-Lime Accent | `#E6FF2A` | Primary action / highlight |

Plus **22 hand-drawn vector icons**, custom pill badges, rounded panels, and bespoke table cell renderers for risk bars, benchmark bars and pill tags.

---

## 📦 Seeded Demo Data

The app boots with a complete clinical dataset so it is instantly demonstrable:

- **10 medicine batches** · **850 units** · **$9,071.25** total inventory value
- Expiry spread across *Critical / Soon / Safe* tiers to exercise the min-heap
- A **9-node, 17-road** weighted city map for Dijkstra and closest-pharmacy lookups
- Patient queue, drug-interaction edges and sales history ready for the audit view

---

## 📚 Documentation

The full delivery package also contains a presentation and two deep-dive documents (kept outside this repository):

- `SmartPharmacyManager_Final_Presentation.pptx` — 9-slide deck (Dijkstra map, FEFO min-heap/stack, Big-O table + speaker notes)
- `SmartPharmacyManager_Complete_App_Details.docx` — full architecture, all 20 files, 6 dashboards, seeded data & demo script
- `SmartPharmacyManager_Algorithms_and_DSA_Reference.docx` — Dijkstra + all 11 custom DSAs + 22 viva Q&As
- `HOW_TO_RUN.txt` — one-page run instructions

---

## 📄 Repository Notes

- `build/` and `nbproject/private/` are git-ignored build/machine output.
- The `.docx` / `.pptx` delivery documents are intentionally **not** committed (see above) — add them back by removing the `*.docx` / `*.pptx` lines from `.gitignore` if you want them versioned.

---

**Built by [Sivayogan Charan](https://github.com/sivayogancharan612-oss)** · *Programming Data Structures & Algorithms (PDSA) project*
