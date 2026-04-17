package com.shoppingcart.service;

import com.shoppingcart.dto.AddressCreateDTO;
import com.shoppingcart.dto.AddressDTO;
import com.shoppingcart.dto.AddressUpdateDTO;
import com.shoppingcart.entity.Address;
import com.shoppingcart.exception.BusinessException;
import com.shoppingcart.repository.AddressRepository;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    public List<AddressDTO> getAddressList(Long userId) {
        List<Address> addresses = addressRepository.selectByUserId(userId);
        return addresses.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public AddressDTO getAddressDetail(Long userId, Long addressId) {
        Address address = addressRepository.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        return convertToDTO(address);
    }

    public AddressDTO getDefaultAddress(Long userId) {
        Address address = addressRepository.selectDefaultByUserId(userId);
        if (address == null) {
            return null;
        }
        return convertToDTO(address);
    }

    @Transactional
    public void addAddress(Long userId, AddressCreateDTO createDTO) {
        if (createDTO.getIsDefault() == 1) {
            addressRepository.clearDefault(userId);
        }

        Address address = new Address();
        BeanUtils.copyProperties(createDTO, address);
        address.setUserId(userId);
        addressRepository.insert(address);
    }

    @Transactional
    public void updateAddress(Long userId, AddressUpdateDTO updateDTO) {
        Address address = addressRepository.selectById(updateDTO.getId());
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }

        if (updateDTO.getIsDefault() == 1 && address.getIsDefault() == 0) {
            addressRepository.clearDefault(userId);
        }

        BeanUtils.copyProperties(updateDTO, address);
        addressRepository.updateById(address);
    }

    @Transactional
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }
        addressRepository.deleteById(addressId);
    }

    @Transactional
    public void setDefaultAddress(Long userId, Long addressId) {
        Address address = addressRepository.selectById(addressId);
        if (address == null || !address.getUserId().equals(userId)) {
            throw new BusinessException("地址不存在");
        }

        addressRepository.clearDefault(userId);
        addressRepository.setDefault(addressId, userId);
    }

    private AddressDTO convertToDTO(Address address) {
        AddressDTO dto = new AddressDTO();
        BeanUtils.copyProperties(address, dto);
        dto.setFullAddress(address.getProvince() + address.getCity() + address.getDistrict() + address.getDetailAddress());
        return dto;
    }
}
