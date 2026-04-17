package com.shoppingcart.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.shoppingcart.dto.PageDTO;
import com.shoppingcart.dto.ProductDTO;
import com.shoppingcart.dto.ProductQueryDTO;
import com.shoppingcart.entity.Category;
import com.shoppingcart.entity.Product;
import com.shoppingcart.repository.CategoryRepository;
import com.shoppingcart.repository.ProductRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private CategoryRepository categoryRepository;

    private List<Long> getAllCategoryIds(Long categoryId) {
        List<Long> ids = new ArrayList<>();
        ids.add(categoryId);
        collectChildCategoryIds(categoryId, ids);
        return ids;
    }

    private void collectChildCategoryIds(Long parentId, List<Long> ids) {
        List<Category> children = categoryRepository.selectByParentId(parentId);
        for (Category child : children) {
            ids.add(child.getId());
            collectChildCategoryIds(child.getId(), ids);
        }
    }

    public PageDTO<ProductDTO> getProductPage(ProductQueryDTO queryDTO) {
        Page<Product> page = new Page<>(queryDTO.getCurrent(), queryDTO.getSize());
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        
        wrapper.eq(Product::getStatus, 1);
        
        if (StringUtils.hasText(queryDTO.getKeyword())) {
            wrapper.like(Product::getName, queryDTO.getKeyword());
        }
        
        if (queryDTO.getCategoryId() != null) {
            List<Long> categoryIds = getAllCategoryIds(queryDTO.getCategoryId());
            wrapper.in(Product::getCategoryId, categoryIds);
        }
        
        wrapper.orderByDesc(Product::getSales);
        
        Page<Product> productPage = productRepository.selectPage(page, wrapper);
        
        PageDTO<ProductDTO> result = new PageDTO<>();
        result.setCurrent(productPage.getCurrent());
        result.setSize(productPage.getSize());
        result.setTotal(productPage.getTotal());
        result.setPages(productPage.getPages());
        result.setRecords(productPage.getRecords().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList()));
        
        return result;
    }

    public ProductDTO getProductDetail(Long id) {
        Product product = productRepository.selectById(id);
        if (product == null || product.getStatus() == 0) {
            return null;
        }
        return convertToDTO(product);
    }

    public List<ProductDTO> getProductsByCategory(Long categoryId) {
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Product::getCategoryId, categoryId)
               .eq(Product::getStatus, 1)
               .orderByDesc(Product::getSales);
        
        return productRepository.selectList(wrapper).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    private ProductDTO convertToDTO(Product product) {
        ProductDTO dto = new ProductDTO();
        BeanUtils.copyProperties(product, dto);
        
        if (product.getSpecifications() != null) {
            List<ProductDTO.SpecificationDTO> specDTOs = product.getSpecifications().stream()
                    .map(spec -> {
                        ProductDTO.SpecificationDTO specDTO = new ProductDTO.SpecificationDTO();
                        specDTO.setName(spec.getName());
                        specDTO.setOptions(spec.getOptions());
                        return specDTO;
                    })
                    .collect(Collectors.toList());
            dto.setSpecifications(specDTOs);
        }
        
        return dto;
    }
}
