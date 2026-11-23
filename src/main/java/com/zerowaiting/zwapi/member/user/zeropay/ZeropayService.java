package com.zerowaiting.zwapi.member.user.zeropay;

import com.zerowaiting.zwapi.global.enums.TransactionType;
import com.zerowaiting.zwapi.global.exception.NotFoundException;
import com.zerowaiting.zwapi.global.util.identity.Identity;
import com.zerowaiting.zwapi.member.user.zeropay.domain.UserAccount;
import com.zerowaiting.zwapi.member.user.zeropay.domain.UserAccountRepository;
import com.zerowaiting.zwapi.member.user.zeropay.domain.UserTransactionDetail;
import com.zerowaiting.zwapi.member.user.zeropay.domain.UserTransactionDetailRepository;
import com.zerowaiting.zwapi.member.user.zeropay.dto.AccountInfoResponse;
import com.zerowaiting.zwapi.member.user.zeropay.dto.AccountTransactionDto;
import com.zerowaiting.zwapi.member.user.zeropay.dto.TransListResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Slf4j
@Service
@RequiredArgsConstructor
public class ZeropayService {
    private final UserAccountRepository userAccountRepository;
    private final UserTransactionDetailRepository userTransactionDetailRepository;
    private final ModelMapper modelMapper;

    public AccountInfoResponse getAccountInfo() {
        UserAccount account = findAccount();

        return AccountInfoResponse.builder()
                .balance(account.getMoney())
                .build();
    }

    public TransListResponse getTransactionList() {
        UserAccount account = findAccount();

        List<UserTransactionDetail> transactionDetailList = userTransactionDetailRepository.findByUserAccount(account);
        List<AccountTransactionDto> transactionDetailDtoList = transactionDetailList.stream()
                .map(detail -> modelMapper.map(detail, AccountTransactionDto.class))
                .toList();

        return TransListResponse.builder().transactionDtoList(transactionDetailDtoList).build();
    }

    private UserAccount findAccount() {
        Identity identity = getIdentityInfo();
        long userId = identity.getId();

        return userAccountRepository.findByUserId(userId)
                .orElseThrow(() -> new NotFoundException("계좌정보가 존재하지 않습니다."));
    }

    @Transactional
    public void saveTransData(List<AccountTransactionDto> list) {
        List<UserTransactionDetail> dbList;
        LocalDate start = list.getFirst().getDate();
        LocalDate end = list.getLast().getDate();

        log.info(list.toString());
        if (start.equals(end)) {
            dbList = userTransactionDetailRepository.findByDate(end);
        } else {
            dbList = userTransactionDetailRepository.findByTerm(start, end);
        }

        Set<String> dbKeys = dbList.stream()
                .map(db -> db.getDate().toString() + db.getTime().toString() + db.getCounterparty() + db.getAmount() + db.getBalance())
                .collect(Collectors.toSet());

        List<AccountTransactionDto> filteredDtoList = list.stream()
                .filter(fetched -> !dbKeys.contains(
                        fetched.getDate().toString() + fetched.getTime().toString() + fetched.getCounterparty() + fetched.getAmount() + fetched.getBalance()
                ))
                .toList();

        List<UserTransactionDetail> saveList = filteredDtoList.stream()
                .map(dto -> {
                    String name = dto.getType().equals("deposit") ? dto.getCounterparty() : dto.getDisplayName();
                    UserAccount account = userAccountRepository.findByNickname(name);
                    if (account == null) return null;

                    account.setMoney(account.getMoney() + dto.getAmount());

                    return UserTransactionDetail.builder()
                            .userAccount(account)
                            .date(dto.getDate())
                            .time(dto.getTime())
                            .description(dto.getDescription())
                            .displayName(dto.getDisplayName())
                            .counterparty(dto.getCounterparty())
                            .amount(dto.getAmount())
                            .balance(dto.getBalance())
                            .transactionType(dto.getType().equals("deposit") ? TransactionType.DEPOSIT : TransactionType.WITHDRAWAL)
                            .branch(dto.getBranch())
                            .build();
                })
                .filter(Objects::nonNull)
                .toList();

        userTransactionDetailRepository.saveAll(saveList);
    }

}
