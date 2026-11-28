package ru.practicum.ewm.main.compilation;

import java.util.List;

public interface CompilationService {
    List<CompilationDto> getAllCompilations(boolean pinned, int from, int size);

    CompilationDto getCompilation(long compId);
}
