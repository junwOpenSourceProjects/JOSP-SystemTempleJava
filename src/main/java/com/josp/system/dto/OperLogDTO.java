package com.josp.system.dto;

import com.josp.system.entity.OperLog;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 操作日志DTO
 *
 * <p>继承 OperLog 复用字段与访问器，消除重复字段声明。</p>
 */
@Data
@EqualsAndHashCode(callSuper = true)
public class OperLogDTO extends OperLog {
}
