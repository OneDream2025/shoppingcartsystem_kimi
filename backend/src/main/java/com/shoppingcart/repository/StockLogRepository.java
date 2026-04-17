package com.shoppingcart.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.shoppingcart.entity.StockLog;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface StockLogRepository extends BaseMapper<StockLog> {
}
