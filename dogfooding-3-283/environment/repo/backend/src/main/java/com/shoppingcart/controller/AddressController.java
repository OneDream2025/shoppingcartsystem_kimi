package com.shoppingcart.controller;

import com.shoppingcart.dto.AddressCreateDTO;
import com.shoppingcart.dto.AddressDTO;
import com.shoppingcart.dto.AddressUpdateDTO;
import com.shoppingcart.service.AddressService;
import com.shoppingcart.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/address")
@Validated
public class AddressController {

    @Autowired
    private AddressService addressService;

    private static final Long CURRENT_USER_ID = 1L;

    @GetMapping("/list")
    public Result<List<AddressDTO>> list() {
        return Result.success(addressService.getAddressList(CURRENT_USER_ID));
    }

    @GetMapping("/detail/{addressId}")
    public Result<AddressDTO> detail(@PathVariable Long addressId) {
        return Result.success(addressService.getAddressDetail(CURRENT_USER_ID, addressId));
    }

    @GetMapping("/default")
    public Result<AddressDTO> getDefault() {
        return Result.success(addressService.getDefaultAddress(CURRENT_USER_ID));
    }

    @PostMapping("/add")
    public Result<Void> add(@Valid @RequestBody AddressCreateDTO createDTO) {
        addressService.addAddress(CURRENT_USER_ID, createDTO);
        return Result.success();
    }

    @PutMapping("/update")
    public Result<Void> update(@Valid @RequestBody AddressUpdateDTO updateDTO) {
        addressService.updateAddress(CURRENT_USER_ID, updateDTO);
        return Result.success();
    }

    @DeleteMapping("/delete/{addressId}")
    public Result<Void> delete(@PathVariable Long addressId) {
        addressService.deleteAddress(CURRENT_USER_ID, addressId);
        return Result.success();
    }

    @PutMapping("/setDefault/{addressId}")
    public Result<Void> setDefault(@PathVariable Long addressId) {
        addressService.setDefaultAddress(CURRENT_USER_ID, addressId);
        return Result.success();
    }
}
