package com.sheng.heritagenexus.mapper;

import com.sheng.heritagenexus.entity.OperationRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;

public interface OperationLogMapper {
    @Insert("""
        insert into operation_log(admin_id, username, module, action, success, duration_ms, created_at)
        values(#{adminId}, #{username}, #{module}, #{action}, #{success}, #{durationMs}, #{createdAt})
        """)
    void insert(OperationRecord record);

    @Select("""
        <script>
        select id, admin_id, username, module, action, success, duration_ms, created_at
        from operation_log
        <where>
            <if test="keyword != null and keyword != ''">
                and (locate(#{keyword}, username) > 0 or locate(#{keyword}, module) > 0
                     or locate(#{keyword}, action) > 0)
            </if>
            <if test="success != null">and success = #{success}</if>
        </where>
        order by id desc
        </script>
        """)
    List<OperationRecord> search(@Param("keyword") String keyword, @Param("success") Boolean success);
}
