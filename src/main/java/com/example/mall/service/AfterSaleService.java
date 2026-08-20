package com.example.mall.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.mall.common.BusinessException;
import com.example.mall.dto.TradeRequests;
import com.example.mall.entity.AfterSale;
import com.example.mall.entity.TradeOrder;
import com.example.mall.mapper.AfterSaleMapper;
import com.example.mall.mapper.TradeOrderMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class AfterSaleService {
    private final AfterSaleMapper afterSaleMapper;
    private final TradeOrderMapper orderMapper;
    public AfterSaleService(AfterSaleMapper afterSaleMapper, TradeOrderMapper orderMapper) { this.afterSaleMapper = afterSaleMapper; this.orderMapper = orderMapper; }
    @Transactional public AfterSale apply(Long userId, TradeRequests.AfterSaleCreate request) { TradeOrder order = orderMapper.selectById(request.orderId()); if (order == null || !userId.equals(order.getUserId())) throw new BusinessException(403, "无权申请该订单售后"); if (!List.of("PAID", "SHIPPED", "COMPLETED").contains(order.getStatus())) throw new BusinessException("当前订单不可申请售后"); AfterSale afterSale = new AfterSale(); afterSale.setAfterSaleNo("AS" + System.currentTimeMillis() + UUID.randomUUID().toString().substring(0, 4)); afterSale.setOrderId(order.getId()); afterSale.setUserId(userId); afterSale.setType(request.type()); afterSale.setReason(request.reason()); afterSale.setAmount(order.getTotalAmount()); afterSale.setStatus("PENDING_REVIEW"); afterSaleMapper.insert(afterSale); return afterSale; }
    public List<AfterSale> list(Long userId) { return afterSaleMapper.selectList(new LambdaQueryWrapper<AfterSale>().eq(AfterSale::getUserId, userId).orderByDesc(AfterSale::getId)); }
    @Transactional public void audit(Long id, boolean approved, String remark) { AfterSale item = afterSaleMapper.selectById(id); if (item == null) throw new BusinessException(404, "售后单不存在"); item.setStatus(approved ? "APPROVED" : "REJECTED"); item.setAuditRemark(remark); item.setUpdatedAt(LocalDateTime.now()); afterSaleMapper.updateById(item); }
}
