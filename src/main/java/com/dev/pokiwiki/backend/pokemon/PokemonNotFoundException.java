package com.dev.pokiwiki.backend.pokemon;

public class PokemonNotFoundException extends RuntimeException {

	public PokemonNotFoundException(int id) {
		super("Pokémon with Pokédex number " + id + " was not found");
	}

}
