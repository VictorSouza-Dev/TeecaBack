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

    // O ?v= muda junto com a foto, evitando que o navegador mostre a imagem antiga
    @Mapping(target = "photoUrl", expression =
            "java(user.getPhotoFileName() == null ? null : \"/user/me/photo?v=\" + user.getPhotoFileName())")
    ResponseUserProfileJson toResponse(UserEntity user);

}
