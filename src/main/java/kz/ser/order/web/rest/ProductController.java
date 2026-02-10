package kz.ser.order.web.rest;


import kz.ser.order.application.abstractions.IProductService;
import kz.ser.order.web.dto.response.ProductDto;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/products")
@RequiredArgsConstructor
public class ProductController {

    private final IProductService productService;

    @GetMapping
    public List<ProductDto> getAll(@RequestParam(defaultValue = "true", required = false) Boolean lowStock) {
        return productService.getAll(lowStock);
    }
}
