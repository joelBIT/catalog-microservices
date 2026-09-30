package eu.joel_rollny.game_service.controllers.v1;

import eu.joel_rollny.game_service.dto.GameDTO;
import eu.joel_rollny.game_service.services.CategoryService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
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
        System.out.println(category);
        return categoryService.getGamesByCategory(category);
    }
}