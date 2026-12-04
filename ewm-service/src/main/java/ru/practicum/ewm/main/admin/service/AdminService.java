package ru.practicum.ewm.main.admin.service;

import ru.practicum.ewm.main.category.dto.CategoryDto;
import ru.practicum.ewm.main.category.dto.NewCategoryDto;
import ru.practicum.ewm.main.compilation.dto.CompilationDto;
import ru.practicum.ewm.main.compilation.dto.NewCompilationDto;
import ru.practicum.ewm.main.compilation.dto.UpdateCompilationRequest;
import ru.practicum.ewm.main.event.dto.EventFullDto;
import ru.practicum.ewm.main.event.dto.EventState;
import ru.practicum.ewm.main.event.dto.UpdateEventAdminRequest;
import ru.practicum.ewm.main.user.dto.NewUserRequest;
import ru.practicum.ewm.main.user.dto.UserDto;

import java.util.List;

public interface AdminService {
    List<UserDto> getUsers(List<Integer> ids, int from, int size);

    UserDto postUser(NewUserRequest newUser);

    void deleteUser(long userId);

    CategoryDto postCategory(NewCategoryDto newCategoryDto);

    void deleteCategory(long catId);

    CategoryDto patchCategory(long catId, CategoryDto categoryDto);

    List<EventFullDto> getEvents(List<Long> users, List<EventState> states, List<Long> categories, String rangeStart, String rangeEnd, int from, int size);

    EventFullDto patchEvent(long eventId, UpdateEventAdminRequest updateEventAdminRequest);

    CompilationDto postCompilation(NewCompilationDto newCompilationDto);

    void deleteCompilation(long compId);

    CompilationDto patchCompilation(long compId, UpdateCompilationRequest updateCompilationRequest);
}
