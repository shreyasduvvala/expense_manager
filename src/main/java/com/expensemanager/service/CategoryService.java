package com.expensemanager.service;

import com.expensemanager.model.Category;
import com.expensemanager.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public List<Category> getAll() {
        return categoryRepository.findAll();
    }

    @Transactional
    public Category create(Category category) {
        if (categoryRepository.existsByName(category.getName()))
            throw new RuntimeException("Category already exists: " + category.getName());
        return categoryRepository.save(category);
    }

    @Transactional
    public Category update(Long id, Category updated) {
        Category c = categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found"));
        c.setName(updated.getName());
        c.setIcon(updated.getIcon());
        c.setColor(updated.getColor());
        c.setType(updated.getType());
        return categoryRepository.save(c);
    }

    @Transactional
    public void delete(Long id) {
        categoryRepository.deleteById(id);
    }
}
