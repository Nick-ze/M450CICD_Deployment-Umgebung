package ch.tbz.recipe.planner.mapper;

import ch.tbz.recipe.planner.domain.Ingredient;
import ch.tbz.recipe.planner.domain.Unit;
import ch.tbz.recipe.planner.entities.IngredientEntity;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.SoftAssertions.assertSoftly;

class IngredientEntityMapperTest {

    private final IngredientEntityMapper mapper = Mappers.getMapper(IngredientEntityMapper.class);

    @Test
    void entityToDomainCopiesAllFields() {
        UUID id = UUID.randomUUID();
        IngredientEntity entity = new IngredientEntity(id, "Milk", "Fresh", Unit.LITRE, 2);

        Ingredient result = mapper.entityToDomain(entity);

        assertSoftly(softly -> {
            softly.assertThat(result.getId()).isEqualTo(id);
            softly.assertThat(result.getName()).isEqualTo("Milk");
            softly.assertThat(result.getComment()).isEqualTo("Fresh");
            softly.assertThat(result.getUnit()).isEqualTo(Unit.LITRE);
            softly.assertThat(result.getAmount()).isEqualTo(2);
        });
    }

    @Test
    void domainToEntityCopiesAllFields() {
        UUID id = UUID.randomUUID();
        Ingredient ingredient = new Ingredient(id, "Sugar", "Brown", Unit.KILOGRAMM, 1);

        IngredientEntity result = mapper.domainToEntity(ingredient);

        assertSoftly(softly -> {
            softly.assertThat(result.getId()).isEqualTo(id);
            softly.assertThat(result.getName()).isEqualTo("Sugar");
            softly.assertThat(result.getComment()).isEqualTo("Brown");
            softly.assertThat(result.getUnit()).isEqualTo(Unit.KILOGRAMM);
            softly.assertThat(result.getAmount()).isEqualTo(1);
        });
    }

    @Test
    void listsAreMappedInOrder() {
        List<IngredientEntity> entities = List.of(
                new IngredientEntity(UUID.randomUUID(), "A", "", Unit.PIECE, 1),
                new IngredientEntity(UUID.randomUUID(), "B", "", Unit.DECILITRE, 2));

        List<Ingredient> domains = mapper.entitiesToDomains(entities);
        List<IngredientEntity> back = mapper.domainsToEntities(domains);

        assertSoftly(softly -> {
            softly.assertThat(domains).extracting(Ingredient::getName).containsExactly("A", "B");
            softly.assertThat(back).isEqualTo(entities);
        });
    }

    @Test
    void nullStaysNull() {
        assertThat(mapper.entityToDomain(null)).isNull();
        assertThat(mapper.domainToEntity(null)).isNull();
        assertThat(mapper.entitiesToDomains(null)).isNull();
        assertThat(mapper.domainsToEntities(null)).isNull();
    }
}
