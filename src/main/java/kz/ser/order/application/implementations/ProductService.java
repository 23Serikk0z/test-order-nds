package kz.ser.order.application.implementations;

import kz.ser.order.application.abstractions.IProductService;
import kz.ser.order.dao.models.Product;
import kz.ser.order.dao.repository.ProductRepository;
import kz.ser.order.web.dto.response.ProductDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService implements IProductService {

    @Value("${stock.low}")
    private Integer lowStocks;

    private final ProductRepository productRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ProductDto> getAll(Boolean lowStock) {

        log.info("getAll lowStocks: {}", lowStocks);
        Specification<Product> specification = (root, query, cb) ->
                cb.lessThan(root.get("stockTotal"), lowStocks);
        var list = productRepository.findAll(specification);

        return list.stream()
                .map(pr -> new ProductDto(
                                pr.getId(),
                                pr.getName(),
                                pr.getSku(),
                                pr.getStockTotal(),
                                pr.getStockReserved()
                        )
                )
                .toList();
    }
}
