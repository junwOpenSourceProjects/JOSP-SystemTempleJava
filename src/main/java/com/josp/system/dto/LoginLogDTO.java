package com.josp.system.dto;

import com.josp.system.entity.LoginLog;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录日志DTO
 *
 * <p>继承 LoginLog 复用字段与访问器，消除重复字段声明。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class LoginLogDTO extends LoginLog {
}
