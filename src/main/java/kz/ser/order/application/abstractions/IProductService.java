package kz.ser.order.application.abstractions;

import kz.ser.order.web.dto.response.ProductDto;

import java.util.List;

public interface IProductService {
    List<ProductDto> getAll(Boolean lowStock);
}
