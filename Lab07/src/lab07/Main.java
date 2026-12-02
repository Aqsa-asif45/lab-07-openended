package lab07;


public class Main {

    private static final int ITEMS = 6;

    public static void main(String[] args) throws InterruptedException {
        ThreadLogger.reset();

        ThreadLifecycleDemo.run();        
     

        ThreadLogger.log("ALL PARTS FINISHED");
        
        ProducerConsumer.run(ITEMS);      
        ProducerConsumerLock.run(ITEMS);  
    }
}
