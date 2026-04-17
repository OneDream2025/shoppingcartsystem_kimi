package com.shoppingcart.controller;

import com.shoppingcart.dto.*;
import com.shoppingcart.service.CartService;
import com.shoppingcart.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;

@RestController
@RequestMapping("/cart")
@Validated
public class CartController {

    @Autowired
    private CartService cartService;

    private static final Long CURRENT_USER_ID = 1L;

    @GetMapping("/list")
    public Result<CartSummaryDTO> list() {
        return Result.success(cartService.getCartSummary(CURRENT_USER_ID));
    }

    @PostMapping("/add")
    public Result<Void> add(@Valid @RequestBody CartAddDTO addDTO) {
        cartService.addToCart(CURRENT_USER_ID, addDTO);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody CartUpdateDTO updateDTO) {
        cartService.updateQuantity(CURRENT_USER_ID, updateDTO);
        return Result.success();
    }

    @DeleteMapping("/delete/{cartId}")
    public Result<Void> delete(@PathVariable Long cartId) {
        cartService.deleteCartItem(CURRENT_USER_ID, cartId);
        return Result.success();
    }

    @PutMapping("/select")
    public Result<Void> select(@Valid @RequestBody CartSelectDTO selectDTO) {
        cartService.updateSelected(CURRENT_USER_ID, selectDTO);
        return Result.success();
    }

    @PutMapping("/selectAll")
    public Result<Void> selectAll(@RequestParam Integer selected) {
        cartService.selectAll(CURRENT_USER_ID, selected);
        return Result.success();
    }
}
