package worker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.TransferService;

import java.util.Random;

public class TransferWorker implements Runnable{

    private final TransferService transferService;
    private final Random random;
    private final Logger logger = LoggerFactory.getLogger(TransferWorker.class);

    public TransferWorker(TransferService transferService){
        this.transferService = transferService;
        this.random = new Random();
    }

    @Override
    public void run() {
        try {
            while (!transferService.isDone()) {
                transferService.performRandomTransfer();

                long sleep = 1000L + random.nextLong(1000L);
                Thread.sleep(sleep);
            }
        } catch (InterruptedException e){
            Thread.currentThread().interrupt();
            logger.error("Worker thread interrupted", e);
        }
    }
}
