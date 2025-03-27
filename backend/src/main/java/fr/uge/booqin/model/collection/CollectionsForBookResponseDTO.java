package fr.uge.booqin.model.collection;

import fr.uge.booqin.hibernate.entity.collection.BookCollection;

import java.util.Set;

public record CollectionsForBookResponseDTO(Set<BookCollection> collections) {}