
package com.fashionstore.dao;

import java.util.List;

import com.fashionstore.model.ProductImage;

public interface ProductImageDAO {

    // Add a new image to a product
    boolean addProductImage(ProductImage productImage);

    // Update an existing product image
    boolean updateProductImage(ProductImage productImage);

    // Delete an image by image ID
    boolean deleteProductImage(int imageId);

    // Retrieve an image by image ID
    ProductImage getProductImageById(int imageId);

    // Retrieve all images belonging to a product
    List<ProductImage> getImagesByProductId(int productId);

    // Retrieve the first image of a product
    ProductImage getFirstImageByProductId(int productId);

    // Delete all images belonging to a product
    boolean deleteImagesByProductId(int productId);

    // Count images belonging to a product
    int getImageCountByProductId(int productId);

}
