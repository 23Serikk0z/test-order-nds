package kz.ser.order.web.dto.response;

public record ProductDto(Long id, String name, String sku, Integer stockTotal, Integer stockReserved) { }
