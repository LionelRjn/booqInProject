package fr.uge.booqin.hibernate.entity.book;

import fr.uge.booqin.hibernate.entity.user.User;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "ShippingLabels")
@Getter
@Setter
@NoArgsConstructor
public class Etiquette {
    @Id
    @GeneratedValue
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lender_id")
    private User lender;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "recipient_id")
    private User recipient;

    public Etiquette(User lender, User recipient) {
        this.lender = Objects.requireNonNull(lender);
        this.recipient = Objects.requireNonNull(recipient);
    }
}