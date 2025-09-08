package co.com.crediya.r2dbc.mapper;

import co.com.crediya.model.user.User;
import co.com.crediya.r2dbc.entity.UserEntity;
import org.mapstruct.Mapper;

public interface PersistenceUserMapper {

    User toDomain(UserEntity userEntity);

    UserEntity toEntity(User user);
}
