package ru.practicum.ewm.main.compilation.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import ru.practicum.ewm.main.compilation.Compilation;
import ru.practicum.ewm.main.compilation.CompilationMapper;
import ru.practicum.ewm.main.compilation.CompilationRepository;
import ru.practicum.ewm.main.compilation.dto.CompilationDto;
import ru.practicum.ewm.main.exception.NotFoundException;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CompilationServiceImpl implements CompilationService {
    private final CompilationRepository compilationRepository;

    @Override
    public List<CompilationDto> getAllCompilations(boolean pinned, int from, int size) {
        List<Compilation> comps = compilationRepository.findAllByPinned(pinned, size, from);
        return comps.stream().map(CompilationMapper::toCompilationDto).toList();
    }

    @Override
    public CompilationDto getCompilation(long compId) {
        return CompilationMapper.toCompilationDto(
                compilationRepository.findById(compId)
                        .orElseThrow(() -> new NotFoundException("Подборка с id " + compId + " не найдена."))
        );
    }
}
