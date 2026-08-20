package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.mall.common.BusinessException;
import com.example.mall.dto.TradeRequests;
import com.example.mall.entity.CartItem;
import com.example.mall.entity.OrderItem;
import com.example.mall.entity.Product;
import com.example.mall.entity.TradeOrder;
import com.example.mall.entity.UserAddress;
import com.example.mall.mapper.CartItemMapper;
import com.example.mall.mapper.OrderItemMapper;
import com.example.mall.mapper.ProductMapper;
import com.example.mall.mapper.TradeOrderMapper;
import com.example.mall.mapper.UserAddressMapper;
import com.example.mall.vo.OrderView;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class OrderService {
    private final TradeOrderMapper orderMapper;
    private final OrderItemMapper itemMapper;
    private final ProductMapper productMapper;
    private final CartItemMapper cartMapper;
    private final UserAddressMapper addressMapper;
    public OrderService(TradeOrderMapper orderMapper, OrderItemMapper itemMapper, ProductMapper productMapper, CartItemMapper cartMapper, UserAddressMapper addressMapper) { this.orderMapper = orderMapper; this.itemMapper = itemMapper; this.productMapper = productMapper; this.cartMapper = cartMapper; this.addressMapper = addressMapper; }

    @Transactional
    public TradeOrder create(Long userId, TradeRequests.OrderCreate request) {
        verifyAddress(userId, request.addressId());
        Product product = productMapper.selectById(request.productId());
        if (product == null || product.getStatus() != 1) throw new BusinessException("商品不可购买");
        if (request.quantity() > product.getStock()) throw new BusinessException("库存不足");
        decreaseStock(product, request.quantity());
        TradeOrder order = newOrder(userId, request.addressId(), request.remark());
        order.setTotalAmount(product.getPrice().multiply(BigDecimal.valueOf(request.quantity()))); orderMapper.insert(order);
        insertItem(order, product, request.quantity());
        return order;
    }

    @Transactional
    public TradeOrder createFromCart(Long userId, TradeRequests.CartOrderCreate request) {
        verifyAddress(userId, request.addressId());
        List<CartItem> cartItems = cartMapper.selectList(new LambdaQueryWrapper<CartItem>().eq(CartItem::getUserId, userId).eq(CartItem::getSelected, 1));
        if (cartItems.isEmpty()) throw new BusinessException("请先选择要结算的商品");
        List<Product> products = new ArrayList<>(); BigDecimal total = BigDecimal.ZERO;
        for (CartItem cart : cartItems) { Product product = productMapper.selectById(cart.getProductId()); if (product == null || product.getStatus() != 1) throw new BusinessException("购物车中存在失效商品"); if (cart.getQuantity() > product.getStock()) throw new BusinessException(product.getName() + "库存不足"); products.add(product); total = total.add(product.getPrice().multiply(BigDecimal.valueOf(cart.getQuantity()))); }
        for (int i = 0; i < cartItems.size(); i++) decreaseStock(products.get(i), cartItems.get(i).getQuantity());
        TradeOrder order = newOrder(userId, request.addressId(), request.remark()); order.setTotalAmount(total); orderMapper.insert(order);
        for (int i = 0; i < cartItems.size(); i++) { insertItem(order, products.get(i), cartItems.get(i).getQuantity()); cartMapper.deleteById(cartItems.get(i).getId()); }
        return order;
    }

    public List<TradeOrder> list(Long userId) { return orderMapper.selectList(new LambdaQueryWrapper<TradeOrder>().eq(TradeOrder::getUserId, userId).orderByDesc(TradeOrder::getId)); }
    public OrderView detail(Long userId, Long id) { TradeOrder order = orderMapper.selectById(id); if (order == null) throw new BusinessException(404, "订单不存在"); if (!userId.equals(order.getUserId())) throw new BusinessException(403, "无权访问该订单"); return new OrderView(order, itemMapper.selectList(new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, id))); }
    @Transactional public void cancel(Long userId, Long id) { OrderView view = detail(userId, id); if (!"PENDING_PAYMENT".equals(view.order().getStatus())) throw new BusinessException("当前订单不可取消"); for (OrderItem item : view.items()) restoreStock(item); view.order().setStatus("CANCELLED"); orderMapper.updateById(view.order()); }
    @Transactional public void confirm(Long userId, Long id) { OrderView view = detail(userId, id); if (!"SHIPPED".equals(view.order().getStatus())) throw new BusinessException("当前订单不可确认收货"); view.order().setStatus("COMPLETED"); view.order().setCompletedAt(LocalDateTime.now()); orderMapper.updateById(view.order()); }
    @Transactional public void pay(String orderNo) { TradeOrder order = orderMapper.selectOne(new LambdaQueryWrapper<TradeOrder>().eq(TradeOrder::getOrderNo, orderNo)); if (order == null) throw new BusinessException(404, "订单不存在"); if (!"PENDING_PAYMENT".equals(order.getStatus())) return; order.setStatus("PAID"); order.setPaymentStatus("PAID"); order.setPaidAt(LocalDateTime.now()); orderMapper.updateById(order); }
    public TradeOrder byOrderNo(String orderNo) { return orderMapper.selectOne(new LambdaQueryWrapper<TradeOrder>().eq(TradeOrder::getOrderNo, orderNo)); }

    private void verifyAddress(Long userId, Long addressId) { UserAddress address = addressMapper.selectById(addressId); if (address == null || !userId.equals(address.getUserId())) throw new BusinessException(403, "收货地址无效或不属于当前用户"); }
    private void decreaseStock(Product product, int quantity) { int changed = productMapper.update(null, new LambdaUpdateWrapper<Product>().eq(Product::getId, product.getId()).eq(Product::getVersion, product.getVersion()).ge(Product::getStock, quantity).setSql("stock = stock - " + quantity).set(Product::getVersion, product.getVersion() + 1)); if (changed != 1) throw new BusinessException("库存竞争，请重试"); }
    private void restoreStock(OrderItem item) { productMapper.update(null, new LambdaUpdateWrapper<Product>().eq(Product::getId, item.getProductId()).setSql("stock = stock + " + item.getQuantity()).setSql("version = version + 1")); }
    private TradeOrder newOrder(Long userId, Long addressId, String remark) { TradeOrder order = new TradeOrder(); order.setOrderNo(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")) + UUID.randomUUID().toString().substring(0, 8)); order.setUserId(userId); order.setAddressId(addressId); order.setStatus("PENDING_PAYMENT"); order.setPaymentStatus("UNPAID"); order.setRemark(remark); return order; }
    private void insertItem(TradeOrder order, Product product, int quantity) { OrderItem item = new OrderItem(); item.setOrderId(order.getId()); item.setProductId(product.getId()); item.setProductName(product.getName()); item.setProductImage(product.getMainImage()); item.setPrice(product.getPrice()); item.setQuantity(quantity); item.setAmount(product.getPrice().multiply(BigDecimal.valueOf(quantity))); itemMapper.insert(item); }
}