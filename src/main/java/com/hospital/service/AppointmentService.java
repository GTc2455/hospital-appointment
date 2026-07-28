package com.hospital.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.dto.AppointmentDTO;
import com.hospital.entity.Appointment;

public interface AppointmentService extends IService<Appointment> {

    /**
     * 创建预约
     */
    Appointment createAppointment(AppointmentDTO appointmentDTO);

    /**
     * 取消预约
     */
    void cancelAppointment(Long id);

    /**
     *处理超时订单
     */
    void cancelTimeoutOrder(String appointNo);


    /**
     * 分页查询用户预约
     */
    IPage<Appointment> pageUserAppointment(Integer pageNum, Integer pageSize, Integer status);

    /**
     * 获取预约详情
     */
    Appointment getAppointmentDetail(Long id);

    /**
     * 完成就诊
     */
    void completeAppointment(Long id);
}