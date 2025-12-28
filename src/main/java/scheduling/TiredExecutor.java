package scheduling;

import java.util.concurrent.PriorityBlockingQueue;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

public class TiredExecutor {

    private final TiredThread[] workers;
    private final PriorityBlockingQueue<TiredThread> idleMinHeap = new PriorityBlockingQueue<>();
    private final AtomicInteger inFlight = new AtomicInteger(0);

    public TiredExecutor(int numThreads) {
        // TODO
        workers = new TiredThread[numThreads]; // placeholder
        for (int i = 0; i < numThreads; i++) {
            double f = Math.random()+0.5;
            workers[i] = new TiredThread(i, f);
            idleMinHeap.add(workers[i]);
            workers[i].start();
        }
    }

    public void submit(Runnable task) {
        inFlight.incrementAndGet();
        while(true){
            TiredThread tired;
            //case 1
            try{
                tired = idleMinHeap.take();
            } catch(InterruptedException e){
                Thread.currentThread().interrupt();
                inFlight.decrementAndGet();
                return;
            }

            //case 2
            Runnable taskToExecute = () -> {
                try{
                    task.run();
                } finally {
                    idleMinHeap.add(tired);
                    int left = inFlight.decrementAndGet();
                    if(left == 0){
                        synchronized (this) {
                            notifyAll();
                        }
                    }
                }
            };

            //case 3
            try{
                tired.newTask(taskToExecute);
                return;
            } catch(IllegalStateException e){
                idleMinHeap.add(tired);
            }
        }
        // TODO
    }

    public void submitAll(Iterable<Runnable> tasks) {
        //submit all tasks
        for (Runnable task : tasks) {
            submit(task);
        }

        //wait until all submitted task is finished
        synchronized (this) {
            while (inFlight.get() != 0) {
                try{
                    wait();
                } catch(InterruptedException e){
                    Thread.currentThread().interrupt();
                    return;
                }
            }
        }
        // TODO: submit tasks one by one and wait until all finish
    }

    public void shutdown() throws InterruptedException {
        //we wait all submitted task finished
        synchronized (this) {
            while (inFlight.get() != 0) {
                wait();
            }
        }
        //stop workers by send poison
        for(TiredThread tired : workers) {
            tired.shutdown();
        }

        //wait for threads to shutdown
        for (TiredThread tired : workers) {
            tired.join();
        }
        // TODO
    }

    public synchronized String getWorkerReport() {
        StringBuilder sb = new StringBuilder();

        for (TiredThread w : workers) {
            sb.append("Worker ")
                    .append(w.getWorkerId())
                    .append(" [")
                    .append(w.getName())
                    .append("]")
                    .append(" | busy=").append(w.isBusy())
                    .append(" | timeUsed(ns)=").append(w.getTimeUsed())
                    .append(" | timeIdle(ns)=").append(w.getTimeIdle())
                    .append(" | fatigue=").append(w.getFatigue())
                    .append('\n');
        }

        return sb.toString();
        // TODO: return readable statistics for each worker
    }
}
