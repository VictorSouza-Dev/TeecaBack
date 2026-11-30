package model.bo;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import model.dao.UserDAO;
import model.dto.request.auth.RequestLoginJson;
import model.dto.response.auth.ResponseLogin;
import model.dto.response.auth.ResponsesTokensJson;
import model.security.cryptography.BCryptEncrypter;
import model.security.token.generator.JwtTokenGenerator;
import shared.exceptions.exceptionsBase.ForbiddenException;
import shared.exceptions.exceptionsBase.InvalidLoginException;

@RequestScoped
public class AuthBO {

    @Inject
    UserDAO userDAO;
    @Inject
    JwtTokenGenerator jwtTokenGenerator;
    @Inject
    BCryptEncrypter encrypter;

    public ResponseLogin login(RequestLoginJson loginJson) {

        var user = userDAO.getByEmail(loginJson.email());
        if(user == null){
            throw  new InvalidLoginException();
        }

         boolean passwordIsValid =  encrypter.checkPassword(loginJson.password(), user.getPassword());
        if(!passwordIsValid){
            throw new InvalidLoginException();
        }

        // Verificado só depois da senha, para não revelar o estado de contas alheias
        if (!user.isActive()) {
            throw new ForbiddenException("Sua conta está desativada. Entre em contato com o administrador.");
        }

        var token = jwtTokenGenerator.generateJwtToken(user);

        return new ResponseLogin(
                user.getName(),
                user.getEmail(),
                user.getRole().name(),
                new ResponsesTokensJson(token)
        );
    }
}
