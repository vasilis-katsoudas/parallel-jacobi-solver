
public class MsgPassingCoordinator {

    private boolean hasMessage =  false;
    private double[] buffer;

    //send boundary
    public synchronized void send(double[] msg){
        while(hasMessage) {
            try {
                wait();
            } catch (InterruptedException e) {
            }
        }
        buffer = msg;
        hasMessage = true;
        notifyAll();
    }

    //receive boundary
    public synchronized double[] receive(){
        while(!hasMessage) {
            try {
                wait();
            } catch (InterruptedException e) {}
        }
        hasMessage = false;
        notifyAll();
        return buffer;
    }


}
