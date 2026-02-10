package org.example.user_service_phone_ecommerce.mapper;

import org.example.user_service_phone_ecommerce.dto.UpdateUserRequest;
import org.example.user_service_phone_ecommerce.dto.UserInformationForUserService;
import org.example.user_service_phone_ecommerce.entity.User;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface UserMapper {
    //MapStruct KHÔNG TỰ HIỂU userId = id
    @Mapping(target = "id", source = "userId")
    User fromUserInformationForUserService (UserInformationForUserService information);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    User fromUpdateUserRequest (UpdateUserRequest request, @MappingTarget User user);
}
