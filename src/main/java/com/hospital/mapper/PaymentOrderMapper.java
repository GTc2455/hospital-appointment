package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.hospital.dto.PaymentOrderVO;
import com.hospital.entity.PaymentOrder;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface PaymentOrderMapper extends BaseMapper<PaymentOrder> {

    /**
     * 自定义分页查询：获取我的支付记录（含就诊人姓名）
     * @param page 分页对象
     * @param userId 当前登录用户ID (用于过滤属于该用户的就诊人)
     * @param status 订单状态 (可选)
     * @return 分页结果
     */
    IPage<PaymentOrderVO> selectMyPaymentPage(IPage<PaymentOrderVO> page,
                                              @Param("userId") Long userId,
                                              @Param("status") Integer status);
}