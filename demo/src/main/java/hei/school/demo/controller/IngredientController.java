package hei.school.demo.controller;

import hei.school.demo.entity.Ingredient;
import hei.school.demo.repository.IngredientRepository;
import hei.school.demo.repository.StockMovementRepository;

import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/ingredients")
public class IngredientController {

    private final IngredientRepository ingredientRepository;

    private final StockMovementRepository stockRepository;

    public IngredientController(
            IngredientRepository ingredientRepository,
            StockMovementRepository stockRepository
    ) {

        this.ingredientRepository =
                ingredientRepository;

        this.stockRepository =
                stockRepository;
    }


    @GetMapping("/{id}")

    public Ingredient getIngredient(
            @PathVariable Integer id
    ) {

        return ingredientRepository.findById(id);
    }


    @GetMapping("/{id}/stock")

    public double getStock(
            @PathVariable Integer id,
            @RequestParam Instant date
    ) {

        return stockRepository.getStockValueAt(
                id,
                date
        );
    }
}