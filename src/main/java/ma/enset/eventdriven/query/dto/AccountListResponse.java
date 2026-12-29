package ma.enset.eventdriven.query.dto;

import java.util.List;

/** Enveloppe typée : une List brute perdrait le type de ses éléments en JSON via Axon Server. */
public record AccountListResponse(List<AccountResponse> accounts) {
}
