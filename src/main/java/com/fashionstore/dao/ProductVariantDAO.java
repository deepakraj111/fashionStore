
package com.fashionstore.dao;

import java.math.BigDecimal;
import java.util.List;

import com.fashionstore.model.ProductVariant;

public interface ProductVariantDAO {

    boolean addVariant(ProductVariant variant);

    boolean updateVariant(ProductVariant variant);

    boolean deleteVariant(int variantId);

    ProductVariant getVariantById(int variantId);

    List<ProductVariant> getVariantsByProductId(int productId);

    List<ProductVariant> getVariantsBySize(String size);

    List<ProductVariant> getVariantsByColor(String color);

    List<ProductVariant> getVariantsBySizeAndColor(String size, String color);

    ProductVariant getVariantByProductSizeAndColor(
            int productId, String size, String color);

    boolean updateStock(int variantId, int quantity);

    boolean increaseStock(int variantId, int quantity);

    boolean decreaseStock(int variantId, int quantity);

    boolean isVariantAvailable(int variantId);

    boolean isQuantityAvailable(int variantId, int quantity);

    boolean updateVariantPrice(int variantId, BigDecimal price);

    List<ProductVariant> getAvailableVariants(int productId);

    boolean variantExists(int productId, String size, String color);
}
