package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.mall.common.BusinessException;
import com.example.mall.common.PageResult;
import com.example.mall.dto.ProductRequests;
import com.example.mall.entity.Product;
import com.example.mall.mapper.ProductMapper;
import com.example.mall.security.UserContext;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class ProductService {
    private final ProductMapper productMapper;
    public ProductService(ProductMapper productMapper) { this.productMapper = productMapper; }
    public PageResult<Product> page(ProductRequests.Query query) {
        long page = query.page() < 1 ? 1 : query.page(); long size = query.size() < 1 || query.size() > 100 ? 10 : query.size();
        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<Product>().select(Product::getId, Product::getSellerId, Product::getCategoryId, Product::getName, Product::getBrand, Product::getMainImage, Product::getPrice, Product::getStock, Product::getSales, Product::getStatus, Product::getCreatedAt).eq(Product::getStatus, 1);
        wrapper.like(query.keyword() != null && !query.keyword().isBlank(), Product::getName, query.keyword()).eq(query.categoryId() != null, Product::getCategoryId, query.categoryId()).eq(query.brand() != null && !query.brand().isBlank(), Product::getBrand, query.brand()).ge(query.minPrice() != null, Product::getPrice, query.minPrice()).le(query.maxPrice() != null, Product::getPrice, query.maxPrice());
        if ("price_asc".equals(query.sort())) wrapper.orderByAsc(Product::getPrice); else if ("price_desc".equals(query.sort())) wrapper.orderByDesc(Product::getPrice); else if ("sales".equals(query.sort())) wrapper.orderByDesc(Product::getSales); else wrapper.orderByDesc(Product::getCreatedAt);
        return PageResult.of(productMapper.selectPage(new Page<>(page, size), wrapper));
    }
    public Product detail(Long id) { Product product = productMapper.selectById(id); if (product == null || product.getStatus() != 1) throw new BusinessException(404, "商品不存在或已下架"); return product; }
    public List<Product> sellerProducts(Long sellerId) { return productMapper.selectList(new LambdaQueryWrapper<Product>().eq(Product::getSellerId, sellerId).orderByDesc(Product::getId)); }
    public Product save(Long sellerId, Long id, ProductRequests.Save request) { Product product = id == null ? new Product() : productMapper.selectById(id); if (product != null && !sellerId.equals(product.getSellerId())) throw new BusinessException(403, "无权操作该商品"); if (product == null) { product = new Product(); product.setSellerId(sellerId); product.setStatus(0); product.setSales(0); product.setVersion(0); }
        product.setName(request.name()); product.setCategoryId(request.categoryId()); product.setBrand(request.brand()); product.setDescription(request.description()); product.setMainImage(request.mainImage()); product.setPrice(request.price()); product.setStock(request.stock()); if (product.getId() == null) productMapper.insert(product); else productMapper.updateById(product); return product; }
    public void changeStatus(Long sellerId, Long id, int status) { Product product = productMapper.selectById(id); if (product == null || !sellerId.equals(product.getSellerId())) throw new BusinessException(403, "无权操作该商品"); productMapper.update(null, new LambdaUpdateWrapper<Product>().eq(Product::getId, id).set(Product::getStatus, status)); }
    public void delete(Long sellerId, Long id) { Product product = productMapper.selectById(id); if (product == null || !sellerId.equals(product.getSellerId())) throw new BusinessException(403, "无权操作该商品"); productMapper.deleteById(id); }
}
