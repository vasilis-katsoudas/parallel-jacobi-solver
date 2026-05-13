**Parallel Jacobi Solver**

This repository contains a Java-based implementation of the Jacobi iterative method, a numerical algorithm used for solving systems of linear equations. 
The project focuses on high-performance computing (HPC) principles by parallelizing the workload across multiple threads.

**Technical Summary**

Parallelization: The implementation utilizes 8 worker threads to process a 100×100 grid concurrently.

Domain Decomposition: The global grid is manually partitioned into sub-grids. Each thread is assigned a specific range of rows to balance the computational load.

Synchronization: A custom message-passing coordinator manages boundary exchanges. It utilizes the monitor pattern (wait and notifyAll) to ensure threads remain synchronized during the iterative process.

Data Management: The project implements "Ghost-Cells" to store neighboring row data, allowing threads to compute values at the edge of their local partitions.

**Component Overview**

Jacobi.java: Initializes the data structures, calculates the source function g[i][j], and manages the thread lifecycle.

Worker.java: Inherits from Thread. It performs the core mathematical updates and handles the local-to-global data synchronization.

MsgPassingCoordinator.java: Provides the thread-safe buffer required for neighboring workers to exchange boundary data after each iteration.

**Execution Instructions**

Compile the source files:
javac src/*.java -d out

Run the application:
java -cp out Jacobi
