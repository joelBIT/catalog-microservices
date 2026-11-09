package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import static eu.joel_rollny.game_service.utils.GameUtils.CATEGORIES_ENDPOINT;

@RestController
@RequestMapping(CATEGORIES_ENDPOINT)
public class CategoryController {
    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public List<String> getCategories() {
        return categoryService.getCategories();
    }

    @GetMapping("/{category}/games")
    public List<GameDTO> getGamesByCategory(@PathVariable("category") String category) {
        return categoryService.getGamesByCategory(category);
    }
}