package org.example.demo.service;

import org.example.demo.model.Category;
import org.example.demo.model.Service;
import org.example.demo.repository.ServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ServiceServiceTest {

    @Mock
    private ServiceRepository repository;

    @InjectMocks
    private ServiceService serviceService;

    private Service service;

    @BeforeEach
    void setUp() {
        Category category = new Category();
        category.setId(1L);
        category.setName("Стрижки");

        service = new Service();
        service.setId(10L);
        service.setName("Классическая стрижка");
        service.setPrice(BigDecimal.valueOf(1200));
        service.setDuration(45);
        service.setCategory(category);
    }

    @Test
    @DisplayName("Успешное сохранение услуги")
    void save_Success() {
        when(repository.save(any(Service.class))).thenAnswer(i -> i.getArgument(0));

        Service saved = serviceService.save(service);

        assertNotNull(saved);
        assertEquals("Классическая стрижка", saved.getName());
        verify(repository, times(1)).save(service);
    }

    @Test
    @DisplayName("Поиск услуги по ID")
    void findById_Success() {
        when(repository.findById(10L)).thenReturn(Optional.of(service));

        Service found = serviceService.findById(10L);

        assertNotNull(found);
        assertEquals(10L, found.getId());
    }

    @Test
    @DisplayName("Получение всех услуг")
    void findAll_Success() {
        when(repository.findAll()).thenReturn(List.of(service));

        List<Service> all = serviceService.findAll();

        assertEquals(1, all.size());
        assertEquals("Классическая стрижка", all.get(0).getName());
    }

    @Test
    @DisplayName("Удаление услуги по ID")
    void deleteById_Success() {
        doNothing().when(repository).deleteById(10L);

        serviceService.deleteById(10L);

        verify(repository, times(1)).deleteById(10L);
    }
}
