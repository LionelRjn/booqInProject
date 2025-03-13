package fr.uge.booqin.hibernate.entity.user;

import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToOne;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.util.UUID;
import java.time.Instant;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class PasswordResetToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;


    @Column(nullable = false, unique = true)
    private String token;

    @OneToOne
    @JoinColumn(nullable = false, name = "user_id")
    private User user;

    @Column(nullable = false)
    private Instant expiresAt;

    public PasswordResetToken(User user) {
        this.token = UUID.randomUUID().toString();
        this.user = user;
        this.expiresAt = Instant.now().plusSeconds(30 * 60); // expire in 30 min
    }

    public boolean isExpired() {
        return Instant.now().isAfter(expiresAt);
    }


}
