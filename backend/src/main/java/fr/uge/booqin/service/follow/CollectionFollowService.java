package fr.uge.booqin.service.follow;


import fr.uge.booqin.hibernate.entity.collection.BookCollection;
import fr.uge.booqin.hibernate.entity.follow.CollectionFollow;
import fr.uge.booqin.hibernate.entity.follow.UserFollow;
import fr.uge.booqin.hibernate.entity.user.User;
import fr.uge.booqin.repository.follow.CollectionFollowRepository;
import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import org.hibernate.mapping.Collection;
import org.springframework.stereotype.Service;

import java.util.Set;
import java.util.stream.Collectors;

@AllArgsConstructor
@Service
public class CollectionFollowService {

    private CollectionFollowRepository collectionFollowRepository;


    @Transactional
    public Set<BookCollection> findFollows(User user) {
        return collectionFollowRepository.findAllByUser(user)
                .stream()
                .map(CollectionFollow::getEntity)
                .collect(Collectors.toSet());
    }
}
