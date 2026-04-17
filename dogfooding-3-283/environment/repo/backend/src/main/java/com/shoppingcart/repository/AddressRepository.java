package com.shoppingcart.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shoppingcart.entity.Address;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

@Mapper
public interface AddressRepository extends BaseMapper<Address> {

    @Select("SELECT * FROM address WHERE user_id = #{userId} ORDER BY is_default DESC, create_time DESC")
    List<Address> selectByUserId(@Param("userId") Long userId);

    @Select("SELECT * FROM address WHERE user_id = #{userId} AND is_default = 1 LIMIT 1")
    Address selectDefaultByUserId(@Param("userId") Long userId);

    @Update("UPDATE address SET is_default = 0 WHERE user_id = #{userId}")
    int clearDefault(@Param("userId") Long userId);

    @Update("UPDATE address SET is_default = 1 WHERE id = #{addressId} AND user_id = #{userId}")
    int setDefault(@Param("addressId") Long addressId, @Param("userId") Long userId);
}
