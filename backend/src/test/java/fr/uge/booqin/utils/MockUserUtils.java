package fr.uge.booqin.utils;

import fr.uge.booqin.hibernate.entity.user.Address;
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

    public static User withUserRole() {
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.USER));
        fakeUser.setAddress(new Address(10, "Rue de Paris", 75000, "Paris", Address.Country.FRANCE));
        return fakeUser;
    }

    public static User withAdminRole() {
        User fakeUser = new User();
        fakeUser.setUsername("Yannn");
        fakeUser.setPassword("azerty");
        fakeUser.setAuthority(new Authority(Authority.AuthorityLevel.ADMIN));
        fakeUser.setAddress(new Address(10, "Rue de Paris", 75000, "Paris", Address.Country.FRANCE));
        return fakeUser;
    }
}
