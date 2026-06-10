package org.example.wallet.repository;

import org.example.wallet.entity.Wallet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletRepository extends JpaRepository<Wallet, UUID> {

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            update wallets
               set balance = balance + :amount,
                   version = version + 1
             where id = :walletId
            """, nativeQuery = true)
    int deposit(@Param("walletId") UUID walletId, @Param("amount") BigDecimal amount);

    @Modifying(flushAutomatically = true, clearAutomatically = true)
    @Query(value = """
            update wallets
               set balance = balance - :amount,
                   version = version + 1
             where id = :walletId
               and balance >= :amount
            """, nativeQuery = true)
    int withdraw(@Param("walletId") UUID walletId, @Param("amount") BigDecimal amount);
}
