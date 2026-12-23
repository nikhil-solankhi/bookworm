package com.bookworm.user.service;

import com.bookworm.common.exception.BusinessException;
import com.bookworm.common.exception.ResourceNotFoundException;
import com.bookworm.user.dto.UserDtos.AddressRequest;
import com.bookworm.user.dto.UserDtos.AddressResponse;
import com.bookworm.user.dto.UserDtos.UpdateProfileRequest;
import com.bookworm.user.dto.UserDtos.UserProfileResponse;
import com.bookworm.user.dto.UserDtos.WalletResponse;
import com.bookworm.user.entity.User;
import com.bookworm.user.entity.UserAddress;
import com.bookworm.user.entity.WalletTransaction;
import com.bookworm.user.mapper.UserMapper;
import com.bookworm.user.repository.UserAddressRepository;
import com.bookworm.user.repository.UserRepository;
import com.bookworm.user.repository.WalletTransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserAddressRepository addressRepository;
    private final WalletTransactionRepository walletTransactionRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public User getUserEntity(UUID userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
    }

    @Transactional(readOnly = true)
    public UserProfileResponse getProfile(UUID userId) {
        return userMapper.toProfileResponse(getUserEntity(userId));
    }

    @Transactional
    public UserProfileResponse updateProfile(UUID userId, UpdateProfileRequest request) {
        User user = getUserEntity(userId);
        user.setFirstName(request.firstName().trim());
        user.setLastName(request.lastName().trim());
        user.setPhone(request.phone());
        log.info("Updated profile for user {}", userId);
        return userMapper.toProfileResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<AddressResponse> getAddresses(UUID userId) {
        return addressRepository.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId)
                .stream()
                .map(userMapper::toAddressResponse)
                .toList();
    }

    @Transactional
    public AddressResponse addAddress(UUID userId, AddressRequest request) {
        User user = getUserEntity(userId);
        if (request.isDefault()) {
            addressRepository.findAllByUserIdOrderByDefaultAddressDescCreatedAtDesc(userId)
                    .forEach(existing -> existing.setDefaultAddress(false));
        }
        UserAddress entity = userMapper.toAddressEntity(request);
        entity.setUser(user);
        UserAddress saved = addressRepository.save(entity);
        log.info("Added delivery address {} for user {}", saved.getId(), userId);
        return userMapper.toAddressResponse(saved);
    }

    @Transactional
    public void deleteAddress(UUID userId, UUID addressId) {
        UserAddress address = addressRepository.findByIdAndUserId(addressId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Address", addressId));
        address.setDeleted(true);
        addressRepository.save(address);
        log.info("Soft deleted address {} for user {}", addressId, userId);
    }

    @Transactional(readOnly = true)
    public WalletResponse getWallet(UUID userId) {
        User user = getUserEntity(userId);
        List<WalletTransaction> txs = walletTransactionRepository.findAllByUserIdOrderByCreatedAtDesc(userId);
        return new WalletResponse(
                user.getGiftPoints(),
                BigDecimal.valueOf(user.getGiftPoints()),
                txs.stream().map(userMapper::toWalletTransactionResponse).toList()
        );
    }

    @Transactional
    public void redeemGiftPoints(User user, int points, UUID orderId) {
        if (points <= 0) {
            return;
        }
        if (user.getGiftPoints() < points) {
            throw new BusinessException("INSUFFICIENT_GIFT_POINTS",
                    "Requested " + points + " gift points, but only " + user.getGiftPoints() + " available");
        }
        user.setGiftPoints(user.getGiftPoints() - points);
        userRepository.save(user);

        WalletTransaction tx = new WalletTransaction();
        tx.setUser(user);
        tx.setOrderId(orderId);
        tx.setTransactionType(WalletTransaction.TransactionType.REDEEM);
        tx.setPoints(-points);
        tx.setDescription("Redeemed on order");
        walletTransactionRepository.save(tx);
    }

    @Transactional
    public void creditGiftPoints(User user, int points, UUID orderId, WalletTransaction.TransactionType type, String description) {
        if (points <= 0) {
            return;
        }
        user.setGiftPoints(user.getGiftPoints() + points);
        userRepository.save(user);

        WalletTransaction tx = new WalletTransaction();
        tx.setUser(user);
        tx.setOrderId(orderId);
        tx.setTransactionType(type);
        tx.setPoints(points);
        tx.setDescription(description);
        walletTransactionRepository.save(tx);
    }
}
