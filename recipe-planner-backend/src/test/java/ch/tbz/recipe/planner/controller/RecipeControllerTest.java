package ch.tbz.recipe.planner.controller;

import ch.tbz.recipe.planner.domain.Ingredient;
import ch.tbz.recipe.planner.domain.Recipe;
import ch.tbz.recipe.planner.domain.Unit;
import ch.tbz.recipe.planner.mapper.RecipeEntityMapper;
import ch.tbz.recipe.planner.service.RecipeService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class RecipeControllerTest {

    @Mock
    private RecipeService service;

    @Mock
    private RecipeEntityMapper mapper;

    private MockMvc mockMvc;
    private Recipe recipe;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new RecipeController(service, mapper)).build();

        Ingredient tomato = new Ingredient(UUID.randomUUID(), "Tomato", "The big ones", Unit.PIECE, 5);
        recipe = new Recipe(UUID.randomUUID(), "Lasagne", "Tasty", "http://example.com/l.jpg", List.of(tomato));
    }

    @Test
    void getRecipesReturnsAllRecipes() throws Exception {
        when(service.getRecipes()).thenReturn(List.of(recipe));

        mockMvc.perform(get("/api/recipes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].name").value("Lasagne"))
                .andExpect(jsonPath("$[0].ingredients[0].name").value("Tomato"));
    }

    @Test
    void getRecipeReturnsRecipeWithGivenId() throws Exception {
        when(service.getRecipeById(recipe.getId())).thenReturn(recipe);

        mockMvc.perform(get("/api/recipes/recipe/{recipeId}", recipe.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(recipe.getId().toString()))
                .andExpect(jsonPath("$.name").value("Lasagne"));
    }

    // Documents the current behaviour: an unknown id gives 200 with an empty body, not 404.
    @Test
    void getRecipeWithUnknownIdReturnsEmptyBody() throws Exception {
        mockMvc.perform(get("/api/recipes/recipe/{recipeId}", UUID.randomUUID()))
                .andExpect(status().isOk())
                .andExpect(content().string(""));
    }

    @Test
    void getRecipeWithInvalidIdReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/recipes/recipe/{recipeId}", "not-a-uuid"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void addRecipeReturnsCreatedRecipe() throws Exception {
        when(service.addRecipe(recipe)).thenReturn(recipe);

        mockMvc.perform(post("/api/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(new ObjectMapper().writeValueAsString(recipe)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Lasagne"));

        verify(service).addRecipe(recipe);
    }
}
