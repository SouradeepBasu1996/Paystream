package com.brainstudio.paystream.account.service;

import com.brainstudio.paystream.account.dto.HolderDto;
import com.brainstudio.paystream.account.model.AccountHolder;
import com.brainstudio.paystream.account.repository.AccountHolderRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AccountHolderService {

    private final AccountHolderRepository accountHolderRepository;

    @Transactional
    public List<HolderDto> findAllHolders(Long accountId){
        List<AccountHolder> accountHolders = accountHolderRepository.findByAccount_Id(accountId);
        return accountHolders.stream().map(holder-> new HolderDto(
                holder.getCustomer().getId(),
                holder.getCustomer().getName(),
                holder.getHolderType()
        )).toList();
    }
}
