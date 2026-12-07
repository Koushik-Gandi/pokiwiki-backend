package com.dev.pokiwiki.backend.pokemon;

import java.util.List;

public record PokemonPageResponse(
		List<PokemonResponse> content,
		int page,
		int size,
		long totalElements,
		int totalPages) {
}
