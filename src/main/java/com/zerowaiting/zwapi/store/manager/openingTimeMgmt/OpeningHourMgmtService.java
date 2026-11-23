package com.zerowaiting.zwapi.store.manager.openingTimeMgmt;

import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.exception.UnauthorizedException;
import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto.OpeningHoursGetterResponse;
import com.zerowaiting.zwapi.store.manager.openingTimeMgmt.dto.StoreOpeningHourDto;
import com.zerowaiting.zwapi.store.manager.storeMgmt.domain.Store;
import com.zerowaiting.zwapi.store.manager.tableMgmt.TableMgmtRepository;
import com.zerowaiting.zwapi.store.manager.tableMgmt.dto.StoreTableDto;
import com.zerowaiting.zwapi.store.manager.utils.StoreFinder;
import com.zerowaiting.zwapi.store.shared.openingTime.domain.StoreOpeningHours;
import com.zerowaiting.zwapi.store.shared.table.domain.StoreTable;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.CheckRole.checkManager;

@Service
@RequiredArgsConstructor
public class OpeningHourMgmtService {
    private final OpeningHourMgmtRepository openingHourMgmtRepository;
    private final ModelMapper modelMapper;
    private final StoreFinder storeFinder;

    public OpeningHoursGetterResponse getOpeningHoursInfo(Long storeId) {
        Store store = storeFinder.checkAuthAndGetStore(storeId);

        List<StoreOpeningHours> storeOpeningHourList = openingHourMgmtRepository.findByStoreId(storeId);
        List<StoreOpeningHourDto> storeOpeningHourDtoList = storeOpeningHourList.stream()
                .map(oh -> modelMapper.map(oh, StoreOpeningHourDto.class))
                .toList();

        return OpeningHoursGetterResponse.builder()
                .storeId(store.getId())
                .closeDate(store.getCloseDate())
                .storeOpeningHourList(storeOpeningHourDtoList)
                .build();
    }

    @Transactional
    public void registerOpeningHours(Long storeId, StoreOpeningHourDto request) {
        Store store = storeFinder.checkAuthAndGetStore(storeId);

        StoreOpeningHours openingHours = modelMapper.map(request, StoreOpeningHours.class);
        openingHours.setStore(store);

        openingHourMgmtRepository.save(openingHours);
    }

    @Transactional
    public void updateOpeningHours(Long storeId, StoreOpeningHourDto request) {
        System.out.println(storeId);
        System.out.println(request);
        storeFinder.checkAuthAndGetStore(storeId);

        StoreOpeningHours storeOpeningHours = openingHourMgmtRepository.findById(request.getId())
                .orElseThrow(() -> new NotFoundException("시간이 존재하지 않습니다."));

        storeOpeningHours.setDayOfWeek(request.getDayOfWeek());
        storeOpeningHours.setOpenTime(request.getOpenTime());
        storeOpeningHours.setCloseTime(request.getCloseTime());
        storeOpeningHours.setBreakStart(request.getBreakStart());
        storeOpeningHours.setBreakEnd(request.getBreakEnd());
        storeOpeningHours.setIsClosed(request.getIsClosed());
        storeOpeningHours.setLastOrderTime(request.getLastOrderTime());
    }

    @Transactional
    public void deleteOpeningHours(Long openingHoursId) {
        checkManager();
        Store store = storeFinder.getStoreByManagerId();

        StoreOpeningHours openingHours = openingHourMgmtRepository.findById(openingHoursId)
                .orElseThrow(() -> new NotFoundException("해당 시간이 없습니다."));

        if (!openingHours.getStore().equals(store)) {
            throw new UnauthorizedException("접근 권한이 없습니다.");
        }

        openingHourMgmtRepository.delete(openingHours);
    }
}
