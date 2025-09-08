package vn.gov.moit.service.custom.sendmail;

import jakarta.persistence.EntityManager;
import jakarta.persistence.criteria.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import vn.gov.moit.domain.*;
import vn.gov.moit.util.mail.SendMailUtil;
import vn.gov.moit.util.mail.constant.FileConstants;
import vn.gov.moit.util.mail.dto.BodyDTO;
import vn.gov.moit.util.mail.dto.EmailDTO;
import vn.gov.moit.util.mail.dto.RecipientDTO;
import vn.gov.moit.util.mail.tempalte.EmailTemplates;
import org.springframework.http.HttpHeaders;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Slf4j
@Service
public class SendMailService {

    @Value("${executor.thread-pool:5}")
    public int THREAD_POOL;

    private final EntityManager entityManager;
    private final SendMailUtil sendMailUtil;

    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");

    @Scheduled(cron = "0 20 18 * * ?")
    public void checkAndNotifyDocuments() {
        log.debug("checkAndNotifyDocuments :");

        Instant now = Instant.now();
        Instant endOfDay = now.plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.DAYS);

        List<User> usersWithExpiringDocuments = getUsersWithExpiringDocuments(now, endOfDay);

        if (!usersWithExpiringDocuments.isEmpty()) {
            notifyUsers(usersWithExpiringDocuments, now, endOfDay);
        }
    }

    private List<User> getUsersWithExpiringDocuments(Instant now, Instant endOfDay) {
        log.debug("getUsersWithExpiringDocuments(now : {}, endOfDay : {})", now, endOfDay);

        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<User> query = criteriaBuilder.createQuery(User.class);

        Root<Document> documentRoot = query.from(Document.class);

        Join<Document, ProcessDoc> processDocJoin = documentRoot.join(Document_.PROCESS, JoinType.INNER);
        Join<ProcessDoc, StepDoc> stepDocJoin = processDocJoin.join(ProcessDoc_.STEP_DOCS, JoinType.INNER);
        Join<StepDoc, User> userJoin = stepDocJoin.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.INNER);

        Predicate isProcessing = criteriaBuilder.isTrue(stepDocJoin.get(StepDoc_.IS_PROCESSING));
        Predicate deadlineBetween = criteriaBuilder.between(documentRoot.get(Document_.PROCESS_DEADLINE_TIME), now, endOfDay);

        query.select(userJoin).distinct(true).where(criteriaBuilder.and(isProcessing, deadlineBetween));

        return entityManager.createQuery(query).getResultList();
    }

    private void notifyUsers(List<User> users, Instant now, Instant endOfDay) {
        log.debug("notifyUsers(users : {}, now : {}, endOfDay : {})", users, now, endOfDay);

        ExecutorService executorService = Executors.newFixedThreadPool(THREAD_POOL);
        CountDownLatch latch = new CountDownLatch(users.size());

        for (User user : users) {
            executorService.submit(() -> {
                try {
                    List<Document> documents = getDocumentsForUser(user.getId(), now, endOfDay);

                    if (!documents.isEmpty()) {
                        sendNotificationToUser(user, documents);
                    }
                } catch (Exception e) {
                    log.error("Error notifying user with ID: {}", user.getId(), e);
                } finally {
                    latch.countDown();
                }
            });
        }

        executorService.shutdown();

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private List<Document> getDocumentsForUser(UUID userId, Instant now, Instant endOfDay) {
        log.debug("getDocumentsForUser(userId : {}, now : {}, endOfDay : {})", userId, now, endOfDay);

        CriteriaBuilder criteriaBuilder = entityManager.getCriteriaBuilder();
        CriteriaQuery<Document> query = criteriaBuilder.createQuery(Document.class);

        Root<Document> documentRoot = query.from(Document.class);
        Join<Document, ProcessDoc> processDocJoin = documentRoot.join(Document_.PROCESS, JoinType.INNER);
        Join<ProcessDoc, StepDoc> stepDocJoin = processDocJoin.join(ProcessDoc_.STEP_DOCS, JoinType.INNER);
        Join<StepDoc, User> userJoin = stepDocJoin.join(StepDoc_.USER_IN_STEP_DOCS, JoinType.INNER);

        Predicate isProcessing = criteriaBuilder.isTrue(stepDocJoin.get(StepDoc_.IS_PROCESSING));
        Predicate deadlineBetween = criteriaBuilder.between(documentRoot.get(Document_.PROCESS_DEADLINE_TIME), now, endOfDay);
        Predicate userMatches = criteriaBuilder.equal(userJoin.get(User_.ID), userId);

        query.select(documentRoot).distinct(true).where(criteriaBuilder.and(isProcessing, deadlineBetween, userMatches));

        return entityManager.createQuery(query).getResultList();
    }

    private void sendNotificationToUser(User user, List<Document> documents) {
        log.debug("sendNotificationToUser(user : {}, documents : {} )", user, documents);

        BodyDTO bodyDTO = BodyDTO.builder()
            .name(user.getFullName())
            .documents(documents)
            .build();

        List<RecipientDTO> recipientDTOList = new ArrayList<>();

        RecipientDTO recipientDTO = RecipientDTO.builder()
            .email(user.getEmail())
            .type(FileConstants.EMAIL_SENT_TYPE_TO)
            .build();
        recipientDTOList.add(recipientDTO);

        String body = buildEmailBody(bodyDTO);

        EmailDTO emailDTO = EmailDTO.builder()
            .subject("Hồ sơ sắp hết hạn")
            .body(body)
            .type(FileConstants.EMAIL_TYPE_HTML)
            .recipients(recipientDTOList)
            .status(FileConstants.EMAIL_TYPE_STATUS_SENT)
            .build();

        this.sendMailUtil.sendEmail(emailDTO);
    }

    private String buildEmailBody(BodyDTO emailDTO) {
        log.debug("buildEmailBody(emailDTO : {})", emailDTO);

        String documentList = emailDTO.getDocuments().stream()
            .map(document -> EmailTemplates.HOSO_ITEM_TEMPLATE
                .replace("{tenHoSo}", document.getName())
                .replace("{ngayHetHan}", formatter.format(document.getProcessDeadlineTime().atZone(ZoneId.systemDefault())))
                .replace("{id}", document.getId().toString()))
            .collect(Collectors.joining());

        return EmailTemplates.EMAIL_HEADER +
            EmailTemplates.EMAIL_BODY_TEMPLATE
                .replace("{tenNguoiNhan}", emailDTO.getName())
                .replace("{hosoList}", documentList) +
            EmailTemplates.EMAIL_FOOTER;
    }
}
