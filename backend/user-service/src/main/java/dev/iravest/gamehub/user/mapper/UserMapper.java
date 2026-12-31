package dev.iravest.gamehub.user.mapper;

import dev.iravest.gamehub.user.dto.response.AddressResponse;
import dev.iravest.gamehub.user.dto.response.UserResponse;
import dev.iravest.gamehub.user.entity.Address;
import dev.iravest.gamehub.user.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toUserResponse(User user){
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getPhone(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }

    public AddressResponse toAddressResponse(Address address){
        return new AddressResponse(
                address.getId(),
                address.getStreet(),
                address.getStreetNumber(),
                address.getCommune(),
                address.getCity(),
                address.getRegion(),
                address.isDefault(),
                address.getCreatedAt(),
                address.getUpdatedAt()
        );
    }
}
