package model.bo.admin;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import model.dao.CartDAO;
import model.dao.FavoriteDAO;
import model.dao.UserDAO;
import model.dto.request.user.RequestAdminCreateUserJson;
import model.dto.response.admin.ResponseAdminUserDetailJson;
import model.dto.response.admin.ResponseAdminUserJson;
import model.entity.UserEntity;
import model.mapper.AdminMapper;
import model.security.cryptography.BCryptEncrypter;
import model.security.token.JwtTokenParser;
import shared.exceptions.ErrorOnValidationException;
import shared.exceptions.NotFoundException;

import java.util.List;
import java.util.UUID;

@RequestScoped
public class AdminUserBO {

    @Inject UserDAO userDAO;
    @Inject CartDAO cartDao;
    @Inject FavoriteDAO favoriteDAO;
    @Inject AdminMapper adminMapper;
    @Inject JwtTokenParser token;
    @Inject BCryptEncrypter encrypter;

    @Transactional
    public List<ResponseAdminUserJson> findAll() {
        var cartCounts = cartDao.countGroupedByUserId();

        return userDAO.findAll()
                .stream()
                .map(user -> adminMapper.toUser(user, cartCounts.getOrDefault(user.getId(), 0L)))
                .toList();
    }

    /** Cria uma conta comum ou de administrador. Não emite token: a sessão continua a de quem criou. */
    @Transactional
    public ResponseAdminUserJson create(RequestAdminCreateUserJson request) {
        var email = request.email().trim();

        if (userDAO.existsByEmailIgnoreCase(email))
            throw new ErrorOnValidationException(List.of("E-mail já cadastrado no sistema."));

        var user = new UserEntity();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setPassword(encrypter.hashPassword(request.password()));
        user.setRole(request.role());

        userDAO.save(user);

        return adminMapper.toUser(user, 0L);
    }

    @Transactional
    public ResponseAdminUserDetailJson findByPublicId(UUID publicId) {
        return toDetail(getUser(publicId));
    }

    @Transactional
    public ResponseAdminUserDetailJson updateStatus(UUID publicId, boolean active) {
        var user = getUser(publicId);
        var current = token.getUser();

        if (!active && current.getPublicId().equals(user.getPublicId())) {
            throw new ErrorOnValidationException(List.of("Você não pode desativar a própria conta."));
        }

        user.setActive(active);

        return toDetail(user);
    }

    private ResponseAdminUserDetailJson toDetail(UserEntity user) {
        return adminMapper.toUserDetail(
                user,
                favoriteDAO.countByUserId(user.getId()),
                cartDao.getByUserId(user.getId())
        );
    }

    private UserEntity getUser(UUID publicId) {
        var user = userDAO.getByUUID(publicId);

        if (user == null)
            throw new NotFoundException("Usuário não encontrado.");

        return user;
    }
}
