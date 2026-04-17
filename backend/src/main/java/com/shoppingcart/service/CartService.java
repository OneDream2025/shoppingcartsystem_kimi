package com.shoppingcart.service;

import com.shoppingcart.dto.*;
import com.shoppingcart.entity.Cart;
import com.shoppingcart.entity.Product;
import com.shoppingcart.exception.BusinessException;
import com.shoppingcart.repository.CartRepository;
import com.shoppingcart.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private ProductRepository productRepository;

    public CartSummaryDTO getCartSummary(Long userId) {
        List<Cart> carts = cartRepository.selectByUserId(userId);
        
        List<CartDTO> cartDTOs = carts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        
        CartSummaryDTO summary = new CartSummaryDTO();
        summary.setCartItems(cartDTOs);
        summary.setTotalCount(cartDTOs.size());
        summary.setSelectedCount((int) cartDTOs.stream().filter(c -> c.getSelected() == 1).count());
        
        BigDecimal totalAmount = cartDTOs.stream()
                .filter(c -> c.getSelected() == 1)
                .map(CartDTO::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        summary.setTotalAmount(totalAmount);
        
        summary.setAllSelected(cartDTOs.stream().allMatch(c -> c.getSelected() == 1) && !cartDTOs.isEmpty());
        
        return summary;
    }

    @Transactional
    public void addToCart(Long userId, CartAddDTO addDTO) {
        Product product = productRepository.selectById(addDTO.getProductId());
        if (product == null || product.getStatus() == 0) {
            throw new BusinessException("商品不存在或已下架");
        }
        
        if (addDTO.getQuantity() > product.getStock()) {
            throw new BusinessException("库存不足");
        }
        
        Cart existingCart = cartRepository.selectByUserIdAndProductId(userId, addDTO.getProductId());
        
        if (existingCart != null) {
            int newQuantity = existingCart.getQuantity() + addDTO.getQuantity();
            if (newQuantity > product.getStock()) {
                throw new BusinessException("购物车商品数量不能超过库存");
            }
            existingCart.setQuantity(newQuantity);
            cartRepository.updateById(existingCart);
        } else {
            Cart cart = new Cart();
            cart.setUserId(userId);
            cart.setProductId(addDTO.getProductId());
            cart.setQuantity(addDTO.getQuantity());
            cart.setSelected(1);
            cart.setSpecifications(addDTO.getSpecifications());
            cartRepository.insert(cart);
        }
    }

    @Transactional
    public void updateQuantity(Long userId, CartUpdateDTO updateDTO) {
        Cart cart = cartRepository.selectById(updateDTO.getCartId());
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车商品不存在");
        }
        
        Product product = productRepository.selectById(cart.getProductId());
        if (updateDTO.getQuantity() > product.getStock()) {
            throw new BusinessException("商品库存不足");
        }
        
        cart.setQuantity(updateDTO.getQuantity());
        cartRepository.updateById(cart);
    }

    @Transactional
    public void deleteCartItem(Long userId, Long cartId) {
        Cart cart = cartRepository.selectById(cartId);
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车商品不存在");
        }
        cartRepository.deleteById(cartId);
    }

    @Transactional
    public void updateSelected(Long userId, CartSelectDTO selectDTO) {
        Cart cart = cartRepository.selectById(selectDTO.getCartId());
        if (cart == null || !cart.getUserId().equals(userId)) {
            throw new BusinessException("购物车商品不存在");
        }
        cart.setSelected(selectDTO.getSelected());
        cartRepository.updateById(cart);
    }

    @Transactional
    public void selectAll(Long userId, Integer selected) {
        cartRepository.updateAllSelected(userId, selected);
    }

    public List<Cart> getSelectedCartItems(Long userId) {
        return cartRepository.selectSelectedByUserId(userId);
    }

    @Transactional
    public void clearSelectedCartItems(Long userId) {
        List<Cart> selectedItems = cartRepository.selectSelectedByUserId(userId);
        for (Cart cart : selectedItems) {
            cartRepository.deleteById(cart.getId());
        }
    }

    private CartDTO convertToDTO(Cart cart) {
        CartDTO dto = new CartDTO();
        dto.setId(cart.getId());
        dto.setProductId(cart.getProductId());
        dto.setQuantity(cart.getQuantity());
        dto.setSelected(cart.getSelected());
        dto.setSpecifications(cart.getSpecifications());
        
        Product product = productRepository.selectById(cart.getProductId());
        if (product != null) {
            dto.setProductName(product.getName());
            dto.setProductImage(product.getMainImage());
            dto.setProductPrice(product.getPrice());
            dto.setStock(product.getStock());
            dto.setTotalPrice(product.getPrice().multiply(new BigDecimal(cart.getQuantity())));
        }
        
        return dto;
    }
}
