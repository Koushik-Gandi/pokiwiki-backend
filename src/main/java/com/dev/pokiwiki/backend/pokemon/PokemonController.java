package com.dev.pokiwiki.backend.pokemon;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Pokemon", description = "Browse and manage Pokémon entries")
public class PokemonController {

	private final PokemonService pokemonService;

	public PokemonController(PokemonService pokemonService) {
		this.pokemonService = pokemonService;
	}

	@GetMapping("/fetch-pokemon")
	@Operation(operationId = "listPokedexEntries", summary = "List Pokédex entries",
			description = "Returns a paginated list with optional generation, name, and type filters.")
	public PokemonPageResponse getPokemon(
			@RequestParam(required = false) Integer generation,
			@RequestParam(required = false) String search,
			@RequestParam(required = false) String type,
			@RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size) {
		return pokemonService.findPokemon(generation, search, type, page, size);
	}

	@GetMapping("/fetch-pokemon-by-id/{id}")
	@Operation(operationId = "getPokedexEntryById", summary = "Get Pokédex entry by ID",
			description = "Returns the entry matching the supplied Pokédex ID.")
	public PokemonResponse getPokemon(@PathVariable int id) {
		return pokemonService.getPokemon(id);
	}

	@PostMapping("/create-pokemon")
	@Operation(operationId = "createPokedexEntry", summary = "Create Pokédex entry",
			description = "Creates a Pokédex entry and returns the created record.")
	public ResponseEntity<PokemonResponse> createPokemon(@RequestBody PokemonRequest request) {
		PokemonResponse pokemon = pokemonService.createPokemon(request);
		return ResponseEntity.created(ServletUriComponentsBuilder.fromCurrentContextPath()
				.path("/api/v1/fetch-pokemon-by-id/{id}")
				.buildAndExpand(pokemon.index())
				.toUri()).body(pokemon);
	}

	@PutMapping("/update-pokemon/{id}")
	@Operation(operationId = "replacePokedexEntry", summary = "Replace Pokédex entry",
			description = "Replaces all editable fields for the entry matching the supplied ID.")
	public PokemonResponse updatePokemon(@PathVariable int id, @RequestBody PokemonRequest request) {
		return pokemonService.updatePokemon(id, request);
	}

	@DeleteMapping("/delete-pokemon/{id}")
	@Operation(operationId = "deletePokedexEntry", summary = "Delete Pokédex entry",
			description = "Deletes the entry matching the supplied Pokédex ID.")
	public ResponseEntity<Void> deletePokemon(@PathVariable int id) {
		pokemonService.deletePokemon(id);
		return ResponseEntity.noContent().build();
	}

	@GetMapping("/generations")
	@Operation(operationId = "listPokemonGenerations", summary = "List generations",
			description = "Returns available generations and their Pokémon counts.")
	public List<GenerationResponse> getGenerations() {
		return pokemonService.getGenerations();
	}

	@GetMapping("/types")
	@Operation(operationId = "listPokemonTypes", summary = "List Pokémon types",
			description = "Returns distinct Pokémon types available for filtering.")
	public List<String> getTypes() {
		return pokemonService.getTypes();
	}

}
