package com.dev.pokiwiki.backend.pokemon;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

public interface PokemonRepository extends JpaRepository<PokemonEntity, Integer>,
		JpaSpecificationExecutor<PokemonEntity> {

	@Query("select p.generation from PokemonEntity p group by p.generation order by p.generation")
	List<Integer> findGenerations();

	long countByGeneration(int generation);

	@Query("select distinct pokemonType from PokemonEntity p join p.types pokemonType order by pokemonType")
	List<String> findDistinctTypes();

}
