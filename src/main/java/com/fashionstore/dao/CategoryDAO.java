
package com.fashionstore.dao;

import java.util.List;

import com.fashionstore.model.Category;

public interface CategoryDAO {

    // Add a new category
    boolean addCategory(Category category);

    // Update category details
    boolean updateCategory(Category category);

    // Delete category by ID
    boolean deleteCategory(int categoryId);

    // Retrieve category by ID
    Category getCategoryById(int categoryId);

    // Retrieve category by name
    Category getCategoryByName(String categoryName);

    // Check whether category already exists
    boolean categoryExists(String categoryName);

    // Retrieve all categories
    List<Category> getAllCategories();

    // Search categories by name
    List<Category> searchCategories(String keyword);

    // Count products belonging to a category
    int getProductCountByCategory(int categoryId);

}
