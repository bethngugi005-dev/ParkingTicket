### Theme E3 Report: High-Performance Parking Allocation System

### 1. Algorithmic System Architecture

The application architecture utilizes a completely decoupled structural approach to handle high-volume lookups and optimal tracking: 

* **Fast O(1) Search Layer (HashMap)**: Maps active unique license plate strings directly to physical spot references. This completely avoids linear loops during verification, updates, or vehicle extraction steps.
* **Fast O(log N) Priority Allocation Layer (Min-Heaps)**: Separates unique PriorityQueue structures for each vehicle class tier (Small, Medium, Large). It leverages the Comparable implementation to automatically isolate and extract the lowest-indexed available spot location first.

### 2. Structural Size Allocation Matching Rules

The internal engine enforces sequential up-sizing constraints to maximize space utility: 

* Vehicles filter through structural size boundaries (SMALL.fitsIn(spotSize)).
* If a target size heap is entirely depleted, the loop automatically falls back to search available higher-tier options (e.g., parking a small vehicle inside an open Medium or Large spot structure).

### 3. Computational Complexity & Scalability Proofs (Big-O Matrix)

* **Vehicle Parking Allocation**: 
𝑂

(

log

𝑁

)
 time complexity due to the min-heap extraction properties (heap.poll()) used to retrieve optimal indexes.
* **Instant Vehicle Information Lookup**: O(1) constant time complexity via hash key indexing tracking configurations.
* **Vehicle Release & Heap Recovery**: 
𝑂

(

log

𝑁

)
 time complexity to safely remove from the active map database and push the structural index back into the priority matrix structure.

### 4. Chapter 23 System Design Framework

### Step 1: Requirements Clarification

* **Functional Requirements**: Real-time tracking of incoming vehicles, optimal parking slot allocation matching strict size-class constraints (Small, Medium, Large), and seamless vehicle checkout processing.
* **Non-Functional Requirements**: High performance slot selection (
𝑂

(

log

𝑛

)
) and instantaneous vehicle verification checkups (O(1)) to preserve scaling limits under load operations.

### Step 2: System Interface Definition (API Contract)

* allocateVehicle(String plate, ElementSize size) → Returns the closest optimal AllocationSpot reference or returns null if constraints fail.
* removeVehicle(String plate) → Returns a boolean indicating successful checkout tracking updating active state bounds.

### Step 3: Data Model Definition

* Data structures reside entirely in system memory to maintain rapid execution targets.
* Entities map as structural components: ElementSize (Enum tracking memory thresholds), AllocationSpot (Entity wrapping states), and TrackingAllocator (The orchestrator engine managing references).

### Step 4: Core High-Level Architecture

The tracking engine splits roles into two parallel algorithmic bounds: 

1. **The Allocation Subsystem**: Priority queues organize available resources automatically to balance and isolate numerical layouts.
2. **The Retrieval Subsystem**: Hash maps register active license tags to enable zero-overhead lookups during validation routines.

### Step 5: Detailed Scale & Optimization Optimization

By separating available resources into localized individual min-heap structures bounded by size dimensions, the engine achieves a sub-linear lookup curve. If lower-tier pools exhaust entirely, allocation cascades upstream without linear index scans. 

### 5. Quality Validation Test Scenarios (Full 15 Edge-Cases Plan)

* **TC-01 [Normal Path]**: Successful boundary matching for an exact small vehicle to a small parking slot setup.
* **TC-02 [Normal Path]**: Cascade up-sizing fallback logic validation when small tiers are filled, pushing allocation into medium categories cleanly.
* **TC-03 [Normal Path]**: System allocates a medium vehicle to an exact medium slot while smaller slots remain vacant.
* **TC-04 [Normal Path]**: System allocates a large vehicle to an exact large slot while smaller slots remain vacant.
* **TC-05 [Boundary Case]**: A small vehicle successfully cascades up into a large slot when both small and medium slots are completely full.
* **TC-06 [Error Path]**: Attempting to park a large vehicle when only small and medium slots are available (System must safely refuse allocation).
* **TC-07 [Error Path]**: Attempting to park a medium vehicle when only small slots are available (System must safely refuse allocation).
* **TC-08 [Error Path]**: Prevention of duplicate parking records targeting an identical license plate ID signature.
* **TC-09 [Error Path]**: Submitting an empty string or null value into the License Plate input field (System must reject input with an alert).
* **TC-10 [Lifecycle Case]**: Reclaiming and freeing an occupied slot, confirming its status changes from Occupied (Red) back to Vacant (Green).
* **TC-11 [Heap Optimization]**: Verifying that the Min-Heap correctly retrieves the lowest-numbered spot index first when multiple spots of the same size are free.
* **TC-12 [Heap Recovery]**: Unparking a vehicle and verifying that its specific slot number is immediately pushed back into its correct size Min-Heap.
* **TC-13 [Data Integrity Case]**: Attempting to release a license plate that does not exist in the active tracking database (System must display a "Not Found" error).
* **TC-14 [Stress Case]**: Completely filling the entire parking lot to capacity and verifying that subsequent allocation attempts across all sizes fail safely.
* **TC-15 [State Continuity]**: Parking a car, releasing it to free the slot, and immediately parking a new car of the same size to ensure the exact same slot is reused flawlessly.
