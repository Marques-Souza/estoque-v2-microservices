package com.estoque.cadastro_service.service;

import com.estoque.cadastro_service.dto.SupplierRequestDto;
import com.estoque.cadastro_service.dto.SupplierRequestUpdateDto;
import com.estoque.cadastro_service.dto.SupplierResponseDto;
import com.estoque.cadastro_service.exception.SupplierAlreadyExistsException;
import com.estoque.cadastro_service.exception.SupplierNotFoundException;
import com.estoque.cadastro_service.mapper.SupplierMapper;
import com.estoque.cadastro_service.model.Supplier;
import com.estoque.cadastro_service.repository.SupplierRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class SupplierServiceTest {

    @Mock
    private SupplierRepository supplierRepository;

    @Mock
    private SupplierMapper supplierMapper;

    @InjectMocks
    private SupplierService supplierService;

    private UUID id;
    private SupplierRequestDto requestDto;
    private SupplierRequestUpdateDto updateDto;
    private Supplier supplier;
    private SupplierResponseDto responseDto;

    @BeforeEach
    void setUp(){
        id = UUID.randomUUID();
        requestDto = new SupplierRequestDto("São Matheus paulista", "saopaulista@gmail.com", "6199999999", "08242206000130");
        updateDto = new SupplierRequestUpdateDto("São Matheus", null, null);

        supplier = new Supplier();
        supplier.setName("São Matheus paulista");
        supplier.setEmail("saopaulista@gmail.com");
        supplier.setPhone("6199999999");
        supplier.setCnpj("08242206000130");

        responseDto = new SupplierResponseDto(id, "São Matheus paulista", "saopaulista@gmail.com", "6199999999", "08242206000130");
    }

    // ---------- CREATE ----------

    @Test
    void shouldThrowWhenEmailAlreadyExists(){
        when(supplierRepository.existsByEmail(requestDto.email())).thenReturn(true);

        assertThrows(SupplierAlreadyExistsException.class, () -> supplierService.create(requestDto));

        verify(supplierRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCnpjAlreadyExists(){
        when(supplierRepository.existsByCnpj(requestDto.cnpj())).thenReturn(true);

        assertThrows(SupplierAlreadyExistsException.class, () -> supplierService.create(requestDto));

        verify(supplierRepository, never()).save(any());
    }

    @Test
    void shouldCreateSupplierWhenDataIsValid(){
        when(supplierMapper.toEntity(requestDto)).thenReturn(supplier);
        when(supplierRepository.save(supplier)).thenReturn(supplier);
        when(supplierMapper.toResponse(supplier)).thenReturn(responseDto);

        SupplierResponseDto result = supplierService.create(requestDto);

        assertEquals(responseDto, result);
        verify(supplierRepository).save(supplier);
    }

    // ---------- FIND BY ID ----------

    @Test
    void shouldReturnSupplierWhenIdExists(){
        when(supplierRepository.findById(id)).thenReturn(Optional.of(supplier));
        when(supplierMapper.toResponse(supplier)).thenReturn(responseDto);

        SupplierResponseDto result = supplierService.findById(id);

        assertEquals(responseDto, result);
    }

    @Test
    void shouldThrowNotFoundWhenIdDoesNotExist(){
        when(supplierRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(SupplierNotFoundException.class, () -> supplierService.findById(id));
    }

    // ---------- FIND ALL ----------

    @Test
    void shouldReturnAllSuppliersWithPagination(){
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Supplier> suppliers = new PageImpl<>(List.of(supplier), pageable, 1);
        when(supplierRepository.findAll(pageable)).thenReturn(suppliers);
        when(supplierMapper.toResponse(supplier)).thenReturn(responseDto);

        Page<SupplierResponseDto> result = supplierService.findAll(null, pageable);

        assertEquals(List.of(responseDto), result.getContent());
        assertEquals(1, result.getTotalElements());
        verify(supplierRepository).findAll(pageable);
    }

    @Test
    void shouldReturnMatchingSuppliersWithPagination(){
        String search = "São Matheus";
        PageRequest pageable = PageRequest.of(0, 10);
        Page<Supplier> suppliers = new PageImpl<>(List.of(supplier), pageable, 1);
        when(supplierRepository.findBySearch(search, pageable)).thenReturn(suppliers);
        when(supplierMapper.toResponse(supplier)).thenReturn(responseDto);

        Page<SupplierResponseDto> result = supplierService.findAll(search, pageable);

        assertEquals(List.of(responseDto), result.getContent());
        assertEquals(1, result.getTotalElements());
        verify(supplierRepository).findBySearch(search, pageable);
    }

    // ---------- UPDATE ----------

    @Test
    void shouldThrowNotFoundWhenUpdatingNonexistentSupplier(){
        when(supplierRepository.findById(id)).thenReturn(Optional.empty());

        assertThrows(SupplierNotFoundException.class, () -> supplierService.update(id, updateDto));
        verify(supplierMapper, never()).updateEntity(any(), any());
    }

    @Test
    void shouldUpdateSupplierWhenIdExists(){
        when(supplierRepository.findById(id)).thenReturn(Optional.of(supplier));
        when(supplierMapper.toResponse(supplier)).thenReturn(responseDto);
        when(supplierRepository.save(supplier)).thenReturn(supplier);

        SupplierResponseDto result = supplierService.update(id, updateDto);

        assertEquals(responseDto, result);
        verify(supplierMapper).updateEntity(updateDto, supplier);
    }
}
