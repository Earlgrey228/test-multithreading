package service;

import model.Account;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Random;
import java.util.concurrent.atomic.AtomicInteger;

public class TransferService {

    private final static int MAX_TRANSACTION_COUNT = 30;
    private final List<Account> accounts;
    private final static Logger logger = LoggerFactory.getLogger(TransferService.class);
    private final AtomicInteger counter;
    private final Random random;

    public TransferService(List<Account> accounts){
        this.accounts = accounts;
        this.counter = new AtomicInteger(0);
        this.random = new Random();
    }

    public boolean transfer(Account from, Account to, int amount){
        if(from.equals(to)){
            logger.warn("Попытка перевода на свой же счет: {} -> {}", from.getId(), to.getId());
            return false;
        }

        if(amount < 0){
            logger.warn("Попытка перевода отрицательного значения {}", amount);
            return false;
        }

        Account first = from.getId().compareTo(to.getId()) < 0 ? from : to;
        Account second = from.getId().compareTo(to.getId()) < 0 ? to: from;

        synchronized (first){
            synchronized (second){
                if(from.getBalance() < amount){
                    logger.warn("Попытка списать больше средств, чем имеется на счету у аккаунта с id {}: {} < {}",
                                from.getId(), from.getBalance(), amount);
                    return false;
                }

                from.setBalance(from.getBalance() - amount);
                to.setBalance(to.getBalance() + amount);

                logger.info("Успешный перевод с аккаунта {} на аккаунт {} на сумму {}: {} -> {}, {} -> {} ",
                            from.getId(), to.getId(),
                            amount,
                            from.getId(), from.getBalance(),
                            to.getId(), to.getBalance()
                );

                return true;

            }
        }
    }

    public void performRandomTransfer(){
        if(isDone()){
            return;
        }

        Account from = accounts.get(random.nextInt(accounts.size()));
        Account to = null;

        boolean isFind = false;
        while(!isFind){
            to = accounts.get(random.nextInt(accounts.size()));
            if(!to.getId().equals(from.getId())){
                isFind = true;
            }
        }

        int randomAmount = 1 +  random.nextInt(1000);

        boolean transferIsSuccess = transfer(from, to, randomAmount);

        if(transferIsSuccess){
            counter.incrementAndGet();
        }

        if(isDone()){
            logger.info("Выполнено {} транзакций, приложение останавливается", MAX_TRANSACTION_COUNT);
        }
    }

    public boolean isDone(){
        return counter.get() >= MAX_TRANSACTION_COUNT;
    }

}