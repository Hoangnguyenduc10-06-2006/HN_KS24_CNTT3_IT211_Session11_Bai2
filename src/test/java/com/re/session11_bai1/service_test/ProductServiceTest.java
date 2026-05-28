package com.re.session11_bai1.service_test;

import com.re.session11_bai1.service.ProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.Mock;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductService.ProductRepository productRepository;

    private ProductService productService;

    @BeforeEach
    void setUp() {
        productService = new ProductService(productRepository);
    }

    @Test
    @DisplayName("1. Thêm số lượng hợp lệ vào sản phẩm hiện có")
    void testAddStockSuccessfully() {
        ProductService.Product product = new ProductService.Product("P001", 10);
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(product);

        int updatedStock = productService.updateStock("P001", 5);

        assertThat(updatedStock).isEqualTo(15);
        assertThat(product.getStockQuantity()).isEqualTo(15);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("2. Trừ số lượng hợp lệ từ sản phẩm hiện có")
    void testDeductStockSuccessfully() {
        ProductService.Product product = new ProductService.Product("P001", 10);
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(product);

        int updatedStock = productService.updateStock("P001", -4);

        assertThat(updatedStock).isEqualTo(6);
        assertThat(product.getStockQuantity()).isEqualTo(6);
        verify(productRepository, times(1)).save(product);
    }

    @Test
    @DisplayName("3. Cố gắng trừ số lượng lớn hơn tồn kho hiện có")
    void testDeductStockMoreThanAvailableShouldThrowException() {
        ProductService.Product product = new ProductService.Product("P001", 10);
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));

        assertThatThrownBy(() -> productService.updateStock("P001", -15))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Resulting stock would be negative");

        verify(productRepository, never()).save(any(ProductService.Product.class));
    }

    @Test
    @DisplayName("4. Cập nhật tồn kho cho sản phẩm không tồn tại")
    void testUpdateStockForNonExistingProductShouldThrowException() {
        when(productRepository.findById("P999")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> productService.updateStock("P999", 5))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("không thấy sp với id: P999");

        verify(productRepository, never()).save(any(ProductService.Product.class));
    }

    @Test
    @DisplayName("5. Kiểm tra phương thức save được gọi đúng cách sau khi cập nhật thành công")
    void testSaveMethodIsCalledOnSuccessfulUpdate() {
        ProductService.Product product = new ProductService.Product("P002", 20);
        when(productRepository.findById("P002")).thenReturn(Optional.of(product));
        when(productRepository.save(any(ProductService.Product.class))).thenReturn(product);

        productService.updateStock("P002", 10);

        verify(productRepository, times(1)).save(product);
    }
}