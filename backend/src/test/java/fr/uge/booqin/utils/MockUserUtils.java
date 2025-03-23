package fr.uge.booqin.utils;

import fr.uge.booqin.hibernate.entity.user.Authority;
import fr.uge.booqin.hibernate.entity.user.User;

public class MockUserUtils {

    private static int i = 0; // Guaranty uniques email and username

    public static User withUsername(String username) {
        User user = new User();
        user.setUsername(username);
        user.setEmail("temp.mail" + i++ + "@gmail.com");
        user.setFirstname("Loremp ipsum");
        user.setLastname("Loremp ipsum");
        user.setPassword("Loremp ipsum");
        user.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        return user;
    }

    public static User withEmail(String email) {
        User user = new User();
        user.setUsername("Lorempipsum" + i++);
        user.setEmail(email);
        user.setFirstname("Loremp ipsum");
        user.setLastname("Loremp ipsum");
        user.setPassword("Loremp ipsum");
        return user;
    }
}
