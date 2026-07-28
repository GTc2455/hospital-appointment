package com.hospital.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.hospital.entity.Department;

import java.util.List;

public interface DepartmentService extends IService<Department> {

    /**
     * 获取所有启用的科室列表
     */
    List<Department> listEnabled();
}