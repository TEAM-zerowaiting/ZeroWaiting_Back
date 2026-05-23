package com.zerowaiting.zwapi.llm.reservation.interfaces;

import com.zerowaiting.zwapi.llm.reservation.applications.ReservationChatService;
import com.zerowaiting.zwapi.llm.reservation.dto.ChatRequest;
import com.zerowaiting.zwapi.llm.reservation.dto.ChatResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/llm")
@RequiredArgsConstructor
public class ReservationChatController {

    private final ReservationChatService chatService;

    @PostMapping("/chat")
    public ChatResponse chat(@RequestBody ChatRequest request) {
        return chatService.chat(request);
    }
}