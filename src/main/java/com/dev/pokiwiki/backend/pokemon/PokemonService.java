package com.dev.pokiwiki.backend.pokemon;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import jakarta.persistence.criteria.Join;

@Service
@Transactional(readOnly = true)
public class PokemonService {

	private static final int MAX_PAGE_SIZE = 100;

	private final PokemonRepository repository;

	public PokemonService(PokemonRepository repository) {
		this.repository = repository;
	}

	public PokemonPageResponse findPokemon(Integer generation, String search, String type, int page, int size) {
		if (generation != null && generation < 1) {
			throw new IllegalArgumentException("generation must be greater than zero");
		}
		if (page < 0) {
			throw new IllegalArgumentException("page must be zero or greater");
		}
		if (size < 1 || size > MAX_PAGE_SIZE) {
			throw new IllegalArgumentException("size must be between 1 and " + MAX_PAGE_SIZE);
		}

		Specification<PokemonEntity> specification = (root, query, criteriaBuilder) -> {
			List<jakarta.persistence.criteria.Predicate> predicates = new ArrayList<>();
			if (generation != null) {
				predicates.add(criteriaBuilder.equal(root.get("generation"), generation));
			}
			if (StringUtils.hasText(search)) {
				String searchTerm = "%" + search.trim().toLowerCase(Locale.ROOT) + "%";
				predicates.add(criteriaBuilder.like(criteriaBuilder.lower(root.get("name")), searchTerm));
			}
			if (StringUtils.hasText(type)) {
				Join<PokemonEntity, String> typeJoin = root.join("types");
				predicates.add(criteriaBuilder.equal(
						criteriaBuilder.lower(typeJoin),
						type.trim().toLowerCase(Locale.ROOT)));
				query.distinct(true);
			}
			return criteriaBuilder.and(predicates.toArray(jakarta.persistence.criteria.Predicate[]::new));
		};

		Page<PokemonEntity> result = repository.findAll(
				specification,
				PageRequest.of(page, size, Sort.by(Sort.Direction.ASC, "id")));
		List<PokemonResponse> content = result.getContent().stream().map(this::toResponse).toList();
		return new PokemonPageResponse(content, page, size, result.getTotalElements(), result.getTotalPages());
	}

	public PokemonResponse getPokemon(int id) {
		return repository.findById(id).map(this::toResponse).orElseThrow(() -> new PokemonNotFoundException(id));
	}

	@Transactional
	public PokemonResponse createPokemon(PokemonRequest request) {
		validate(request);
		if (repository.existsById(request.index())) {
			throw new PokemonAlreadyExistsException(request.index());
		}
		return toResponse(repository.save(toEntity(request)));
	}

	@Transactional
	public PokemonResponse updatePokemon(int id, PokemonRequest request) {
		validate(request);
		if (request.index() != id) {
			throw new IllegalArgumentException("index must match the Pokémon ID in the URL");
		}
		PokemonEntity pokemon = repository.findById(id).orElseThrow(() -> new PokemonNotFoundException(id));
		copyToEntity(request, pokemon);
		return toResponse(repository.save(pokemon));
	}

	@Transactional
	public void deletePokemon(int id) {
		PokemonEntity pokemon = repository.findById(id).orElseThrow(() -> new PokemonNotFoundException(id));
		repository.delete(pokemon);
	}

	public List<GenerationResponse> getGenerations() {
		return repository.findGenerations().stream()
				.map(generation -> new GenerationResponse(
						generation,
						"Gen" + generation,
						repository.countByGeneration(generation)))
				.toList();
	}

	public List<String> getTypes() {
		return repository.findDistinctTypes();
	}

	private void validate(PokemonRequest request) {
		if (request == null) {
			throw new IllegalArgumentException("request body is required");
		}
		if (request.index() < 1) {
			throw new IllegalArgumentException("index must be greater than zero");
		}
		if (request.generation() < 1) {
			throw new IllegalArgumentException("generation must be greater than zero");
		}
		if (!StringUtils.hasText(request.name()) || request.name().trim().length() > 100) {
			throw new IllegalArgumentException("name is required and must be at most 100 characters");
		}
		if (request.type() == null || request.type().isEmpty()
				|| request.type().stream().anyMatch(type ->
						!StringUtils.hasText(type) || type.trim().length() > 30)) {
			throw new IllegalArgumentException("type must contain non-empty values of at most 30 characters");
		}
		if (request.abilities() == null
				|| request.abilities().stream().anyMatch(ability ->
						!StringUtils.hasText(ability) || ability.trim().length() > 100)) {
			throw new IllegalArgumentException("abilities must contain values of at most 100 characters");
		}
		if (request.baseStats() == null
				|| isInvalidStat(request.baseStats().hp())
				|| isInvalidStat(request.baseStats().attack())
				|| isInvalidStat(request.baseStats().defense())
				|| isInvalidStat(request.baseStats().specialAttack())
				|| isInvalidStat(request.baseStats().specialDefense())
				|| isInvalidStat(request.baseStats().speed())) {
			throw new IllegalArgumentException("baseStats must contain all six non-negative stats");
		}
		if (request.description() != null && request.description().length() > 2000) {
			throw new IllegalArgumentException("description must be at most 2000 characters");
		}
		if (request.evolution() != null && request.evolution().length() > 1000) {
			throw new IllegalArgumentException("evolution must be at most 1000 characters");
		}
		if (!StringUtils.hasText(request.imagePath()) || request.imagePath().length() > 512) {
			throw new IllegalArgumentException("imagePath is required and must be at most 512 characters");
		}
	}

	private boolean isInvalidStat(Integer stat) {
		return stat == null || stat < 0;
	}

	private PokemonEntity toEntity(PokemonRequest request) {
		PokemonEntity pokemon = new PokemonEntity();
		copyToEntity(request, pokemon);
		return pokemon;
	}

	private void copyToEntity(PokemonRequest request, PokemonEntity pokemon) {
		pokemon.setId(request.index());
		pokemon.setName(request.name().trim());
		pokemon.setGeneration(request.generation());
		pokemon.setTypes(request.type().stream().map(String::trim).toList());
		pokemon.setDescription(request.description());
		pokemon.setEvolution(request.evolution());
		pokemon.setAbilities(request.abilities().stream().map(String::trim).toList());
		pokemon.setBaseStats(new BaseStats(
				request.baseStats().hp(),
				request.baseStats().attack(),
				request.baseStats().defense(),
				request.baseStats().specialAttack(),
				request.baseStats().specialDefense(),
				request.baseStats().speed()));
		pokemon.setImagePath(request.imagePath());
	}

	private PokemonResponse toResponse(PokemonEntity pokemon) {
		BaseStats stats = pokemon.getBaseStats();
		return new PokemonResponse(
				pokemon.getId(),
				pokemon.getName(),
				pokemon.getGeneration(),
				List.copyOf(pokemon.getTypes()),
				pokemon.getDescription(),
				pokemon.getEvolution(),
				List.copyOf(pokemon.getAbilities()),
				new PokemonBaseStats(
						stats.getHp(),
						stats.getAttack(),
						stats.getDefense(),
						stats.getSpecialAttack(),
						stats.getSpecialDefense(),
						stats.getSpeed()),
				pokemon.getImagePath());
	}

}
