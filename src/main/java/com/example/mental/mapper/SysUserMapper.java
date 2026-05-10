package com.example.mental.mapper;

import com.example.mental.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface SysUserMapper {
    SysUser findById(@Param("id") Long id);

    SysUser findByUsername(@Param("username") String username);

    List<SysUser> findAll(@Param("role") String role);

    List<SysUser> findByRole(@Param("role") String role);

    int countByUsername(@Param("username") String username, @Param("excludeId") Long excludeId);

    int insert(SysUser user);

    int update(SysUser user);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int deleteById(@Param("id") Long id);
}
