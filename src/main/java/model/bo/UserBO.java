package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.UserDAO;
import model.dto.response.auth.ResponsesTokensJson;
import model.dto.response.user.ResponseRegisteredUserJson;
import model.dto.user.request.RequestRegisterUserJson;
import model.entity.UserEntity;
import model.entity.enums.UserRole;
import model.mapper.UserMapper;
import model.security.cryptography.BCryptEncrypter;
import model.security.token.generator.JwtTokenGenerator;
import model.security.token.parse.JwtTokenParser;
import org.mindrot.jbcrypt.BCrypt;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;

import java.util.List;

@RequestScoped
public class UserBO {

    @Inject
    UserDAO userDAO;
    @Inject
    UserMapper userMapper;
    @Inject
    JwtTokenParser jwtTokenParser;
    @Inject
    JwtTokenGenerator  jwtTokenGenerator;
    @Inject
    BCryptEncrypter encrypter;

    @Transactional
    public ResponseRegisteredUserJson add(RequestRegisterUserJson request) {
        var emailExist = userDAO.existActiveUserByEmail(request.email());
        if (emailExist) {
            throw new ErrorOnValidationException(List.of("E-mail já cadastrado no sistema."));
        }

        UserEntity user = userMapper.toEntity(request);
        user.setPassword(encrypter.hashPassword(request.password()));
        user.setRole(UserRole.USER);

        userDAO.save(user);

        return new ResponseRegisteredUserJson(
                user.getName(),
                new ResponsesTokensJson(jwtTokenGenerator.generateJwtToken(user))
        );
    }

    @Transactional
    public ResponseRegisteredUserJson addAdmin(RequestRegisterUserJson request) {

        var emailExist = userDAO.existActiveUserByEmail(request.email());

        if (emailExist) {
            throw new ErrorOnValidationException(List.of("E-mail já cadastrado no sistema."));
        }

        UserEntity user = userMapper.toEntity(request);

        user.setPassword(encrypter.hashPassword(request.password()));
        user.setRole(UserRole.ADMIN);

        userDAO.save(user);

        return new ResponseRegisteredUserJson(
                user.getName(),
                new ResponsesTokensJson(jwtTokenGenerator.generateJwtToken(user))
        );
    }

    public UserEntity getUserProfile() {
        return jwtTokenParser.getUser();
    }
}