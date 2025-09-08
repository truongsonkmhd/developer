package vn.gov.moit.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.function.Function;
import java.util.function.Supplier;

@Component
public class TransactionTemplateUtil {

    @Autowired
    private PlatformTransactionManager transactionManager;

    private TransactionTemplate INSTANCE;

    public TransactionTemplate getInstance(){
        if(INSTANCE == null){
            INSTANCE = new TransactionTemplate(transactionManager);
//            INSTANCE.setPropagationBehavior(TransactionDefinition.PROPAGATION_REQUIRES_NEW);
        }
        return INSTANCE;
    }

    public <T> T executeCommitNow(Supplier<T> function){
        return this.getInstance().execute(status -> {
            T result = function.get();
            status.flush();
            return result;
        });
    }
}
