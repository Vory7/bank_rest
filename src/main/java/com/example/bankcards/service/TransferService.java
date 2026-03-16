package com.example.bankcards.service;

import com.example.bankcards.dto.TransferRequest;
import com.example.bankcards.entity.Card;
import com.example.bankcards.entity.Transfer;
import com.example.bankcards.repository.CardRepository;
import com.example.bankcards.repository.TransferRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TransferService {

    private final CardRepository cardRepository;
    private final TransferRepository transferRepository;

    public TransferService(CardRepository cardRepository,
                           TransferRepository transferRepository) {
        this.cardRepository = cardRepository;
        this.transferRepository = transferRepository;
    }

    @Transactional
    public void transfer(TransferRequest request) {

        Card from = cardRepository.findById(request.getFromCardId())
                .orElseThrow(() -> new RuntimeException("Source card not found"));

        Card to = cardRepository.findById(request.getToCardId())
                .orElseThrow(() -> new RuntimeException("Target card not found"));

        if (from.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Not enough money");
        }

        from.setBalance(from.getBalance().subtract(request.getAmount()));
        to.setBalance(to.getBalance().add(request.getAmount()));

        cardRepository.save(from);
        cardRepository.save(to);

        Transfer transfer = Transfer.builder()
                .fromCardId(from.getId())
                .toCardId(to.getId())
                .amount(request.getAmount())
                .createdAt(LocalDateTime.now())
                .build();

        transferRepository.save(transfer);
    }
}
