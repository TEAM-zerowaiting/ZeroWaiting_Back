package com.zerowaiting.zwapi.reservation.user.myTable;

import com.zerowaiting.zwapi.reservation.user.myTable.dto.MyTableDataResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/mytable")
public class MyTableController {
    private final MyTableService myTableService;

    //현재 테이블 내역 불러오기
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public MyTableDataResponse getMyCurrentTable() {
        return myTableService.getMyCurrentTable();
    }
}
