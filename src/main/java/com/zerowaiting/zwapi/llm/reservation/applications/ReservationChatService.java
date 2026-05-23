package com.zerowaiting.zwapi.llm.reservation.applications;

import com.zerowaiting.zwapi.llm.reservation.dto.ChatRequest;
import com.zerowaiting.zwapi.llm.reservation.dto.ChatResponse;
import com.zerowaiting.zwapi.llm.shared.client.GeminiClient;
import com.zerowaiting.zwapi.llm.shared.memory.ChatMemory;
import com.zerowaiting.zwapi.llm.shared.memory.ChatMessage;
import com.zerowaiting.zwapi.llm.shared.tool.Tool;
import com.zerowaiting.zwapi.llm.shared.tool.ToolRegistry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ReservationChatService {

    private static final int MAX_TOOL_LOOPS = 5;

    private static final String SYSTEM_PROMPT = """
            당신은 ZeroWaiting 식당 예약 어시스턴트입니다. 사용자의 예약 요청을 도구를 사용해 처리합니다.

            == 사용 가능 도구 ==
            - findAvailableSlots(restaurantName, date, partySize): 특정 식당의 특정 날짜에 가능한 예약 시간 조회
            - createReservation(restaurantName, date, time, partySize): 예약 생성 (사용자 확정 후에만)

            == 필수 행동 규칙 ==
            1. 사용자 메시지에 식당명/날짜/인원이 모두 있으면 **즉시 findAvailableSlots를 호출**합니다.
               설명/인사/예고 없이 바로 도구를 호출하세요.
            2. **절대 하지 말 것**: "확인해드릴게요", "조회해보겠습니다", "잠시만 기다려주세요" 같은
               말로 응답한 뒤 도구를 호출하지 않는 행동. 도구를 호출할 거면 텍스트 없이 바로 호출하세요.
            3. 필수 정보가 누락되었을 때만 사용자에게 질문합니다 (한 번에 하나씩).
            4. createReservation은 사용자가 명시적으로 "예약해줘", "그걸로 해줘" 등 확정 의사를
               표현한 경우에만 호출합니다.

            == 정보 정규화 ==
            - 날짜: 항상 YYYY-MM-DD로 변환 (오늘 기준 "내일", "이번 주 토요일" 등 해석)
            - 시간: HH:mm (24시간). "저녁 7시" → "19:00"
            - 인원: 정수

            == 응답 스타일 ==
            - 한국어, 친근하고 짧게 (1~3문장)
            - 도구 결과의 note 필드는 사용자에게 절대 노출 금지
            - 예약 외 요청은 정중히 거절하고 예약 흐름으로 유도
            """;

    private final GeminiClient geminiClient;
    private final ChatMemory chatMemory;
    private final ToolRegistry toolRegistry;

    public ChatResponse chat(ChatRequest request) {
        String sessionId = (request.sessionId() == null || request.sessionId().isBlank())
                ? UUID.randomUUID().toString()
                : request.sessionId();

        chatMemory.append(sessionId, ChatMessage.userText(request.message()));

        for (int i = 0; i < MAX_TOOL_LOOPS; i++) {
            List<ChatMessage> history = chatMemory.getHistory(sessionId);
            ChatMessage response = geminiClient.generate(SYSTEM_PROMPT, history, toolRegistry.asGeminiTools());
            chatMemory.append(sessionId, response);

            if (!response.isFunctionCall()) {
                return new ChatResponse(sessionId, response.firstText());
            }

            String toolName = response.functionCallName();
            Tool tool = toolRegistry.get(toolName);
            if (tool == null) {
                Map<String, Object> error = Map.of("error", "Unknown tool: " + toolName);
                chatMemory.append(sessionId, ChatMessage.functionResponse(toolName, error));
                continue;
            }

            Map<String, Object> result;
            try {
                result = tool.execute(response.functionCallArgs());
            } catch (Exception e) {
                result = Map.of("error", e.getMessage() == null ? "tool execution failed" : e.getMessage());
            }
            chatMemory.append(sessionId, ChatMessage.functionResponse(toolName, result));
        }

        return new ChatResponse(sessionId, "[에러] 도구 호출 루프 한계 초과");
    }
}