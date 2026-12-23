package org.mvasylchuk.pfcc.domain.controller;

import org.flywaydb.test.annotation.FlywayTest;
import org.junit.jupiter.api.Test;
import org.mvasylchuk.pfcc.IntegrationTest;
import org.mvasylchuk.pfcc.common.dto.BaseResponse;
import org.mvasylchuk.pfcc.common.dto.Page;
import org.mvasylchuk.pfcc.domain.dto.MealOptionDto;
import org.mvasylchuk.pfcc.domain.dto.CommandMealDto;
import org.mvasylchuk.pfcc.domain.dto.MealDto;
import org.mvasylchuk.pfcc.common.dto.WeightDto;
import org.mvasylchuk.pfcc.domain.entity.FoodType;
import org.mvasylchuk.pfcc.util.WithTestUser;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Objects;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;

@IntegrationTest
class MealControllerTest {

    @Autowired
    private MealController mealController;

    @Test
    @FlywayTest(locationsForMigrate = "migration/MealControllerTest")
    @WithTestUser(id = 1, email = "test1@mail.com", roles = "USER")
    void updateSimpleMealWeight() {
        CommandMealDto.SimpleCommandMealDto command = new CommandMealDto.SimpleCommandMealDto();
        command.setFoodId(1L);
        command.setEatenOn(LocalDateTime.of(2025, 1, 1, 12, 0));
        command.setWeight(new WeightDto(null, null, new BigDecimal("100"), null));

        MealDto created = mealController.save(command).getData();
        command.setId(created.getId());
        command.setWeight(new WeightDto(null, null, new BigDecimal("150"), null));

        mealController.save(command);
        MealDto updated = mealController.getById(created.getId()).getData();
        assertThat(updated.getWeight().getInGram()).isEqualByComparingTo("150");
        assertThat(updated.getPfcc().getProtein()).isEqualByComparingTo("34.5");
    }

    @Test
    @FlywayTest(locationsForMigrate = "migration/MealControllerTest")
    @WithTestUser(id = 1, email = "test1@mail.com", roles = "USER")
    void getOptions_whenPageSizeIsSmall() {
        BaseResponse<Page<MealOptionDto>> options = mealController.getOptions(null, 0, 2);

        Page<MealOptionDto> page = options.getData();

        assertEquals(0, page.getPage());
        assertEquals(2, page.getPageSize());
        assertEquals(3, page.getTotalPages());
        assertEquals(5, page.getTotalElements());
    }

    @Test
    @FlywayTest(locationsForMigrate = "migration/MealControllerTest")
    @WithTestUser(id = 1, email = "test1@mail.com", roles = "USER")
    void getOptions() {
        BaseResponse<Page<MealOptionDto>> rsp = mealController.getOptions(null, 0, 10);

        assertNotNull(rsp);
        assertTrue(rsp.isSuccess());

        Page<MealOptionDto> page = rsp.getData();

        assertEquals(0, page.getPage());
        assertEquals(10, page.getPageSize());
        assertEquals(1, page.getTotalPages());
        assertEquals(5, page.getTotalElements());

        assertThat(page.getData())
                .hasSize(5)
                .anyMatch(o -> Objects.equals(o.getFoodId(), 1L) &&
                        FoodType.INGREDIENT.equals(o.getType()) &&
                        o.getOwnedByUser())
                .anyMatch(o -> Objects.equals(o.getFoodId(), 2L) &&
                        FoodType.INGREDIENT.equals(o.getType()) &&
                        o.getOwnedByUser())
                .anyMatch(o -> Objects.equals(o.getFoodId(), 3L) &&
                        FoodType.RECIPE.equals(o.getType()) &&
                        o.getOwnedByUser())
                .anyMatch(o -> Objects.equals(o.getFoodId(), 5L) &&
                        FoodType.INGREDIENT.equals(o.getType()) &&
                        !o.getOwnedByUser())
                .anyMatch(o -> Objects.equals(o.getFoodId(), 8L) &&
                        FoodType.RECIPE.equals(o.getType()) &&
                        !o.getOwnedByUser());
    }
}
