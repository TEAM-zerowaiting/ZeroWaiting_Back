package com.zerowaiting.zwapi.llm.recommendation.interfaces;

import com.zerowaiting.zwapi.llm.recommendation.applications.StoreIndexingService;
import com.zerowaiting.zwapi.llm.shared.vectorstore.VectorStore;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/llm")
@RequiredArgsConstructor
public class StoreIndexingController {

    private final StoreIndexingService indexingService;
    private final VectorStore vectorStore;

    @PostMapping("/reindex")
    public StoreIndexingService.IndexingResult reindex() {
        return indexingService.reindexAll();
    }

    @GetMapping("/index/status")
    public Map<String, Object> status() {
        return Map.of(
                "indexedCount", vectorStore.size()
        );
    }
}