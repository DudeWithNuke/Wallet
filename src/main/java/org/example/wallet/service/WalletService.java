package org.example.wallet.service;

import lombok.RequiredArgsConstructor;
import org.example.wallet.dto.request.OperationType;
import org.example.wallet.dto.response.WalletBalanceResponse;
import org.example.wallet.dto.request.WalletOperationRequest;
import org.example.wallet.entity.Wallet;
import org.example.wallet.exception.InsufficientFundsException;
import org.example.wallet.exception.WalletNotFoundException;
import org.example.wallet.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class WalletService {
    private final WalletRepository walletRepository;

    @Transactional
    public WalletBalanceResponse applyOperation(WalletOperationRequest request) {
        UUID walletId = request.walletId();
        int updatedRows = request.operationType() == OperationType.DEPOSIT
                ? walletRepository.deposit(walletId, request.amount())
                : walletRepository.withdraw(walletId, request.amount());

        if (updatedRows == 0) {
            if (!walletRepository.existsById(walletId)) {
                throw new WalletNotFoundException(walletId);
            }
            throw new InsufficientFundsException();
        }

        return getBalance(walletId);
    }

    @Transactional(readOnly = true)
    public WalletBalanceResponse getBalance(UUID walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
        return new WalletBalanceResponse(wallet.getId(), wallet.getBalance());
    }
}
