package com.dev.pokiwiki.backend.pokemon;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.json.JsonParserFactory;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class PokemonSeedLoader implements ApplicationRunner {

	private final PokemonRepository repository;

	public PokemonSeedLoader(PokemonRepository repository) {
		this.repository = repository;
	}

	@Override
	@Transactional
	public void run(ApplicationArguments args) throws Exception {
		if (repository.count() > 0) {
			return;
		}

		ClassPathResource seedFile = new ClassPathResource("db.json");
		try (InputStream input = seedFile.getInputStream()) {
			String json = new String(input.readAllBytes(), StandardCharsets.UTF_8);
			Map<String, Object> root = asMap(JsonParserFactory.getJsonParser().parseMap(json), "root");
			Map<String, Object> pokemonList = asMap(root.get("PokemonList"), "PokemonList");
			Map<String, Object> generations = asMap(pokemonList.get("Generations"), "Generations");
			List<PokemonEntity> pokemon = new ArrayList<>();

			for (Map.Entry<String, Object> generationEntry : generations.entrySet()) {
				String generationName = generationEntry.getKey();
				if (!generationName.matches("Gen[1-9][0-9]*")) {
					throw new IllegalStateException("Unexpected generation name: " + generationName);
				}
				int generation = Integer.parseInt(generationName.substring(3));
				for (Object item : asList(generationEntry.getValue(), generationName)) {
					pokemon.add(toEntity(asMap(item, generationName + " entry"), generation));
				}
			}

			if (pokemon.isEmpty()) {
				throw new IllegalStateException("The db.json seed file contains no Pokémon");
			}
			repository.saveAll(pokemon);
		}
	}

	private PokemonEntity toEntity(Map<String, Object> data, int generation) {
		PokemonEntity pokemon = new PokemonEntity();
		pokemon.setId(asNumber(data.get("index"), "index").intValue());
		pokemon.setName(asString(data.get("name"), "name"));
		pokemon.setGeneration(generation);
		pokemon.setTypes(asStringList(data.get("type"), "type"));
		pokemon.setDescription(asString(data.get("description"), "description"));
		pokemon.setEvolution(asNullableString(data.get("evolution"), "evolution"));
		pokemon.setAbilities(asStringList(data.get("abilities"), "abilities"));
		pokemon.setImagePath(asString(data.get("imagePath"), "imagePath"));

		Map<String, Object> stats = asMap(data.get("baseStats"), "baseStats");
		pokemon.setBaseStats(new BaseStats(
				asNumber(stats.get("HP"), "baseStats.HP").intValue(),
				asNumber(stats.get("Attack"), "baseStats.Attack").intValue(),
				asNumber(stats.get("Defense"), "baseStats.Defense").intValue(),
				asNumber(stats.get("Sp. Attack"), "baseStats.Sp. Attack").intValue(),
				asNumber(stats.get("Sp. Defense"), "baseStats.Sp. Defense").intValue(),
				asNumber(stats.get("Speed"), "baseStats.Speed").intValue()));
		return pokemon;
	}

	private Map<String, Object> asMap(Object value, String field) {
		if (!(value instanceof Map<?, ?> map)) {
			throw new IllegalStateException("Expected an object for " + field);
		}
		Map<String, Object> result = new java.util.LinkedHashMap<>();
		for (Map.Entry<?, ?> entry : map.entrySet()) {
			if (!(entry.getKey() instanceof String key)) {
				throw new IllegalStateException("Expected string object keys for " + field);
			}
			result.put(key, entry.getValue());
		}
		return result;
	}

	private List<?> asList(Object value, String field) {
		if (!(value instanceof List<?> list)) {
			throw new IllegalStateException("Expected an array for " + field);
		}
		return list;
	}

	private List<String> asStringList(Object value, String field) {
		List<String> strings = new ArrayList<>();
		for (Object item : asList(value, field)) {
			strings.add(asString(item, field));
		}
		return strings;
	}

	private String asString(Object value, String field) {
		if (!(value instanceof String string)) {
			throw new IllegalStateException("Expected a string for " + field);
		}
		return string;
	}

	private String asNullableString(Object value, String field) {
		return value == null ? null : asString(value, field);
	}

	private Number asNumber(Object value, String field) {
		if (!(value instanceof Number number)) {
			throw new IllegalStateException("Expected a number for " + field);
		}
		return number;
	}

}
