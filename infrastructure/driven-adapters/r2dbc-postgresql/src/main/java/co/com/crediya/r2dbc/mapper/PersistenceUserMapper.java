package co.com.crediya.r2dbc.mapper;

import co.com.crediya.model.user.User;
import co.com.crediya.r2dbc.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PersistenceUserMapper {

    User toDomain(UserEntity userEntity);

    @Mapping(target = "userId", ignore = true)
    UserEntity toEntity(User user);
}
