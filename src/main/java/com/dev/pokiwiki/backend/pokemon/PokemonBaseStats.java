package com.dev.pokiwiki.backend.pokemon;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(name = "PokemonBaseStats", description = "The six Pokémon base statistics.")
public record PokemonBaseStats(
		@JsonProperty("HP")
		@Schema(description = "Hit points", example = "50", requiredMode = Schema.RequiredMode.REQUIRED)
		Integer hp,
		@JsonProperty("Attack")
		@Schema(description = "Attack", example = "50", requiredMode = Schema.RequiredMode.REQUIRED)
		Integer attack,
		@JsonProperty("Defense")
		@Schema(description = "Defense", example = "50", requiredMode = Schema.RequiredMode.REQUIRED)
		Integer defense,
		@JsonProperty("Sp. Attack")
		@Schema(description = "Special attack", example = "50", requiredMode = Schema.RequiredMode.REQUIRED)
		Integer specialAttack,
		@JsonProperty("Sp. Defense")
		@Schema(description = "Special defense", example = "50", requiredMode = Schema.RequiredMode.REQUIRED)
		Integer specialDefense,
		@JsonProperty("Speed")
		@Schema(description = "Speed", example = "50", requiredMode = Schema.RequiredMode.REQUIRED)
		Integer speed) {
}
