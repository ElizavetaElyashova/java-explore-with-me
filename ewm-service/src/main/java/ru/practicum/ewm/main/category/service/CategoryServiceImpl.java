package ru.practicum.ewm.main.category.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.ewm.main.category.CategoryRepository;
import ru.practicum.ewm.main.category.dto.CategoryDto;
import ru.practicum.ewm.main.exception.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;


    @Override
    public List<CategoryDto> getAll(int from, int size) {
        return categoryRepository.findAllCategories(size, from).stream()
                .map(CategoryDto::to)
                .toList();
    }

    @Override
    public CategoryDto getById(long catId) {
        return CategoryDto.to(categoryRepository.findById(catId)
                .orElseThrow(() -> new NotFoundException("Категория с id " + catId + " не найдена.")));
    }
}
