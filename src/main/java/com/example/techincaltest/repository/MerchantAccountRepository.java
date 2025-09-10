package com.example.techincaltest.repository;

import com.example.techincaltest.pojo.entity.MerchantAccount;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.QueryHints;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface MerchantAccountRepository extends JpaRepository<MerchantAccount, UUID> {

    @NonNull
    @Query("SELECT ma FROM MerchantAccount ma WHERE ma.id = :id")
    @Lock(LockModeType.PESSIMISTIC_FORCE_INCREMENT)
    Optional<MerchantAccount> findByIdForUpdate(@NonNull UUID id);

}
