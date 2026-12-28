package dev.iravest.gamehub.user.repository;

import dev.iravest.gamehub.user.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AddressRepository extends JpaRepository<Address, UUID> {

    List<Address> findAllByUserIdAndDeletedAtIsNull(UUID userId);

    Optional<Address> findByIdAndUserIdAndDeletedAtIsNull(UUID id, UUID userId);

    Optional<Address> findByUserIdAndIsDefaultTrueAndDeletedAtIsNull(UUID userId);
}