package fr.uge.jee.entity;
import javax.persistence.*;

public interface Vote<T> {
    Long getId();
    User getUser();
    T getTarget();
    int getVoteType();
}
