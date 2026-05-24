package com.zerowaiting.zwapi.llm.recommendation.applications;

import com.zerowaiting.zwapi.llm.shared.embedding.EmbeddingClient;
import com.zerowaiting.zwapi.llm.shared.embedding.TaskType;
import com.zerowaiting.zwapi.llm.shared.vectorstore.VectorStore;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.StoreAmenity;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreAmenityRepository;
import com.zerowaiting.zwapi.store.manager.storeMgmt.infrastructures.StoreRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StoreIndexingService {

    private static final String ID_PREFIX = "store:";

    private final StoreRepository storeRepository;
    private final StoreAmenityRepository storeAmenityRepository;
    private final EmbeddingClient embeddingClient;
    private final VectorStore vectorStore;

    @Transactional(readOnly = true)
    public IndexingResult reindexAll() {
        long startMillis = System.currentTimeMillis();
        vectorStore.clear();

        List<Store> stores = storeRepository.findAll();
        int success = 0;
        int failed = 0;

        for (Store store : stores) {
            try {
                indexStore(store);
                success++;
            } catch (Exception e) {
                log.error("Failed to index store id={}", store.getId(), e);
                failed++;
            }
        }

        vectorStore.persist();

        long elapsed = System.currentTimeMillis() - startMillis;
        log.info("Reindex done. total={} success={} failed={} elapsedMs={}",
                stores.size(), success, failed, elapsed);

        return new IndexingResult(stores.size(), success, failed, elapsed);
    }

    private void indexStore(Store store) {
        List<String> amenities = storeAmenityRepository.findByStoreId(store.getId())
                .stream()
                .map(StoreAmenity::getAmenity)
                .toList();

        String text = buildDocumentText(store, amenities);
        float[] embedding = embeddingClient.embed(text, TaskType.RETRIEVAL_DOCUMENT);

        Map<String, Object> metadata = new LinkedHashMap<>();
        metadata.put("storeId", store.getId());
        metadata.put("name", store.getName());
        metadata.put("address", store.getAddress());
        metadata.put("mainCategory", store.getMainCategory() == null ? null : store.getMainCategory().name());
        metadata.put("intro", store.getIntro());
        metadata.put("amenities", amenities);

        vectorStore.upsert(ID_PREFIX + store.getId(), embedding, metadata);
    }

    private String buildDocumentText(Store store, List<String> amenities) {
        StringBuilder sb = new StringBuilder();
        sb.append("가게명: ").append(store.getName()).append("\n");

        if (store.getMainCategory() != null) {
            sb.append("카테고리: ").append(store.getMainCategory().name()).append("\n");
        }
        if (store.getIntro() != null && !store.getIntro().isBlank()) {
            sb.append("소개: ").append(store.getIntro()).append("\n");
        }
        if (store.getExplanation() != null && !store.getExplanation().isBlank()) {
            sb.append("설명: ").append(store.getExplanation()).append("\n");
        }
        if (!amenities.isEmpty()) {
            sb.append("편의시설: ").append(amenities.stream().collect(Collectors.joining(", "))).append("\n");
        }
        if (store.getAddress() != null) {
            sb.append("주소: ").append(store.getAddress()).append("\n");
        }

        return sb.toString();
    }

    public record IndexingResult(int total, int success, int failed, long elapsedMs) {}
}