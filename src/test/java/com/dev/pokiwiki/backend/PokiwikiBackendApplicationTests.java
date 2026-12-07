package com.dev.pokiwiki.backend;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "spring.datasource.url=jdbc:h2:mem:pokiwiki-test;DB_CLOSE_DELAY=-1")
class PokiwikiBackendApplicationTests {

	@Autowired
	private MockMvc mockMvc;

	@Test
	void contextLoads() {
	}

	@Test
	void exposesOpenApiDocumentationForPokemonEndpoints() throws Exception {
		mockMvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.info.title").value("Pokiwiki Backend API"))
				.andExpect(jsonPath("$.paths['/api/v1/fetch-pokemon']").exists())
				.andExpect(jsonPath("$.paths['/api/v1/fetch-pokemon'].get.operationId").value("listPokedexEntries"))
				.andExpect(jsonPath("$.paths['/api/v1/create-pokemon'].post.operationId").value("createPokedexEntry"))
				.andExpect(jsonPath("$.paths['/api/v1/update-pokemon/{id}'].put.operationId").value("replacePokedexEntry"))
				.andExpect(jsonPath("$.components.schemas.PokemonBaseStats.properties.HP").exists())
				.andExpect(jsonPath("$.components.schemas.PokemonBaseStats.properties.Attack").exists())
				.andExpect(jsonPath("$.components.schemas.PokemonBaseStats.properties.Defense").exists())
				.andExpect(jsonPath("$.components.schemas.PokemonBaseStats.properties['Sp. Attack']").exists())
				.andExpect(jsonPath("$.components.schemas.PokemonBaseStats.properties['Sp. Defense']").exists())
				.andExpect(jsonPath("$.components.schemas.PokemonBaseStats.properties.Speed").exists());

		mockMvc.perform(get("/swagger-ui/index.html"))
				.andExpect(status().isOk());
	}

	@Test
	void listsPokemonWithGenerationFilterAndPagination() throws Exception {
		mockMvc.perform(get("/api/v1/fetch-pokemon")
						.param("generation", "1")
						.param("page", "0")
						.param("size", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.page").value(0))
				.andExpect(jsonPath("$.size").value(2))
				.andExpect(jsonPath("$.totalElements").value(15))
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[0].index").value(1))
				.andExpect(jsonPath("$.content[0].generation").value(1));

		mockMvc.perform(get("/api/v1/fetch-pokemon")
						.param("generation", "1")
						.param("page", "1")
						.param("size", "2"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.page").value(1))
				.andExpect(jsonPath("$.size").value(2))
				.andExpect(jsonPath("$.totalElements").value(15))
				.andExpect(jsonPath("$.content.length()").value(2))
				.andExpect(jsonPath("$.content[0].index").value(3))
				.andExpect(jsonPath("$.content[0].generation").value(1));
	}

	@Test
	void returnsPokemonDetailUsingFrontendFieldNames() throws Exception {
		mockMvc.perform(get("/api/v1/fetch-pokemon-by-id/4"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.index").value(4))
				.andExpect(jsonPath("$.name").value("Charmander"))
				.andExpect(jsonPath("$.type[0]").value("Fire"))
				.andExpect(jsonPath("$.baseStats['Sp. Attack']").value(60))
				.andExpect(jsonPath("$.imagePath").value("assets/pokemonImages/004.png"));
	}

	@Test
	void returnsAvailableGenerationsAndTypes() throws Exception {
		mockMvc.perform(get("/api/v1/generations"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.length()").value(9))
				.andExpect(jsonPath("$[0].generation").value(1))
				.andExpect(jsonPath("$[0].name").value("Gen1"))
				.andExpect(jsonPath("$[0].count").value(15));

		mockMvc.perform(get("/api/v1/types"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$[?(@ == 'Fire')]").isNotEmpty());
	}

	@Test
	void filtersByNameAndTypeTogether() throws Exception {
		mockMvc.perform(get("/api/v1/fetch-pokemon")
						.param("search", "char")
						.param("type", "fire"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.totalElements").value(4))
				.andExpect(jsonPath("$.content[0].name").value("Charmander"));
	}

	@Test
	void reportsNotFoundAndRejectsInvalidPageSize() throws Exception {
		mockMvc.perform(get("/api/v1/fetch-pokemon-by-id/9999"))
				.andExpect(status().isNotFound());

		mockMvc.perform(get("/api/v1/fetch-pokemon").param("size", "101"))
				.andExpect(status().isBadRequest());
	}

	@Test
	void createsUpdatesAndDeletesPokemon() throws Exception {
		String pokemon = """
				{
				  "index": 99999,
				  "name": "Testmon",
				  "generation": 1,
				  "type": ["Test"],
				  "description": "A test Pokémon",
				  "evolution": null,
				  "abilities": ["Testing"],
				  "baseStats": {
				    "HP": 45,
				    "Attack": 49,
				    "Defense": 49,
				    "Sp. Attack": 65,
				    "Sp. Defense": 65,
				    "Speed": 45
				  },
				  "imagePath": "assets/pokemonImages/test.png"
				}
				""";

		mockMvc.perform(post("/api/v1/create-pokemon")
						.contentType("application/json")
						.content(pokemon))
				.andExpect(status().isCreated())
				.andExpect(header().string("Location",
						org.hamcrest.Matchers.endsWith("/api/v1/fetch-pokemon-by-id/99999")))
				.andExpect(jsonPath("$.index").value(99999))
				.andExpect(jsonPath("$.name").value("Testmon"));

		mockMvc.perform(post("/api/v1/create-pokemon")
						.contentType("application/json")
						.content(pokemon))
				.andExpect(status().isConflict());

		String updatedPokemon = pokemon.replace("Testmon", "Updatedmon");
		mockMvc.perform(put("/api/v1/update-pokemon/99999")
						.contentType("application/json")
						.content(updatedPokemon))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.name").value("Updatedmon"));

		mockMvc.perform(delete("/api/v1/delete-pokemon/99999"))
				.andExpect(status().isNoContent())
				.andExpect(content().string(""));

		mockMvc.perform(get("/api/v1/fetch-pokemon-by-id/99999"))
				.andExpect(status().isNotFound());
	}

	@Test
	void rejectsPokemonUpdateWithMismatchedPathId() throws Exception {
		mockMvc.perform(put("/api/v1/update-pokemon/99999")
						.contentType("application/json")
						.content("""
								{
								  "index": 100000,
								  "name": "Testmon",
								  "generation": 1,
								  "type": ["Test"],
								  "description": "A test Pokémon",
								  "evolution": null,
								  "abilities": [],
								  "baseStats": {
								    "HP": 45,
								    "Attack": 49,
								    "Defense": 49,
								    "Sp. Attack": 65,
								    "Sp. Defense": 65,
								    "Speed": 45
								  },
								  "imagePath": "assets/pokemonImages/test.png"
								}
								"""))
				.andExpect(status().isBadRequest());
	}

}
