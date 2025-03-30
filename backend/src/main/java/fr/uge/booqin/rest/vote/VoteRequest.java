package fr.uge.booqin.rest.vote;

import fr.uge.booqin.hibernate.entity.vote.VoteType;

public record VoteRequest(VoteType voteType){}