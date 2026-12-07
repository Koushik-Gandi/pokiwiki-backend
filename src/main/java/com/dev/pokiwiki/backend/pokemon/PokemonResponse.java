package com.dev.pokiwiki.backend.pokemon;

import java.util.List;

public record PokemonResponse(
		int index,
		String name,
		int generation,
		List<String> type,
		String description,
		String evolution,
		List<String> abilities,
		PokemonBaseStats baseStats,
		String imagePath) {
}
