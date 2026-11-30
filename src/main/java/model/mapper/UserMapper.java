package model.mapper;

import model.dto.request.user.RequestRegisterUserJson;
import model.dto.response.user.ResponseUserProfileJson;
import model.entity.UserEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "cdi")
public interface UserMapper {

    @Mapping(target = "password", ignore = true)
    UserEntity toEntity(RequestRegisterUserJson userDTO);

    @Mapping(target = "photoUrl", expression =
            "java(user.getPhotoFileName() == null ? null : \"/user/me/photo?v=\" + user.getPhotoFileName())")
    ResponseUserProfileJson toResponse(UserEntity user);

}
