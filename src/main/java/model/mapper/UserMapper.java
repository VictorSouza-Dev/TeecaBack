package model.mapper;

import model.dto.user.request.RequestRegisterUserJson;
import model.dto.user.response.ResponseUserProfileJson;
import model.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "cdi")
public interface UserMapper {

    @Mapping(target = "password", ignore = true)
    UserEntity toEntity(RequestRegisterUserJson userDTO);

    ResponseUserProfileJson toResponse(UserEntity user);

}
