package com.hospital.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.hospital.entity.Notice;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Update;

/**
 * 公告 Mapper 接口
 */
@Mapper
public interface NoticeMapper extends BaseMapper<Notice> {

    /**
     * 如果后续数据库增加了 view_count 字段，可以使用此方法更新
     */
//    @Update("UPDATE notice SET view_count = view_count + 1 WHERE id = #{id}")
//    void updateViewCount(Long id);
}