import java.util.Arrays;

public class Worker extends Thread {

    private final int id;
    private final int start;
    private final int end;
    private final int size;
    private final MsgPassingCoordinator upCoordinator;
    private final MsgPassingCoordinator downCoordinator;

    Worker(int id, int start, int end, int size, MsgPassingCoordinator up, MsgPassingCoordinator down) {
        this.id = id + 1;
        this.start = start;
        this.end = end;
        this.size = size;
        this.upCoordinator = up;
        this.downCoordinator = down;
    }

    @Override
    public void run() {
        int local_rows = end - start +1;

        //local copies + 1-row neighbour top and bottom
        double[][] local_current = new double[local_rows+2][size];
        double[][] local_next = new double[local_rows+2][size];

        //copy portion of global grid
        for (int i=1; i<=local_rows; i++) {
            System.arraycopy(Jacobi.current[start+i-1], 0, local_current[i], 0, size);
        }

        if (upCoordinator == null) {
            Arrays.fill(local_current[0], 0.0);
        }
        if (downCoordinator == null) {
            Arrays.fill(local_current[local_rows+1], 0.0);
        }

        System.out.println("Thread " + id + " started. Rows: " + start + " to " + end);

        //main loop
        for (int t=0; t<Jacobi.iter; t++){
            //debugging
            if (t % 20000 == 0) {
                System.out.println("Thread "+ id +" iteration "+ t +" sending boundaries: up ="+(upCoordinator!=null)+", down="+(downCoordinator!=null));
            }

            //exchange boundary rows with neighbours
            try{
                if (upCoordinator!=null){
                    upCoordinator.send(Arrays.copyOf(local_current[1], size));
                    local_current[0] = upCoordinator.receive();
                }
                if  (downCoordinator!=null){
                    downCoordinator.send(Arrays.copyOf(local_current[local_rows], size));
                    local_current[local_rows+1] = downCoordinator.receive();
                }
            }
            catch(Exception e){
                e.printStackTrace();
            }

            //debugging
            if (t % 20000 == 0) {
                System.out.println("Thread "+ id +" received new boundaries at iteration "+ t);
            }

            if (t % 20000 == 0) {
                int middle = (end-start+1)/2;
                double val = local_current[middle][size/2];
                System.out.println("Thread "+ id +" - sample local cell = "+ val +" at iteration "+ t);
            }

            //jacobi's formula
            for (int i=1; i<=local_rows; i++) {
                for (int j=1; j<Jacobi.N; j++) {
                    local_next[i][j] = (1-Jacobi.gamma)*local_current[i][j]+(Jacobi.gamma/4)*(local_current[i+1][j]+local_current[i-1][j]+local_current[i][j+1]+local_current[i][j-1])-(Jacobi.gamma*Jacobi.g[start +i-1][j]/(4*Jacobi.N*Jacobi.N));
                }
            }

            //swap
            double[][] temp = local_current;
            local_current = local_next;
            local_next = temp;

        }

        //debugging
        System.out.println("Thread " + id + " finished. Writing back rows " + start + " to " +end);

        //copy result to global
        for (int i=1; i<=local_rows; i++) {
            System.arraycopy(local_current[i],0, Jacobi.current[start+i-1], 0, size);
        }

    }

}
