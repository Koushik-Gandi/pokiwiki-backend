package com.dev.pokiwiki.backend.pokemon;

public class PokemonAlreadyExistsException extends RuntimeException {

	public PokemonAlreadyExistsException(int id) {
		super("Pokémon with Pokédex number " + id + " already exists");
	}

}
