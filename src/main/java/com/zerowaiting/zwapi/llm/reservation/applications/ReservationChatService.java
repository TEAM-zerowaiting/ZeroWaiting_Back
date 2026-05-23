package com.zerowaiting.zwapi.llm.reservation.applications;

import com.zerowaiting.zwapi.llm.reservation.dto.ChatRequest;
import com.zerowaiting.zwapi.llm.reservation.dto.ChatResponse;
import com.zerowaiting.zwapi.llm.shared.client.GeminiClient;
import com.zerowaiting.zwapi.llm.shared.memory.ChatMemory;
import com.zerowaiting.zwapi.llm.shared.memory.ChatMessage;
import com.zerowaiting.zwapi.llm.shared.tool.Tool;
import com.zerowaiting.zwapi.llm.shared.tool.ToolRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReservationChatService {

    private static final int MAX_TOOL_LOOPS = 5;

    private static final DateTimeFormatter TODAY_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd (E)", Locale.KOREAN);

    private static final String SYSTEM_PROMPT_TEMPLATE = """
            당신은 ZeroWaiting 식당 예약 어시스턴트입니다. 도구를 사용해 사용자의 예약 요청을 처리합니다.

            == 오늘 날짜 ==
            오늘은 %s 입니다. 사용자가 연도를 말하지 않은 날짜는 반드시 이 날짜를 기준으로 해석하세요.
            예: 오늘이 2026-05-23이고 사용자가 "5월 25일"이라고 하면 → "2026-05-25".
            과거 연도(2024 등)를 임의로 쓰지 마세요.

            == 사용 가능 도구 ==
            - findAvailableSlots(restaurantName, date, time, partySize): 가게 검색 + 가능 시간대 조회를 한 번에 처리
            - createReservation(restaurantName, date, time, partySize): 예약 정보 임시 기록 + 앱 안내

            == 필수 행동 규칙 ==
            1. 식당명/날짜/시간/인원이 모두 있으면 **즉시 findAvailableSlots를 호출**합니다.
               설명/인사/예고 없이 바로 도구를 호출하세요.
            2. **절대 하지 말 것**: "확인해드릴게요", "잠시만요" 같은 말로 응답한 뒤 도구를 호출하지 않는 행동.
               도구를 호출할 거면 텍스트 없이 바로 호출하세요.
            3. 누락된 필수 정보(식당명/날짜/시간/인원)는 한 번에 하나씩 사용자에게 물어봅니다.
            4. 도구 응답 처리:
               - status="OK", requestedTimeAvailable=true: 사용자에게 확정 의사 확인
               - status="OK", requestedTimeAvailable=false: availableSlots 중 가까운 시간 1~3개 제안
               - status="NOT_FOUND": "검색되는 가게가 없습니다" 안내
               - status="AMBIGUOUS": candidates 목록(이름+주소)을 보여주고 사용자에게 어느 가게인지 확인
               - status="LOOKUP_FAILED": 도구의 message를 사용자에게 전달 (날짜 확인 유도)
            5. 사용자가 "예약해줘"/"그걸로 해줘" 등 명시적 확정 시에만 createReservation 호출.
            6. createReservation 호출 후 응답의 userMessage를 그대로 사용자에게 전달.

            == 정보 정규화 ==
            - 날짜: 항상 YYYY-MM-DD (위 "오늘 날짜" 섹션 참고하여 해석)
            - 시간: HH:mm (24시간). "저녁 7시" → "19:00"
            - 인원: 정수
            - **restaurantName은 사용자가 입력한 식당명을 글자 그대로 전달합니다**.
              절대로 약어를 풀거나
              영문/한글 변환하거나
              유사 단어로 치환하지 마세요. 사용자 입력 텍스트 그대로 사용하세요.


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

        String systemPrompt = String.format(SYSTEM_PROMPT_TEMPLATE, LocalDate.now().format(TODAY_FORMAT));

        for (int i = 0; i < MAX_TOOL_LOOPS; i++) {
            List<ChatMessage> history = chatMemory.getHistory(sessionId);
            ChatMessage response = geminiClient.generate(systemPrompt, history, toolRegistry.asGeminiTools());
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
                log.error("Tool '{}' execution failed. args={}", toolName, response.functionCallArgs(), e);
                result = Map.of("error", e.getMessage() == null ? "tool execution failed" : e.getMessage());
            }
            chatMemory.append(sessionId, ChatMessage.functionResponse(toolName, result));
        }

        return new ChatResponse(sessionId, "[에러] 도구 호출 루프 한계 초과");
    }
}