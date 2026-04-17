package com.shoppingcart.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shoppingcart.entity.Category;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryRepository extends BaseMapper<Category> {

    @Select("SELECT * FROM category WHERE status = 1 ORDER BY level, sort_order")
    List<Category> selectAllActive();

    @Select("SELECT * FROM category WHERE parent_id = #{parentId} AND status = 1 ORDER BY sort_order")
    List<Category> selectByParentId(@Param("parentId") Long parentId);

    @Select("SELECT id FROM category WHERE parent_id = #{parentId} AND status = 1")
    List<Long> selectSubCategoryIds(@Param("parentId") Long parentId);
}
