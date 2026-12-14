/* package com.expensetracker.app.api;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController 
@RequestMapping("/api/test/versioning")
public class BuiltInApiVersionTestController {

    //
    @GetMapping(value = "/{id}", version = "1.0+")
    public ExpenseV1Response getExpenseV1(@PathVariable Long id) {

        return new ExpenseV1Response(id, 500.00);
    }

    @GetMapping(value = "/{id}", version = "1.1+")
    public ExpenseV11Response getExpenseV11(@PathVariable Long id) {

        return new ExpenseV11Response(
                id,
                500.00,
                "Grocery shopping"
        );
    }/

    @GetMapping(value = "/{id}", version = "2.0+")
    public ExpenseV2Response getExpenseV2(@PathVariable Long id) {

        return new ExpenseV2Response(
                    id,
                    new AmountResponse(500.00, "INR")
            );
    }

    @GetMapping(value = "/{id}", version = "3.0+")
    public ExpenseV2Response getExpenseV3(@PathVariable Long id) {

        return new ExpenseV2Response(
                    id,
                    new AmountResponse(500.00, "INR")
            );
    }

}

record ExpenseV1Response(
        Long id,
        Double amount
) {}

record ExpenseV11Response(
        Long id,
        Double amount,
        String description
) {}

record ExpenseV2Response(
        Long id,
        AmountResponse amount
) {}

record AmountResponse(
        Double value,
        String currency
) {} 
 */