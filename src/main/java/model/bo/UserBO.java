package model.bo;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.bo.ImageProcessingService.ImageSpec;
import model.dao.PasswordResetTokenDAO;
import model.dao.UserDAO;
import model.dto.response.auth.ResponsesTokensJson;
import model.dto.response.user.ResponseRegisteredUserJson;
import model.dto.user.request.RequestChangePasswordJson;
import model.dto.user.request.RequestRegisterUserJson;
import model.dto.user.request.RequestUpdateProfileJson;
import model.dto.user.response.ResponseUserProfileJson;
import model.entity.UserEntity;
import model.entity.enums.UserRole;
import model.mapper.UserMapper;
import model.security.cryptography.BCryptEncrypter;
import model.security.token.generator.JwtTokenGenerator;
import model.security.token.parse.JwtTokenParser;
import org.jboss.resteasy.reactive.multipart.FileUpload;
import shared.exceptions.exceptionsBase.ErrorOnValidationException;
import shared.exceptions.exceptionsBase.ForbiddenException;
import shared.exceptions.exceptionsBase.InvalidTokenException;
import shared.exceptions.exceptionsBase.NotFoundException;

import java.io.File;
import java.nio.file.Files;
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
    @Inject
    SecurityIdentity securityIdentity;
    @Inject
    ImageProcessingService imageProcessingService;
    @Inject
    PasswordResetTokenDAO passwordResetTokenDAO;

    @Transactional
    public ResponseRegisteredUserJson add(RequestRegisterUserJson request) {
        var emailExist = userDAO.existsByEmail(request.email());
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

        boolean adminAlreadyExists = userDAO.existsByRole(UserRole.ADMIN);

        if (adminAlreadyExists && !securityIdentity.hasRole(UserRole.ADMIN.name().toLowerCase())) {
            throw new ForbiddenException("Apenas administradores podem criar novos administradores.");
        }

        var emailExist = userDAO.existsByEmail(request.email());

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

    // Retorna apenas os dados públicos do perfil (nunca a entidade, que contém o hash da senha)
    public ResponseUserProfileJson getUserProfile() {
        return userMapper.toResponse(getAuthenticatedUser());
    }

    @Transactional
    public ResponseUserProfileJson updateProfile(RequestUpdateProfileJson request) {
        var user = getAuthenticatedUser();
        var email = request.email().trim();

        // O e-mail é a credencial de login: alterá-lo exige confirmar a senha
        if (!email.equals(user.getEmail())) {
            requireCurrentPassword(user, request.currentPassword(), "Informe a senha atual para alterar o e-mail.");

            if (userDAO.existsByEmailAndIdNot(email, user.getId()))
                throw new ErrorOnValidationException(List.of("E-mail já cadastrado no sistema."));
        }

        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPhone(request.phone() == null || request.phone().isBlank() ? null : request.phone().trim());

        return userMapper.toResponse(user);
    }

    @Transactional
    public void changePassword(RequestChangePasswordJson request) {
        var user = getAuthenticatedUser();

        requireCurrentPassword(user, request.currentPassword(), "Informe a senha atual.");

        if (!request.newPassword().equals(request.confirmPassword()))
            throw new ErrorOnValidationException(List.of("A confirmação não confere com a nova senha."));

        if (encrypter.checkPassword(request.newPassword(), user.getPassword()))
            throw new ErrorOnValidationException(List.of("A nova senha deve ser diferente da atual."));

        user.setPassword(encrypter.hashPassword(request.newPassword()));

        // Um link de redefinição pedido antes da troca deixa de valer
        passwordResetTokenDAO.invalidateByUserId(user.getId());
    }

    @Transactional
    public ResponseUserProfileJson updatePhoto(FileUpload image) {
        var errors = imageProcessingService.validate(image, ImageSpec.PROFILE_PHOTO);

        if (!errors.isEmpty())
            throw new ErrorOnValidationException(errors);

        return replacePhoto(imageProcessingService.process(image, ImageSpec.PROFILE_PHOTO));
    }

    @Transactional
    public ResponseUserProfileJson removePhoto() {
        return replacePhoto(null);
    }

    /** Arquivo da foto do usuário autenticado; ninguém acessa a foto de outra conta. */
    public File getPhoto() {
        var fileName = getAuthenticatedUser().getPhotoFileName();

        if (fileName != null) {
            var path = imageProcessingService.resolve(fileName, ImageSpec.PROFILE_PHOTO);
            if (Files.isRegularFile(path)) return path.toFile();
        }

        throw new NotFoundException("Foto de perfil não encontrada.");
    }

    private ResponseUserProfileJson replacePhoto(String fileName) {
        var user = getAuthenticatedUser();
        var previous = user.getPhotoFileName();

        user.setPhotoFileName(fileName);
        userDAO.flush();
        imageProcessingService.delete(previous, ImageSpec.PROFILE_PHOTO);

        return userMapper.toResponse(user);
    }

    private void requireCurrentPassword(UserEntity user, String password, String missingMessage) {
        if (password == null || password.isBlank())
            throw new ErrorOnValidationException(List.of(missingMessage));

        // 400, e não 401: a sessão continua válida, apenas a senha digitada está errada
        if (!encrypter.checkPassword(password, user.getPassword()))
            throw new ErrorOnValidationException(List.of("Senha atual incorreta."));
    }

    private UserEntity getAuthenticatedUser() {
        var user = jwtTokenParser.getUser();

        if (user == null)
            throw new InvalidTokenException();

        return user;
    }
}