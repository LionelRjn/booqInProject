package fr.uge.booqin.hibernate.entity.user;


import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "Authority")
public class Authority {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private  Long id;
    private AuthorityLevel authorityLevel;

    public Authority(AuthorityLevel authorityLevel) {
        this.authorityLevel = authorityLevel;
    }

    public enum AuthorityLevel {
        ADMIN,
        USER
    }
}
