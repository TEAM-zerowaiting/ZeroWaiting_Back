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
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import static com.zerowaiting.zwapi.global.util.identity.IdentityGetterUtil.getIdentityInfo;

@Service
@RequiredArgsConstructor
public class ZeropayService {
    private final UserAccountRepository userAccountRepository;
    private final UserTransactionDetailRepository userTransactionDetailRepository;
    private final ModelMapper modelMapper;

    public AccountInfoResponse getAccountInfo() {
        UserAccount account = findAccount();

        return AccountInfoResponse.builder()
                .bankCode(account.getBankCode())
                .accountNumber(account.getAccountNumber())
                .accountHolderName(account.getAccountHolderName())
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
        if (start.equals(end)) {
            dbList = userTransactionDetailRepository.findByDate(end);
        } else {
            dbList = userTransactionDetailRepository.findByTerm(start, end);
        }

        List<AccountTransactionDto> filteredDtoList = list.stream()
                .filter(fetched -> dbList.stream()
                        .noneMatch(db ->
                                Objects.equals(db.getDate(), fetched.getDate()) &&
                                        Objects.equals(db.getTime(), fetched.getTime()) &&
                                        Objects.equals(db.getCounterparty(), fetched.getCounterparty()) &&
                                        Objects.equals(db.getAmount(), fetched.getAmount()) &&
                                        Objects.equals(db.getBalance(), fetched.getBalance())
                        ))

                .toList();

        List<UserTransactionDetail> saveList = filteredDtoList.stream()
                .map(dto -> {
                    UserAccount account = userAccountRepository.findByNickname(dto.getDisplayName());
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
                            .transactionType(dto.getType().equals("입금") ? TransactionType.DEPOSIT : TransactionType.WITHDRAWAL)
                            .branch(dto.getBranch())
                            .build();
                })
                .filter(Objects::nonNull)
                .toList();

        userTransactionDetailRepository.saveAll(saveList);
    }

}
