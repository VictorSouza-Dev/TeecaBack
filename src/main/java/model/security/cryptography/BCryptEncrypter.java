package model.security.cryptography;

import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class BCryptEncrypter {
    private static final int salt = 12;

    public String hashPassword(String password) {
        return org.mindrot.jbcrypt.BCrypt.hashpw(password, org.mindrot.jbcrypt.BCrypt.gensalt(salt));
    }
    
    public boolean checkPassword(String password, String hash) {
        return org.mindrot.jbcrypt.BCrypt.checkpw(password, hash);
    }
}
