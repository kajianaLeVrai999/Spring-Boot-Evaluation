package hei.school.demo.controller;

import hei.school.demo.dto.CreateDishRequest;
import hei.school.demo.entity.Dish;
import hei.school.demo.repository.DishRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/dishes")
public class DishController {

    private final DishRepository repository;

    public DishController(
            DishRepository repository
    ) {

        this.repository =
                repository;
    }


    @PostMapping

    public ResponseEntity<?> createDishes(

            @RequestBody
            List<CreateDishRequest> requests
    ) {

        try {

            for (
                    CreateDishRequest r :
                    requests
            ) {

                if (
                        repository.existsByName(
                                r.getName()
                        )
                ) {

                    return ResponseEntity
                            .badRequest()
                            .body(
                                    "Dish.name="
                                            +
                                            r.getName()
                                            +
                                            " already exists"
                            );
                }
            }

            List<Dish> dishes =

                    requests.stream()

                            .map(
                                    r -> new Dish(
                                            null,
                                            r.getName(),
                                            r.getDishType(),
                                            r.getPrice()
                                    )
                            )

                            .collect(
                                    Collectors.toList()
                            );

            List<Dish> saved =
                    repository.saveAll(
                            dishes
                    );

            return ResponseEntity

                    .status(201)

                    .body(saved);

        } catch (Exception e) {

            return ResponseEntity

                    .status(500)

                    .body(
                            e.getMessage()
                    );
        }
    }


    @GetMapping

    public List<Dish> getFiltered(

            @RequestParam(required = false)
            Double priceUnder,

            @RequestParam(required = false)
            Double priceOver,

            @RequestParam(required = false)
            String name
    ) {

        return repository.findAllFiltered(

                priceUnder,

                priceOver,

                name
        );
    }
}