package com.shoppingcart.controller;

import com.shoppingcart.dto.PageDTO;
import com.shoppingcart.dto.ProductDTO;
import com.shoppingcart.dto.ProductQueryDTO;
import com.shoppingcart.service.ProductService;
import com.shoppingcart.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/product")
public class ProductController {

    @Autowired
    private ProductService productService;

    @GetMapping("/list")
    public Result<PageDTO<ProductDTO>> list(ProductQueryDTO queryDTO) {
        return Result.success(productService.getProductPage(queryDTO));
    }

    @GetMapping("/detail/{id}")
    public Result<ProductDTO> detail(@PathVariable Long id) {
        ProductDTO product = productService.getProductDetail(id);
        if (product == null) {
            return Result.error("商品不存在");
        }
        return Result.success(product);
    }

    @GetMapping("/category/{categoryId}")
    public Result<PageDTO<ProductDTO>> getByCategory(@PathVariable Long categoryId,
                                                      @RequestParam(defaultValue = "1") Long current,
                                                      @RequestParam(defaultValue = "12") Long size) {
        ProductQueryDTO queryDTO = new ProductQueryDTO();
        queryDTO.setCategoryId(categoryId);
        queryDTO.setCurrent(current);
        queryDTO.setSize(size);
        return Result.success(productService.getProductPage(queryDTO));
    }
}
