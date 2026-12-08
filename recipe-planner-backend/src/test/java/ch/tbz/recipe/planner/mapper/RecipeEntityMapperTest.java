package ch.tbz.recipe.planner.mapper;

import ch.tbz.recipe.planner.domain.Ingredient;
import ch.tbz.recipe.planner.domain.Recipe;
import ch.tbz.recipe.planner.domain.Unit;
import ch.tbz.recipe.planner.entities.IngredientEntity;
import ch.tbz.recipe.planner.entities.RecipeEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

class RecipeEntityMapperTest {

    private final RecipeEntityMapper mapper = Mappers.getMapper(RecipeEntityMapper.class);

    @Test
    void entityToDomainCopiesAllFields() {
        UUID id = UUID.randomUUID();
        IngredientEntity tomato = new IngredientEntity(UUID.randomUUID(), "Tomato", "Big", Unit.PIECE, 5);
        RecipeEntity entity = new RecipeEntity(id, "Lasagne", "Tasty", "image.jpg", List.of(tomato));

        Recipe result = mapper.entityToDomain(entity);

        assertSoftly(softly -> {
            softly.assertThat(result.getId()).isEqualTo(id);
            softly.assertThat(result.getName()).isEqualTo("Lasagne");
            softly.assertThat(result.getDescription()).isEqualTo("Tasty");
            softly.assertThat(result.getImageUrl()).isEqualTo("image.jpg");
            softly.assertThat(result.getIngredients()).hasSize(1);
            softly.assertThat(result.getIngredients()).extracting(Ingredient::getName).containsExactly("Tomato");
        });
    }

    @Test
    void domainToEntityCopiesAllFields() {
        UUID id = UUID.randomUUID();
        Ingredient flour = new Ingredient(UUID.randomUUID(), "Flour", "White", Unit.GRAMM, 200);
        Recipe recipe = new Recipe(id, "Pizza", "Crispy", "pizza.jpg", List.of(flour));

        RecipeEntity result = mapper.domainToEntity(recipe);

        assertSoftly(softly -> {
            softly.assertThat(result.getId()).isEqualTo(id);
            softly.assertThat(result.getName()).isEqualTo("Pizza");
            softly.assertThat(result.getDescription()).isEqualTo("Crispy");
            softly.assertThat(result.getImageUrl()).isEqualTo("pizza.jpg");
            softly.assertThat(result.getIngredients()).hasSize(1);
            softly.assertThat(result.getIngredients()).extracting(IngredientEntity::getName).containsExactly("Flour");
        });
    }

    @Test
    void nullStaysNull() {
        assertThat(mapper.entityToDomain(null)).isNull();
        assertThat(mapper.domainToEntity(null)).isNull();
    }
}
