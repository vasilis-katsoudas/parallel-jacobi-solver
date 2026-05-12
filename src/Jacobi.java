import java.util.*;

public class Jacobi {
    static final int N = 100;
    static final double gamma = 0.9;
    static final int iter = 100000;
    static final int size = N+1;
    static final int threads = 8;

    //global arrays
    static double[][] current = new double[size][size];
    static double[][] g = new double[size][size];

    public static void main(String[] args) throws InterruptedException {

        //compute g
        for (int i=1; i<N; i++){
            for (int j=1; j<N; j++){
                double x = (double)i/N;
                double y = (double)j/N;
                g[i][j] = -2*(x*(1-x)+y*(1-y));
            }
        }

        //(alt) int threads = Runtime.getRuntime().availableProcessors();
        System.out.println("Threads: " + threads);

        //handle message passing
        MsgPassingCoordinator[] coordinator = new MsgPassingCoordinator[threads-1];
        for (int i=0; i<threads - 1; i++) {
            coordinator[i] = new MsgPassingCoordinator();
        }

        //compute rows for each thread
        int inner_rows = N-1;
        int base_rows = inner_rows/threads;
        int extra_rows = inner_rows%threads;
        int[] start_row = new int[threads];
        int[] end_row = new int[threads];
        int row = 1;
        for (int i=0; i<threads; i++) {
            int rows = base_rows + (i<extra_rows?1:0);
            start_row[i] = row;
            end_row[i] = row + rows-1;
            row += rows;
        }

        Worker[] workerThreads = new Worker[threads];

        long start = System.nanoTime();

        //start worker threads
        for (int i=0; i<threads; i++) {
            MsgPassingCoordinator up = (i>0) ? coordinator[i-1] : null;
            MsgPassingCoordinator down = (i<threads-1) ? coordinator[i] : null;
            workerThreads[i] = new Worker(i, start_row[i], end_row[i], size, up, down);
            workerThreads[i].start();
        }

        for (Worker w: workerThreads) {
            w.join();
        }

        //check time
        long end = System.nanoTime();
        double time = (end - start)/1e9;
        System.out.printf("time: %.3f sec",time);

    }

}
