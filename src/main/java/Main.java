import model.Account;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import service.TransferService;
import worker.TransferWorker;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class Main {

    private static final int THREAD_COUNT = 4;
    private static final Logger logger = LoggerFactory.getLogger(Main.class);

    public static void main(String[] args) {
        List<Account> accounts = new ArrayList<>();
        for(int i = 0; i < 4; i++){
            Account account = Account
                    .builder()
                    .id(UUID.randomUUID())
                    .balance(10000)
                    .build();
            accounts.add(account);
        }

        logger.info("init accounts");
        accounts.forEach(account -> logger.info("{}", account));

        TransferService transferService = new TransferService(accounts);

        ExecutorService executorService = Executors.newFixedThreadPool(4);

        for(int i = 0; i < THREAD_COUNT; i++){
            executorService.submit(new TransferWorker(transferService));
        }

        while(!transferService.isDone()){
            try{
                Thread.sleep(100L);
            } catch (InterruptedException e){
                Thread.currentThread().interrupt();
                break;
            }
        }

        executorService.shutdown();
        try{
            if(executorService.awaitTermination(10, TimeUnit.SECONDS)){
                executorService.shutdownNow();
            }
        } catch (InterruptedException e){
            executorService.shutdownNow();
            Thread.currentThread().interrupt();
        }

        logger.info("accounts after transactions");
        accounts.forEach(account -> logger.info("{}", account));

        int totalAmount = accounts.stream().mapToInt(Account::getBalance).sum();
        logger.info("total money sum after transfers: {}, expected: {}", totalAmount, 10_000 * THREAD_COUNT);

    }
}