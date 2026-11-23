package com.zerowaiting.zwapi.support.user.tos;

import com.zerowaiting.zwapi.support.user.tos.dto.TosListResponse;
import lombok.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class TosController {
    private final TosService tosService;

    @GetMapping("/api/tos")
    @ResponseStatus(HttpStatus.OK)
    public TosListResponse getTosList() {
        return tosService.getTosList();
    }
}
