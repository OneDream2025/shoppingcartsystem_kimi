package com.shoppingcart.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.SneakyThrows;
import org.apache.ibatis.type.BaseTypeHandler;
import org.apache.ibatis.type.JdbcType;

import java.math.BigDecimal;
import java.sql.CallableStatement;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName(value = "product", autoResultMap = true)
public class Product extends BaseEntity {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String name;

    private String description;

    private String mainImage;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private List<String> images;

    private Long categoryId;

    private BigDecimal price;

    private BigDecimal originalPrice;

    private Integer stock;

    private Integer sales;

    @TableField(typeHandler = SpecificationListTypeHandler.class)
    private List<Specification> specifications;

    private Integer status;

    @Data
    public static class Specification {
        private String name;
        private List<String> options;
    }

    public static class SpecificationListTypeHandler extends BaseTypeHandler<List<Specification>> {
        private static final ObjectMapper mapper = new ObjectMapper();

        @Override
        @SneakyThrows
        public void setNonNullParameter(PreparedStatement ps, int i, List<Specification> parameter, JdbcType jdbcType) throws SQLException {
            ps.setString(i, mapper.writeValueAsString(parameter));
        }

        @Override
        @SneakyThrows
        public List<Specification> getNullableResult(ResultSet rs, String columnName) throws SQLException {
            String json = rs.getString(columnName);
            if (json == null || json.isEmpty()) {
                return null;
            }
            return mapper.readValue(json, new TypeReference<List<Specification>>() {});
        }

        @Override
        @SneakyThrows
        public List<Specification> getNullableResult(ResultSet rs, int columnIndex) throws SQLException {
            String json = rs.getString(columnIndex);
            if (json == null || json.isEmpty()) {
                return null;
            }
            return mapper.readValue(json, new TypeReference<List<Specification>>() {});
        }

        @Override
        @SneakyThrows
        public List<Specification> getNullableResult(CallableStatement cs, int columnIndex) throws SQLException {
            String json = cs.getString(columnIndex);
            if (json == null || json.isEmpty()) {
                return null;
            }
            return mapper.readValue(json, new TypeReference<List<Specification>>() {});
        }
    }
}
